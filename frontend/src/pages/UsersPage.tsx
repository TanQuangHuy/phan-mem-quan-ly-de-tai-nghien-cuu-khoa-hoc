import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Form, Input, Modal, Select, Space, Table, Tag, Typography, message } from 'antd';
import { PlusOutlined, SearchOutlined, TeamOutlined } from '@ant-design/icons';
import { apiClient, type UserProfile } from '../api/client';

const { Title, Text } = Typography;
interface PageResult<T> { content: T[]; totalElements: number; number: number; size: number }

export function UsersPage({ canCreate }: { canCreate: boolean }) {
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [open, setOpen] = useState(false);
  const [form] = Form.useForm();
  const queryClient = useQueryClient();
  const users = useQuery({ queryKey: ['users', query, page], queryFn: async () => (await apiClient.get<PageResult<UserProfile>>('/users', { params: { q: query || undefined, page, size: 10, sort: 'hoTen,asc' } })).data });
  const create = useMutation({ mutationFn: (values: Record<string, unknown>) => apiClient.post('/users', values), onSuccess: () => { message.success('Đã tạo tài khoản'); setOpen(false); form.resetFields(); void queryClient.invalidateQueries({ queryKey: ['users'] }); }, onError: () => message.error('Không thể tạo tài khoản. Kiểm tra tên đăng nhập, email và mã khoa.') });

  return <div className="dashboard-page"><div className="page-heading"><div><Text className="page-eyebrow">QUẢN TRỊ HỆ THỐNG</Text><Title level={2}>Người dùng</Title><Text className="page-subtitle">Tra cứu tài khoản, vai trò và đơn vị công tác.</Text></div>{canCreate && <Button type="primary" icon={<PlusOutlined />} onClick={() => setOpen(true)}>Thêm người dùng</Button>}</div>
    <Card className="content-card users-card" title={<Space><TeamOutlined /><span>Danh sách tài khoản</span></Space>} extra={<Input allowClear prefix={<SearchOutlined />} placeholder="Tìm theo tên, email..." value={query} onChange={(event) => { setPage(0); setQuery(event.target.value); }} />}> 
      {users.isError && <Alert type="error" showIcon message="Không tải được danh sách người dùng" description="Tài khoản hiện tại có thể chưa được cấp quyền quản lý người dùng." />}
      <Table<UserProfile> rowKey="idNguoiDung" loading={users.isLoading} dataSource={users.data?.content ?? []} pagination={{ current: page + 1, pageSize: 10, total: users.data?.totalElements ?? 0, showSizeChanger: false, onChange: (next) => setPage(next - 1), showTotal: (total) => `${total} tài khoản` }} columns={[
        { title: 'Người dùng', key: 'user', render: (_, row) => <div className="table-user"><span className="table-avatar">{row.hoTen?.slice(0, 1)}</span><div><Text strong>{row.hoTen}</Text><Text type="secondary">{row.tenDangNhap}</Text></div></div> },
        { title: 'Email', dataIndex: 'email', render: (value?: string) => value || '—' },
        { title: 'Đơn vị', dataIndex: 'tenKhoa', render: (value?: string, row?: UserProfile) => value || row?.maKhoa || '—' },
        { title: 'Vai trò', dataIndex: 'roles', render: (roles: string[] = []) => <Space size={[4, 4]} wrap>{roles.map((role) => <Tag key={role} color="blue">{role}</Tag>)}</Space> },
      ]} />
    </Card>
    <Modal title="Tạo tài khoản người dùng" open={canCreate && open} onCancel={() => setOpen(false)} onOk={() => form.submit()} confirmLoading={create.isPending} okText="Tạo tài khoản" cancelText="Hủy" destroyOnClose>
      <Form form={form} layout="vertical" onFinish={(values) => create.mutate(values)} initialValues={{ loaiNguoiDung: 'GIANG_VIEN', roles: ['GIANG_VIEN'] }}>
        <Form.Item name="tenDangNhap" label="Tên đăng nhập" rules={[{ required: true }]}><Input autoComplete="off" /></Form.Item><Form.Item name="matKhau" label="Mật khẩu khởi tạo" rules={[{ required: true }, { min: 8, message: 'Tối thiểu 8 ký tự' }]}><Input.Password autoComplete="new-password" /></Form.Item>
        <Form.Item name="hoTen" label="Họ và tên" rules={[{ required: true }]}><Input /></Form.Item><Form.Item name="email" label="Email" rules={[{ required: true }, { type: 'email' }]}><Input /></Form.Item><Form.Item name="soDienThoai" label="Số điện thoại"><Input /></Form.Item><Form.Item name="maKhoa" label="Mã khoa"><Input /></Form.Item>
        <Form.Item name="loaiNguoiDung" label="Vai trò chính" rules={[{ required: true }]}><Select options={['ADMIN','QLKH','BCN_KHOA','HOI_DONG','GIANG_VIEN','CHU_NHIEM','THANH_VIEN','SINH_VIEN','BGH','KH_TC'].map((role) => ({ value: role, label: role }))} /></Form.Item>
        <Form.Item name="roles" label="Vai trò được gán" rules={[{ required: true }]}><Select mode="multiple" options={['ADMIN','QLKH','BCN_KHOA','HOI_DONG','GIANG_VIEN','CHU_NHIEM','THANH_VIEN','SINH_VIEN','BGH','KH_TC'].map((role) => ({ value: role, label: role }))} /></Form.Item>
      </Form>
    </Modal>
  </div>;
}
