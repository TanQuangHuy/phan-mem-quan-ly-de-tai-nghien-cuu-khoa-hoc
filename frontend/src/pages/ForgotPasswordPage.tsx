import { useState } from 'react';
import { Alert, Button, Card, Form, Input, Typography } from 'antd';
import { ArrowLeftOutlined, MailOutlined } from '@ant-design/icons';
import { Link } from 'react-router-dom';
import { apiClient } from '../api/client';

const { Title, Text, Paragraph } = Typography;

export function ForgotPasswordPage() {
  const [sent, setSent] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function submit(values: { email: string }) {
    setLoading(true);
    setError('');
    try {
      await apiClient.post('/auth/forgot-password', { email: values.email.trim() });
      setSent(true);
    } catch {
      setError('Không thể ghi nhận yêu cầu lúc này. Vui lòng thử lại.');
    } finally { setLoading(false); }
  }

  return <main className="recovery-shell"><Card className="recovery-card" bordered={false}><div className="mobile-brand">UTE<span>·</span>NCKH</div><Text className="form-kicker">HỖ TRỢ TÀI KHOẢN</Text><Title level={2}>Quên mật khẩu?</Title><Paragraph className="form-intro">Nhập email cơ quan để ghi nhận yêu cầu hỗ trợ đặt lại mật khẩu.</Paragraph>
    {sent ? <Alert type="success" showIcon message="Yêu cầu đã được ghi nhận" description="Vui lòng liên hệ quản trị viên hệ thống để được hỗ trợ." /> : <>{error && <Alert className="login-error" type="error" showIcon message={error} />}<Form layout="vertical" onFinish={submit} requiredMark={false}><Form.Item label="Email cơ quan" name="email" rules={[{ required: true, message: 'Vui lòng nhập email' }, { type: 'email', message: 'Email chưa đúng định dạng' }]}><Input prefix={<MailOutlined />} placeholder="ten@ute.udn.vn" size="large" /></Form.Item><Button className="login-submit" type="primary" htmlType="submit" loading={loading} block>Gửi yêu cầu</Button></Form></>}
    <Link className="back-login" to="/"><ArrowLeftOutlined /> Quay lại đăng nhập</Link><Text className="recovery-help">Nếu không truy cập được email, hãy liên hệ Phòng Khoa học.</Text>
  </Card></main>;
}
