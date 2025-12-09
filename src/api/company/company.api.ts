import { Company } from "@/types/company";
import axios from "@/lib/axios";

export const fetchCompanies = async (): Promise<Company[] | null> => {
  const res = await axios.get<Company[] | null>("/companies");
  return res.data;
};