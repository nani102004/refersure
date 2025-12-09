import { useMutation, useQueryClient } from "@tanstack/react-query";
import { updateCandidateProfile, updateUserProfile } from "./profile.api";
import { getPresignedUploadUrl, uploadFileToS3 } from "../file/file.api";
import { UpdateProfileRequest, UpdateProfileResponse } from "@/types/user";

export const useUpdateProfile = () => {
  const queryClient = useQueryClient()
  
  return useMutation<UpdateProfileResponse, Error, {
    userId: string
    data: UpdateProfileRequest
    resumeFile?: File
  }>({
    mutationFn: async ({ userId, data }) => {
      return await updateUserProfile(userId, {
        ...data,
      })
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["user"] });
    }
  })
}

export const useUpdateCandidateProfile = () => {
  const queryClient = useQueryClient();
  
  return useMutation<UpdateProfileResponse, Error, {
    userId: string
    data: UpdateProfileRequest
    resumeFile?: File
  }>({
    mutationFn: async ({ userId, data, resumeFile }) => {
      let resumeFileKey: string | undefined;
      
      if (resumeFile) {
        const { file, url } = await getPresignedUploadUrl(resumeFile.name);
        await uploadFileToS3(url, resumeFile);
        resumeFileKey = file;
      }
      
      return await updateCandidateProfile(userId, {
        ...data,
        resumeFileKey,
      });
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["user"] });
    },
  });
};
