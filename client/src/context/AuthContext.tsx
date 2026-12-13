import { createContext, useCallback, useContext, useMemo, useState, type ReactNode } from "react";
import { authApi } from "@/api/authApi";
import { clearAccessToken, setAccessToken } from "@/api/client";
import type { AuthResponse, LoginPayload, RegisterBusinessPayload } from "@/types/auth";

const SESSION_KEY = "shiftsync.session";

type Session = Omit<AuthResponse, "accessToken" | "expiresInSeconds">;

interface AuthContextValue {
  session: Session | null;
  isAuthenticated: boolean;
  login: (payload: LoginPayload) => Promise<Session>;
  register: (payload: RegisterBusinessPayload) => Promise<Session>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

function loadSession(): Session | null {
  const raw = localStorage.getItem(SESSION_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw) as Session;
  } catch {
    return null;
  }
}

function storeSession(response: AuthResponse): Session {
  const session: Session = {
    userId: response.userId,
    businessId: response.businessId,
    businessName: response.businessName,
    email: response.email,
    fullName: response.fullName,
    role: response.role
  };
  setAccessToken(response.accessToken);
  localStorage.setItem(SESSION_KEY, JSON.stringify(session));
  return session;
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(() => loadSession());

  const login = useCallback(async (payload: LoginPayload) => {
    const response = await authApi.login(payload);
    const nextSession = storeSession(response);
    setSession(nextSession);
    return nextSession;
  }, []);

  const register = useCallback(async (payload: RegisterBusinessPayload) => {
    const response = await authApi.register(payload);
    const nextSession = storeSession(response);
    setSession(nextSession);
    return nextSession;
  }, []);

  const logout = useCallback(() => {
    clearAccessToken();
    localStorage.removeItem(SESSION_KEY);
    setSession(null);
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({ session, isAuthenticated: session !== null, login, register, logout }),
    [session, login, register, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}
