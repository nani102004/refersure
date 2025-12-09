import { TabsContent } from "@/components/ui/tabs"
import { ApplicationTable } from "./application-table"
import { ApplicationPagination } from "./application-pagination"
import type { CandidateApplication } from "@/types/candidate-application"
import { EmptyState } from "./empty-state"
import { Card, CardContent } from "@/components/ui/card";

interface ApplicationTabContentProps {
  tabValue: string
  applications: CandidateApplication[]
  currentPage: number
  totalPages: number
  pageSize: number
  totalItems: number
  onPageChange: (page: number) => void
  onWithdraw: (application: CandidateApplication) => void
  canWithdraw: (status: string) => boolean
  getStatusBadgeColor: (status: string) => string
  getDisplayStatus: (status: string) => string
}

export function ApplicationTabContent({
  tabValue,
  applications,
  currentPage,
  totalPages,
  pageSize,
  totalItems,
  onPageChange,
  onWithdraw,
  canWithdraw,
  getStatusBadgeColor,
  getDisplayStatus
}: ApplicationTabContentProps) {
  return (
    <Card className="mt-6">
      <CardContent>
        <TabsContent value={tabValue} className="mt-0">
          {applications.length === 0 ? (
            <EmptyState tab={tabValue} />
          ) : (
            <>
              <ApplicationTable
                applications={applications}
                onWithdraw={onWithdraw}
                canWithdraw={canWithdraw}
                getStatusBadgeColor={getStatusBadgeColor}
                getDisplayStatus={getDisplayStatus}
              />
              <ApplicationPagination
                currentPage={currentPage}
                totalPages={totalPages}
                pageSize={pageSize}
                totalItems={totalItems}
                onPageChange={onPageChange}
              />
            </>
          )}
        </TabsContent>
      </CardContent>
    </Card>
  )
}