import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { ApplicationTabContent } from "./application-tab";
import { CheckCircle, Clock, XCircle } from "lucide-react";
import { motion, AnimatePresence } from "framer-motion";
import type { CandidateApplication } from "@/types/candidate-application";

interface ApplicationTabsProps {
  activeTab: string
  onTabChange: (tab: string) => void
  paginatedActive: CandidateApplication[]
  paginatedInactive: CandidateApplication[]
  paginatedCompleted: CandidateApplication[]
  totalActive: number
  totalInactive: number
  totalCompleted: number
  currentPage: number
  totalPages: number
  pageSize: number
  onPageChange: (page: number) => void
  onWithdraw: (application: CandidateApplication) => void
  canWithdraw: (status: string) => boolean
  getStatusBadgeColor: (status: string) => string
  getDisplayStatus: (status: string) => string
}

export function ApplicationTabs({
  activeTab,
  onTabChange,
  paginatedActive,
  paginatedInactive,
  paginatedCompleted,
  totalActive,
  totalInactive,
  totalCompleted,
  currentPage,
  totalPages,
  pageSize,
  onPageChange,
  onWithdraw,
  canWithdraw,
  getStatusBadgeColor,
  getDisplayStatus
}: ApplicationTabsProps) {
  return (
    <Tabs value={activeTab} onValueChange={onTabChange} className="w-full">
      <TabsList className="grid w-full grid-cols-3">
        <TabsTrigger value="active" className="flex shrink-0 items-center gap-2">
          <Clock className="h-4 w-4" />
          Active ({totalActive})
        </TabsTrigger>
        <TabsTrigger value="inactive" className="flex shrink-0 items-center gap-2">
          <XCircle className="h-4 w-4" />
          Inactive ({totalInactive})
        </TabsTrigger>
        <TabsTrigger value="completed" className="flex shrink-0 items-center gap-2">
          <CheckCircle className="h-4 w-4" />
          Completed ({totalCompleted})
        </TabsTrigger>
      </TabsList>

      <AnimatePresence mode="wait">
        {activeTab === "active" && (
          <motion.div
            key="active"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: 10 }}
            transition={{ duration: 0.3, ease: "easeInOut" }}
          >
            <ApplicationTabContent
              tabValue="active"
              applications={paginatedActive}
              currentPage={currentPage}
              totalPages={totalPages}
              pageSize={pageSize}
              totalItems={totalActive}
              onPageChange={onPageChange}
              onWithdraw={onWithdraw}
              canWithdraw={canWithdraw}
              getStatusBadgeColor={getStatusBadgeColor}
              getDisplayStatus={getDisplayStatus}
            />
          </motion.div>
        )}

        {activeTab === "inactive" && (
          <motion.div
            key="inactive"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: 10 }}
            transition={{ duration: 0.3, ease: "easeInOut" }}
          >
            <ApplicationTabContent
              tabValue="inactive"
              applications={paginatedInactive}
              currentPage={currentPage}
              totalPages={totalPages}
              pageSize={pageSize}
              totalItems={totalInactive}
              onPageChange={onPageChange}
              onWithdraw={onWithdraw}
              canWithdraw={canWithdraw}
              getStatusBadgeColor={getStatusBadgeColor}
              getDisplayStatus={getDisplayStatus}
            />
          </motion.div>
        )}

        {activeTab === "completed" && (
          <motion.div
            key="completed"
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: 10 }}
            transition={{ duration: 0.3, ease: "easeInOut" }}
          >
            <ApplicationTabContent
              tabValue="completed"
              applications={paginatedCompleted}
              currentPage={currentPage}
              totalPages={totalPages}
              pageSize={pageSize}
              totalItems={totalCompleted}
              onPageChange={onPageChange}
              onWithdraw={onWithdraw}
              canWithdraw={canWithdraw}
              getStatusBadgeColor={getStatusBadgeColor}
              getDisplayStatus={getDisplayStatus}
            />
          </motion.div>
        )}
      </AnimatePresence>
    </Tabs>
  )
}