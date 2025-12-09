import axios from "@/lib/axios";
import { ReferrerOnboardingMetadata } from "@/types/metadata";

export const sendEmailOtp = async (data: { emailId: string; company: string }) => {
  await axios.post("/register/verify/generate-otp", data);
};

export const verifyWorkEmail = async (data: {
  emailId: string;
  companyId: string;
  otpCode: string;
}) => {
  await axios.post("/register/verify/work-email", data);
};

export const registerCandidate = async (data: {
  name: string;
  resumeFileKey: string;
  linkedInUrl?: string;
  phoneNumber: string;
}) => {
  await axios.post("/register/candidate", data);
  await axios.get("/auth/handle/refresh");
};

export const registerReferrer = async (data: {
  name: string;
  companyId: string;
  workEmailId: string;
  countryCode: string;
  discipline: string;
  phoneNumber?: string;
  applicationsPerWeek: number;
}) => {
  await axios.post("/register/referrer", data);
  await axios.get("/auth/handle/refresh");
};

export const sendPhoneOtp = async (data: { phoneNumber: string; userType: string }) => {
  await axios.post("/register/verify/phone/generate-otp", data);
};

export const verifyPhoneOtp = async (data: { phoneNumber: string; otpCode: string }) => {
  await axios.post("/register/verify/phone", data);
};

export const getReferrerMetadata = async (): Promise<ReferrerOnboardingMetadata> => {
  const response = await axios.get("/register/referrer/metadata");
  return response.data;
};

