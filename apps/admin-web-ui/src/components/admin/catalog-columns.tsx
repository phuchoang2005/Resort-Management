"use client";
import { Button, Tag } from "antd";
import type { ColumnsType } from "antd/es/table";
import { resortTime } from "../../lib/admin-api";
import type { AdminCatalog, AdminResource } from "../../lib/admin-api";
import { roomStatusLabels } from "../../lib/api-contract";
import type {
  Room,
  RoomType,
  Service,
  ServiceSlot,
  StaffAccount,
} from "../../lib/api-contract";
export function columnsFor(
  resource: AdminResource,
  catalog: AdminCatalog,
  onEdit: (record: { id: string }) => void,
): ColumnsType<any> {
  const action = {
    title: "Thao tác",
    key: "action",
    fixed: "right" as const,
    render: (_: unknown, record: { id: string }) => (
      <Button type="link" onClick={() => onEdit(record)}>
        Sửa
      </Button>
    ),
  };
  switch (resource) {
    case "roomTypes":
      return [
        textColumn<RoomType>("name", "Tên"),
        textColumn<RoomType>("capacity", "Sức chứa"),
        moneyColumn<RoomType>("nightlyPriceVnd", "Giá/đêm"),
        activeColumn<RoomType>(),
        action,
      ];
    case "rooms":
      return [
        textColumn<Room>("number", "Số phòng"),
        {
          title: "Loại phòng",
          render: (_, item) =>
            catalog.roomTypes.find((type) => type.id === item.roomTypeId)
              ?.name ?? item.roomTypeId,
        },
        {
          title: "Trạng thái",
          render: (_, item: Room) => roomStatusLabels[item.status],
        },
        activeColumn<Room>(),
        action,
      ];
    case "services":
      return [
        textColumn<Service>("name", "Tên"),
        moneyColumn<Service>("priceVnd", "Giá"),
        activeColumn<Service>(),
        action,
      ];
    case "serviceSlots":
      return [
        {
          title: "Dịch vụ",
          render: (_, item: ServiceSlot) =>
            catalog.services.find((service) => service.id === item.serviceId)
              ?.name ?? item.serviceId,
        },
        {
          title: "Bắt đầu (giờ Việt Nam)",
          render: (_, row: ServiceSlot) =>
            resortTime(row.startsAt).replace("T", " "),
        },
        textColumn<ServiceSlot>("remaining", "Còn lại"),
        activeColumn<ServiceSlot>(),
        action,
      ];
    case "staff":
      return [
        textColumn<StaffAccount>("fullName", "Họ tên"),
        textColumn<StaffAccount>("email", "Email"),
        activeColumn<StaffAccount>(),
        action,
      ];
  }
}
function textColumn<T extends object>(
  key: keyof T,
  title: string,
): ColumnsType<any>[number] {
  return { title, dataIndex: key as string, key: key as string };
}
function moneyColumn<T extends object>(
  key: keyof T,
  title: string,
): ColumnsType<any>[number] {
  return {
    title,
    dataIndex: key as string,
    key: key as string,
    render: (value: number) => `${value.toLocaleString("vi-VN")} ₫`,
  };
}
function activeColumn<
  T extends { active: boolean },
>(): ColumnsType<any>[number] {
  return {
    title: "Hiển thị",
    dataIndex: "active",
    key: "active",
    render: (value: boolean) => (
      <Tag color={value ? "green" : "default"}>
        {value ? "Đang bật" : "Tắt"}
      </Tag>
    ),
  };
}
