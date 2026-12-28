"use client";

import { Space, Typography } from "antd";
import { resourceLabels, type AdminResource } from "../../lib/admin-api";
import { CatalogClient } from "./catalog-client";
export function ResourcePage({ resource }: { resource: AdminResource }) {
  return (
    <>
      <Space direction="vertical" size={4} className="catalog-heading">
        <Typography.Title level={1}>
          {resourceLabels[resource]}
        </Typography.Title>
      </Space>
      <CatalogClient key={resource} resource={resource} />
    </>
  );
}
