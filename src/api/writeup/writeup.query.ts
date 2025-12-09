import { useMutation } from "@tanstack/react-query";
import { generateWriteup } from "@/api/writeup/writeup.api";

export const useGenerateWriteup = () => {
  return useMutation({
    mutationFn: (companyId: string) => generateWriteup(companyId),
  });
};
