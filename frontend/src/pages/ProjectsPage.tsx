import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, Form, Input, InputNumber, Modal, Select, Space, Table, Tag, Typography, message } from 'antd';
import { PlusOutlined, SearchOutlined } from '@ant-design/icons';
import { apiClient, type UserProfile } from '../api/client';

const { Title, Text } = Typography;
interface Project { idDeTai: number; maDeTai: string; tieuDe: string; linhVuc: string; trangThai: string; tenKhoa?: string; tenChuNhiem?: string; ngayTao?: string }
interface PageResult<T> { content: T[]; totalElements: number; page: number; size: number }
interface ProposalValues { idDot: number; maKhoa?: string; tieuDe: string; linhVuc: string; loaiNghienCuu: string; thoiGianThucHien: number; tongKhoan?: number; tinhCapThiet: string; mucTieu: string; noiDungChinh: string; ketQuaDuKien: string; hieuQuaDuKien: string }

const statuses: Record<string, string> = { DRAFT: 'Bản nháp', PROPOSED: 'Đã nộp', SCREENED: 'Đã rà soát', LIST_APPROVED: 'Được vào danh mục', IN_PROGRESS: 'Đang thực hiện', COMPLETED: 'Hoàn thành', REJECTED: 'Không được duyệt' };

export function ProjectsPage({ user }: { user: UserProfile }) {
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [open, setOpen] = useState(false);
  const [form] = Form.useForm<ProposalValues>();
  const queryClient = useQueryClient();
  const projects = useQuery({ queryKey: ['projects-list', query, page], queryFn: async () => (await apiClient.get<PageResult<Project>>('/de-tai', { params: { q: query || undefined, page, size: 10, sort: 'ngayTao,desc' } })).data });
  const periods = useQuery({ queryKey: ['open-registration-periods'], queryFn: async () => (await apiClient.get<PageResult<{ idDot: number; tenDot: string; trangThaiMo: boolean }>>('/dot-dang-ky', { params: { dang_mo: true, page: 0, size: 50 } })).data, enabled: open });
  const create = useMutation({ mutationFn: async (values: ProposalValues) => (await apiClient.post<Project>('/de-tai', { ...values, bm01: {} })).data, onSuccess: () => { message.success('Đã tạo bản nháp đề xuất'); setOpen(false); form.resetFields(); void queryClient.invalidateQueries({ queryKey: ['projects-list'] }); void queryClient.invalidateQueries({ queryKey: ['projects'] }); }, onError: () => message.error('Không thể tạo đề xuất. Kiểm tra đợt đăng ký và hồ sơ của bạn.') });
  const canCreate = (user.roles ?? []).some((role) => ['ADMIN', 'QLKH', 'BGH', 'BCN_KHOA', 'GIANG_VIEN', 'CHU_NHIEM'].includes(role));

  return <div className="dashboard-page"><div className="page-heading"><div><Text className="page-eyebrow">HỒ SƠ NGHIÊN CỨU</Text><Title level={2}>Đề tài</Title><Text className="page-subtitle">Tra cứu và quản lý các đề xuất trong phạm vi được phân quyền.</Text></div>{canCreate && <Button type="primary" icon={<PlusOutlined />} onClick={() => setOpen(true)}>Tạo đề xuất BM.01</Button>}</div>
    <Card className="content-card users-card" title="Danh sách đề tài" extra={<Input allowClear prefix={<SearchOutlined />} placeholder="Mã đề tài hoặc tên..." value={query} onChange={(event) => { setPage(0); setQuery(event.target.value); }} />}>
      {projects.isError && <Alert type="error" showIcon message="Không tải được danh sách đề tài" />}
      <Table<Project> rowKey="idDeTai" loading={projects.isLoading} dataSource={projects.data?.content ?? []} pagination={{ current: page + 1, pageSize: 10, total: projects.data?.totalElements ?? 0, showSizeChanger: false, onChange: (next) => setPage(next - 1), showTotal: (total) => `${total} đề tài` }} columns={[
        { title: 'Mã đề tài', dataIndex: 'maDeTai', render: (value: string) => <Text strong className="project-code">{value}</Text> },
        { title: 'Tên đề tài', dataIndex: 'tieuDe', render: (value: string) => <Text>{value}</Text> },
        { title: 'Chủ nhiệm', dataIndex: 'tenChuNhiem', render: (value?: string) => value || '—' },
        { title: 'Khoa', dataIndex: 'tenKhoa', render: (value?: string) => value || '—' },
        { title: 'Trạng thái', dataIndex: 'trangThai', render: (value: string) => <Tag>{statuses[value] ?? value}</Tag> },
      ]} />
    </Card>
    <Modal title="Tạo đề xuất đề tài · BM.01" open={open} onCancel={() => setOpen(false)} onOk={() => form.submit()} confirmLoading={create.isPending} okText="Lưu bản nháp" cancelText="Hủy" width={700} destroyOnClose>
      {periods.isError && <Alert type="error" showIcon message="Không tải được đợt đăng ký" />}
      <Form form={form} layout="vertical" onFinish={(values) => create.mutate(values)} initialValues={{ loaiNghienCuu: 'UNG_DUNG', thoiGianThucHien: 12 }}>
        <Form.Item name="idDot" label="Đợt đăng ký" rules={[{ required: true, message: 'Chọn đợt đăng ký đang mở' }]}><Select loading={periods.isLoading} placeholder="Chọn đợt đăng ký" options={(periods.data?.content ?? []).map((period) => ({ value: period.idDot, label: period.tenDot }))} /></Form.Item>
        <Form.Item name="tieuDe" label="Tên đề tài" rules={[{ required: true, message: 'Nhập tên đề tài' }]}><Input maxLength={500} /></Form.Item>
        <Space size={14} align="start" className="form-row"><Form.Item name="linhVuc" label="Lĩnh vực" rules={[{ required: true, message: 'Nhập lĩnh vực' }]}><Input /></Form.Item><Form.Item name="loaiNghienCuu" label="Loại hình" rules={[{ required: true }]}><Select options={[{ value: 'CO_BAN', label: 'Cơ bản' }, { value: 'UNG_DUNG', label: 'Ứng dụng' }, { value: 'TRIEN_KHAI', label: 'Triển khai' }]} /></Form.Item><Form.Item name="thoiGianThucHien" label="Thời gian (tháng)" rules={[{ required: true }]}><InputNumber min={1} max={60} /></Form.Item></Space>
        <Form.Item name="tinhCapThiet" label="Tính cấp thiết" rules={[{ required: true }]}><Input.TextArea rows={2} /></Form.Item><Form.Item name="mucTieu" label="Mục tiêu" rules={[{ required: true }]}><Input.TextArea rows={2} /></Form.Item><Form.Item name="noiDungChinh" label="Nội dung chính" rules={[{ required: true }]}><Input.TextArea rows={3} /></Form.Item><Form.Item name="ketQuaDuKien" label="Sản phẩm và kết quả dự kiến" rules={[{ required: true }]}><Input.TextArea rows={2} /></Form.Item><Form.Item name="hieuQuaDuKien" label="Hiệu quả dự kiến" rules={[{ required: true }]}><Input.TextArea rows={2} /></Form.Item><Form.Item name="tongKhoan" label="Kinh phí dự kiến (đồng)"><InputNumber min={0} precision={0} style={{ width: '100%' }} /></Form.Item>
      </Form>
    </Modal>
  </div>;
}
