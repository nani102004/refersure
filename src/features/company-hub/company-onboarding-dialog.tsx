"use client";

import React, { useEffect, useState } from "react";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { useMarketplaceRegistrations, useRegisterInMarketplace } from "@/api/marketplace/marketplace.query";
import { useCompanies } from "@/api/company/company.query";
import { useCurrentUser } from "@/api/auth/auth.query";
import { toast } from "sonner";
import { Skeleton } from "@/components/ui/skeleton";
import Image from "next/image";

interface Props {
  open: boolean;
  onOpenChange: (val: boolean) => void;
  onComplete: () => void;
}

export function CompanyOnboardingDialog({
                                          open,
                                          onOpenChange,
                                          onComplete,
                                        }: Props) {
  const { data: companies = [], isLoading: isCompaniesLoading } = useCompanies();
  const {
    data: registeredCompanyIds = [],
    isLoading: isRegisteredLoading,
  } = useMarketplaceRegistrations();
  const { data: user, isLoading: isUserLoading } = useCurrentUser();
  
  const [search, setSearch] = useState("");
  const [selectedIds, setSelectedIds] = useState<string[]>([]);
  
  const isLoading = isCompaniesLoading || isRegisteredLoading || isUserLoading;
  const marketplaceQuota = user?.marketplaceQuota ?? 0;
  
  const registeredSet = new Set(registeredCompanyIds);
  const unregisteredCompanies = companies.filter(
    (c) => !registeredSet.has(c.companyId),
  );
  
  const filteredCompanies = unregisteredCompanies.filter((c) => {
    const lower = search.toLowerCase();
    return (
      c.name.toLowerCase().includes(lower) ||
      c.industryType.toLowerCase().includes(lower) ||
      c.size.toLowerCase().includes(lower)
    );
  });
  
  const toggleSelect = (id: string) => {
    setSelectedIds((prev) => {
      if (prev.includes(id)) return prev.filter((i) => i !== id);
      if (prev.length >= marketplaceQuota) return prev;
      return [...prev, id];
    });
  };
  
  const { mutate: register, isPending } = useRegisterInMarketplace();
  
  const handleSubmit = () => {
    if (selectedIds.length === 0) {
      onComplete();
      return;
    }
    
    register(selectedIds, {
      onSuccess: () => {
        toast.success("Successfully registered with selected companies.");
        onComplete();
      },
      onError: () => {
        toast.error("Registration failed. Please try again.");
      },
    });
  };
  
  useEffect(() => {
    if (!open) {
      setSelectedIds([]);
      setSearch("");
    }
  }, [open]);
  
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent onInteractOutside={(e) => {
        e.preventDefault();
      }}
                     onEscapeKeyDown={(e) => e.preventDefault()} className="max-w-4xl">
        <DialogHeader>
          <div className="flex items-center gap-2">
            <DialogTitle className="text-purple-700 dark:text-purple-400">
              Choose Companies to Register
            </DialogTitle>
          </div>
          <DialogDescription className="font-medium">
            Registering lets companies view your profile and reach out if they think you&#39;re a good fit for referral
            opportunities.
          </DialogDescription>
        </DialogHeader>
        
        <div className="mt-2">
          <Input
            placeholder="Search companies by name, industry, or size..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="mb-2"
          />
          <p className="text-sm text-muted-foreground">
            You can select up to <strong>{marketplaceQuota}</strong> companies.
          </p>
        </div>
        
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 max-h-[400px] overflow-y-auto">
          {isLoading
            ? Array.from({ length: 4 }).map((_, idx) => (
              <div key={idx} className="border p-4 rounded-md space-y-2">
                <Skeleton className="h-4 w-3/4" />
                <Skeleton className="h-4 w-1/2" />
                <Skeleton className="h-3 w-full" />
              </div>
            ))
            : [...filteredCompanies].sort((a, b) => {
              const aSelected = selectedIds.includes(a.companyId);
              const bSelected = selectedIds.includes(b.companyId);
              if (aSelected === bSelected) return 0;
              return aSelected ? -1 : 1;
            }).map((company) => {
              const isSelected = selectedIds.includes(company.companyId);
              return (
                <div
                  key={company.companyId}
                  onClick={() => toggleSelect(company.companyId)}
                  className={`flex gap-4 items-start cursor-pointer border p-4 rounded-md transition-all
                    ${
                    isSelected
                      ? "border-purple-600 bg-purple-50 dark:bg-purple-900/30 shadow-md"
                      : "border-muted hover:border-purple-400"
                  }`}
                >
                  <Image
                    src={company.logoUrl || "/fallback-logo.png"}
                    alt={company.name}
                    width={40}
                    height={40}
                    className="rounded-md object-contain bg-white dark:bg-slate-800 p-1"
                  />
                  <div>
                    <p
                      className={`font-semibold ${
                        isSelected
                          ? "text-purple-700 dark:text-purple-300"
                          : "text-slate-900 dark:text-white"
                      }`}
                    >
                      {company.name}
                    </p>
                    <p className="text-sm text-muted-foreground line-clamp-2">
                      {company.description}
                    </p>
                  </div>
                </div>
              );
            })}
        </div>
        
        {!isLoading && filteredCompanies.length === 0 && (
          <div className="text-center text-muted-foreground text-sm py-6">
            <p>No companies match your search.</p>
            {search && (
              <Button
                size="sm"
                variant="outline"
                onClick={() => setSearch("")}
                className="mt-2"
              >
                Reset Search
              </Button>
            )}
          </div>
        )}
        
        <DialogFooter className="mt-4">
          <Button type="button" variant="outline" onClick={onComplete}>
            Skip for Now
          </Button>
          <Button
            onClick={handleSubmit}
            disabled={isPending || selectedIds.length === 0}
          >
            Register & Continue
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
