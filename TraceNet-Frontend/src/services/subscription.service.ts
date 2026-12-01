import { api } from "./api";

export interface SubscriptionData {
  fullName: string;
  email: string;
  mobileNumber?: string;
  address?: string;
  city?: string;
  lat?: number;
  lng?: number;
}

export const sendOtp = async (mobileNumber: string) => {
  const res = await api.post("/subscribe/send-otp", { mobileNumber });
  return res.data;
};

export const verifyOtp = async (mobileNumber: string, otp: string) => {
  const res = await api.post("/subscribe/verify-otp", { mobileNumber, otp });
  return res.data;
};

export const subscribeForAlerts = async (data: SubscriptionData) => {
  const res = await api.post("/subscribe", data);
  return res.data;
};
