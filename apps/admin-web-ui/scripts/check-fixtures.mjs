import { readdir, readFile } from "node:fs/promises";
import { join, relative, resolve } from "node:path";

const fixtureRoot = resolve(import.meta.dirname, "../../../fixtures/api/v1");
const uuid =
  /^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;

const files = await jsonFiles(fixtureRoot);
const fixtures = await Promise.all(
  files.map(async (file) => ({
    file,
    value: JSON.parse(await readFile(file, "utf8")),
  })),
);
for (const fixture of fixtures)
  validateEndpointFixture(fixture.value, relative(fixtureRoot, fixture.file));

const models = fixtures.find(({ file }) =>
  file.endsWith("demo-read-models.json"),
)?.value;
if (!models) throw new Error("Missing demo-read-models.json.");
validateReadModels(models);
console.log(`Validated ${fixtures.length} shared fixture files.`);

async function jsonFiles(directory) {
  const entries = await readdir(directory, { withFileTypes: true });
  const children = await Promise.all(
    entries.map((entry) => {
      const path = join(directory, entry.name);
      return entry.isDirectory()
        ? jsonFiles(path)
        : entry.name.endsWith(".json")
          ? [path]
          : [];
    }),
  );
  return children.flat();
}

function validateEndpointFixture(fixture, name) {
  if (name === "demo-read-models.json") return;
  if (
    !isRecord(fixture) ||
    typeof fixture.endpoint !== "string" ||
    !Array.isArray(fixture.cases) ||
    fixture.cases.length === 0
  ) {
    throw new Error(`${name}: expected endpoint and non-empty cases.`);
  }
  for (const item of fixture.cases) {
    if (
      !isRecord(item) ||
      !isRecord(item.request) ||
      !isRecord(item.response) ||
      typeof item.response.status !== "number" ||
      !isRecord(item.response.body)
    ) {
      throw new Error(`${name}: every case needs request and response.`);
    }
    const body = item.response.body;
    if (item.response.status >= 400) {
      if (
        !isRecord(body.error) ||
        typeof body.error.code !== "string" ||
        typeof body.error.message !== "string" ||
        !isRecord(body.error.details)
      ) {
        throw new Error(
          `${name}: error response must use { error: { code, message, details } }.`,
        );
      }
    } else if ("error" in body) {
      throw new Error(`${name}: successful response cannot contain error.`);
    }
  }
}

function validateReadModels(models) {
  const requiredCollections = [
    "users",
    "roomTypes",
    "rooms",
    "services",
    "serviceSlots",
    "bookings",
    "serviceBookings",
    "supportRequests",
    "staff",
  ];
  for (const collection of requiredCollections)
    if (!Array.isArray(models[collection]))
      throw new Error(`demo-read-models: missing ${collection}.`);

  const ids = new Set();
  for (const collection of requiredCollections) {
    for (const item of models[collection]) {
      if (!isRecord(item) || typeof item.id !== "string" || !uuid.test(item.id))
        throw new Error(`demo-read-models: invalid id in ${collection}.`);
      if (ids.has(item.id) && collection !== "staff")
        throw new Error(`demo-read-models: duplicate id ${item.id}.`);
      ids.add(item.id);
    }
  }
  const references = [
    ["rooms", "roomTypeId"],
    ["serviceSlots", "serviceId"],
    ["bookings", "guestId"],
    ["bookings", "roomId"],
    ["serviceBookings", "bookingId"],
    ["serviceBookings", "slotId"],
    ["supportRequests", "bookingId"],
    ["supportRequests", "roomId"],
  ];
  for (const [collection, field] of references) {
    for (const item of models[collection])
      if (typeof item[field] !== "string" || !ids.has(item[field]))
        throw new Error(`demo-read-models: invalid ${collection}.${field}.`);
  }
  for (const request of models.supportRequests) {
    if (
      !["HOUSEKEEPING", "AMENITY", "MAINTENANCE", "OTHER"].includes(
        request.type,
      )
    )
      throw new Error("demo-read-models: invalid request type.");
    if (!["GUEST", "CHECKOUT"].includes(request.source))
      throw new Error("demo-read-models: invalid request source.");
  }
}

function isRecord(value) {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}
