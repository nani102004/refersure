import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  getReferrerMetadata,
  registerCandidate,
  registerReferrer,
  sendEmailOtp,
  sendPhoneOtp,
  verifyPhoneOtp,
  verifyWorkEmail,
} from "@/api/registration/registration.api";
import { toast } from "sonner";
import { getPresignedUploadUrl, uploadFileToS3 } from "@/api/file/file.api";
import { getErrorMessage } from "@/utils/get-error-message";

export const useSendEmailOtp = () =>
  useMutation({
    mutationFn: sendEmailOtp,
    onSuccess: () => toast.success("OTP sent to your email."),
    onError: (error) =>
      toast.error(getErrorMessage(error, "Failed to send email OTP.")),
  });

export const useVerifyWorkEmail = () =>
  useMutation({
    mutationFn: verifyWorkEmail,
    onSuccess: () => toast.success("Email verified successfully."),
    onError: (error) =>
      toast.error(getErrorMessage(error, "Invalid OTP or email verification failed.")),
  });

export const useSendPhoneOtp = () =>
  useMutation({
    mutationFn: sendPhoneOtp,
    onSuccess: () => toast.success("OTP sent to your phone."),
    onError: (error) =>
      toast.error(getErrorMessage(error, "Failed to send phone OTP.")),
  });

export const useVerifyPhoneOtp = () =>
  useMutation({
    mutationFn: verifyPhoneOtp,
    onSuccess: () => toast.success("Phone verified successfully."),
    onError: (error) =>
      toast.error(getErrorMessage(error, "Invalid phone OTP.")),
  });

interface RegisterCandidateArgs {
  name: string;
  linkedInUrl?: string;
  phoneNumber: string;
  resume: File;
}

export const useRegisterCandidate = () => {
  const queryClient = useQueryClient();
  
  return useMutation({
    mutationFn: async ({ name, linkedInUrl, phoneNumber, resume }: RegisterCandidateArgs) => {
      const { file, url } = await getPresignedUploadUrl(resume.name);
      await uploadFileToS3(url, resume);
      
      await registerCandidate({
        name,
        resumeFileKey: file,
        linkedInUrl,
        phoneNumber,
      });
    },
    
    onSuccess: async () => {
      toast.success("Candidate registered successfully.");
      sessionStorage.setItem("onboarding", "true");
      await queryClient.invalidateQueries({ queryKey: ["user"] });
    },
    
    onError: (error) =>
      toast.error(getErrorMessage(error, "Candidate registration failed.")),
  });
};


export const useRegisterReferrer = () => {
  const queryClient = useQueryClient();
  
  return useMutation({
    mutationFn: registerReferrer,
    
    onSuccess: async () => {
      toast.success("Referrer registered successfully.");
      await queryClient.invalidateQueries({ queryKey: ["user"] });
    },
    
    onError: (error) =>
      toast.error(getErrorMessage(error, "Referrer registration failed.")),
  });
};

export const useReferrerMetadata = () => {
  return useQuery({
    queryKey: ["referrer", "metadata"],
    queryFn: getReferrerMetadata,
    staleTime: Infinity,
  });
};
