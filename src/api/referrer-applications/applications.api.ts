import axios from "@/lib/axios"
import { Application, ApplicationStatus } from "@/types/applications"

export const getReferrerApplications = async (referrerId: string): Promise<Application[]> => {
  const response = await axios.get(`/referrer/${referrerId}/applications`)
  return response.data
}

export const updateApplicationStatus = async (
  applicationId: string,
  status: ApplicationStatus
): Promise<void> => {
  await axios.patch(`/application/${applicationId}/status`, { status })
}

export const getResumeUrl = async (filename: string): Promise<string> => {
  const response = await axios.get(`/file/${filename}`)
  return response.data
}