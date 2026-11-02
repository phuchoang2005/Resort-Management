'use client';

import {
  Alert,
  Card,
  ConfigProvider,
  Descriptions,
  Divider,
  Layout,
  List,
  Tag,
  Typography,
} from 'antd';

const resources = [
  ['Loại phòng', '/api/v1/admin/room-types'],
  ['Phòng', '/api/v1/admin/rooms'],
  ['Dịch vụ', '/api/v1/admin/services'],
  ['Khung dịch vụ', '/api/v1/admin/service-slots'],
  ['Nhân viên', '/api/v1/admin/staff'],
] as const;

export function AdminSpikeShell() {
  return (
    <ConfigProvider theme={{ token: { colorPrimary: '#0f766e', borderRadius: 8 } }}>
      <Layout className="spike-shell">
        <Layout.Sider width={248} theme="light" className="spike-side" breakpoint="lg" collapsedWidth="0">
          <div className="spike-brand">
            <Typography.Text type="secondary">RESORT MANAGEMENT</Typography.Text>
            <Typography.Title level={4} style={{ margin: '4px 0 0' }}>Quản trị</Typography.Title>
            <Tag color="cyan">Spike · Phase 1</Tag>
          </div>
          <Divider style={{ margin: 0 }} />
          <nav aria-label="Phạm vi quản trị Phase 1">
            <List
              size="small"
              dataSource={resources}
              renderItem={([label]) => <List.Item style={{ padding: '10px 20px' }}>{label}</List.Item>}
            />
          </nav>
        </Layout.Sider>
        <Layout.Content className="spike-content">
          <Typography.Title level={1}>Waku Admin shell</Typography.Title>
          <Typography.Paragraph type="secondary">
            Điểm kiểm tra production cho contract và component Ant Design. CRUD, đăng nhập và fake store sẽ được thêm ở Phase 4.
          </Typography.Paragraph>
          <Alert
            type="info"
            showIcon
            message="Dữ liệu mô phỏng"
            description="Fixture versioned ở /fixtures là nguồn contract dùng chung; Waku chưa gọi NestJS trong Phase 1."
          />
          <Divider />
          <div className="spike-catalog">
            <Card title="Contract đã chốt" size="small">
              <Descriptions column={1} size="small">
                <Descriptions.Item label="Danh sách">{`{ items: [...] }`}</Descriptions.Item>
                <Descriptions.Item label="Tiền">Số nguyên VND</Descriptions.Item>
                <Descriptions.Item label="Thời điểm">ISO 8601 có offset</Descriptions.Item>
                <Descriptions.Item label="Lỗi">{'{ error: { code, message, details } }'}</Descriptions.Item>
              </Descriptions>
            </Card>
            <Card title="Endpoint sẵn sàng cho adapter" size="small">
              <List
                size="small"
                dataSource={resources}
                renderItem={([label, path]) => (
                  <List.Item>
                    <Typography.Text>{label}</Typography.Text>
                    <Typography.Text type="secondary" code>{path}</Typography.Text>
                  </List.Item>
                )}
              />
            </Card>
          </div>
        </Layout.Content>
      </Layout>
    </ConfigProvider>
  );
}
