import axios from "@/lib/axios";
import { User } from "@/types/user";

export const loginWithOAuthProvider = (
  provider: "google" | "linkedin",
  role?: string,
): void => {
  const url = new URL(`auth/login/${provider}`, process.env.NEXT_PUBLIC_API_URL);
  if (role) {
    url.searchParams.append("role", role);
  }
  
  window.location.href = url.toString();
};

export const logoutAPI = async (): Promise<void> => {
  await axios.get("/auth/handle/logout");
};

export const refreshToken = async (): Promise<void> => {
  await axios.get("/auth/handle/refresh");
};

export const fetchCurrentUser = async (): Promise<User | null> => {
  const res = await axios.get<User | null>("/userprofile");
  return res.data;
};