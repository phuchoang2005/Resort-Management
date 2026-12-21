CREATE TYPE "InvoiceItemType" AS ENUM ('ROOM', 'SERVICE');

CREATE TABLE "invoices" (
    "id" UUID NOT NULL,
    "booking_id" UUID NOT NULL,
    CONSTRAINT "invoices_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "invoices_booking_id_fkey"
        FOREIGN KEY ("booking_id") REFERENCES "bookings"("id") ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE "invoice_items" (
    "id" UUID NOT NULL,
    "invoice_id" UUID NOT NULL,
    "type" "InvoiceItemType" NOT NULL,
    "reference_id" UUID NOT NULL,
    "amount_vnd" BIGINT NOT NULL,
    "active" BOOLEAN NOT NULL DEFAULT true,
    CONSTRAINT "invoice_items_pkey" PRIMARY KEY ("id"),
    CONSTRAINT "invoice_items_invoice_id_fkey"
        FOREIGN KEY ("invoice_id") REFERENCES "invoices"("id") ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE UNIQUE INDEX "invoices_booking_id_key" ON "invoices"("booking_id");
CREATE INDEX "invoice_items_invoice_id_idx" ON "invoice_items"("invoice_id");

-- Prisma cannot express a partial unique index in the schema.
CREATE UNIQUE INDEX "invoice_items_one_room_per_invoice"
    ON "invoice_items"("invoice_id") WHERE "type" = 'ROOM';
