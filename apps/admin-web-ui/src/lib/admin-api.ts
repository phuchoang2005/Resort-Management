import type {
  Room,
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

export type AdminCatalog = { [K in AdminResource]: AdminRecordMap[K][] } & {
  places?: { id: string; name: string }[];
};
export type AdminDraft = Record<string, string | number | boolean | null>;

export interface AdminApi {
  places(): Promise<{ id: string; name: string }[]>;
  list<K extends AdminResource>(resource: K): Promise<AdminRecordMap[K][]>;
  save<K extends AdminResource>(
    resource: K,
    draft: AdminDraft,
    id?: string,
  ): Promise<AdminRecordMap[K]>;
  savePhoto(resource: PhotoResource, id: string, file: File): Promise<void>;
}

export type PhotoResource = "roomTypes" | "services";
export const hasPhoto = (resource: AdminResource): resource is PhotoResource =>
  resource === "roomTypes" || resource === "services";
export const photoUrl = (photo: string) =>
  `${import.meta.env?.VITE_API_BASE_URL ?? "http://localhost:3000/api/v1"}/photos/${photo}`;

export function createLiveAdminApi(token: string): AdminApi {
  const base =
    import.meta.env?.VITE_API_BASE_URL ?? "http://localhost:3000/api/v1";
  async function call(path: string, init?: RequestInit): Promise<unknown> {
    const response = await fetch(`${base}${path}`, {
      ...init,
      headers: {
        Authorization: `Bearer ${token}`,
        ...(init?.body instanceof FormData
          ? {}
          : { "Content-Type": "application/json" }),
        ...init?.headers,
      },
    });
    if (response.status === 401)
      throw new Error("UNAUTHENTICATED: Phiên đăng nhập đã hết hạn.");
    const body: unknown = await response.json();
    if (!response.ok) {
      const parsed = parseApiError(body);
      const prefix =
        response.status === 400
          ? "Dữ liệu không hợp lệ"
          : response.status === 409
            ? "Không thể lưu do xung đột"
            : parsed.error.code;
      throw new Error(
        parsed.error.message === prefix
          ? prefix
          : `${prefix}: ${parsed.error.message}`,
      );
    }
    return body;
  }
  return {
    async places() {
      return parseAdminList(
        await call("/resort/places"),
        (item) => item as { id: string; name: string },
      ).items;
    },
    async list(resource) {
      const path = resourcePaths[resource];
      return parseAdminList(
        await call(path),
        (item) => item as AdminRecordMap[typeof resource],
      ).items;
    },
    async save(resource, draft, id) {
      const path = resourcePaths[resource];
      const payload: AdminDraft = { ...draft };
      delete payload.id;
      if (resource === "staff" && id) {
        delete payload.email;
        delete payload.initialPassword;
      }
      if (resource === "serviceSlots") {
        delete payload.remaining;
        const time = String(payload.startsAt);
        if (payload.startsAt && !/(Z|[+-]\d\d:\d\d)$/.test(time))
          payload.startsAt =
            (time.length === 16 ? time + ":00" : time) + "+07:00";
      }
      if (resource === "services") {
        if ("description" in draft) payload.description ||= null;
        if ("meetingPlaceId" in draft) payload.meetingPlaceId ||= null;
      }
      if (
        resource === "roomTypes" &&
        "description" in draft &&
        !payload.description
      )
        payload.description = null;
      return (await call(`${path}${id ? `/${id}` : ""}`, {
        method: id ? "PATCH" : "POST",
        body: JSON.stringify(payload),
      })) as AdminRecordMap[typeof resource];
    },
    async savePhoto(resource, id, file) {
      const body = new FormData();
      body.append("file", file);
      await call(`${resourcePaths[resource]}/${id}/photo`, {
        method: "POST",
        body,
      });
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
  if (!response.ok) throw new Error(parseApiError(body).error.message);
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

export function emptyDraft(resource: AdminResource): AdminDraft {
  switch (resource) {
    case "roomTypes":
      return {
        name: "",
        description: "",
        capacity: 1,
        nightlyPriceVnd: 1,
        active: true,
      };
    case "rooms":
      return { number: "", roomTypeId: "", status: "AVAILABLE", active: true };
    case "services":
      return {
        name: "",
        description: "",
        priceVnd: 1,
        active: true,
        category: "STANDARD",
        maxParticipants: 1,
        meetingPlaceId: null,
      };
    case "serviceSlots":
      return {
        serviceId: "",
        startsAt: "",
        capacity: 1,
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
    values.startsAt = resortTime(values.startsAt);
  return values;
}

export function resortTime(iso: string) {
  const date = new Date(iso);
  return new Date(date.getTime() + 7 * 3600000).toISOString().slice(0, 19);
}
