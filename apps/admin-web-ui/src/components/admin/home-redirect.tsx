"use client";
import { useEffect } from "react";
import { useRouter } from "waku";
export function HomeRedirect() {
  const router = useRouter();
  useEffect(() => {
    void router.replace("/admin/room-types");
  }, [router]);
  return null;
}
