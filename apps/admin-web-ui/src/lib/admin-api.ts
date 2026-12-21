import fixture from "../../../../fixtures/api/v1/demo-read-models.json";

import type {
  Room,
  RoomStatus,
  RoomType,
  Service,
  ServiceSlot,
  StaffAccount,
} from "./api-contract";
import { parseAdminList, parseApiError } from "./api-contract";

export const adminResources = [
  "roomTypes",
  "rooms",
  "services",
  "serviceSlots",
  "staff",
] as const;
export type AdminResource = (typeof adminResources)[number];

export const resourceLabels: Record<AdminResource, string> = {
  roomTypes: "Loại phòng",
  rooms: "Phòng",
  services: "Dịch vụ",
  serviceSlots: "Khung dịch vụ",
  staff: "Nhân viên",
};

export const resourcePaths = {
  roomTypes: "/admin/room-types",
  rooms: "/admin/rooms",
  services: "/admin/services",
  serviceSlots: "/admin/service-slots",
  staff: "/admin/staff",
} as const satisfies Record<AdminResource, string>;

export type AdminRecordMap = {
  roomTypes: RoomType;
  rooms: Room;
  services: Service;
  serviceSlots: ServiceSlot;
  staff: StaffAccount;
};

export type AdminCatalog = { [K in AdminResource]: AdminRecordMap[K][] };
export type AdminDraft = Record<string, string | number | boolean | null>;

export interface AdminApi {
  list<K extends AdminResource>(resource: K): Promise<AdminRecordMap[K][]>;
  save<K extends AdminResource>(
    resource: K,
    draft: AdminDraft,
    id?: string,
  ): Promise<AdminRecordMap[K]>;
}

export function createLiveAdminApi(token: string): AdminApi {
  const preview = createFakeAdminApi();
  const paths: Partial<Record<AdminResource, string>> = {
    roomTypes: "room-types",
    rooms: "rooms",
  };
  const base =
    import.meta.env?.VITE_API_BASE_URL ?? "http://localhost:3000/api/v1";
  async function call(path: string, init?: RequestInit): Promise<unknown> {
    const response = await fetch(`${base}/${path}`, {
      ...init,
      headers: {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
        ...init?.headers,
      },
    });
    const body: unknown = await response.json();
    if (!response.ok) {
      const parsed = parseApiError(body);
      throw new Error(`${parsed.error.code}: ${parsed.error.message}`);
    }
    return body;
  }
  return {
    async list(resource) {
      const path = paths[resource];
      if (!path) return preview.list(resource);
      return parseAdminList(
        await call(`admin/${path}`),
        (item) => item as AdminRecordMap[typeof resource],
      ).items;
    },
    async save(resource, draft, id) {
      const path = paths[resource];
      if (!path) return preview.save(resource, draft, id);
      const payload = { ...draft };
      if (resource === "roomTypes" && !payload.description)
        payload.description = null;
      return (await call(`admin/${path}${id ? `/${id}` : ""}`, {
        method: id ? "PATCH" : "POST",
        body: JSON.stringify(payload),
      })) as AdminRecordMap[typeof resource];
    },
  };
}

export async function loginAdmin(
  email: string,
  password: string,
): Promise<string> {
  const base =
    import.meta.env?.VITE_API_BASE_URL ?? "http://localhost:3000/api/v1";
  const response = await fetch(`${base}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email, password }),
  });
  const body: unknown = await response.json();
  if (!response.ok)
    throw new Error(
      `${parseApiError(body).error.code}: ${parseApiError(body).error.message}`,
    );
  if (
    !body ||
    typeof body !== "object" ||
    !("accessToken" in body) ||
    !("user" in body) ||
    typeof body.accessToken !== "string" ||
    !body.user ||
    typeof body.user !== "object" ||
    !("role" in body.user) ||
    body.user.role !== "ADMIN"
  )
    throw new Error("Tài khoản này không có quyền Admin.");
  return body.accessToken;
}

const roomStatuses: RoomStatus[] = [
  "AVAILABLE",
  "OCCUPIED",
  "DIRTY",
  "MAINTENANCE",
];

export function createFakeAdminApi(): AdminApi {
  const records: AdminCatalog = cloneFixture();

  return {
    async list(resource) {
      await wait();
      return structuredClone(records[resource]);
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

export function emptyDraft(resource: AdminResource): AdminDraft {
  switch (resource) {
    case "roomTypes":
      return {
        name: "",
        description: "",
        capacity: 1,
        nightlyPriceVnd: 0,
        active: true,
      };
    case "rooms":
      return { number: "", roomTypeId: "", status: "AVAILABLE", active: true };
    case "services":
      return { name: "", description: "", priceVnd: 0, active: true };
    case "serviceSlots":
      return {
        serviceId: "",
        startsAt: "",
        capacity: 1,
        remaining: 1,
        active: true,
      };
    case "staff":
      return { fullName: "", email: "", active: true };
  }
}

export function recordDraft(record: { id: string }): AdminDraft {
  const { id: _id, ...draft } = record;
  const values = { ...draft } as AdminDraft;
  if (typeof values.startsAt === "string")
    values.startsAt = values.startsAt.slice(0, 16);
  return values;
}

function cloneFixture(): AdminCatalog {
  return structuredClone({
    roomTypes: fixture.roomTypes,
    rooms: fixture.rooms,
    services: fixture.services,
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
        priceVnd: number("priceVnd", 0),
        active: boolean("active"),
      } as AdminRecordMap[K];
    case "serviceSlots":
      return {
        id: recordId,
        serviceId: text("serviceId"),
        startsAt: isoWithOffset(text("startsAt")),
        capacity: number("capacity", 1),
        remaining: number("remaining", 0),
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
