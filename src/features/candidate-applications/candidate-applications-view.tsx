"use client";

import { useEffect, useState } from "react";
import type { CandidateApplication, WithdrawDialogState } from "@/types/candidate-application";
import { useQuery } from "@tanstack/react-query";
import { fetchCompanies } from "@/api/company/company.api";
import { Company } from "@/types/company";
import { TooltipProvider } from "@/components/ui/tooltip";
import { toast } from "sonner";
import { useCurrentUser } from "@/api/auth/auth.query";
import { useCandidateApplications, useWithdrawApplication } from "@/api/application/application.query";

import { PageHeader } from "./components/page-header";
import { SearchBar } from "./components/search-bar";
import { ApplicationTabs } from "./components/application-tabs";
import { WithdrawDialog } from "./components/withdraw-dialog";

export function CandidateApplicationsPageView() {
  const { data: user } = useCurrentUser()
  const { data: companies = []} = useQuery({
    queryKey: ["companies"],
    queryFn: fetchCompanies,
  })
  const candidateId = user?.userId
  const [currentPage, setCurrentPage] = useState(1)
  const pageSize = 10
  const [searchTerm, setSearchTerm] = useState("")
  const [activeTab, setActiveTab] = useState("active")
  const [withdrawDialog, setWithdrawDialog] = useState<WithdrawDialogState>({
    open: false,
    application: null,
  })
  const [isWithdrawing, setIsWithdrawing] = useState(false)

  const companyMap: Record<string, Company> = {}
  companies?.forEach((company) => {
    if (company.companyId) {
      companyMap[company.companyId] = company
    }
  })

  const {
    data: initapplications = [],
  } = useCandidateApplications(candidateId ?? "")

  const withdrawMutation = useWithdrawApplication()

  // Transform applications with company data
  const applications: CandidateApplication[] = initapplications.map((app) => {
    const companyId = app.companyId?.trim()
    console.log("app.companyId:", app.companyId, "companyMap keys:", Object.keys(companyMap))
    const company = (companyId && companyMap[companyId]) ? companyMap[companyId] : { name: "Unknown", logoUrl: "" }
    return {
      ...app,
      company: {
        name: company.name,
        logoUrl: company.logoUrl,
      },
    }
  })

  const getFilteredApplications = (
    applications: CandidateApplication[],
    tab: string,
    searchTerm: string,
    page: number,
    pageSize: number
  ) => {
    const filtered = applications.filter((app) => {
      const matchesSearch = app.company.name.toLowerCase().includes(searchTerm.toLowerCase());
  
      switch (tab) {
        case "active":
          return matchesSearch && ["ASSIGNED", "MATCHING"].includes(app.status);
        case "inactive":
          return matchesSearch && ["INACTIVE", "UNFIT", "JOB_EXPIRED", "WITHDRAWN"].includes(app.status);
        case "completed":
          return matchesSearch && app.status === "COMPLETED";
        default:
          return matchesSearch;
      }
    });
  
    const total = filtered.length;
    const start = (page - 1) * pageSize;
    const end = start + pageSize;
    const paginated = filtered.slice(start, end);
  
    return { paginated, total };
  };
  
  const { paginated: paginatedActive, total: totalActive } = getFilteredApplications(
    applications, "active", searchTerm, currentPage, pageSize
  )
  const { paginated: paginatedInactive, total: totalInactive } = getFilteredApplications(
    applications, "inactive", searchTerm, currentPage, pageSize
  )
  const { paginated: paginatedCompleted, total: totalCompleted } = getFilteredApplications(
    applications, "completed", searchTerm, currentPage, pageSize
  )

  // Calculate total pages
  const totalPages =
    activeTab === "active"
      ? Math.ceil(totalActive / pageSize)
      : activeTab === "inactive"
      ? Math.ceil(totalInactive / pageSize)
      : Math.ceil(totalCompleted / pageSize)

  // Reset page when tab or search changes
  useEffect(() => {
    setCurrentPage(1)
  }, [activeTab, searchTerm])

  // Handlers
  const handleWithdraw = (application: CandidateApplication) => {
    setWithdrawDialog({ open: true, application })
  }

  const handleCloseDialog = () => {
    setWithdrawDialog({ open: false, application: null })
  }

  const confirmWithdraw = async () => {
    if (withdrawDialog.application) {
      setIsWithdrawing(true)
      withdrawMutation.mutate(
        String(withdrawDialog.application.applicationId),
        {
          onSuccess: () => {
            toast.success(`Your referral application to ${withdrawDialog.application?.company.name} has been withdrawn.`)
            setWithdrawDialog({ open: false, application: null })
            setIsWithdrawing(false)
          },
          onError: (error: any) => {
            toast.error(
              error?.response?.data?.message ||
              "Failed to withdraw application. Please try again."
            )
            setIsWithdrawing(false)
          },
        }
      )
    }
  }

  const handlePageChange = (page: number) => {
    setCurrentPage(page)
  }

  const handleSearchChange = (value: string) => {
    setSearchTerm(value)
  }

  const handleTabChange = (tab: string) => {
    setActiveTab(tab)
  }

  const getDisplayStatus = (status: string) => {
  const statusMap: Record<string, string> = {
    "UNFIT": "REJECTED",
    "ASSIGNED": "ASSIGNED",
    "MATCHING": "MATCHING",
    "JOB_EXPIRED": "JOB EXPIRED",
    "WITHDRAWN": "WITHDRAWN",
    "COMPLETED": "COMPLETED",
    "INACTIVE": "INACTIVE"
  };
  return statusMap[status] || status;
};

const getStatusBadgeColor = (status: string) => {
  switch (status) {
    case "ASSIGNED":
    case "MATCHING":
      return "bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-300"
    case "UNFIT":
      return "bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-300"
    case "JOB EXPIRED":
      return "bg-orange-100 text-orange-800 dark:bg-orange-900 dark:text-orange-300"
    case "WITHDRAWN":
      return "bg-gray-100 text-gray-800 dark:bg-gray-900 dark:text-gray-300"
    case "COMPLETED":
      return "bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-300"
    case "INACTIVE":
      return "bg-yellow-100 text-yellow-800 dark:bg-yellow-900 dark:text-yellow-300"
    default:
      return "bg-gray-100 text-gray-800 dark:bg-gray-900 dark:text-gray-300"
  }
}

const canWithdraw = (status: string) => {
  return ["ASSIGNED", "MATCHING"].includes(status)
}

  return (
    <TooltipProvider>
      <div className="space-y-6">
        <PageHeader />
        
        <SearchBar 
          searchTerm={searchTerm} 
          onSearchChange={handleSearchChange} 
        />
        
        <ApplicationTabs
          activeTab={activeTab}
          onTabChange={handleTabChange}
          paginatedActive={paginatedActive}
          paginatedInactive={paginatedInactive}
          paginatedCompleted={paginatedCompleted}
          totalActive={totalActive}
          totalInactive={totalInactive}
          totalCompleted={totalCompleted}
          currentPage={currentPage}
          totalPages={totalPages}
          pageSize={pageSize}
          onPageChange={handlePageChange}
          onWithdraw={handleWithdraw}
          canWithdraw={canWithdraw}
          getStatusBadgeColor={getStatusBadgeColor}
          getDisplayStatus={getDisplayStatus}
        />

        <WithdrawDialog
          withdrawDialog={withdrawDialog}
          onClose={handleCloseDialog}
          onConfirm={confirmWithdraw}
          isWithdrawing={isWithdrawing}
        />
      </div>
    </TooltipProvider>
  )
}