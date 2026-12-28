import "../styles.css";

import type { ReactNode } from "react";
import { AuthProvider } from "../components/admin/auth-provider";

type RootLayoutProps = { children: ReactNode };

export default async function RootLayout({ children }: RootLayoutProps) {
  return (
    <div>
      <meta
        name="description"
        content="Quản lý phòng, dịch vụ và tài khoản nhân viên"
      />
      <link rel="icon" type="image/png" href="/images/favicon.png" />
      <AuthProvider>
        <main>{children}</main>
      </AuthProvider>
    </div>
  );
}

export const getConfig = async () => {
  return {
    render: "static",
  } as const;
};
