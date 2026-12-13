import axios, { type InternalAxiosRequestConfig } from 'axios';

const ACCESS_TOKEN_KEY = 'nckh.accessToken';
const REFRESH_TOKEN_KEY = 'nckh.refreshToken';

export interface UserProfile {
  idNguoiDung: number;
  tenDangNhap: string;
  hoTen: string;
  email?: string;
  soDienThoai?: string;
  maKhoa?: string;
  tenKhoa?: string;
  hocVi?: string;
  chucDanhKhoaHoc?: string;
  roles: string[];
}

export interface TokenResponse {
  accessToken: string;
  refreshToken: string;
  user: UserProfile;
  roles: string[];
}

export const apiClient = axios.create({
  baseURL: '/api/v1',
  headers: { 'Content-Type': 'application/json' },
});

export const tokenStore = {
  getAccess: () => localStorage.getItem(ACCESS_TOKEN_KEY),
  getRefresh: () => localStorage.getItem(REFRESH_TOKEN_KEY),
  save: (tokens: Pick<TokenResponse, 'accessToken' | 'refreshToken'>) => {
    localStorage.setItem(ACCESS_TOKEN_KEY, tokens.accessToken);
    localStorage.setItem(REFRESH_TOKEN_KEY, tokens.refreshToken);
  },
  clear: () => {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
  },
};

apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = tokenStore.getAccess();
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

let refreshInFlight: Promise<string | null> | null = null;

apiClient.interceptors.response.use(
  (response) => response,
  async (error: unknown) => {
    if (!axios.isAxiosError(error) || error.response?.status !== 401) throw error;
    const original = error.config as (InternalAxiosRequestConfig & { _retry?: boolean }) | undefined;
    const refreshToken = tokenStore.getRefresh();
    if (!original || original._retry || !refreshToken || original.url?.includes('/auth/')) {
      tokenStore.clear();
      window.dispatchEvent(new Event('nckh:unauthorized'));
      throw error;
    }

    original._retry = true;
    refreshInFlight ??= apiClient.post<TokenResponse>('/auth/refresh', { refreshToken })
      .then(({ data }) => {
        tokenStore.save(data);
        return data.accessToken;
      })
      .catch(() => {
        tokenStore.clear();
        window.dispatchEvent(new Event('nckh:unauthorized'));
        return null;
      })
      .finally(() => { refreshInFlight = null; });

    const nextToken = await refreshInFlight;
    if (!nextToken) throw error;
    original.headers.Authorization = `Bearer ${nextToken}`;
    return apiClient(original);
  },
);

export async function login(tenDangNhap: string, matKhau: string) {
  const { data } = await apiClient.post<TokenResponse>('/auth/login', {
    ten_dang_nhap: tenDangNhap,
    mat_khau: matKhau,
  });
  tokenStore.save(data);
  return data;
}
