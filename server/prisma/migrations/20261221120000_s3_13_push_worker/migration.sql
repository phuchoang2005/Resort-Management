-- CreateEnum
CREATE TYPE "PushJobStatus" AS ENUM ('PENDING', 'PROCESSING', 'SENT', 'FAILED');
-- AlterTable
ALTER TABLE "push_jobs" ADD COLUMN     "attempts" INTEGER NOT NULL DEFAULT 0,
ADD COLUMN     "claim_token" UUID,
ADD COLUMN     "failure_code" TEXT,
ADD COLUMN     "lease_until" TIMESTAMPTZ(3),
ADD COLUMN     "next_attempt_at" TIMESTAMPTZ(3) NOT NULL DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN     "status" "PushJobStatus" NOT NULL DEFAULT 'PENDING';
-- CreateIndex
CREATE INDEX "push_jobs_status_next_attempt_at_idx" ON "push_jobs"("status", "next_attempt_at");
-- CreateIndex
CREATE INDEX "push_jobs_status_lease_until_idx" ON "push_jobs"("status", "lease_until");
