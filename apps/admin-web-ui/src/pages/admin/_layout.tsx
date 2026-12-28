import type { ReactNode } from "react";
import { AdminLayout } from "../../components/admin/admin-layout";
export default async function Layout({ children }: { children: ReactNode }) {
  return <AdminLayout>{children}</AdminLayout>;
}
export const getConfig = async () => ({ render: "static" }) as const;
