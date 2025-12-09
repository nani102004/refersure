import { useQuery } from "@tanstack/react-query";
import { fetchCompanies } from "@/api/company/company.api";

export const useCompanies = () =>
  useQuery({
    queryKey: ["companies"],
    queryFn: fetchCompanies,
    staleTime: Infinity,
  });
