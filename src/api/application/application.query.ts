import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { getPresignedUploadUrl, uploadFileToS3 } from "@/api/file/file.api";
import { submitJobApplication, fetchCandidateApplications, withdrawApplication } from "@/api/application/application.api";
import { toast } from "sonner";

interface SubmitApplicationArgs {
  companyId: string;
  jobUrl: string;
  writeup?: string;
  resume?: File | null;
}

export const useSubmitApplication = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: async ({ companyId, jobUrl, writeup, resume }: SubmitApplicationArgs) => {
      let resumeFileKey: string | null = null;
      
      if (resume) {
        const { file, url } = await getPresignedUploadUrl(resume.name);
        await uploadFileToS3(url, resume);
        resumeFileKey = file;
      }
      
      await submitJobApplication({
        companyId,
        jobLink: jobUrl,
        writeUp: writeup,
        resumeFileKey,
      });
    },
    
    onSuccess: async () => {
      await queryClient.invalidateQueries({queryKey: ["user"]})
      toast.success("Application submitted!");
    },
    
    onError: () => {
      toast.error("Submission failed", {
        description: "Please try again later.",
      });
    },
  });
};

export const useCandidateApplications = (candidateId: string) =>
  useQuery({
    queryKey: ["candidate-applications", candidateId],
    queryFn: () => fetchCandidateApplications(candidateId),
    enabled: !!candidateId,
  });

  export const useWithdrawApplication = () => {
    const queryClient = useQueryClient();
    return useMutation({
      mutationFn: withdrawApplication,
      onSuccess: (_data, applicationId, _context) => {
        queryClient.invalidateQueries({ queryKey: ["candidate-applications"] });
      },
    });
  };