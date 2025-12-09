import { Discipline } from "./user";

export interface MarketplaceListing {
  marketplaceListingId: string;
  companyId: string;
  status: string;
  resumeId: string | null;
  writeUp: string | null;
  name: string;
  emailId: string;
  phoneNumber: string;
  discipline: Discipline | null;
  linkedInUrl: string | null;
  totalYearsOfExperience: number | null;
  companies: string[];
  institutes: string[];
  skills: string[];
  resumeScore : number|60;
}