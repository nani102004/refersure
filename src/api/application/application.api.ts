import axios from "@/lib/axios";
import { CandidateApplication } from "@/types/candidate-application";

export interface SubmitApplicationPayload {
  companyId: string;
  jobLink: string;
  writeUp?: string;
  resumeFileKey?: string | null;
}

export const submitJobApplication = async (data: SubmitApplicationPayload): Promise<void> => {
  await axios.post("/application/create", data);
};

export const fetchCandidateApplications = async (candidateId: string) => {
  const res = await axios.get<CandidateApplication[]>(`/candidate/${candidateId}/applications`);
  return res.data;
};

export const withdrawApplication = async (applicationId: string) => {
  await axios.patch(`/application/${applicationId}/status`, { status: "WITHDRAWN" });
};