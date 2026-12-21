CREATE TYPE "BookingStatus" AS ENUM ('CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT', 'CANCELLED');

CREATE TABLE "bookings" (
  "id" UUID NOT NULL,
  "code" TEXT NOT NULL,
  "guest_id" UUID NOT NULL,
  "room_id" UUID NOT NULL,
  "check_in_date" DATE NOT NULL,
  "check_out_date" DATE NOT NULL,
  "guests" INTEGER NOT NULL,
  "status" "BookingStatus" NOT NULL DEFAULT 'CONFIRMED',
  "nightly_price_snapshot_vnd" BIGINT NOT NULL,
  "total_amount_vnd" BIGINT NOT NULL,
  "created_at" TIMESTAMPTZ(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT "bookings_pkey" PRIMARY KEY ("id"),
  CONSTRAINT "bookings_dates_check" CHECK ("check_out_date" > "check_in_date"),
  CONSTRAINT "bookings_guests_check" CHECK ("guests" > 0),
  CONSTRAINT "bookings_price_check" CHECK ("nightly_price_snapshot_vnd" > 0 AND "total_amount_vnd" > 0)
);
CREATE UNIQUE INDEX "bookings_code_key" ON "bookings"("code");
CREATE INDEX "bookings_room_id_check_in_date_check_out_date_idx" ON "bookings"("room_id", "check_in_date", "check_out_date");
CREATE INDEX "bookings_guest_id_created_at_idx" ON "bookings"("guest_id", "created_at");
ALTER TABLE "bookings" ADD CONSTRAINT "bookings_guest_id_fkey" FOREIGN KEY ("guest_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE "bookings" ADD CONSTRAINT "bookings_room_id_fkey" FOREIGN KEY ("room_id") REFERENCES "rooms"("id") ON DELETE RESTRICT ON UPDATE CASCADE;

CREATE TABLE "booking_keys" (
  "id" UUID NOT NULL,
  "guest_id" UUID NOT NULL,
  "key" UUID NOT NULL,
  "body_hash" TEXT NOT NULL,
  "booking_id" UUID NOT NULL,
  CONSTRAINT "booking_keys_pkey" PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX "booking_keys_guest_id_key_key" ON "booking_keys"("guest_id", "key");
CREATE UNIQUE INDEX "booking_keys_booking_id_key" ON "booking_keys"("booking_id");
ALTER TABLE "booking_keys" ADD CONSTRAINT "booking_keys_guest_id_fkey" FOREIGN KEY ("guest_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
ALTER TABLE "booking_keys" ADD CONSTRAINT "booking_keys_booking_id_fkey" FOREIGN KEY ("booking_id") REFERENCES "bookings"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
