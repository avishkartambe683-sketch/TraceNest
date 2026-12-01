import axios from "axios";

// SSR (server-side): use the internal Docker service URL so the Node.js process
// can reach the backend container directly on the Docker bridge network.
// Browser (client-side): use a relative URL "/api/v1" so all requests are
// transparently proxied by the Vite dev-server (vite.config.ts proxy: /api → backend:8080).
// This avoids CORS entirely — the browser only ever talks to its own origin.
const isServer = typeof window === "undefined";
const API_BASE_URL = isServer
  ? (process.env.INTERNAL_API_URL || "http://backend:8080/api/v1")
  : "/api/v1";

export const api = axios.create({
  baseURL: API_BASE_URL,
});

api.interceptors.request.use((config) => {
  if (typeof window !== "undefined") {
    try {
      const token = localStorage.getItem("tracenest.token");
      if (token && config.headers) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    } catch {
      // Local storage inaccessible (e.g. strict privacy mode)
    }
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    // If request was 401 Unauthorized, safely clear expired/invalid credentials
    if (error.response?.status === 401 && typeof window !== "undefined") {
      try {
        localStorage.removeItem("tracenest.token");
      } catch {
        // ignore
      }
    }
    return Promise.reject(error);
  }
);
