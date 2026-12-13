import { useQuery } from '@tanstack/react-query';
import { Alert, Card, Col, Empty, Row, Skeleton, Tag, Typography } from 'antd';
import { ArrowUpOutlined, FileSearchOutlined, FolderOpenOutlined, HourglassOutlined, ReadOutlined } from '@ant-design/icons';
import { apiClient, type UserProfile } from '../api/client';

const { Title, Text } = Typography;

interface PageResult<T> {
  content: T[];
  totalElements: number;
}

interface Project {
  idDeTai: number;
  maDeTai: string;
  tieuDe: string;
  trangThai: string;
  tenKhoa?: string;
  ngayCapNhat?: string;
}

const stateLabels: Record<string, string> = {
  DRAFT: 'Bản nháp', PROPOSED: 'Đã nộp', SCREENED: 'Đã rà soát', LIST_APPROVED: 'Được vào danh mục',
  PRELIMINARY_SUBMITTED: 'Đã nộp thuyết minh', SELECTION_APPROVED: 'Được tuyển chọn',
  CONTRACT_SIGNED: 'Đã ký hợp đồng', IN_PROGRESS: 'Đang thực hiện', MODIFICATION_REQUESTED: 'Chờ điều chỉnh',
  ACCEPTANCE_REQUESTED: 'Chờ nghiệm thu', EVALUATED: 'Đã đánh giá', REVISION_REQUIRED: 'Cần hoàn thiện',
  COMPLETED: 'Hoàn thành', REJECTED: 'Không được duyệt', LIQUIDATED: 'Đã thanh lý',
};

export function DashboardPage({ user }: { user: UserProfile }) {
  const roles = user.roles ?? [];
  const staffView = roles.some((role) => ['ADMIN', 'QLKH', 'BGH'].includes(role));
  const projects = useQuery({
    queryKey: ['projects', user.idNguoiDung, staffView],
    queryFn: async () => (await apiClient.get<PageResult<Project>>('/de-tai', { params: { page: 0, size: 6, sort: 'ngayCapNhat,desc' } })).data,
  });
  const notices = useQuery({
    queryKey: ['notifications', user.idNguoiDung],
    queryFn: async () => (await apiClient.get<PageResult<{ idThongBao: number; tieuDe: string; noiDung: string; ngayTao: string }>>('/thong-bao', { params: { page: 0, size: 3 } })).data,
  });
  const list = projects.data?.content ?? [];
  const title = staffView ? 'Không gian điều hành' : 'Không gian nghiên cứu';

  return (
    <div className="dashboard-page">
      <div className="page-heading"><div><Text className="page-eyebrow">{new Intl.DateTimeFormat('vi-VN', { weekday: 'long', day: '2-digit', month: 'long', year: 'numeric', timeZone: 'Asia/Ho_Chi_Minh' }).format(new Date()).toLocaleUpperCase('vi-VN')}</Text><Title level={2}>{title}</Title><Text className="page-subtitle">Xin chào {user.hoTen}, đây là những cập nhật mới nhất trong công việc của bạn.</Text></div><Tag color="blue" className="role-tag">{roles.join(' · ')}</Tag></div>
      <Row gutter={[16, 16]} className="metric-row">
        <Col xs={24} sm={12} xl={6}><Card className="metric-card"><div className="metric-icon blue"><FolderOpenOutlined /></div><Text className="metric-label">Đề tài đang theo dõi</Text><div className="metric-value">{projects.isLoading ? '—' : projects.data?.totalElements ?? 0}</div><Text className="metric-foot"><ArrowUpOutlined /> Hồ sơ trong hệ thống</Text></Card></Col>
        <Col xs={24} sm={12} xl={6}><Card className="metric-card"><div className="metric-icon amber"><HourglassOutlined /></div><Text className="metric-label">Đang thực hiện</Text><div className="metric-value">{list.filter((item) => item.trangThai === 'IN_PROGRESS').length}</div><Text className="metric-foot">Theo dữ liệu trang hiện tại</Text></Card></Col>
        <Col xs={24} sm={12} xl={6}><Card className="metric-card"><div className="metric-icon green"><ReadOutlined /></div><Text className="metric-label">Đã hoàn thành</Text><div className="metric-value">{list.filter((item) => item.trangThai === 'COMPLETED').length}</div><Text className="metric-foot">Theo dữ liệu trang hiện tại</Text></Card></Col>
        <Col xs={24} sm={12} xl={6}><Card className="metric-card"><div className="metric-icon violet"><FileSearchOutlined /></div><Text className="metric-label">Thông báo mới</Text><div className="metric-value">{notices.data?.totalElements ?? 0}</div><Text className="metric-foot">Cập nhật trong hệ thống</Text></Card></Col>
      </Row>
      <Row gutter={[18, 18]}>
        <Col xs={24} xl={16}>
          <Card className="content-card" title={<div><Title level={4}>Đề tài gần đây</Title><Text type="secondary">Các hồ sơ bạn có quyền theo dõi</Text></div>}>
            {projects.isLoading ? <Skeleton active paragraph={{ rows: 5 }} /> : projects.isError ? <Alert type="error" showIcon message="Không tải được danh sách đề tài" description="Vui lòng thử tải lại sau." /> : list.length === 0 ? <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="Chưa có đề tài nào trong phạm vi của bạn" /> : <div className="project-list">{list.map((project) => <article className="project-row" key={project.idDeTai}><div className="project-symbol"><FolderOpenOutlined /></div><div className="project-main"><Text className="project-code">{project.maDeTai}</Text><Text className="project-title">{project.tieuDe}</Text><Text className="project-meta">{project.tenKhoa ?? 'Đơn vị chưa cập nhật'}</Text></div><Tag className="project-status">{stateLabels[project.trangThai] ?? project.trangThai}</Tag></article>)}</div>}
          </Card>
        </Col>
        <Col xs={24} xl={8}>
          <Card className="content-card notice-card" title={<div><Title level={4}>Thông báo</Title><Text type="secondary">Tin mới từ hệ thống</Text></div>}>
            {notices.isLoading ? <Skeleton active paragraph={{ rows: 4 }} /> : notices.isError ? <Alert type="warning" showIcon message="Chưa tải được thông báo" /> : !notices.data?.content?.length ? <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="Bạn chưa có thông báo mới" /> : <div className="notice-list">{notices.data.content.map((notice) => <div className="notice-item" key={notice.idThongBao}><span className="notice-dot" /><div><Text className="notice-title">{notice.tieuDe}</Text><Text className="notice-body">{notice.noiDung}</Text><Text className="notice-date">{notice.ngayTao ? new Date(notice.ngayTao).toLocaleDateString('vi-VN') : ''}</Text></div></div>)}</div>}
          </Card>
          <Card className="workflow-card"><div className="workflow-card-icon"><ReadOutlined /></div><Text className="workflow-kicker">QUY TRÌNH QT.01-KHCN</Text><Title level={4}>Theo dõi xuyên suốt</Title><Text type="secondary">Từ đề xuất ban đầu đến nghiệm thu và lưu trữ hồ sơ trên một nền tảng thống nhất.</Text><div className="workflow-progress"><span /><span /><span /><span /><span /><span /></div><Text className="workflow-caption">Đề xuất · Tuyển chọn · Thực hiện · Nghiệm thu</Text></Card>
        </Col>
      </Row>
    </div>
  );
}
