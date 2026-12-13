import { useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Alert, Button, Card, Col, Form, Input, Row, Skeleton, Typography, message } from 'antd';
import { SaveOutlined, UserOutlined } from '@ant-design/icons';
import { apiClient, type UserProfile } from '../api/client';

const { Title, Text } = Typography;

export function ProfilePage({ onUpdate }: { onUpdate: (user: UserProfile) => void }) {
  const [form] = Form.useForm();
  const profile = useQuery({ queryKey: ['me'], queryFn: async () => (await apiClient.get<UserProfile>('/me')).data });

  useEffect(() => { if (profile.data) form.setFieldsValue(profile.data); }, [form, profile.data]);

  async function save(values: Partial<UserProfile>) {
    try {
      const { data } = await apiClient.patch<UserProfile>('/me', values);
      onUpdate(data);
      await profile.refetch();
      message.success('Đã cập nhật hồ sơ cá nhân');
    } catch {
      message.error('Không thể cập nhật hồ sơ. Vui lòng kiểm tra dữ liệu và thử lại.');
    }
  }

  return <div className="dashboard-page"><div className="page-heading"><div><Text className="page-eyebrow">TÀI KHOẢN CỦA BẠN</Text><Title level={2}>Hồ sơ cá nhân</Title><Text className="page-subtitle">Thông tin liên hệ và hồ sơ chuyên môn.</Text></div></div>
    {profile.isLoading ? <Card><Skeleton active /></Card> : profile.isError ? <Alert type="error" showIcon message="Không tải được hồ sơ" /> : <Card className="content-card profile-card"><div className="profile-banner"><div className="profile-avatar"><UserOutlined /></div><div><Title level={4}>{profile.data?.hoTen}</Title><Text type="secondary">{profile.data?.tenDangNhap} · {profile.data?.roles?.join(' · ')}</Text></div></div>
      <Form form={form} layout="vertical" onFinish={save} requiredMark={false}>
        <Row gutter={18}><Col xs={24} md={12}><Form.Item label="Họ và tên" name="hoTen" rules={[{ required: true, message: 'Vui lòng nhập họ tên' }]}><Input /></Form.Item></Col><Col xs={24} md={12}><Form.Item label="Tên đăng nhập"><Input value={profile.data?.tenDangNhap} disabled /></Form.Item></Col>
          <Col xs={24} md={12}><Form.Item label="Email" name="email"><Input type="email" /></Form.Item></Col><Col xs={24} md={12}><Form.Item label="Số điện thoại" name="soDienThoai"><Input /></Form.Item></Col>
          <Col xs={24} md={12}><Form.Item label="Đơn vị công tác" name="donViCongTac"><Input /></Form.Item></Col><Col xs={24} md={12}><Form.Item label="Học vị" name="hocVi"><Input /></Form.Item></Col>
          <Col xs={24} md={12}><Form.Item label="Chức danh khoa học" name="chucDanhKhoaHoc"><Input /></Form.Item></Col><Col xs={24} md={12}><Form.Item label="Khoa" name="tenKhoa"><Input value={profile.data?.tenKhoa} disabled /></Form.Item></Col>
          <Col xs={24}><Form.Item label="Chuyên môn" name="chuyenMon"><Input.TextArea rows={3} /></Form.Item></Col><Col xs={24}><Form.Item label="Địa chỉ liên hệ" name="diaChiLienHe"><Input.TextArea rows={2} /></Form.Item></Col>
        </Row><Button type="primary" htmlType="submit" icon={<SaveOutlined />}>Lưu thay đổi</Button>
      </Form></Card>}
  </div>;
}
