import { Alert, Space, Typography } from "antd";
import { resourceLabels, type AdminResource } from "../../lib/admin-api";
import { CatalogClient } from "./catalog-client";
export function ResourcePage({ resource }: { resource: AdminResource }) {
  const live = resource === "roomTypes" || resource === "rooms";
  return (
    <>
      <Alert
        type="info"
        showIcon
        message={live ? "Dữ liệu từ PostgreSQL" : "Bản xem trước từ fixture"}
        description={
          live
            ? "Thay đổi được lưu qua NestJS. Tải lại trang và đăng nhập lại để kiểm tra."
            : "Dịch vụ, khung dịch vụ và nhân viên chưa nối API trong S2-06."
        }
      />
      <Space direction="vertical" size={4} className="catalog-heading">
        <Typography.Title level={1}>
          {resourceLabels[resource]}
        </Typography.Title>
        <Typography.Text type="secondary">
          {live
            ? "Danh sách từ server; lưu thay đổi vào PostgreSQL."
            : "Bản xem trước dùng dữ liệu fixture."}
        </Typography.Text>
      </Space>
      <CatalogClient key={resource} resource={resource} />
    </>
  );
}
