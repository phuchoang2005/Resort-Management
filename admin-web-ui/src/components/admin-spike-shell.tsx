'use client';

import {
  Alert, Button, Card, ConfigProvider, Divider, Empty, Form, Input, InputNumber,
  Layout, Menu, Modal, Result, Select, Space, Spin, Switch, Table, Tag, Typography, message,
} from 'antd';
import type { ColumnsType } from 'antd/es/table';
import { useEffect, useMemo, useState } from 'react';

import {
  adminResources, createLiveAdminApi, loginAdmin, emptyDraft, recordDraft, resourceLabels,
  type AdminApi, type AdminCatalog, type AdminDraft, type AdminRecordMap, type AdminResource,
} from '../lib/admin-api';
import type { Room, RoomType, Service, ServiceSlot, StaffAccount } from '../lib/api-contract';

type EditState = { resource: AdminResource; record?: { id: string } };
const blankCatalog: AdminCatalog = { roomTypes: [], rooms: [], services: [], serviceSlots: [], staff: [] };

export function AdminSpikeShell() {
  const [token, setToken] = useState<string>();
  const api = useMemo(() => token ? createLiveAdminApi(token) : undefined, [token]);
  const [resource, setResource] = useState<AdminResource>('roomTypes');
  const [catalog, setCatalog] = useState<AdminCatalog>(blankCatalog);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string>();
  const [editing, setEditing] = useState<EditState>();

  const reload = async () => {
    setLoading(true);
    setError(undefined);
    try {
      if (!api) return;
      const entries = await Promise.all(adminResources.map(async (key) => [key, await api.list(key)] as const));
      setCatalog(Object.fromEntries(entries) as AdminCatalog);
    } catch (reason) {
      const msg = reason instanceof Error ? reason.message : 'Không tải được dữ liệu.';
      if (msg.startsWith('UNAUTHENTICATED:')) setToken(undefined);
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    if (token) void reload();
  }, [token]);

  if (!token || !api) return <DemoLogin onSuccess={setToken} />;

  return (
    <ConfigProvider theme={{ token: { colorPrimary: '#0f766e', borderRadius: 8 } }}>
      <Layout className="admin-shell">
        <Layout.Sider width={250} theme="light" className="admin-side" breakpoint="lg" collapsedWidth="0">
          <div className="admin-brand">
            <Typography.Text type="secondary">RESORT MANAGEMENT</Typography.Text>
            <Typography.Title level={4} style={{ margin: '4px 0 8px' }}>Quản trị Waku</Typography.Title>
            <Tag color="cyan">Phòng thật · Sprint 2</Tag>
          </div>
          <Menu selectedKeys={[resource]} onClick={({ key }) => setResource(key as AdminResource)} items={adminResources.map((key) => ({ key, label: resourceLabels[key] }))} />
          <div className="admin-side-footer"><Button type="link" onClick={() => setToken(undefined)}>Đăng xuất</Button></div>
        </Layout.Sider>
        <Layout.Content className="admin-content">
          <Alert type="info" showIcon message={resource === 'roomTypes' || resource === 'rooms' ? 'Dữ liệu từ PostgreSQL' : 'Bản xem trước từ fixture'} description={resource === 'roomTypes' || resource === 'rooms' ? 'Thay đổi được lưu qua NestJS. Tải lại trang và đăng nhập lại để kiểm tra.' : 'Dịch vụ, khung dịch vụ và nhân viên chưa nối API trong S2-06.'} />
          <CatalogPage resource={resource} catalog={catalog} loading={loading} error={error} onRetry={reload} onCreate={() => setEditing({ resource })} onEdit={(record) => setEditing({ resource, record })} />
        </Layout.Content>
      </Layout>
      <RecordModal api={api} editState={editing} catalog={catalog} onClose={() => setEditing(undefined)} onSaved={async () => { await reload(); setEditing(undefined); }} />
    </ConfigProvider>
  );
}

