"use client";

import {
  createContext,
  useContext,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import { createLiveAdminApi, type AdminApi } from "../../lib/admin-api";

type AuthState = {
  api: AdminApi | undefined;
  login: (token: string) => void;
  logout: () => void;
};
const AuthContext = createContext<AuthState | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string>();
  const api = useMemo(
    () => (token ? createLiveAdminApi(token) : undefined),
    [token],
  );
  return (
    <AuthContext.Provider
      value={{ api, login: setToken, logout: () => setToken(undefined) }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAdminAuth() {
  const state = useContext(AuthContext);
  if (!state) throw new Error("Admin auth provider is missing.");
  return state;
}
