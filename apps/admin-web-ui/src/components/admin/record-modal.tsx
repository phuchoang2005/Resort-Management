"use client";
import { Alert, Form, Modal, message } from "antd";
import { useEffect, useState } from "react";
import {
  emptyDraft,
  recordDraft,
  resourceLabels,
  type AdminApi,
  type AdminCatalog,
  type AdminDraft,
  type AdminResource,
} from "../../lib/admin-api";
import { Fields } from "./record-fields";
export type EditState = { resource: AdminResource; record?: { id: string } };
export function RecordModal({
  api,
  onUnauthorized,
  editState,
  catalog,
  onClose,
  onSaved,
}: {
  api: AdminApi;
  onUnauthorized?: () => void;
  editState: EditState | undefined;
  catalog: AdminCatalog;
  onClose: () => void;
  onSaved: () => Promise<void>;
}) {
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState<string>();
  const [form] = Form.useForm<AdminDraft>();
  const resource = editState?.resource;
  const record =
    resource && editState.record
      ? catalog[resource].find((item) => item.id === editState.record?.id)
      : undefined;
  useEffect(() => {
    if (resource) {
      form.resetFields();
      form.setFieldsValue(record ? recordDraft(record) : emptyDraft(resource));
      setSaveError(undefined);
    }
  }, [form, record, resource]);
  if (!resource) return null;
  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      setSaveError(undefined);
      await api.save(resource, values, record?.id);
      message.success("Đã lưu thay đổi.");
      await onSaved();
    } catch (reason) {
      if (reason instanceof Error) {
        if (reason.message.startsWith("UNAUTHENTICATED:")) onUnauthorized?.();
        else setSaveError(reason.message);
      }
    } finally {
      setSaving(false);
    }
  };
  return (
    <Modal
      open
      title={`${record ? "Sửa" : "Thêm"} ${resourceLabels[resource].toLowerCase()}`}
      okText="Lưu"
      cancelText="Hủy"
      onCancel={onClose}
      onOk={() => void submit()}
      confirmLoading={saving}
      destroyOnHidden
    >
      {saveError && (
        <Alert
          type="error"
          showIcon
          message={saveError}
          style={{ marginBottom: 16 }}
        />
      )}
      <Form form={form} layout="vertical" preserve={false}>
        <Fields editing={!!record} resource={resource} catalog={catalog} />
      </Form>
    </Modal>
  );
}
