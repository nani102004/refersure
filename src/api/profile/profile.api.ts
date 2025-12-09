import axios from "@/lib/axios";
import { UpdateProfileRequest, UpdateProfileResponse } from "@/types/user";


export const updateUserProfile = async (userId: string, data: UpdateProfileRequest): Promise<UpdateProfileResponse> => {
  const response = await axios.put(`/userprofile/update/${userId}`, data)
  return response.data
}

export const updateCandidateProfile = async (userId: string, data: UpdateProfileRequest): Promise<UpdateProfileResponse> => {
  const response = await axios.put(`/candidate/${userId}`, data);
  return response.data;
};