-- CreateEnum
CREATE TYPE "RequestType" AS ENUM ('HOUSEKEEPING', 'AMENITY', 'MAINTENANCE', 'TRANSFER', 'OTHER');
-- CreateEnum
CREATE TYPE "RequestSource" AS ENUM ('GUEST', 'CHECKOUT');
-- CreateEnum
CREATE TYPE "RequestStatus" AS ENUM ('NEW', 'IN_PROGRESS', 'DONE', 'DECLINED', 'CANCELLED');
-- CreateTable
CREATE TABLE "support_requests" (
    "id" UUID NOT NULL,
    "booking_id" UUID NOT NULL,
    "room_id" UUID NOT NULL,
    "created_by" UUID,
    "assigned_to" UUID,
    "type" "RequestType" NOT NULL,
    "source" "RequestSource" NOT NULL,
    "description" VARCHAR(500) NOT NULL,
    "status" "RequestStatus" NOT NULL DEFAULT 'NEW',
    "resolution_note" VARCHAR(500),
    "decline_reason" VARCHAR(500),
    "created_at" TIMESTAMPTZ(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at" TIMESTAMPTZ(3) NOT NULL,
    CONSTRAINT "support_requests_pkey" PRIMARY KEY ("id")
);
-- CreateTable
CREATE TABLE "request_history" (
    "id" UUID NOT NULL,
    "request_id" UUID NOT NULL,
    "from_status" "RequestStatus",
    "to_status" "RequestStatus" NOT NULL,
    "actor_id" UUID,
    "changed_at" TIMESTAMPTZ(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "request_history_pkey" PRIMARY KEY ("id")
);
-- CreateTable
CREATE TABLE "transfer_details" (
    "request_id" UUID NOT NULL,
    "from_place_id" UUID NOT NULL,
    "to_place_id" UUID NOT NULL,
    "requested_at" TIMESTAMPTZ(3) NOT NULL,
    "passengers" INTEGER NOT NULL,
    "luggage_note" VARCHAR(200),
    CONSTRAINT "transfer_details_pkey" PRIMARY KEY ("request_id")
);
-- CreateTable
CREATE TABLE "request_keys" (
    "guest_id" UUID NOT NULL,
    "key" UUID NOT NULL,
    "body_hash" TEXT NOT NULL,
    "request_id" UUID NOT NULL,
    CONSTRAINT "request_keys_pkey" PRIMARY KEY ("guest_id","key")
);
-- CreateIndex
CREATE INDEX "support_requests_booking_id_created_at_idx" ON "support_requests"("booking_id", "created_at");
-- CreateIndex
CREATE INDEX "support_requests_status_created_at_idx" ON "support_requests"("status", "created_at");
-- CreateIndex
CREATE INDEX "request_history_request_id_changed_at_idx" ON "request_history"("request_id", "changed_at");
-- CreateIndex
CREATE UNIQUE INDEX "request_keys_request_id_key" ON "request_keys"("request_id");
-- AddForeignKey
ALTER TABLE "support_requests" ADD CONSTRAINT "support_requests_booking_id_fkey" FOREIGN KEY ("booking_id") REFERENCES "bookings"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "support_requests" ADD CONSTRAINT "support_requests_room_id_fkey" FOREIGN KEY ("room_id") REFERENCES "rooms"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "support_requests" ADD CONSTRAINT "support_requests_created_by_fkey" FOREIGN KEY ("created_by") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "support_requests" ADD CONSTRAINT "support_requests_assigned_to_fkey" FOREIGN KEY ("assigned_to") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "request_history" ADD CONSTRAINT "request_history_request_id_fkey" FOREIGN KEY ("request_id") REFERENCES "support_requests"("id") ON DELETE CASCADE ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "request_history" ADD CONSTRAINT "request_history_actor_id_fkey" FOREIGN KEY ("actor_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "transfer_details" ADD CONSTRAINT "transfer_details_request_id_fkey" FOREIGN KEY ("request_id") REFERENCES "support_requests"("id") ON DELETE CASCADE ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "transfer_details" ADD CONSTRAINT "transfer_details_from_place_id_fkey" FOREIGN KEY ("from_place_id") REFERENCES "resort_places"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "transfer_details" ADD CONSTRAINT "transfer_details_to_place_id_fkey" FOREIGN KEY ("to_place_id") REFERENCES "resort_places"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "request_keys" ADD CONSTRAINT "request_keys_guest_id_fkey" FOREIGN KEY ("guest_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "request_keys" ADD CONSTRAINT "request_keys_request_id_fkey" FOREIGN KEY ("request_id") REFERENCES "support_requests"("id") ON DELETE CASCADE ON UPDATE CASCADE;

-- Guest requests are repeatable per stay. Checkout can create one task per stay.
CREATE UNIQUE INDEX "support_requests_checkout_booking_key"
  ON "support_requests" ("booking_id") WHERE "source" = 'CHECKOUT';

ALTER TABLE "transfer_details" ADD CONSTRAINT "transfer_details_valid_trip"
  CHECK ("from_place_id" <> "to_place_id" AND "passengers" > 0);
