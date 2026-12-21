BEGIN;

CREATE TABLE "resort_places" (
    "id" UUID NOT NULL,
    "name" TEXT NOT NULL,
    "category" TEXT NOT NULL,
    "description" TEXT NOT NULL,
    "address" TEXT NOT NULL,
    "opening_hours" TEXT NOT NULL,
    "latitude" DOUBLE PRECISION,
    "longitude" DOUBLE PRECISION,
    "active" BOOLEAN NOT NULL DEFAULT true,
    CONSTRAINT "resort_places_pkey" PRIMARY KEY ("id")
);

-- Validate existing meeting-place IDs without discarding any service data.
ALTER TABLE "services" ADD CONSTRAINT "services_meeting_place_id_fkey"
    FOREIGN KEY ("meeting_place_id") REFERENCES "resort_places"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
CREATE INDEX "services_meeting_place_id_idx" ON "services"("meeting_place_id");

COMMIT;
