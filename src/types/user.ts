export type UserRole = "CANDIDATE" | "REFERRER";
export type Discipline = string;
export type CountryCode = string;

export interface User {
  userId: string;
  emailId: string;
  name: string;
  discipline?: Discipline;
  countryCode?: CountryCode;
  userRoles: UserRole[];
  phoneNumber?: string;
  companyId?: string;
  workEmailId?: string;
  workEmailVerified?: boolean;
  linkedInUrl?: string;
  resumeId?: string;
  resumeUrl?: string;
  marketplaceQuota?: number;
  writeUp?: string;
  lastLoginAt?: string;
  referralQuota?: number
  boostQuota?: number
  maxRequestsPerWeek?: number;
}

export interface UpdateProfileResponse {
  resumeId: string
  name: string
  emailId: string
  phoneNumber?: string
}

export interface UpdateProfileRequest {
  name: string
  resumeFileKey?: string
  maxRequestsPerWeek?: number;
}