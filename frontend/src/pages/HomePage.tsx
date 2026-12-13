import { useEffect, useState } from 'react';
import { Alert, Button, Card, Checkbox, Form, Input, Space, Typography } from 'antd';
import { ArrowRightOutlined, LockOutlined, UserOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { login } from '../api/client';

const { Title, Paragraph, Text } = Typography;

export function HomePage() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [remember, setRemember] = useState(true);
  const [form] = Form.useForm();

  useEffect(() => {
    const savedUsername = localStorage.getItem('nckh.savedUsername');
    if (savedUsername) form.setFieldValue('tenDangNhap', savedUsername);
  }, [form]);

  async function submit(values: { tenDangNhap: string; matKhau: string }) {
    setLoading(true);
    setError('');
    try {
      const session = await login(values.tenDangNhap.trim(), values.matKhau);
      localStorage.setItem('nckh.user', JSON.stringify(session.user));
      if (remember) localStorage.setItem('nckh.savedUsername', values.tenDangNhap.trim());
      else localStorage.removeItem('nckh.savedUsername');
      navigate('/dashboard', { replace: true });
    } catch {
      setError('Tên đăng nhập hoặc mật khẩu không đúng. Vui lòng thử lại.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="login-shell">
      <section className="login-brand-panel">
        <div className="brand-mark">UTE<span>·</span>NCKH</div>
        <div className="brand-copy">
          <Text className="eyebrow">ĐẠI HỌC ĐÀ NẴNG · TRƯỜNG ĐH SƯ PHẠM KỸ THUẬT</Text>
          <Title>Quản lý đề tài<br />khoa học và công nghệ</Title>
          <Paragraph>Số hóa hành trình nghiên cứu, từ đề xuất đến nghiệm thu và lưu trữ hồ sơ.</Paragraph>
          <div className="brand-divider" />
          <Text className="brand-caption">Quy trình QT.01-KHCN <span>·</span> ISO 9001:2015</Text>
        </div>
        <div className="brand-footer">PHÒNG KHOA HỌC · UTE ĐÀ NẴNG</div>
      </section>
      <section className="login-form-panel">
        <Card className="login-card" variant="borderless">
          <div className="mobile-brand">UTE<span>·</span>NCKH</div>
          <Text className="form-kicker">CỔNG THÔNG TIN NỘI BỘ</Text>
          <Title level={2}>Chào mừng trở lại</Title>
          <Paragraph className="form-intro">Đăng nhập để tiếp tục công việc nghiên cứu của bạn.</Paragraph>
          {error && <Alert className="login-error" type="error" showIcon message={error} />}
          <Form form={form} layout="vertical" size="large" onFinish={submit} requiredMark={false}>
            <Form.Item label="Tên đăng nhập" name="tenDangNhap" rules={[{ required: true, message: 'Vui lòng nhập tên đăng nhập' }]}>
              <Input prefix={<UserOutlined />} placeholder="Nhập tên đăng nhập" autoComplete="username" />
            </Form.Item>
            <Form.Item label="Mật khẩu" name="matKhau" rules={[{ required: true, message: 'Vui lòng nhập mật khẩu' }]}>
              <Input.Password prefix={<LockOutlined />} placeholder="Nhập mật khẩu" autoComplete="current-password" />
            </Form.Item>
            <div className="login-options">
              <Checkbox checked={remember} onChange={(event) => setRemember(event.target.checked)}>Ghi nhớ tên đăng nhập</Checkbox>
              <Button type="link" className="forgot-button" onClick={() => navigate('/quen-mat-khau')}>Quên mật khẩu?</Button>
            </div>
            <Button className="login-submit" type="primary" htmlType="submit" loading={loading} block>
              Đăng nhập <ArrowRightOutlined />
            </Button>
          </Form>
          <div className="form-bottom"><span />DÀNH CHO CÁN BỘ, GIẢNG VIÊN VÀ HỘI ĐỒNG<span /></div>
          <Space className="security-note"><LockOutlined /><Text>Phiên làm việc được bảo vệ an toàn</Text></Space>
        </Card>
      </section>
    </main>
  );
}
