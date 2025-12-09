import { formatDate } from "@/utils/format-date";
import Image from "next/image";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Tooltip, TooltipContent, TooltipTrigger } from "@/components/ui/tooltip";
import { ExternalLink, X } from "lucide-react";
import type { CandidateApplication } from "@/types/candidate-application";

interface ApplicationTableProps {
  applications: CandidateApplication[]
  onWithdraw: (application: CandidateApplication) => void
  canWithdraw: (status: string) => boolean
  getStatusBadgeColor: (status: string) => string
  getDisplayStatus: (status: string) => string
}

export function ApplicationTable({ 
  applications, 
  onWithdraw, 
  canWithdraw, 
  getStatusBadgeColor, 
  getDisplayStatus 
}: ApplicationTableProps) {
  return (
    <Table className="min-w-[700px] font-bold text-black">
      <TableHeader>
        <TableRow>
          <TableHead>Company</TableHead>
          <TableHead>Status</TableHead>
          <TableHead>Last Updated</TableHead>
          <TableHead>Job Posting</TableHead>
          <TableHead>Actions</TableHead>
        </TableRow>
      </TableHeader>
      <TableBody>
        {applications.map((application, idx) => (
          <TableRow key={application.applicationId || idx}>
            <TableCell>
              <div className="flex items-center space-x-3">
                <div className="w-8 h-8 bg-gradient-to-r from-blue-500 to-purple-600 rounded-lg flex items-center justify-center text-white font-bold text-sm">
                  {application.company.logoUrl ? (
                    <Image
                      src={application.company.logoUrl}
                      alt={application.company.name}
                      height={48}
                      width={48}
                      className="w-8 h-8 object-contain rounded-lg"
                      style={{ background: "white" }}
                    />
                  ) : (
                    <span className="text-white font-bold text-sm">
                      {application.company.name[0] || "?"}
                    </span>
                  )}
                </div>
                <span className="font-medium">{application.company.name}</span>
              </div>
            </TableCell>
            <TableCell>
              <Badge className={getStatusBadgeColor(application.status)}>
                {getDisplayStatus(application.status)}
              </Badge>
            </TableCell>
            <TableCell className="text-nowrap">{formatDate(application.lastUpdated)}</TableCell>
            <TableCell>
              <Tooltip>
                <TooltipTrigger asChild>
                  <Button
                    variant="outline"
                    size="sm"
                    onClick={() => window.open(application.jobLink, "_blank")}
                    className="flex items-center gap-2"
                  >
                    <ExternalLink className="h-4 w-4" />
                    <span className="hidden md:inline">View Job</span>
                  </Button>
                </TooltipTrigger>
                <TooltipContent>
                  <p>View job posting</p>
                </TooltipContent>
              </Tooltip>
            </TableCell>
            <TableCell>
              {canWithdraw(application.status) ? (
                <Tooltip>
                  <TooltipTrigger asChild>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => onWithdraw(application)}
                      className="text-red-600 border-red-200 hover:bg-red-50 hover:border-red-300"
                    >
                      <X className="h-4 w-4 mr-1" />
                      Withdraw
                    </Button>
                  </TooltipTrigger>
                  <TooltipContent>
                    <p>Withdraw this application</p>
                  </TooltipContent>
                </Tooltip>
              ) : (
                <span className="text-sm text-slate-500">No actions available</span>
              )}
            </TableCell>
          </TableRow>
        ))}
      </TableBody>
    </Table>
  )
}