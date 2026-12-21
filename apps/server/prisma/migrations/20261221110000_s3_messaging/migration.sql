-- CreateTable
CREATE TABLE "revoked_sessions" (
    "id" UUID NOT NULL,
    "expires_at" TIMESTAMPTZ(3) NOT NULL,
    CONSTRAINT "revoked_sessions_pkey" PRIMARY KEY ("id")
);
-- CreateTable
CREATE TABLE "conversations" (
    "id" UUID NOT NULL,
    "member_a_id" UUID NOT NULL,
    "member_b_id" UUID NOT NULL,
    "booking_id" UUID,
    "last_seq" INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT "conversations_pkey" PRIMARY KEY ("id")
);
-- CreateTable
CREATE TABLE "messages" (
    "id" UUID NOT NULL,
    "conversation_id" UUID NOT NULL,
    "sender_id" UUID NOT NULL,
    "seq" INTEGER NOT NULL,
    "idempotency_key" UUID NOT NULL,
    "body" TEXT,
    "created_at" TIMESTAMPTZ(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "messages_pkey" PRIMARY KEY ("id")
);
-- CreateTable
CREATE TABLE "attachments" (
    "id" UUID NOT NULL,
    "conversation_id" UUID NOT NULL,
    "uploader_id" UUID NOT NULL,
    "upload_key" UUID NOT NULL,
    "message_id" UUID,
    "mime_type" TEXT NOT NULL,
    "byte_size" INTEGER NOT NULL,
    "content_hash" TEXT NOT NULL,
    CONSTRAINT "attachments_pkey" PRIMARY KEY ("id")
);
-- CreateTable
CREATE TABLE "push_devices" (
    "installation_id" UUID NOT NULL,
    "user_id" UUID NOT NULL,
    "session_id" UUID NOT NULL,
    "endpoint" TEXT NOT NULL,
    CONSTRAINT "push_devices_pkey" PRIMARY KEY ("installation_id")
);
-- CreateTable
CREATE TABLE "push_jobs" (
    "message_id" UUID NOT NULL,
    "installation_id" UUID NOT NULL,
    "recipient_id" UUID NOT NULL,
    "created_at" TIMESTAMPTZ(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "push_jobs_pkey" PRIMARY KEY ("message_id","installation_id")
);
-- CreateIndex
CREATE INDEX "revoked_sessions_expires_at_idx" ON "revoked_sessions"("expires_at");
-- CreateIndex
CREATE INDEX "conversations_member_a_id_idx" ON "conversations"("member_a_id");
-- CreateIndex
CREATE INDEX "conversations_member_b_id_idx" ON "conversations"("member_b_id");
-- CreateIndex
CREATE UNIQUE INDEX "messages_conversation_id_seq_key" ON "messages"("conversation_id", "seq");
-- CreateIndex
CREATE UNIQUE INDEX "messages_conversation_id_sender_id_idempotency_key_key" ON "messages"("conversation_id", "sender_id", "idempotency_key");
-- CreateIndex
CREATE UNIQUE INDEX "attachments_message_id_key" ON "attachments"("message_id");
-- CreateIndex
CREATE UNIQUE INDEX "attachments_conversation_id_uploader_id_upload_key_key" ON "attachments"("conversation_id", "uploader_id", "upload_key");
-- CreateIndex
CREATE UNIQUE INDEX "push_devices_endpoint_key" ON "push_devices"("endpoint");
-- CreateIndex
CREATE INDEX "push_devices_user_id_idx" ON "push_devices"("user_id");
-- CreateIndex
CREATE INDEX "push_devices_session_id_idx" ON "push_devices"("session_id");
-- CreateIndex
CREATE INDEX "push_jobs_installation_id_idx" ON "push_jobs"("installation_id");
-- AddForeignKey
ALTER TABLE "conversations" ADD CONSTRAINT "conversations_member_a_id_fkey" FOREIGN KEY ("member_a_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "conversations" ADD CONSTRAINT "conversations_member_b_id_fkey" FOREIGN KEY ("member_b_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "conversations" ADD CONSTRAINT "conversations_booking_id_fkey" FOREIGN KEY ("booking_id") REFERENCES "bookings"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "messages" ADD CONSTRAINT "messages_conversation_id_fkey" FOREIGN KEY ("conversation_id") REFERENCES "conversations"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "messages" ADD CONSTRAINT "messages_sender_id_fkey" FOREIGN KEY ("sender_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "attachments" ADD CONSTRAINT "attachments_conversation_id_fkey" FOREIGN KEY ("conversation_id") REFERENCES "conversations"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "attachments" ADD CONSTRAINT "attachments_uploader_id_fkey" FOREIGN KEY ("uploader_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "attachments" ADD CONSTRAINT "attachments_message_id_fkey" FOREIGN KEY ("message_id") REFERENCES "messages"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "push_devices" ADD CONSTRAINT "push_devices_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "users"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "push_jobs" ADD CONSTRAINT "push_jobs_message_id_fkey" FOREIGN KEY ("message_id") REFERENCES "messages"("id") ON DELETE RESTRICT ON UPDATE CASCADE;
-- AddForeignKey
ALTER TABLE "push_jobs" ADD CONSTRAINT "push_jobs_installation_id_fkey" FOREIGN KEY ("installation_id") REFERENCES "push_devices"("installation_id") ON DELETE CASCADE ON UPDATE CASCADE;

-- Nullable booking IDs need separate uniqueness rules for internal and stay conversations.
ALTER TABLE "conversations" ADD CONSTRAINT "conversations_ordered_members"
    CHECK ("member_a_id" < "member_b_id");
CREATE UNIQUE INDEX "conversations_internal_pair_key"
    ON "conversations"("member_a_id", "member_b_id") WHERE "booking_id" IS NULL;
CREATE UNIQUE INDEX "conversations_stay_pair_key"
    ON "conversations"("booking_id", "member_a_id", "member_b_id") WHERE "booking_id" IS NOT NULL;
