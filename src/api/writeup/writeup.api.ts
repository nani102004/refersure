import axios from "@/lib/axios";

export const generateWriteup = async (companyId: string): Promise<string> => {
    const res = await axios.post<string>(`/candidate/generate-writeup/${companyId}`);
  return res.data;
};