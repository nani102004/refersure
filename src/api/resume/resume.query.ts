import { useQuery } from "@tanstack/react-query";
import { getResume } from "./resume.api";

export const useResume = (resumeId?: string) => {
  return useQuery({
    queryKey: ["resume", resumeId],
    queryFn: () => getResume(resumeId!),
    enabled: !!resumeId
  })
}