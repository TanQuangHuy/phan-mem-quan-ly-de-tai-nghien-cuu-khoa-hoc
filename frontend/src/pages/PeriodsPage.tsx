import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Button, Card, DatePicker, Form, Input, InputNumber, Modal, Select, Space, Table, Tag, Typography, message } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { apiClient } from '../api/client';

const { Title, Text } = Typography;
interface Period { idDot: number; tenDot: string; namHoc: string; capDeTai: string; ngayBatDau: string; ngayKetThuc: string; trangThaiMo: boolean; quyKinhPhi?: number; soNgayHanKyHopDong?: number; moTa?: string }
interface PageResult<T> { content: T[]; totalElements: number }
interface PeriodForm { tenDot: string; namHoc: string; capDeTai: string; ngayBatDau: dayjs.Dayjs; ngayKetThuc: dayjs.Dayjs; quyKinhPhi?: number; soNgayHanKyHopDong?: number; moTa?: string }

export function PeriodsPage() {
  const [open, setOpen] = useState(false);
  const [form] = Form.useForm<PeriodForm>();
  const client = useQueryClient();
  const periods = useQuery({ queryKey: ['periods'], queryFn: async () => (await apiClient.get<PageResult<Period>>('/dot-dang-ky', { params: { page: 0, size: 100, sort: 'ngayBatDau,desc' } })).data });
  const refresh = () => client.invalidateQueries({ queryKey: ['periods'] });
  const create = useMutation({ mutationFn: async (values: PeriodForm) => apiClient.post('/dot-dang-ky', { ...values, ngayBatDau: values.ngayBatDau.format('YYYY-MM-DD'), ngayKetThuc: values.ngayKetThuc.format('YYYY-MM-DD') }), onSuccess: () => { message.success('Đã tạo đợt đăng ký'); setOpen(false); form.resetFields(); void refresh(); }, onError: () => message.error('Không thể tạo đợt đăng ký') });
  const toggle = useMutation({ mutationFn: (period: Period) => apiClient.post(`/dot-dang-ky/${period.idDot}/${period.trangThaiMo ? 'dong' : 'mo'}`), onSuccess: () => { message.success('Đã cập nhật trạng thái đợt'); void refresh(); }, onError: () => message.error('Không thể cập nhật trạng thái đợt') });

  return <div className="dashboard-page"><div className="page-heading"><div><Text className="page-eyebrow">THỜI GIAN TIẾP NHẬN HỒ SƠ</Text><Title level={2}>Đợt đăng ký</Title><Text className="page-subtitle">Tạo và theo dõi các đợt tiếp nhận đề xuất đề tài.</Text></div><Button type="primary" icon={<PlusOutlined />} onClick={() => setOpen(true)}>Tạo đợt</Button></div>
    <Card className="content-card"><Table<Period> rowKey="idDot" loading={periods.isLoading} dataSource={periods.data?.content ?? []} pagination={{ pageSize: 10, showTotal: (total) => `${total} đợt` }} columns={[
      { title: 'Tên đợt', dataIndex: 'tenDot', render: (value: string, period) => <div><Text strong>{value}</Text><br /><Text type="secondary">{period.namHoc}</Text></div> },
      { title: 'Cấp đề tài', dataIndex: 'capDeTai', render: (value: string) => value === 'CAP_TRUONG' ? 'Cấp trường' : 'Cấp sinh viên' },
      { title: 'Thời gian', render: (_, period) => `${dayjs(period.ngayBatDau).format('DD/MM/YYYY')} – ${dayjs(period.ngayKetThuc).format('DD/MM/YYYY')}` },
      { title: 'Trạng thái', dataIndex: 'trangThaiMo', render: (value: boolean) => <Tag color={value ? 'green' : 'default'}>{value ? 'Đang mở' : 'Đã đóng'}</Tag> },
      { title: '', render: (_, period) => <Button size="small" onClick={() => toggle.mutate(period)} loading={toggle.isPending}>{period.trangThaiMo ? 'Đóng đợt' : 'Mở đợt'}</Button> },
    ]} />
    </Card>
    <Modal title="Tạo đợt đăng ký" open={open} onCancel={() => setOpen(false)} onOk={() => form.submit()} confirmLoading={create.isPending} okText="Tạo đợt" cancelText="Hủy" destroyOnClose>
      <Form form={form} layout="vertical" onFinish={(values) => create.mutate(values)} initialValues={{ capDeTai: 'CAP_TRUONG', soNgayHanKyHopDong: 30 }}>
        <Form.Item name="tenDot" label="Tên đợt" rules={[{ required: true }]}><Input /></Form.Item><Space className="form-row" align="start"><Form.Item name="namHoc" label="Năm học" rules={[{ required: true }]}><Input placeholder="2026–2027" /></Form.Item><Form.Item name="capDeTai" label="Cấp đề tài" rules={[{ required: true }]}><Select options={[{ value: 'CAP_TRUONG', label: 'Cấp trường' }, { value: 'CAP_SINH_VIEN', label: 'Cấp sinh viên' }]} /></Form.Item></Space>
        <Space className="form-row" align="start"><Form.Item name="ngayBatDau" label="Ngày bắt đầu" rules={[{ required: true }]}><DatePicker format="DD/MM/YYYY" /></Form.Item><Form.Item name="ngayKetThuc" label="Ngày kết thúc" rules={[{ required: true }]}><DatePicker format="DD/MM/YYYY" /></Form.Item></Space>
        <Form.Item name="quyKinhPhi" label="Quỹ kinh phí (đồng)"><InputNumber min={0} precision={0} style={{ width: '100%' }} /></Form.Item><Form.Item name="soNgayHanKyHopDong" label="Hạn ký hợp đồng (ngày)"><InputNumber min={1} max={365} /></Form.Item><Form.Item name="moTa" label="Mô tả"><Input.TextArea rows={2} /></Form.Item>
      </Form>
    </Modal>
  </div>;
}
