import React, { useState } from "react";
import { TableCell, TableRow } from "@/components/ui/table";
import { Badge } from "@/components/ui/badge";
import { Calendar, CheckCircle, Copy, ExternalLink, Eye, FileText, XCircle } from "lucide-react";
import { Application, ApplicationStatus } from "@/types/applications";
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/components/ui/tooltip";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import Link from "next/link";
import { formatDate } from "@/utils/format-date";

interface ReferrerApplicationTableRowProps {
  app: Application;
  handleCopyText: (text: string, label: string) => Promise<void>;
  getInitials: (name: string) => string;
  getDisplayStatus: (status: ApplicationStatus) => string;
  getStatusColor: (status: ApplicationStatus) => string;
  isActionable: (status: ApplicationStatus) => boolean;
  handleReview: (candidate: Application, decision: "approve" | "reject") => void;
  isSubmitting: boolean;
}

export default function ReferrerApplicationTableRow({
  app,
  handleCopyText,
  getInitials,
  getDisplayStatus,
  getStatusColor,
  isActionable,
  handleReview,
  isSubmitting,
}: ReferrerApplicationTableRowProps) {
  const [dialog, setDialog] = useState(false);

  return (
    <TableRow>
      <TableCell>
        <div className="flex items-center space-x-3">
          <div
            className="w-10 h-10 bg-gradient-to-r from-blue-500 to-purple-600 rounded-full flex items-center justify-center text-white font-bold">
            {getInitials(app.candidate?.name)}
          </div>
          <div>
            <div className="font-semibold text-slate-900 dark:text-white">
              {app.candidate?.name}
            </div>
          </div>
        </div>
      </TableCell>
      <TableCell style={{ width: "120px" }} className="w-32">
        <div className="text-sm">
          <div className="font-medium">{app.candidate?.education}</div>
        </div>
      </TableCell>
      <TableCell>
        <div className="text-center">
          {app.candidate?.experience < 1 ? (
            <>
              <span className="font-semibold">
                {Math.round(app.candidate?.experience * 12)}
              </span>
              <span className="text-xs text-slate-500"> months</span>
            </>
          ) : (
            <>
              <span className="font-semibold">{app.candidate?.experience}</span>
              <span className="text-xs text-slate-500"> years</span>
            </>
          )}
        </div>
      </TableCell>
      <TableCell>
        <div className="space-y-1">
          {app.candidate?.workExperience.slice(0, 3).map((exp, index) => (
            <Badge key={index} variant="secondary" className="text-xs">
              {exp.company}
            </Badge>
          ))}
          {app.candidate?.workExperience.length > 3 && (
            <Badge onClick={() => setDialog(true)} variant="outline" className="text-xs">
              +{app.candidate?.workExperience.length - 3}
            </Badge>
          )}
        </div>
      </TableCell>
      <TableCell style={{ width: "120px" }} className="w-32">
        <div className="w-full flex items-center justify-center">
          {typeof app.candidate?.candidateScore === "number" ? (
            <span className={`px-2 py-1 rounded font-bold text-base
        ${app.candidate.candidateScore >= 80
                ? "bg-green-100 text-green-700 dark:bg-green-900 dark:text-green-200"
                : app.candidate.candidateScore >= 60
                  ? "bg-yellow-100 text-yellow-800 dark:bg-yellow-800 dark:text-yellow-200"
                  : "bg-red-100 text-red-700 dark:bg-red-900 dark:text-red-200"
              }`
            }>
              {app.candidate.candidateScore}
            </span>
          ) : (
            <span className="text-slate-500">N/A</span>
          )}
        </div>
      </TableCell>

      <TableCell style={{ width: "160px" }} className="w-40">
        <div className="flex items-center text-sm text-slate-600 dark:text-slate-300 text-nowrap">
          <Calendar className="h-4 w-4 mr-1" />
          {formatDate(app.lastUpdated)}
        </div>
      </TableCell>
      <TableCell>
        <Badge
          className={getStatusColor(app.status)}>{getDisplayStatus(app.status as ApplicationStatus)}</Badge>
      </TableCell>
      <TableCell className="text-right">
        <TooltipProvider>
          <div className="flex justify-end space-x-2">
            <Dialog open={dialog} onOpenChange={setDialog}>
              <DialogTrigger asChild>
                <div>
                  <Tooltip>
                    <TooltipTrigger asChild>
                      <Button variant="outline" size="sm">
                        <Eye className="h-4 w-4" />
                      </Button>
                    </TooltipTrigger>
                    <TooltipContent>
                      <p>View Application Details</p>
                    </TooltipContent>
                  </Tooltip>
                </div>
              </DialogTrigger>
              <DialogContent
                className="max-w-4xl max-h-[80vh] overflow-y-auto">
                <DialogHeader className="relative">
                  <DialogTitle className="text-xl font-semibold">Application Details</DialogTitle>
                  <DialogDescription>
                    Complete application information and candidate profile
                  </DialogDescription>
                </DialogHeader>
                <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                  <div className="lg:col-span-2 space-y-6">
                    <div>
                      <h3 className="text-lg font-semibold mb-3">Basic Information</h3>
                      <div className="space-y-3">
                        {[
                          { label: "Name", value: app.candidate?.name },
                          { label: "Email", value: app.candidate?.email },
                          { label: "Phone", value: app.candidate?.phone },
                          {
                            label: "Experience", value: app.candidate?.experience < 1
                              ? `${Math.round(app.candidate?.experience * 12)} months`
                              : `${app.candidate?.experience} years`,
                          },
                        ].map((field) => (
                          <div key={field.label} className="flex justify-between items-center mr-6">
                            <div className="text-sm">
                              <span className="font-semibold">{field.label}:</span> {field.value}
                            </div>
                            <Button
                              variant="ghost"
                              size="icon"
                              className="h-6 w-6"
                              onClick={() => handleCopyText(field.value, field.label)}
                            >
                              <Copy className="h-3 w-3" />
                            </Button>
                          </div>
                        ))}

                        <div className="flex justify-between items-center">
                          <div className="text-sm">
                            <span className="font-semibold">Education:</span>
                            {app.candidate?.educationList.map(({ institute }, index) => <Badge key={index}
                              variant="secondary">{institute}</Badge>)}
                          </div>
                        </div>
                      </div>
                    </div>

                    <div>
                      <h3 className="text-lg font-semibold mb-3">Work Experience</h3>
                      <div className="space-y-3">
                        {app.candidate?.workExperience.map((exp, index) => (
                          <div key={index} className="border-l-2 border-blue-200 pl-4">
                            <div className="font-medium">{exp.role}</div>
                            <div className="text-slate-600 dark:text-slate-300">
                              {exp.company}
                            </div>
                            <div className="text-sm text-slate-500">{exp.duration}</div>
                          </div>
                        ))}
                      </div>
                    </div>

                    <div className="relative">
                      <div className="flex justify-between items-start mb-3 mr-6">
                        <h3 className="text-lg font-semibold">Candidate Write-up</h3>
                        <Button
                          variant="ghost"
                          size="icon"
                          className="h-6 w-6"
                          onClick={() => handleCopyText(app.writeUp, "Candidate Write-up")}
                        >
                          <Copy className="h-3 w-3" />
                        </Button>
                      </div>
                      <p
                        className="text-sm text-slate-600 dark:text-slate-300 bg-slate-50 dark:bg-slate-800 p-4 rounded-lg">
                        {app.writeUp}
                      </p>
                    </div>
                  </div>

                  <div className="space-y-6">
                    <div className="space-y-2">
                      <Tooltip>
                        <TooltipTrigger asChild>
                          <Button
                            variant="outline"
                            className="w-full justify-start bg-transparent"
                            asChild
                          >
                            <Link target="_blank" href={app.resume}>
                              <FileText className="h-4 w-4 mr-2" />
                              View Resume
                            </Link>
                          </Button>
                        </TooltipTrigger>
                        <TooltipContent>
                          <p>Open resume in new tab</p>
                        </TooltipContent>
                      </Tooltip>
                    </div>

                    {typeof app.candidate?.candidateScore === "number" && (
                      <div className="my-2 w-full flex items-center justify-start">
                        <span className="px-2 py-1 rounded font-bold text-base  flex items-center">
                          Profile Score:&nbsp;
                          <span className={
                            app.candidate.candidateScore >= 80
                              ? "bg-green-100 text-green-700 dark:bg-green-900 dark:text-green-200"
                              : app.candidate.candidateScore >= 60
                                ? "bg-yellow-100 text-yellow-800 dark:bg-yellow-800 dark:text-yellow-200"
                                : "bg-red-100 text-red-700 dark:bg-red-900 dark:text-red-200"
                          }>
                            {app.candidate.candidateScore}
                          </span>
                        </span>
                      </div>
                    )}

                    {!!app.jobOpeningUrl &&
                      <div className="relative">
                        <div className="flex justify-between items-start mb-3 mr-6 ">
                          <h3 className="text-lg font-semibold">Job Opening</h3>
                          <Button
                            variant="ghost"
                            size="icon"
                            className="h-6 w-6"
                            onClick={() => handleCopyText(app.jobOpeningUrl, "Job Opening URL")}
                          >
                            <Copy className="h-3 w-3" />
                          </Button>
                        </div>
                        <a
                          href={app.jobOpeningUrl}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="flex items-center text-blue-600 hover:underline"
                        >
                          <ExternalLink className="h-4 w-4 mr-2" />
                          View Job Opening
                        </a>
                      </div>
                    }

                    <div>
                      <h3 className="text-lg font-semibold mb-3">Skills</h3>
                      <div className="flex flex-wrap gap-2">
                        {app.candidate?.skills.map((skill, index) => (
                          <Badge key={index} variant="secondary" className="text-xs">
                            {skill}
                          </Badge>
                        ))}
                      </div>
                    </div>

                    {isActionable(app.status) && (
                      <div>
                        <h3 className="text-lg font-semibold mb-3">Actions</h3>
                        <div className="space-y-2">
                          <Button
                            className="w-full bg-green-600 hover:bg-green-700"
                            onClick={() => handleReview(app, "approve")}
                            disabled={isSubmitting}
                          >
                            <CheckCircle className="h-4 w-4 mr-2" />
                            Approve Referral
                          </Button>
                          <Button
                            variant="outline"
                            className="w-full bg-red-600 hover:bg-red-700 text-white border-red-600"
                            onClick={() => handleReview(app, "reject")}
                            disabled={isSubmitting}
                          >
                            <XCircle className="h-4 w-4 mr-2" />
                            Decline Referral
                          </Button>
                        </div>
                      </div>
                    )}
                  </div>
                </div>
              </DialogContent>
            </Dialog>

            <Tooltip>
              <TooltipTrigger asChild>
                <Button
                  variant="outline"
                  size="sm"
                  asChild
                >
                  <Link target="_blank" href={app.resume}>
                    <FileText className="h-4 w-4" />
                  </Link>
                </Button>
              </TooltipTrigger>
              <TooltipContent>
                <p>View Resume</p>
              </TooltipContent>
            </Tooltip>

            {isActionable(app.status) && (
              <>
                <Tooltip>
                  <TooltipTrigger asChild>
                    <Button
                      size="sm"
                      className="bg-green-600 hover:bg-green-700"
                      onClick={() => handleReview(app, "approve")}
                      disabled={isSubmitting}
                    >
                      <CheckCircle className="h-4 w-4" />
                    </Button>
                  </TooltipTrigger>
                  <TooltipContent>
                    <p>Approve Referral</p>
                  </TooltipContent>
                </Tooltip>
                <Tooltip>
                  <TooltipTrigger asChild>
                    <Button
                      size="sm"
                      className="bg-red-600 hover:bg-red-700 text-white"
                      onClick={() => handleReview(app, "reject")}
                      disabled={isSubmitting}
                    >
                      <XCircle className="h-4 w-4" />
                    </Button>
                  </TooltipTrigger>
                  <TooltipContent>
                    <p>Decline Referral</p>
                  </TooltipContent>
                </Tooltip>
              </>
            )}
          </div>
        </TooltipProvider>
      </TableCell>
    </TableRow>
  );
}