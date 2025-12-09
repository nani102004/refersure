import axios from "@/lib/axios";

export interface Resume {
  resumeId: string
  resumeFileKey: string
  userId: string
  parsedData?: Record<string, unknown>
  resumeFeedback?: string[]
}

export const getResume = async (resumeId: string): Promise<Resume> => {
  const response = await axios.get(`/internal/resume/${resumeId}`);
  return response.data;
}