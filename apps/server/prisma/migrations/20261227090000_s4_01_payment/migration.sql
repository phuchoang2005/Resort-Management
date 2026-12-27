CREATE TYPE "PaymentMethod" AS ENUM ('CASH', 'TRANSFER');

CREATE TABLE "payment_records" (
    "id" UUID PRIMARY KEY,
    "invoice_id" UUID NOT NULL UNIQUE REFERENCES "invoices"("id") ON UPDATE CASCADE,
    "amount_vnd" BIGINT NOT NULL CHECK ("amount_vnd" > 0),
    "method" "PaymentMethod" NOT NULL,
    "recorded_by" UUID NOT NULL REFERENCES "users"("id") ON UPDATE CASCADE,
    "recorded_at" TIMESTAMPTZ(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "key" UUID NOT NULL,
    "response" JSONB NOT NULL,
    UNIQUE ("recorded_by", "key")
);
