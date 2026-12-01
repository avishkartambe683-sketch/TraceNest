import { api } from "./api";
import type { Report, ReportFilters, CreateReportInput } from "./types";

type BackendReport = {
  id: string;
  type: Report["type"];
  title: string;
  description: string;
  status: Report["status"];
  reward?: number;
  contact: string;
  images?: string[];
  createdAt: string;
  lastSeen?: string;
  location?: {
    lat: number;
    lng: number;
    address?: string;
    city?: string;
    state?: string;
    postcode?: string;
    country?: string;
    source?: "gps" | "manual";
  };
  details?: {
    age?: number;
    gender?: string;
    clothing?: string;
    species?: string;
    breed?: string;
    color?: string;
    vehicleType?: string;
    vehicleNumber?: string;
    manufacturer?: string;
    model?: string;
    year?: number;
    firNumber?: string;
    policeStation?: string;
    policeComplaint?: string;
  };
};

// Map backend ReportDto to frontend flat Report
function mapToFrontend(r: BackendReport): Report {
  return {
    id: r.id,
    type: r.type,
    title: r.title,
    description: r.description,
    status: r.status,
    reward: typeof r.reward === "number" && r.reward > 0 ? r.reward : undefined,
    contact: r.contact,
    images: r.images || [],
    createdAt: r.createdAt,
    lastSeen: r.lastSeen,
    lat: r.location?.lat ?? 0,
    lng: r.location?.lng ?? 0,
    address: r.location?.address,
    city: r.location?.city ?? "",
    state: r.location?.state,
    postcode: r.location?.postcode,
    country: r.location?.country,
    locationSource: r.location?.source,
    age: r.details?.age,
    gender: r.details?.gender,
    clothing: r.details?.clothing,
    species: r.details?.species,
    breed: r.details?.breed,
    color: r.details?.color,
    vehicleType: r.details?.vehicleType,
    vehicleNumber: r.details?.vehicleNumber,
    manufacturer: r.details?.manufacturer,
    model: r.details?.model,
    year: r.details?.year,
    firNumber: r.details?.firNumber,
    policeStation: r.details?.policeStation,
    policeComplaint: r.details?.policeComplaint,
  };
}

export async function listReports(filters: ReportFilters = {}): Promise<Report[]> {
  const { q, type, status, city, sort } = filters;
  const params = new URLSearchParams();
  if (q) params.append("q", q);
  if (type && type !== "all") params.append("type", type);
  if (status && status !== "all") params.append("status", status);
  if (city) params.append("city", city);
  if (sort) params.append("sort", sort);

  const res = await api.get(`/reports?${params.toString()}`);
  const items = res.data.items || [];
  return items.map(mapToFrontend);
}

export async function getReport(id: string): Promise<Report> {
  const res = await api.get(`/reports/${id}`);
  return mapToFrontend(res.data);
}

export async function createReport(input: CreateReportInput): Promise<Report> {
  const payload = {
    type: input.type,
    title: input.title,
    description: input.description,
    contact: input.contact,
    reward: input.reward,
    lastSeen: input.lastSeen,
    location: {
      lat: input.lat,
      lng: input.lng,
      address: input.address,
      city: input.city,
      state: input.state,
      postcode: input.postcode,
      country: input.country,
      source: input.locationSource,
    },
    details: {
      age: input.age,
      gender: input.gender,
      clothing: input.clothing,
      species: input.species,
      breed: input.breed,
      color: input.color,
      vehicleType: input.vehicleType,
      vehicleNumber: input.vehicleNumber,
      manufacturer: input.manufacturer,
      model: input.model,
      year: input.year,
      firNumber: input.firNumber,
      policeStation: input.policeStation,
      policeComplaint: input.policeComplaint,
    },
  };

  const formData = new FormData();
  formData.append("request", new Blob([JSON.stringify(payload)], { type: "application/json" }));

  if (input.images && input.images.length > 0) {
    for (const file of input.images as unknown as File[]) {
      formData.append("images", file);
    }
  }

  const res = await api.post("/reports", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  });
  return mapToFrontend(res.data);
}

export async function updateReport(id: string, input: Partial<Report>): Promise<Report> {
  const payload: Record<string, unknown> = {
    title: input.title,
    description: input.description,
    contact: input.contact,
    reward: input.reward,
    lastSeen: input.lastSeen,
  };
  if (input.lat !== undefined || input.lng !== undefined || input.city !== undefined) {
    payload.location = {
      lat: input.lat,
      lng: input.lng,
      address: input.address,
      city: input.city,
      state: input.state,
      postcode: input.postcode,
      country: input.country,
      source: input.locationSource,
    };
  }
  if (input.images) {
    payload.images = input.images;
  }
  payload.details = {
    age: input.age,
    gender: input.gender,
    clothing: input.clothing,
    species: input.species,
    breed: input.breed,
    color: input.color,
    vehicleType: input.vehicleType,
    vehicleNumber: input.vehicleNumber,
    manufacturer: input.manufacturer,
    model: input.model,
    year: input.year,
    firNumber: input.firNumber,
    policeStation: input.policeStation,
    policeComplaint: input.policeComplaint,
  };

  const res = await api.patch(`/reports/${id}`, payload);
  return mapToFrontend(res.data);
}

export async function deleteReport(id: string): Promise<void> {
  await api.delete(`/reports/${id}`);
}

export async function updateStatus(
  id: string,
  status: Report["status"],
): Promise<Report> {
  const res = await api.patch(`/reports/${id}/status`, { status });
  return mapToFrontend(res.data);
}

export async function getMyReports(page = 0, size = 50): Promise<Report[]> {
  const res = await api.get(`/reports/mine?page=${page}&size=${size}`);
  const items = res.data.items || [];
  return items.map(mapToFrontend);
}

export async function getStats() {
  try {
    const res = await api.get("/reports/stats");
    return {
      total: res.data.total ?? 0,
      active: res.data.active ?? 0,
      found: res.data.found ?? 0,
      resolved: res.data.resolved ?? 0,
    };
  } catch {
    const res = await api.get("/dashboard/summary");
    const stats = res.data.communityStats || {};
    return {
      total: stats.total ?? 0,
      active: stats.active ?? 0,
      found: stats.found ?? 0,
      resolved: stats.resolved ?? 0,
    };
  }
}

export function getPosterUrl(id: string): string {
  // Use relative path — the Vite proxy forwards /api/* to the backend.
  // This works both locally and in Docker without CORS issues.
  return `/api/v1/reports/${id}/poster`;
}
