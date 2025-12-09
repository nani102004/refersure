export interface Company {
  companyId: string;
  name: string;
  logoUrl: string;
  careerPageUrl: string;
  description: string;
  benefits: string[];
  industryType: string;
  size: string;
  isRegistered?: boolean;
}
