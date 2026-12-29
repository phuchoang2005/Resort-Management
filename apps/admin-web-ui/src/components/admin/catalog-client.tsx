"use client";

import { Button, Divider, Empty, Result, Space, Spin, Table } from "antd";
import { useEffect, useState } from "react";
import {
  resourceLabels,
  type AdminCatalog,
  type AdminResource,
} from "../../lib/admin-api";
import { useAdminAuth } from "./auth-provider";

import { columnsFor } from "./catalog-columns";
import { RecordModal, type EditState } from "./record-modal";
const blankCatalog: AdminCatalog = {
  roomTypes: [],
  rooms: [],
  services: [],
  serviceSlots: [],
  staff: [],
};

export function CatalogClient({ resource }: { resource: AdminResource }) {
  const { api, logout } = useAdminAuth();
  const [catalog, setCatalog] = useState<AdminCatalog>(blankCatalog);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string>();
  const [editing, setEditing] = useState<EditState>();
  const reload = async () => {
    if (!api) return;
    setLoading(true);
    setError(undefined);
    try {
      const needed: AdminResource[] =
        resource === "rooms"
          ? ["roomTypes", "rooms"]
          : resource === "serviceSlots"
            ? ["services", "serviceSlots"]
            : [resource];
      const entries = await Promise.all(
        needed.map(async (key) => [key, await api.list(key)] as const),
      );
      const places = resource === "services" ? await api.places() : [];
      setCatalog((current) => ({
        ...current,
        places,
        ...Object.fromEntries(entries),
      }));
    } catch (reason) {
      const msg =
        reason instanceof Error ? reason.message : "Không tải được dữ liệu.";
      if (msg.startsWith("UNAUTHENTICATED:")) logout();
      setError(msg);
    } finally {
      setLoading(false);
    }
  };
  useEffect(() => {
    void reload();
  }, [api, resource]);
  if (!api) return null;
  return (
    <>
      <CatalogPage
        resource={resource}
        catalog={catalog}
        loading={loading}
        error={error}
        onRetry={reload}
        onCreate={() => setEditing({ resource })}
        onEdit={(record) => setEditing({ resource, record })}
      />
      {editing && (
        <RecordModal
          api={api}
          onUnauthorized={logout}
          editState={editing}
          catalog={catalog}
          onClose={() => setEditing(undefined)}
          onSaved={async () => {
            await reload();
            setEditing(undefined);
          }}
        />
      )}
    </>
  );
}

export function CatalogPage({
  resource,
  catalog,
  loading,
  error,
  onRetry,
  onCreate,
  onEdit,
}: {
  resource: AdminResource;
  catalog: AdminCatalog;
  loading: boolean;
  error: string | undefined;
  onRetry: () => Promise<void>;
  onCreate: () => void;
  onEdit: (record: { id: string }) => void;
}) {
  const items = catalog[resource];
  return (
    <section className="catalog-page">
      <Space wrap className="catalog-actions">
        <Button onClick={() => void onRetry()}>Tải lại</Button>
        <Button type="primary" onClick={onCreate}>
          Thêm {resourceLabels[resource].toLowerCase()}
        </Button>
      </Space>
      <Divider />
      {error ? (
        <Result
          status="error"
          title="Không thể tải dữ liệu"
          subTitle={error}
          extra={
            <Button type="primary" onClick={() => void onRetry()}>
              Thử lại
            </Button>
          }
        />
      ) : loading ? (
        <div className="loading-state">
          <Spin size="large" />
        </div>
      ) : items.length === 0 ? (
        <Empty description="Chưa có dữ liệu" />
      ) : (
        <Table
          rowKey="id"
          pagination={{ pageSize: 8 }}
          columns={columnsFor(resource, catalog, onEdit)}
          dataSource={items}
          scroll={{ x: 720 }}
        />
      )}
    </section>
  );
}
