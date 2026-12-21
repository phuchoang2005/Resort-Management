"use client";
import { Form, Input, InputNumber, Select, Switch } from "antd";
import type { AdminCatalog, AdminResource } from "../../lib/admin-api";
export function Fields({
  resource,
  catalog,
}: {
  resource: AdminResource;
  catalog: AdminCatalog;
}) {
  const active = (
    <Form.Item name="active" label="Đang hoạt động" valuePropName="checked">
      <Switch />
    </Form.Item>
  );
  switch (resource) {
    case "roomTypes":
      return (
        <>
          <TextField name="name" label="Tên loại phòng" />{" "}
          <TextField name="description" label="Mô tả" optional />{" "}
          <NumberField name="capacity" label="Sức chứa" min={1} />{" "}
          <NumberField name="nightlyPriceVnd" label="Giá/đêm (VND)" min={1} />{" "}
          {active}
        </>
      );
    case "rooms":
      return (
        <>
          <TextField name="number" label="Số phòng" />{" "}
          <SelectField
            name="roomTypeId"
            label="Loại phòng"
            options={catalog.roomTypes.map((item) => ({
              value: item.id,
              label: item.name,
            }))}
          />{" "}
          <SelectField
            name="status"
            label="Trạng thái"
            options={["AVAILABLE", "OCCUPIED", "DIRTY", "MAINTENANCE"].map(
              (value) => ({ value, label: value }),
            )}
          />{" "}
          {active}
        </>
      );
    case "services":
      return (
        <>
          <TextField name="name" label="Tên dịch vụ" />{" "}
          <TextField name="description" label="Mô tả" optional />{" "}
          <NumberField name="priceVnd" label="Giá (VND)" min={0} /> {active}
        </>
      );
    case "serviceSlots":
      return (
        <>
          <SelectField
            name="serviceId"
            label="Dịch vụ"
            options={catalog.services.map((item) => ({
              value: item.id,
              label: item.name,
            }))}
          />{" "}
          <Form.Item
            name="startsAt"
            label="Bắt đầu"
            rules={[{ required: true, message: "Vui lòng chọn thời điểm." }]}
          >
            <Input type="datetime-local" />
          </Form.Item>{" "}
          <NumberField name="capacity" label="Sức chứa" min={1} />{" "}
          <NumberField name="remaining" label="Chỗ còn lại" min={0} /> {active}
        </>
      );
    case "staff":
      return (
        <>
          <TextField name="fullName" label="Họ tên" />{" "}
          <TextField name="email" label="Email" type="email" /> {active}
        </>
      );
  }
}

function TextField({
  name,
  label,
  optional = false,
  type,
}: {
  name: string;
  label: string;
  optional?: boolean;
  type?: string;
}) {
  return (
    <Form.Item
      name={name}
      label={label}
      rules={
        optional
          ? []
          : [
              {
                required: true,
                whitespace: true,
                message: `Vui lòng nhập ${label.toLowerCase()}.`,
              },
            ]
      }
    >
      <Input {...(type ? { type } : {})} />
    </Form.Item>
  );
}
function NumberField({
  name,
  label,
  min,
}: {
  name: string;
  label: string;
  min: number;
}) {
  return (
    <Form.Item
      name={name}
      label={label}
      rules={[
        { required: true, message: `Vui lòng nhập ${label.toLowerCase()}.` },
      ]}
    >
      <InputNumber min={min} precision={0} className="number-input" />
    </Form.Item>
  );
}
function SelectField({
  name,
  label,
  options,
}: {
  name: string;
  label: string;
  options: Array<{ value: string; label: string }>;
}) {
  return (
    <Form.Item
      name={name}
      label={label}
      rules={[
        { required: true, message: `Vui lòng chọn ${label.toLowerCase()}.` },
      ]}
    >
      <Select options={options} />
    </Form.Item>
  );
}
