import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  createApplicationFromMarketplace,
  fetchMarketplaceListings,
  fetchMarketplaceRegistrations,
  registerInMarketplace,
} from "@/api/marketplace/marketplace.api";
import { User } from "@/types/user";
import { toast } from "sonner";
import { useRouter } from "next/navigation";


export const useMarketplaceRegistrations = () =>
  useQuery({
    queryKey: ["marketplace"],
    queryFn: fetchMarketplaceRegistrations,
  });

export const useRegisterInMarketplace = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: registerInMarketplace,
    
    onMutate: async (newCompanyIds: string[]) => {
      await queryClient.cancelQueries({ queryKey: ["marketplace"] });
      const previousMarketplace = queryClient.getQueryData<string[]>(["marketplace"]);
      queryClient.setQueryData<string[]>(["marketplace"], (old) => {
        const current = old ?? [];
        return Array.from(new Set([...current, ...newCompanyIds]));
      });
      
      const previousUser = queryClient.getQueryData<User>(["user"]);
      if (previousUser && previousUser.marketplaceQuota !== undefined) {
        queryClient.setQueryData<User>(["user"], {
          ...previousUser,
          marketplaceQuota: Math.max(0, previousUser.marketplaceQuota - newCompanyIds.length),
        });
      }
      
      return { previousMarketplace, previousUser };
    },
    onError: (_err, _newCompanyIds, context) => {
      if (context?.previousMarketplace) {
        queryClient.setQueryData(["marketplace"], context.previousMarketplace);
      }
      
      if (context?.previousUser) {
        queryClient.setQueryData(["user"], context.previousUser);
      }
      
      console.log(_err);
      
      toast.error("Registration failed", {
        description: "Something went wrong while registering. Please try again.",
      });
    },
    
    onSettled: async () => {
      await queryClient.invalidateQueries({ queryKey: ["marketplace"] });
      await queryClient.invalidateQueries({ queryKey: ["user"] });
    },
  });
};

export const useMarketplaceListings = () =>
  useQuery({
    queryKey: ["marketplace-listings"],
    queryFn: fetchMarketplaceListings,
  });

export const useCreateApplicationFromMarketplace = () => {
  const queryClient = useQueryClient();
  const router = useRouter();
  return useMutation({
    mutationFn: createApplicationFromMarketplace,
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["referrer-applications"] });
      await queryClient.invalidateQueries({ queryKey: ["marketplace-listings"] });
      toast.success("Application created successfully! You can now view and manage it from your dashboard.");
      router.push("/referrer/applications");
    },
    onError: () => {
      toast.error("Failed to create application.");
    },
  });
};