function DemoLogin({ onSuccess }: { onSuccess: (token: string) => void }) {
  const [email, setEmail] = useState('chi.admin@resort.demo');
  const [password, setPassword] = useState('DemoPass123!');
  const [error, setError] = useState<string>();
  const login = async () => {
    try { setError(undefined); onSuccess(await loginAdmin(email, password)); }
    catch (reason) { setError(reason instanceof Error ? reason.message : 'Không đăng nhập được.'); }
  };
  return (
    <ConfigProvider theme={{ token: { colorPrimary: '#0f766e', borderRadius: 8 } }}>
      <main className="login-page"><Card className="login-card">
        <Typography.Text type="secondary">RESORT MANAGEMENT</Typography.Text>
        <Typography.Title level={2}>Đăng nhập quản trị</Typography.Title>
        <Typography.Paragraph type="secondary">Đăng nhập qua NestJS. Tải lại trang cần đăng nhập lại.</Typography.Paragraph>
        {error && <Alert type="error" showIcon message={error} style={{ marginBottom: 16 }} />}
        <Form layout="vertical" onFinish={login}>
          <Form.Item label="Email"><Input value={email} onChange={(event) => setEmail(event.target.value)} /></Form.Item>
          <Form.Item label="Mật khẩu"><Input.Password value={password} onChange={(event) => setPassword(event.target.value)} /></Form.Item>
          <Button type="primary" htmlType="submit" block>Vào trang quản trị</Button>
        </Form>
        <Typography.Paragraph type="secondary" className="demo-credential">Mẫu: chi.admin@resort.demo / DemoPass123!</Typography.Paragraph>
      </Card></main>
    </ConfigProvider>
  );
}

function CatalogPage({ resource, catalog, loading, error, onRetry, onCreate, onEdit }: {
  resource: AdminResource; catalog: AdminCatalog; loading: boolean; error: string | undefined;
  onRetry: () => Promise<void>; onCreate: () => void; onEdit: (record: { id: string }) => void;
}) {
  const items = catalog[resource];
  return (
    <section className="catalog-page">
      <Space direction="vertical" size={4} className="catalog-heading"><Typography.Title level={1}>{resourceLabels[resource]}</Typography.Title><Typography.Text type="secondary">{resource === 'roomTypes' || resource === 'rooms' ? 'Danh sách từ server; lưu thay đổi vào PostgreSQL.' : 'Bản xem trước dùng dữ liệu fixture.'}</Typography.Text></Space>
      <Space wrap className="catalog-actions"><Button onClick={() => void onRetry()}>Tải lại</Button><Button type="primary" onClick={onCreate}>Thêm {resourceLabels[resource].toLowerCase()}</Button></Space>
      <Divider />
      {error ? <Result status="error" title="Không thể tải dữ liệu" subTitle={error} extra={<Button type="primary" onClick={() => void onRetry()}>Thử lại</Button>} /> : loading ? <div className="loading-state"><Spin size="large" /></div> : items.length === 0 ? <Empty description="Chưa có dữ liệu mô phỏng" /> : <Table rowKey="id" pagination={{ pageSize: 8 }} columns={columnsFor(resource, catalog, onEdit)} dataSource={items} scroll={{ x: 720 }} />}
    </section>
  );
}

function RecordModal({ api, editState, catalog, onClose, onSaved }: {
  api: AdminApi; editState: EditState | undefined; catalog: AdminCatalog; onClose: () => void; onSaved: () => Promise<void>;
}) {
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState<string>();
  const [form] = Form.useForm<AdminDraft>();
  const resource = editState?.resource;
  const record = resource && editState.record ? catalog[resource].find((item) => item.id === editState.record?.id) : undefined;
  useEffect(() => {
    if (resource) { form.setFieldsValue(record ? recordDraft(record) : emptyDraft(resource)); setSaveError(undefined); }
  }, [form, record, resource]);
  if (!resource) return null;
  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true); setSaveError(undefined);
      await api.save(resource, values, record?.id);
      message.success(resource === 'roomTypes' || resource === 'rooms' ? 'Đã lưu vào PostgreSQL.' : 'Đã lưu bản xem trước.');
      await onSaved();
    } catch (reason) {
      if (reason instanceof Error) setSaveError(reason.message);
    } finally { setSaving(false); }
  };
  return <Modal open title={`${record ? 'Sửa' : 'Thêm'} ${resourceLabels[resource].toLowerCase()}`} okText="Lưu" cancelText="Hủy" onCancel={onClose} onOk={() => void submit()} confirmLoading={saving} destroyOnHidden>
    {saveError && <Alert type="error" showIcon message={saveError} style={{ marginBottom: 16 }} />}
    <Form form={form} layout="vertical" preserve={false}><Fields resource={resource} catalog={catalog} /></Form>
  </Modal>;
}

