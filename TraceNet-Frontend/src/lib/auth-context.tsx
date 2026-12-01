import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import { api } from "../services/api";

export type User = {
  id: string;
  name: string;
  email: string;
  phone?: string;
  city?: string;
  role: "USER" | "ADMIN";
  avatarUrl?: string;
};

type AuthCtx = {
  user: User | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (name: string, email: string, password: string) => Promise<void>;
  logout: () => void;
};

const Ctx = createContext<AuthCtx | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchUser = async () => {
      if (typeof window === "undefined") {
        setLoading(false);
        return;
      }
      try {
        const token = localStorage.getItem("tracenest.token");
        if (token) {
          const res = await api.get("/auth/me");
          setUser(res.data);
        }
      } catch {
        try {
          localStorage.removeItem("tracenest.token");
        } catch {
          // ignore
        }
        setUser(null);
      } finally {
        setLoading(false);
      }
    };
    fetchUser();
  }, []);

  const login = async (email: string, password: string) => {
    const res = await api.post("/auth/login", { email, password });
    if (typeof window !== "undefined") {
      try {
        localStorage.setItem("tracenest.token", res.data.accessToken);
      } catch {
        // ignore
      }
    }
    setUser(res.data.user);
  };

  const register = async (name: string, email: string, password: string) => {
    const res = await api.post("/auth/register", { name, email, password });
    if (typeof window !== "undefined") {
      try {
        localStorage.setItem("tracenest.token", res.data.accessToken);
      } catch {
        // ignore
      }
    }
    setUser(res.data.user);
  };

  const logout = async () => {
    try {
      await api.post("/auth/logout");
    } catch {
      // ignore
    }
    if (typeof window !== "undefined") {
      try {
        localStorage.removeItem("tracenest.token");
      } catch {
        // ignore
      }
    }
    setUser(null);
  };

  return <Ctx.Provider value={{ user, loading, login, register, logout }}>{children}</Ctx.Provider>;
}

export function useAuth() {
  const c = useContext(Ctx);
  if (!c) throw new Error("useAuth outside AuthProvider");
  return c;
}
