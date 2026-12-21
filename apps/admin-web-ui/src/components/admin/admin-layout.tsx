"use client";

import { Button, ConfigProvider, Layout, Tag, Typography } from "antd";
import type { ReactNode } from "react";
import { Link, useRouter } from "waku";
import {
  adminResources,
  resourceLabels,
  resourcePaths,
} from "../../lib/admin-api";
import { useAdminAuth } from "./auth-provider";
import { Login } from "./login";

export function AdminLayout({ children }: { children: ReactNode }) {
  const { api, logout } = useAdminAuth();
  const { path } = useRouter();
  return (
    <ConfigProvider
      theme={{ token: { colorPrimary: "#0f766e", borderRadius: 8 } }}
    >
      {!api ? (
        <Login />
      ) : (
        <Layout className="admin-shell">
          <Layout.Sider
            width={250}
            theme="light"
            className="admin-side"
            breakpoint="lg"
            collapsedWidth="0"
          >
            <div className="admin-brand">
              <Typography.Text type="secondary">
                RESORT MANAGEMENT
              </Typography.Text>
              <Typography.Title level={4} style={{ margin: "4px 0 8px" }}>
                Quản trị Waku
              </Typography.Title>
              <Tag color="cyan">Phòng thật · Sprint 2</Tag>
            </div>
            <nav aria-label="Quản trị" className="admin-nav">
              {adminResources.map((resource) => (
                <Link
                  key={resource}
                  to={resourcePaths[resource]}
                  className={path === resourcePaths[resource] ? "active" : ""}
                  aria-current={
                    path === resourcePaths[resource] ? "page" : undefined
                  }
                >
                  {resourceLabels[resource]}
                </Link>
              ))}
            </nav>
            <div className="admin-side-footer">
              <Button type="link" onClick={logout}>
                Đăng xuất
              </Button>
            </div>
          </Layout.Sider>
          <Layout.Content className="admin-content">{children}</Layout.Content>
        </Layout>
      )}
    </ConfigProvider>
  );
}
