import type { Meta, StoryObj } from "@storybook/react-vite";
import fixture from "../../../../../fixtures/api/v1/demo-read-models.json";
import {
  type AdminCatalog,
  type AdminApi,
  type AdminDraft,
  type AdminResource,
  type AdminRecordMap,
} from "../../lib/admin-api";
import { RecordModal } from "./record-modal";

const catalog = cloneFixture();

const meta = {
  title: "Admin/Record modal",
  component: RecordModal,
  args: {
    api: createFakeAdminApi(),
    catalog,
    editState: { resource: "roomTypes" },
    onClose: () => {},
    onSaved: async () => {},
  },
  parameters: {
    layout: "fullscreen",
    controls: { exclude: ["api", "catalog"] },
  },
} satisfies Meta<typeof RecordModal>;

export default meta;
type Story = StoryObj<typeof meta>;

export const CreateRoomType: Story = {};
export const EditRoomType: Story = {
  args: {
    editState: {
      resource: "roomTypes",
      record: { id: catalog.roomTypes[0]!.id },
    },
  },
};

import type { RoomStatus } from "../../lib/api-contract";
const roomStatuses: RoomStatus[] = [
  "AVAILABLE",
  "OCCUPIED",
  "DIRTY",
  "MAINTENANCE",
];

function createFakeAdminApi(): AdminApi {
  const records: AdminCatalog = cloneFixture();

  return {
    async places() {
      return [];
    },
    async savePhoto() {},
    async list(resource) {
      await wait();
      return structuredClone(
        records[resource],
      ) as AdminRecordMap[typeof resource][];
    },
    async save(resource, draft, id) {
      await wait();
      const record = recordFromDraft(resource, draft, id);
      const collection = records[resource] as Array<{ id: string }>;
      const index = collection.findIndex((item) => item.id === record.id);
      if (index === -1) collection.unshift(record);
      else collection[index] = record;
      return structuredClone(record);
    },
  };
}

function cloneFixture(): AdminCatalog {
  return structuredClone({
    roomTypes: fixture.roomTypes,
    rooms: fixture.rooms,
    services: fixture.services.map((item) => ({
      ...item,
      category: "STANDARD",
      meetingPlaceId: null,
      maxParticipants: 1,
    })),
    serviceSlots: fixture.serviceSlots,
    staff: fixture.staff,
  }) as AdminCatalog;
}

function recordFromDraft<K extends AdminResource>(
  resource: K,
  draft: AdminDraft,
  id?: string,
): AdminRecordMap[K] {
  const recordId = id ?? crypto.randomUUID();
  const text = (field: string) => requiredString(draft[field], field);
  const boolean = (field: string) => draft[field] === true;
  const number = (field: string, minimum: number) =>
    requiredNumber(draft[field], field, minimum);

  switch (resource) {
    case "roomTypes":
      return {
        id: recordId,
        name: text("name"),
        description: nullableText(draft.description),
        capacity: number("capacity", 1),
        nightlyPriceVnd: number("nightlyPriceVnd", 0),
        active: boolean("active"),
      } as AdminRecordMap[K];
    case "rooms": {
      const status = text("status") as RoomStatus;
      if (!roomStatuses.includes(status))
        throw new Error("Trạng thái phòng không hợp lệ.");
      return {
        id: recordId,
        number: text("number"),
        roomTypeId: text("roomTypeId"),
        status,
        active: boolean("active"),
      } as AdminRecordMap[K];
    }
    case "services":
      return {
        id: recordId,
        name: text("name"),
        description: nullableText(draft.description),
        priceVnd: number("priceVnd", 1),
        category: text("category"),
        meetingPlaceId: nullableText(draft.meetingPlaceId),
        maxParticipants: number("maxParticipants", 1),
        active: boolean("active"),
      } as AdminRecordMap[K];
    case "serviceSlots":
      return {
        id: recordId,
        serviceId: text("serviceId"),
        startsAt: isoWithOffset(text("startsAt")),
        capacity: number("capacity", 1),
        remaining: number("capacity", 1),
        active: boolean("active"),
      } as AdminRecordMap[K];
    case "staff": {
      const email = text("email");
      if (!/^\S+@\S+\.\S+$/.test(email)) throw new Error("Email không hợp lệ.");
      return {
        id: recordId,
        fullName: text("fullName"),
        email,
        active: boolean("active"),
      } as AdminRecordMap[K];
    }
  }
}

function requiredString(value: unknown, field: string): string {
  if (typeof value !== "string" || value.trim().length === 0)
    throw new Error(`Vui lòng nhập ${field}.`);
  return value.trim();
}

function nullableText(value: unknown): string | null {
  return typeof value === "string" && value.trim().length > 0
    ? value.trim()
    : null;
}

function requiredNumber(
  value: unknown,
  field: string,
  minimum: number,
): number {
  const parsed = typeof value === "number" ? value : Number(value);
  if (!Number.isFinite(parsed) || parsed < minimum || !Number.isInteger(parsed))
    throw new Error(`${field} phải là số nguyên từ ${minimum}.`);
  return parsed;
}

function isoWithOffset(value: string): string {
  if (
    !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2})?([+-]\d{2}:\d{2}|Z)?$/.test(value)
  )
    throw new Error("Thời điểm không hợp lệ.");
  return /([+-]\d{2}:\d{2}|Z)$/.test(value) ? value : `${value}:00+07:00`;
}

function wait() {
  return new Promise<void>((resolve) => window.setTimeout(resolve, 180));
}
