"use client";
import { Alert, Form, Image, Modal, message } from "antd";
import { useEffect, useState } from "react";
import {
  emptyDraft,
  hasPhoto,
  photoUrl,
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
  const [photo, setPhoto] = useState<File>();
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
      setPhoto(undefined);
    }
  }, [form, record, resource]);
  if (!resource) return null;
  const currentPhoto = record && "photo" in record ? record.photo : null;
  const submit = async () => {
    try {
      const values = await form.validateFields();
      setSaving(true);
      setSaveError(undefined);
      const saved = await api.save(resource, values, record?.id);
      if (photo && hasPhoto(resource)) {
        // The record is saved already, so a failed photo must not keep the form open and create it twice.
        try {
          await api.savePhoto(resource, saved.id, photo);
        } catch (reason) {
          message.error(
            `Đã lưu nhưng chưa tải được ảnh. ${reason instanceof Error ? reason.message : ""}`,
          );
          await onSaved();
          return;
        }
      }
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
        {hasPhoto(resource) && (
          <Form.Item
            label="Ảnh (JPEG, PNG hoặc WebP, tối đa 10 MB)"
            htmlFor="photo"
          >
            {currentPhoto && (
              <Image
                src={photoUrl(currentPhoto)}
                alt="Ảnh hiện tại"
                height={120}
              />
            )}
            <input
              id="photo"
              type="file"
              accept="image/jpeg,image/png,image/webp"
              onChange={(event) => setPhoto(event.target.files?.[0])}
            />
          </Form.Item>
        )}
      </Form>
    </Modal>
  );
}
