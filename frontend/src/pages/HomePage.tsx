import { Card, Typography } from 'antd';

const { Title, Paragraph } = Typography;

export function HomePage() {
  return (
    <div style={{ padding: 24, maxWidth: 960, margin: '0 auto' }}>
      <Card>
        <Title level={3} style={{ color: '#0B5CAD', marginTop: 0 }}>
          Hệ thống Quản lý Đề tài KH&amp;CN cấp Trường (UTE – ĐHĐN)
        </Title>
        <Paragraph>
          Số hóa quy trình QT.01-KHCN (ISO 9001:2015). Khung khởi tạo Vòng 0 đã sẵn sàng.
        </Paragraph>
      </Card>
    </div>
  );
}
