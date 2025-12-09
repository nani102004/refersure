import axios from "@/lib/axios";
import { MarketplaceListing } from "@/types/marketplace";

export const fetchMarketplaceRegistrations = async (): Promise<Array<string> | null> => {
  const res = await axios.get<Array<string> | null>("/marketplace");
  return res.data;
};

export const registerInMarketplace = async (companyIdList: string[]): Promise<void> => {
  await axios.post("/marketplace/enroll", {
    companyIdList,
  });
};

export const fetchMarketplaceListings = async (): Promise<MarketplaceListing[]> => {
  const res = await axios.get<MarketplaceListing[]>("/marketplace/listings");
  return res.data;
};

export const createApplicationFromMarketplace = async (marketplaceListingId: string): Promise<void> => {
  await axios.post("/marketplace/application/create", {
    marketplaceListingId,
  });
};