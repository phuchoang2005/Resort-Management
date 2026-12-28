export type ApiError = {
  code: string;
  message: string;
  details: Record<string, unknown>;
};

export type ApiErrorResponse = { error: ApiError };

export type AdminList<T> = { items: T[] };

export type RoomStatus = "AVAILABLE" | "OCCUPIED" | "DIRTY" | "MAINTENANCE";
export const roomStatusLabels: Record<RoomStatus, string> = {
  AVAILABLE: "Trống",
  OCCUPIED: "Có khách",
  DIRTY: "Cần dọn",
  MAINTENANCE: "Bảo trì",
};
export type RequestStatus = "NEW" | "IN_PROGRESS" | "DONE" | "CANCELLED";
export type RequestType = "HOUSEKEEPING" | "AMENITY" | "MAINTENANCE" | "OTHER";

export type RoomType = {
  id: string;
  name: string;
  description: string | null;
  capacity: number;
  nightlyPriceVnd: number;
  active: boolean;
  photo?: string | null;
};
export type Room = {
  id: string;
  number: string;
  roomTypeId: string;
  status: RoomStatus;
  active: boolean;
};
export type Service = {
  id: string;
  name: string;
  description: string | null;
  priceVnd: number;
  active: boolean;
  category: "STANDARD" | "EXPERIENCE";
  meetingPlaceId: string | null;
  maxParticipants: number;
  photo?: string | null;
};
export type ServiceSlot = {
  id: string;
  serviceId: string;
  startsAt: string;
  capacity: number;
  remaining: number;
  active: boolean;
};
export type StaffAccount = {
  id: string;
  fullName: string;
  email: string;
  active: boolean;
};

export function parseAdminList<T>(
  value: unknown,
  parseItem: (item: unknown) => T,
): AdminList<T> {
  if (!isRecord(value) || !Array.isArray(value.items))
    throw new Error("Expected an admin list response with items.");
  return { items: value.items.map(parseItem) };
}

export function parseApiError(value: unknown): ApiErrorResponse {
  if (
    !isRecord(value) ||
    !isRecord(value.error) ||
    typeof value.error.code !== "string" ||
    typeof value.error.message !== "string" ||
    !isRecord(value.error.details)
  ) {
    throw new Error("Expected { error: { code, message, details } }.");
  }
  return {
    error: {
      code: value.error.code,
      message: value.error.message,
      details: value.error.details,
    },
  };
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}
