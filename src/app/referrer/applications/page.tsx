"use client";

import { useMemo, useState } from "react";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
import { Slider } from "@/components/ui/slider";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { RadioGroup, RadioGroupItem } from "@/components/ui/radio-group";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { ArrowUpDown, ChevronLeft, ChevronRight } from "lucide-react";
import { Table, TableBody, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import {
  RefDialog,
  RefDialogContent,
  RefDialogDescription,
  RefDialogHeader,
  RefDialogTitle,
} from "@/components/ui/referrer-dialog";
import { Label } from "@/components/ui/label";
import { motion } from "framer-motion";
import { toast } from "sonner";
import { LoadingButton } from "@/components/ui/loading-button";
import { useCurrentUser } from "@/api/auth/auth.query";
import { useReferrerApplications, useUpdateApplicationStatus } from "@/api/referrer-applications/applications.query";
import { Application, ApplicationStatus } from "@/types/applications";
import ReferrerApplicationTableRow from "@/components/referrer-application-table-row";

export default function ReferrerApplicationsPage() {
  const [activeTab, setActiveTab] = useState("all");
  const { data: user, isLoading: isLoadingUser } = useCurrentUser();
  const [sortBy, setSortBy] = useState("candidateScore");
  const [sortOrder, setSortOrder] = useState<"asc" | "desc">("desc");
  const [statusSort, setStatusSort] = useState("all");
  const [currentPage, setCurrentPage] = useState(1);
  const [reviewDialogOpen, setReviewDialogOpen] = useState(false);
  const [reviewDecision, setReviewDecision] = useState<"approve" | "reject" | "">("");
  const [confirmationChecked, setConfirmationChecked] = useState(false);
  const [rejectionReason, setRejectionReason] = useState("");
  const [selectedCandidate, setSelectedCandidate] = useState<Application | null>(null);
  const [minExperience, setMinExperience] = useState(0);
  const [maxExperience, setMaxExperience] = useState(15);
  const { data: applications = [], isLoading: isLoadingApplications } =
    useReferrerApplications(user?.userId);

  const { mutate: updateStatus, isPending: isSubmitting } = useUpdateApplicationStatus();

  const itemsPerPage = 10;

  const getDisplayStatus = (status: ApplicationStatus) => {
    switch (status) {
      case "MATCHING":
      case "ASSIGNED":
        return "ASSIGNED";
      case "COMPLETED":
        return "COMPLETED";
      case "UNFIT":
        return "REJECTED";
      case "JOB_EXPIRED":
        return "JOB EXPIRED";
      default:
        return status.replace(/_/g, " ");
    }
  };

  const getTabStatus = (status: ApplicationStatus) => {
    if (status === "COMPLETED") return "completed";

    if (status === "MATCHING" || status === "ASSIGNED") {
      return "active";
    }

    return "inactive";
  };

  const sortedApplications = [...applications].sort((a, b) => {
    const aScore = a.candidate?.candidateScore ?? 0;
    const bScore = b.candidate?.candidateScore ?? 0;
    return bScore - aScore;
  });

  const filteredAndSortedApplications = useMemo(() => {
    const filtered = sortedApplications.filter((app) => {
      const tabStatus = getTabStatus(app.status);
      if (activeTab !== "all" && tabStatus !== activeTab) return false;
      if (app.candidate?.experience < minExperience || app.candidate?.experience > maxExperience) return false;
      return !(statusSort !== "all" && app.status !== statusSort);

    });

    filtered.sort((a, b) => {
      let aValue: string | number | Date;
      let bValue: string | number | Date;

      switch (sortBy) {
        case "name":
          aValue = a.candidate?.name;
          bValue = b.candidate?.name;
          break;
        case "experience":
          aValue = a.candidate?.experience;
          bValue = b.candidate?.experience;
          break;
        case "status":
          aValue = a.status;
          bValue = b.status;
          break;
        case "candidateScore":
          aValue = a.candidate?.candidateScore ?? 0;
          bValue = b.candidate?.candidateScore ?? 0;
          break;
        default:
          return 0;
      }

      if (aValue < bValue) return sortOrder === "asc" ? -1 : 1;
      if (aValue > bValue) return sortOrder === "asc" ? 1 : -1;
      return 0;
    });

    return filtered;
  }, [sortedApplications, activeTab, minExperience, maxExperience, statusSort, sortBy, sortOrder]);

  const totalPages = Math.ceil(filteredAndSortedApplications.length / itemsPerPage);
  const paginatedApplications = filteredAndSortedApplications.slice(
    (currentPage - 1) * itemsPerPage,
    currentPage * itemsPerPage,
  );

  const handleSort = (column: string) => {
    if (sortBy === column) {
      setSortOrder(sortOrder === "asc" ? "desc" : "asc");
    } else {
      setSortBy(column);
      setSortOrder("asc");
    }
  };

  const handleReview = (candidate: Application, decision: "approve" | "reject") => {
    setSelectedCandidate(candidate);
    setReviewDecision(decision);
    setConfirmationChecked(false);
    setRejectionReason("");
    setReviewDialogOpen(true);
  };

  const handleSubmitReview = async () => {
    if (!selectedCandidate ||
      (reviewDecision === "approve" && !confirmationChecked) ||
      (reviewDecision === "reject" && !rejectionReason)) {
      return;
    }

    const status: ApplicationStatus = reviewDecision === "approve"
      ? "COMPLETED"
      : rejectionReason === "unfit" ? "UNFIT" : "JOB_EXPIRED";
    try {
      updateStatus({
        applicationId: selectedCandidate.id,
        status,
      });
      setReviewDialogOpen(false);
      setConfirmationChecked(false);
      setRejectionReason("");
      setSelectedCandidate(null);
    } catch {
      toast.error("Failed to update application status");
    }
  };

  const statusCounts = {
    all: applications.length,
    active: applications.filter((app) => getTabStatus(app.status) === "active").length,
    inactive: applications.filter((app) => getTabStatus(app.status) === "inactive").length,
    completed: applications.filter((app) => getTabStatus(app.status) === "completed").length,
  };

  const getStatusColor = (status: string) => {
    const displayStatus = getDisplayStatus(status as ApplicationStatus);
    switch (displayStatus) {
      case "ASSIGNED":
        return "bg-yellow-100 text-yellow-800 dark:bg-yellow-900 dark:text-yellow-300 pointer-events-none";
      case "COMPLETED":
        return "bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-300 pointer-events-none";
      case "REJECTED":
        return "bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-300 pointer-events-none";
      case "JOB EXPIRED":
        return "bg-gray-300 text-gray-800 dark:bg-gray-700 dark:text-gray-200 pointer-events-none";
      default:
        return "bg-gray-100 text-gray-800 dark:bg-gray-900 dark:text-gray-300 pointer-events-none";
    }
  };

  const isActionable = (status: ApplicationStatus) => {
    return status === "ASSIGNED" || status === "MATCHING";
  };

  const handleCopyText = async (text: string, label: string) => {
    try {
      await navigator.clipboard.writeText(text);
      toast.success(`${label} copied to clipboard!`);
    } catch {
      toast.error(`Failed to copy ${label}`);
    }
  };

  const getInitials = (name: string) => {
    if (!name) return "??";
    const cleanedName = name.trim().replace(/\s+/g, " ").replace(/-/g, " ");
    const parts = cleanedName.split(" ");
    const first = parts[0]?.[0]?.toUpperCase() || "";
    const last = parts.length > 1 ? parts[parts.length - 1]?.[0]?.toUpperCase() : "";
    return `${first}${last}`;
  };

  if (isLoadingUser || isLoadingApplications) {
    return;
  }

  return (
    <div className="space-y-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5 }}
        className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4"
      >
        <div>
          <h1 className="text-3xl font-bold text-slate-900 dark:text-white">Application Dashboard</h1>
          <p className="text-slate-600 dark:text-slate-300 mt-1">Review and manage candidate referral requests</p>
        </div>
      </motion.div>

      {/* Tabs for Status */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.5, delay: 0.1 }}
      >
        <Tabs value={activeTab} onValueChange={setActiveTab} className="w-full">
          <TabsList className="grid w-full grid-cols-4">
            <TabsTrigger value="all">All ({statusCounts.all})</TabsTrigger>
            <TabsTrigger value="active">Active ({statusCounts.active})</TabsTrigger>
            <TabsTrigger value="inactive">Inactive ({statusCounts.inactive})</TabsTrigger>
            <TabsTrigger value="completed">Completed ({statusCounts.completed})</TabsTrigger>
          </TabsList>

          {/* Filters - Positioned under tabs and aligned right */}
          <motion.div
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.5, delay: 0.2 }}
            className="mt-4"
          >
            <div className="flex justify-end">
              <Card className="w-auto">
                <CardContent className="p-4">
                  <div className="flex items-center gap-6">
                    <div className="flex items-center gap-4 min-w-[200px]">
                      <Label className="text-sm font-medium whitespace-nowrap">
                        Min: {minExperience} years
                      </Label>
                      <Slider
                        value={[minExperience]}
                        onValueChange={(value) => setMinExperience(value[0])}
                        max={15}
                        min={0}
                        step={1}
                        className="w-[120px]"
                      />
                    </div>

                    {/* Max Experience Slider */}
                    <div className="flex items-center gap-4 min-w-[200px]">
                      <Label className="text-sm font-medium whitespace-nowrap">
                        Max: {maxExperience} years
                      </Label>
                      <Slider
                        value={[maxExperience]}
                        onValueChange={(value) => setMaxExperience(value[0])}
                        max={15}
                        min={0}
                        step={1}
                        className="w-[120px]"
                      />
                    </div>

                    {/* Status Sort Filter */}
                    <div className="flex items-center gap-2">
                      <Label className="text-sm font-medium whitespace-nowrap">Status:</Label>
                      <Select value={statusSort} onValueChange={setStatusSort}>
                        <SelectTrigger className="w-[150px]">
                          <SelectValue placeholder="Filter by status" />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="all">All Status</SelectItem>
                          <SelectItem value="ASSIGNED">Assigned</SelectItem>
                          <SelectItem value="COMPLETED">Completed</SelectItem>
                          <SelectItem value="UNFIT">Rejected</SelectItem>
                        </SelectContent>
                      </Select>
                    </div>
                  </div>
                </CardContent>
              </Card>
            </div>
          </motion.div>

          <TabsContent value={activeTab} className="mt-6">
            <Card>
              <CardContent>
                <div className="overflow-x-auto">
                  <Table>
                    <TableHeader>
                      <TableRow className="font-bold text-black">
                        <TableHead>
                          <Button
                            variant="ghost"
                            onClick={() => handleSort("name")}
                            className="h-auto p-0 font-bold"
                          >
                            Name
                            <ArrowUpDown className="ml-2 h-4 w-4" />
                          </Button>
                        </TableHead>
                        <TableHead style={{ width: "120px" }} className="w-32">
                          Education
                        </TableHead>
                        <TableHead>
                          <Button
                            variant="ghost"
                            onClick={() => handleSort("experience")}
                            className="h-auto p-0 font-bold"
                          >
                            Experience
                            <ArrowUpDown className="ml-2 h-4 w-4" />
                          </Button>
                        </TableHead>
                        <TableHead className="">Work Experience</TableHead>
                        <TableHead className="">
                          <Button
                            variant="ghost"
                            onClick={() => handleSort("candidateScore")}
                            className="h-auto p-0 font-bold"
                          >
                            Profile Score
                            <ArrowUpDown className="ml-2 h-4 w-4" />
                          </Button>
                        </TableHead>
                        <TableHead style={{ width: "160px" }} className="w-40">
                          Last Updated
                        </TableHead>
                        <TableHead>
                          <Button
                            variant="ghost"
                            onClick={() => handleSort("status")}
                            className="h-auto p-0 font-bold"
                          >
                            Status
                            <ArrowUpDown className="ml-2 h-4 w-4" />
                          </Button>
                        </TableHead>
                        <TableHead className="text-right">Actions</TableHead>
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      {paginatedApplications.map((app) => (
                        <ReferrerApplicationTableRow
                          key={app.id}
                          app={app}
                          getDisplayStatus={getDisplayStatus}
                          getInitials={getInitials}
                          getStatusColor={getStatusColor}
                          handleCopyText={handleCopyText}
                          isActionable={isActionable}
                          handleReview={handleReview}
                          isSubmitting={isSubmitting}
                        />))}
                    </TableBody>
                  </Table>
                </div>

                {/* Pagination */}
                <div className="flex items-center justify-between mt-6">
                  <div className="text-sm text-slate-600 dark:text-slate-300">
                    Showing {(currentPage - 1) * itemsPerPage + 1} to{" "}
                    {Math.min(currentPage * itemsPerPage, filteredAndSortedApplications.length)} of{" "}
                    {filteredAndSortedApplications.length} applications
                  </div>
                  <div className="flex items-center space-x-2">
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => setCurrentPage((prev) => Math.max(prev - 1, 1))}
                      disabled={currentPage === 1}
                    >
                      <ChevronLeft className="h-4 w-4" />
                      Previous
                    </Button>
                    <div className="flex items-center space-x-1">
                      {Array.from({ length: Math.min(5, totalPages) }, (_, i) => {
                        const pageNum = i + 1;
                        return (
                          <Button
                            key={pageNum}
                            variant={currentPage === pageNum ? "default" : "outline"}
                            size="sm"
                            onClick={() => setCurrentPage(pageNum)}
                            className="w-8 h-8 p-0"
                          >
                            {pageNum}
                          </Button>
                        );
                      })}
                      {totalPages > 5 && (
                        <>
                          <span className="text-slate-400">...</span>
                          <Button
                            variant={currentPage === totalPages ? "default" : "outline"}
                            size="sm"
                            onClick={() => setCurrentPage(totalPages)}
                            className="w-8 h-8 p-0"
                          >
                            {totalPages}
                          </Button>
                        </>
                      )}
                    </div>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => setCurrentPage((prev) => Math.min(prev + 1, totalPages))}
                      disabled={currentPage === totalPages}
                    >
                      Next
                      <ChevronRight className="h-4 w-4" />
                    </Button>
                  </div>
                </div>
              </CardContent>
            </Card>
          </TabsContent>
        </Tabs>
      </motion.div>

      {/* Review Dialog */}
      <RefDialog open={reviewDialogOpen} onOpenChange={setReviewDialogOpen}>
        <RefDialogContent className="backdrop-blur-xs bg-white/95 dark:bg-slate-900/95">
          <RefDialogHeader>
            <RefDialogTitle className="flex items-center justify-between">
              {reviewDecision === "approve" ? "Approve Referral" : "Why do you want to cancel this referral request?"}
            </RefDialogTitle>
            <RefDialogDescription>
              {reviewDecision === "approve"
                ? "You're about to approve this referral request. The candidate will be notified and their application will be submitted."
                : "Please select a reason for declining this referral request."}
            </RefDialogDescription>
          </RefDialogHeader>
          <div className="space-y-4">
            {reviewDecision === "reject" ? (
              <RadioGroup value={rejectionReason} onValueChange={setRejectionReason} className="flex flex-row gap-6">
                <div className="flex items-center space-x-2">
                  <RadioGroupItem value="unfit" id="unfit" />
                  <Label htmlFor="unfit">Candidate is unfit for the position</Label>
                </div>
                <div className="flex items-center space-x-2">
                  <RadioGroupItem value="expired" id="expired" />
                  <Label htmlFor="expired">Job has expired</Label>
                </div>
              </RadioGroup>
            ) : (
              <div className="flex items-center space-x-2">
                <Checkbox
                  id="confirmation"
                  checked={confirmationChecked}
                  onCheckedChange={(checked) => setConfirmationChecked(checked === true)}
                />
                <Label htmlFor="confirmation" className="text-sm">
                  I confirm that I want to approve this referral application.
                </Label>
              </div>
            )}
            <div className="flex justify-end space-x-2">
              <Button variant="outline" onClick={() => setReviewDialogOpen(false)} disabled={isSubmitting}>
                Cancel
              </Button>
              <LoadingButton
                onClick={handleSubmitReview}
                loading={isSubmitting}
                disabled={
                  reviewDecision === "approve"
                    ? !confirmationChecked
                    : !rejectionReason
                }
                className={
                  reviewDecision === "approve"
                    ? "bg-green-600 hover:bg-green-700"
                    : "bg-red-600 hover:bg-red-700"
                }
              >
                {reviewDecision === "approve" ? "Approve Referral" : "Decline Referral"}
              </LoadingButton>
            </div>
          </div>
        </RefDialogContent>
      </RefDialog>
    </div>
  );
}