import { useMutation, useQuery } from "@tanstack/react-query";
import { fetchCurrentUser, loginWithOAuthProvider, logoutAPI } from "./auth.api";

export const useCurrentUser = () =>
  useQuery({
    queryKey: ["user"],
    queryFn: fetchCurrentUser,
  });

export const useLoginWithGoogle = () => {
  return useMutation({
    mutationFn: () =>
      new Promise<void>((resolve) => {
        loginWithOAuthProvider("google");
        resolve();
      }),
  });
};

export const useLoginWithLinkedIn = () => {
  return useMutation({
    mutationFn: () =>
      new Promise<void>((resolve) => {
        loginWithOAuthProvider("linkedin");
        resolve();
      }),
  });
};

export const useLogout = () =>
  useMutation({
    mutationFn: logoutAPI,
  });
