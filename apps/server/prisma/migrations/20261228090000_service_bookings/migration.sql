CREATE TYPE "ServiceBookingSource" AS ENUM ('CATALOG', 'CUSTOM');
CREATE TYPE "ServiceBookingStatus" AS ENUM ('BOOKED', 'DONE', 'CANCELLED');
CREATE TYPE "CustomServiceStatus" AS ENUM ('PENDING_REVIEW', 'OFFERED', 'ACCEPTED', 'DECLINED', 'EXPIRED');
ALTER TABLE "invoice_items" ADD COLUMN     "service_booking_id" UUID;
CREATE TABLE "service_bookings" (
    "id" UUID NOT NULL,
    "booking_id" UUID NOT NULL,
    "slot_id" UUID,
    "source" "ServiceBookingSource" NOT NULL,
    "starts_at" TIMESTAMPTZ(3) NOT NULL,
    "participants" INTEGER NOT NULL CHECK ("participants" > 0),
    "special_instructions" VARCHAR(500),
    "cancel_reason" VARCHAR(500),
    "status" "ServiceBookingStatus" NOT NULL DEFAULT 'BOOKED',
    "price_snapshot_vnd" BIGINT NOT NULL,
    "created_at" TIMESTAMPTZ(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "service_bookings_pkey" PRIMARY KEY ("id")
);
CREATE TABLE "custom_service_requests" (
    "id" UUID NOT NULL,
    "booking_id" UUID NOT NULL,
    "service_id" UUID,
    "service_booking_id" UUID,
    "description" VARCHAR(500) NOT NULL,
    "preferred_at" TIMESTAMPTZ(3) NOT NULL,
    "participants" INTEGER NOT NULL CHECK ("participants" > 0),
    "status" "CustomServiceStatus" NOT NULL DEFAULT 'PENDING_REVIEW',
    "offer_description" VARCHAR(500),
    "offer_starts_at" TIMESTAMPTZ(3),
    "offer_price_vnd" BIGINT,
    "offer_expires_at" TIMESTAMPTZ(3),
    "offered_by" UUID,
    "decline_reason" VARCHAR(500),
    "created_at" TIMESTAMPTZ(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "custom_service_requests_pkey" PRIMARY KEY ("id")
);
CREATE TABLE "idempotency_keys" (
    "actor_id" UUID NOT NULL,
    "operation" TEXT NOT NULL,
    "key" UUID NOT NULL,
    "body_hash" TEXT NOT NULL,
    "response" JSONB NOT NULL,
    CONSTRAINT "idempotency_keys_pkey" PRIMARY KEY ("actor_id","operation","key")
);
CREATE INDEX "service_bookings_booking_id_created_at_idx" ON "service_bookings"("booking_id", "created_at");
CREATE INDEX "service_bookings_slot_id_status_idx" ON "service_bookings"("slot_id", "status");
CREATE INDEX "service_bookings_status_starts_at_idx" ON "service_bookings"("status", "starts_at");
CREATE UNIQUE INDEX "custom_service_requests_service_booking_id_key" ON "custom_service_requests"("service_booking_id");
CREATE INDEX "custom_service_requests_booking_id_created_at_idx" ON "custom_service_requests"("booking_id", "created_at");
CREATE INDEX "custom_service_requests_status_created_at_idx" ON "custom_service_requests"("status", "created_at");
CREATE UNIQUE INDEX "invoice_items_service_booking_id_key" ON "invoice_items"("service_booking_id");
ALTER TABLE "invoice_items" ADD CONSTRAINT "invoice_items_service_booking_id_fkey" FOREIGN KEY ("service_booking_id") REFERENCES "service_bookings"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE "service_bookings" ADD CONSTRAINT "service_bookings_booking_id_fkey" FOREIGN KEY ("booking_id") REFERENCES "bookings"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE "service_bookings" ADD CONSTRAINT "service_bookings_slot_id_fkey" FOREIGN KEY ("slot_id") REFERENCES "service_slots"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE "custom_service_requests" ADD CONSTRAINT "custom_service_requests_booking_id_fkey" FOREIGN KEY ("booking_id") REFERENCES "bookings"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE "custom_service_requests" ADD CONSTRAINT "custom_service_requests_service_id_fkey" FOREIGN KEY ("service_id") REFERENCES "services"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE "custom_service_requests" ADD CONSTRAINT "custom_service_requests_service_booking_id_fkey" FOREIGN KEY ("service_booking_id") REFERENCES "service_bookings"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE "custom_service_requests" ADD CONSTRAINT "custom_service_requests_offered_by_fkey" FOREIGN KEY ("offered_by") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE "idempotency_keys" ADD CONSTRAINT "idempotency_keys_actor_id_fkey" FOREIGN KEY ("actor_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
