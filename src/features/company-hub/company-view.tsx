"use client";

import React, { useEffect, useState } from "react";
import { motion } from "framer-motion";
import { Building2, FileText, Info, Users } from "lucide-react";

import { useCompanies } from "@/api/company/company.query";
import { useMarketplaceRegistrations, useRegisterInMarketplace } from "@/api/marketplace/marketplace.query";

import { ApplyDialog, CompanyCard, CompanyFilters, CompanySkeleton, RegisterDialog } from "./components";
import { Button } from "@/components/ui/button";
import { Company } from "@/types/company";

import {
  Pagination,
  PaginationContent,
  PaginationItem,
  PaginationLink,
  PaginationNext,
  PaginationPrevious,
} from "@/components/ui/pagination";
import { getPaginationRange } from "@/utils/pagination";
import { useCurrentUser } from "@/api/auth/auth.query";
import { toast } from "sonner";
import { useSubmitApplication } from "@/api/application/application.query";
import { ApplicationFormValues } from "@/schema/validation/application";
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/components/ui/tooltip";


export function CompanyView() {
  const [searchTerm, setSearchTerm] = useState("");
  const [industryFilter, setIndustryFilter] = useState("all");
  const [sizeFilter, setSizeFilter] = useState("all");
  
  const [currentPage, setCurrentPage] = useState(1);
  const itemsPerPage = 9;
  
  const [isRegisterDialogOpen, setIsRegisterDialogOpen] = useState(false);
  const [isApplyDialogOpen, setIsApplyDialogOpen] = useState(false);
  const [selectedCompany, setSelectedCompany] = useState<Company | null>(null);
  
  const { data: companies = [], isLoading: companiesLoading, error: companiesError } = useCompanies();
  const { data: registeredCompanyIds = [], isLoading: registrationsLoading, error: registrationsError } =
    useMarketplaceRegistrations();
  const { data: user } = useCurrentUser();
  
  const registeredCompanies = new Set(registeredCompanyIds);
  
  const companiesWithReg = companies?.map(c => ({
    ...c,
    isRegistered: registeredCompanies.has(c.companyId),
  })) || [];
  
  const filtered = companiesWithReg.filter(c => {
    const lowerSearch = searchTerm.toLowerCase();
    return (
      (c.name.toLowerCase().includes(lowerSearch) ||
        c.industryType.toLowerCase().includes(lowerSearch) ||
        c.description.toLowerCase().includes(lowerSearch)) &&
      (industryFilter === "all" || c.industryType.toLowerCase() === industryFilter.toLowerCase()) &&
      (sizeFilter === "all" || c.size === sizeFilter)
    );
  }) || [];
  
  const totalPages = Math.ceil(filtered.length / itemsPerPage);
  const paginated = filtered.slice(
    (currentPage - 1) * itemsPerPage,
    currentPage * itemsPerPage,
  );
  
  
  useEffect(() => {
    setCurrentPage(1);
  }, [searchTerm, industryFilter, sizeFilter]);
  
  const handleRegister = (company: Company) => {
    setSelectedCompany(company);
    setIsRegisterDialogOpen(true);
  };
  const handleApply = (company: Company) => {
    setSelectedCompany(company);
    setIsApplyDialogOpen(true);
  };
  
  const { mutate: register, isPending } = useRegisterInMarketplace();
  
  const confirmRegistration = () => {
    if (!selectedCompany) return;
    
    register([selectedCompany.companyId], {
      onSuccess: () => {
        toast.success("Registered successfully", {
          description: "You have been registered with the selected companies.",
        });
        setSelectedCompany(null);
        setIsRegisterDialogOpen(false);
      },
    });
  };
  
  const { mutate: submitApplicationMutation, isPending: isSubmitApplicationPending } = useSubmitApplication();
  
  const handleSubmitApplication = (data: ApplicationFormValues) => {
    if (!selectedCompany) return;
    submitApplicationMutation(
      {
        companyId: selectedCompany.companyId,
        jobUrl: data.jobUrl,
        writeup: data.writeup,
        resume: data.resume,
      },
      {
        onSuccess: () => {
          setIsApplyDialogOpen(false);
          setSelectedCompany(null);
        },
      }
    );
  };
  
  const industryOptions = Array.from(new Set(companies?.map(c => c.industryType))).sort();
  const sizeOptions = Array.from(new Set(companies?.map(c => c.size))).sort();
  
  if (companiesLoading || registrationsLoading) {
    return (
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 p-6">
        {Array.from({ length: itemsPerPage }).map((_, i) => (
          <CompanySkeleton key={i} />
        ))}
      </div>
    );
  }
  
  if (companiesError || registrationsError) {
    return (
      <div className="p-6 flex items-center justify-center min-h-[400px]">
        <p className="text-red-600 dark:text-red-400 mb-2">Error loading data</p>
        <p className="text-slate-600 dark:text-slate-300">
          {companiesError?.message || registrationsError?.message || "Please try again later"}
        </p>
      </div>
    );
  }
  
  return (
    <div className="space-y-6 -mb-6">
      <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: 0.5 }}>
        <h1 className="text-3xl font-bold text-slate-900 dark:text-white">Company Hub</h1>
        <p className="text-slate-600 dark:text-slate-300 mt-1">
          Register with companies and apply for positions
        </p>
      </motion.div>
      
      <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }}
                  transition={{ duration: 0.5, delay: 0.1 }} className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="p-6 border rounded-lg flex justify-between items-center">
          <div>
            <p className="text-sm font-medium text-slate-600 dark:text-slate-300">
              Total Companies
            </p>
            <p className="text-2xl font-bold text-slate-900 dark:text-white mt-1">
              {companies?.length}
            </p>
          </div>
          <Building2 className="h-8 w-8 text-blue-600" />
        </div>
        <TooltipProvider>
          <div className="p-6 border rounded-lg flex justify-between items-center">
            <div>
              <div className="flex items-center gap-2">
                <p className="text-sm font-medium text-slate-600 dark:text-slate-300">
                  Application Quota
                </p>
                <Tooltip>
                  <TooltipTrigger asChild>
                    <Info className="w-5 h-5 text-blue-600 hover:text-blue-700 cursor-pointer" />
                  </TooltipTrigger>
                  <TooltipContent side="top">
                    Number of applications you can submit via referral.
                  </TooltipContent>
                </Tooltip>
              </div>
              <p className="text-2xl font-bold text-slate-900 dark:text-white mt-1">
                {user?.referralQuota || 0}
              </p>
            </div>
            <FileText className="h-8 w-8 text-green-600" />
          </div>
          
          <div className="p-6 border rounded-lg flex justify-between items-center">
            <div>
              <div className="flex items-center gap-2">
                <p className="text-sm font-medium text-slate-600 dark:text-slate-300">
                  Companies Registration Quota
                </p>
                <Tooltip>
                  <TooltipTrigger asChild>
                    <Info className="w-5 h-5 text-blue-600 hover:text-blue-700 cursor-pointer" />
                  </TooltipTrigger>
                  <TooltipContent side="top">
                    Number of companies you can register in the marketplace.
                  </TooltipContent>
                </Tooltip>
              </div>
              <p className="text-2xl font-bold text-slate-900 dark:text-white mt-1">
                {user?.marketplaceQuota || 0}
              </p>
            </div>
            <Users className="h-8 w-8 text-purple-600" />
          </div>
        </TooltipProvider>
      </motion.div>
      
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5, delay: 0.2 }}
        className="p-4 border rounded-lg z-30 bg-background shadow-md"
      >
        <CompanyFilters
          searchTerm={searchTerm}
          setSearchTerm={setSearchTerm}
          industryFilter={industryFilter}
          setIndustryFilter={setIndustryFilter}
          sizeFilter={sizeFilter}
          setSizeFilter={setSizeFilter}
          industryOptions={industryOptions}
          sizeOptions={sizeOptions}
        />
      </motion.div>
      
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {paginated.map((company, idx) => (
          <motion.div key={company.companyId} initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }}
                      transition={{ duration: 0.5, delay: idx * 0.1 }}>
            <CompanyCard company={company} onRegister={handleRegister} onApply={handleApply} disableApply={!user?.referralQuota} disableRegister={!user?.marketplaceQuota} />
          </motion.div>
        ))}
      </div>
      
      {filtered.length === 0 && (
        <div className="text-center py-12">
          <Building2 className="h-12 w-12 text-slate-400 mx-auto mb-4" />
          <p className="text-slate-600 dark:text-slate-300">No companies match your criteria.</p>
          <Button variant="default" className="mt-4" onClick={() => {
            setSearchTerm("");
            setIndustryFilter("all");
            setSizeFilter("all");
          }}>
            Reset Filters
          </Button>
        </div>
      )}
      
      {filtered.length > itemsPerPage && (
        <div className="sticky bottom-0 z-30 -mx-6 p-6 bg-background shadow-md rounded-t-2xl border-t py-4 mt-4">
          <Pagination className="justify-center">
            <PaginationContent>
              <PaginationItem>
                <PaginationPrevious
                  onClick={() => setCurrentPage((p) => Math.max(1, p - 1))}
                  aria-disabled={currentPage === 1}
                />
              </PaginationItem>
              
              {getPaginationRange(currentPage, totalPages).map((page, idx) =>
                typeof page === "string" ? (
                  <PaginationItem key={`ellipsis-${idx}`}>
                    <span className="px-2 text-muted-foreground select-none">...</span>
                  </PaginationItem>
                ) : (
                  <PaginationItem key={page}>
                    <PaginationLink
                      isActive={currentPage === page}
                      onClick={() => setCurrentPage(page)}
                    >
                      {page}
                    </PaginationLink>
                  </PaginationItem>
                ),
              )}
              
              <PaginationItem>
                <PaginationNext
                  onClick={() => setCurrentPage((p) => Math.min(totalPages, p + 1))}
                  aria-disabled={currentPage === totalPages}
                />
              </PaginationItem>
            </PaginationContent>
          </Pagination>
        </div>
      )}
      
      <RegisterDialog
        company={selectedCompany}
        open={isRegisterDialogOpen}
        onOpenChange={setIsRegisterDialogOpen}
        onConfirm={confirmRegistration}
        isLoading={isPending}
      />
      <ApplyDialog
        company={selectedCompany}
        open={isApplyDialogOpen}
        onOpenChange={setIsApplyDialogOpen}
        onSubmit={handleSubmitApplication}
        isLoading={isSubmitApplicationPending}
        resumeURL={user?.resumeUrl}
      />
    </div>
  );
}