function Fields({ resource, catalog }: { resource: AdminResource; catalog: AdminCatalog }) {
  const active = <Form.Item name="active" label="Đang hoạt động" valuePropName="checked"><Switch /></Form.Item>;
  switch (resource) {
    case 'roomTypes': return <><TextField name="name" label="Tên loại phòng" /> <TextField name="description" label="Mô tả" optional /> <NumberField name="capacity" label="Sức chứa" min={1} /> <NumberField name="nightlyPriceVnd" label="Giá/đêm (VND)" min={1} /> {active}</>;
    case 'rooms': return <><TextField name="number" label="Số phòng" /> <SelectField name="roomTypeId" label="Loại phòng" options={catalog.roomTypes.map((item) => ({ value: item.id, label: item.name }))} /> <SelectField name="status" label="Trạng thái" options={['AVAILABLE', 'OCCUPIED', 'DIRTY', 'MAINTENANCE'].map((value) => ({ value, label: value }))} /> {active}</>;
    case 'services': return <><TextField name="name" label="Tên dịch vụ" /> <TextField name="description" label="Mô tả" optional /> <NumberField name="priceVnd" label="Giá (VND)" min={0} /> {active}</>;
    case 'serviceSlots': return <><SelectField name="serviceId" label="Dịch vụ" options={catalog.services.map((item) => ({ value: item.id, label: item.name }))} /> <Form.Item name="startsAt" label="Bắt đầu" rules={[{ required: true, message: 'Vui lòng chọn thời điểm.' }]}><Input type="datetime-local" /></Form.Item> <NumberField name="capacity" label="Sức chứa" min={1} /> <NumberField name="remaining" label="Chỗ còn lại" min={0} /> {active}</>;
    case 'staff': return <><TextField name="fullName" label="Họ tên" /> <TextField name="email" label="Email" type="email" /> {active}</>;
  }
}

function TextField({ name, label, optional = false, type }: { name: string; label: string; optional?: boolean; type?: string }) {
  return <Form.Item name={name} label={label} rules={optional ? [] : [{ required: true, whitespace: true, message: `Vui lòng nhập ${label.toLowerCase()}.` }]}><Input {...(type ? { type } : {})} /></Form.Item>;
}
function NumberField({ name, label, min }: { name: string; label: string; min: number }) {
  return <Form.Item name={name} label={label} rules={[{ required: true, message: `Vui lòng nhập ${label.toLowerCase()}.` }]}><InputNumber min={min} precision={0} className="number-input" /></Form.Item>;
}
function SelectField({ name, label, options }: { name: string; label: string; options: Array<{ value: string; label: string }> }) {
  return <Form.Item name={name} label={label} rules={[{ required: true, message: `Vui lòng chọn ${label.toLowerCase()}.` }]}><Select options={options} /></Form.Item>;
}

function columnsFor(resource: AdminResource, catalog: AdminCatalog, onEdit: (record: { id: string }) => void): ColumnsType<any> {
  const action = { title: 'Thao tác', key: 'action', fixed: 'right' as const, render: (_: unknown, record: { id: string }) => <Button type="link" onClick={() => onEdit(record)}>Sửa</Button> };
  switch (resource) {
    case 'roomTypes': return [textColumn<RoomType>('name', 'Tên'), textColumn<RoomType>('capacity', 'Sức chứa'), moneyColumn<RoomType>('nightlyPriceVnd', 'Giá/đêm'), activeColumn<RoomType>(), action];
    case 'rooms': return [textColumn<Room>('number', 'Số phòng'), { title: 'Loại phòng', render: (_, item) => catalog.roomTypes.find((type) => type.id === item.roomTypeId)?.name ?? item.roomTypeId }, textColumn<Room>('status', 'Trạng thái'), activeColumn<Room>(), action];
    case 'services': return [textColumn<Service>('name', 'Tên'), moneyColumn<Service>('priceVnd', 'Giá'), activeColumn<Service>(), action];
    case 'serviceSlots': return [{ title: 'Dịch vụ', render: (_, item: ServiceSlot) => catalog.services.find((service) => service.id === item.serviceId)?.name ?? item.serviceId }, textColumn<ServiceSlot>('startsAt', 'Bắt đầu'), textColumn<ServiceSlot>('remaining', 'Còn lại'), activeColumn<ServiceSlot>(), action];
    case 'staff': return [textColumn<StaffAccount>('fullName', 'Họ tên'), textColumn<StaffAccount>('email', 'Email'), activeColumn<StaffAccount>(), action];
  }
}
function textColumn<T extends object>(key: keyof T, title: string): ColumnsType<any>[number] { return { title, dataIndex: key as string, key: key as string }; }
function moneyColumn<T extends object>(key: keyof T, title: string): ColumnsType<any>[number] { return { title, dataIndex: key as string, key: key as string, render: (value: number) => `${value.toLocaleString('vi-VN')} ₫` }; }
function activeColumn<T extends { active: boolean }>(): ColumnsType<any>[number] { return { title: 'Hiển thị', dataIndex: 'active', key: 'active', render: (value: boolean) => <Tag color={value ? 'green' : 'default'}>{value ? 'Đang bật' : 'Tắt'}</Tag> }; }
