import React, { useState } from "react";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import {
  Briefcase,
  CheckCircle,
  Clock,
  ExternalLink,
  Eye,
  GraduationCap,
} from "lucide-react";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";
import { MarketplaceListing } from "@/types/marketplace";
import { useCreateApplicationFromMarketplace } from "@/api/marketplace/marketplace.query";

// ✅ Helper function
const formatExperience = (years?: number) => {
  if (!years || years <= 0) return "0 months";
  return years < 1
    ? `${Math.round(years * 12)} months`
    : `${years} ${years > 1 ? "years" : "year"}`;
};

export default function MarketplaceCandidateCard({
  candidate,
}: {
  candidate: MarketplaceListing;
}) {
  const [dialog, setDialog] = useState(false);
  const createApplication = useCreateApplicationFromMarketplace();

  return (
    <Card className="group hover:shadow-2xl transition-all duration-300 border border-slate-200 dark:border-slate-700 bg-white dark:bg-slate-800 rounded-xl overflow-hidden">
      <CardContent className="p-6 sm:p-8">
        {/* Header */}
        <div className="flex flex-col sm:flex-row sm:items-start sm:justify-between mb-6 gap-4">
          <div className="flex-1">
            <div className="flex items-center gap-3 mb-3">
              <div className="w-12 h-12 flex items-center justify-center rounded-full bg-gradient-to-r from-blue-500 to-indigo-600 text-white font-semibold text-lg">
                {candidate.name?.charAt(0) || "U"}
              </div>
              <div>
                <h3 className="text-lg sm:text-xl font-bold text-slate-900 dark:text-white group-hover:text-blue-600 transition-colors">
                  {candidate.name}
                </h3>
                <p className="text-sm text-slate-500 dark:text-slate-400 truncate max-w-[200px]">
                  {candidate.emailId}
                </p>
              </div>
            </div>

            <div className="flex flex-wrap items-center gap-2 mb-3">
              <Badge variant="outline" className="bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200">
                <Briefcase className="h-3 w-3 mr-1" />
                {candidate.discipline}
              </Badge>
              <Badge variant="secondary">
                <Clock className="h-3 w-3 mr-1" />
                {formatExperience(candidate.totalYearsOfExperience!)}
              </Badge>
            </div>
          </div>

          <div>
            <Button
              onClick={() =>
                createApplication.mutate(candidate.marketplaceListingId)
              }
              disabled={createApplication.status === "pending"}
              className="bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white shadow-lg hover:shadow-xl transition-all duration-200"
            >
              <CheckCircle className="h-4 w-4 mr-2" />
              {createApplication.status === "pending"
                ? "Referring..."
                : "Refer Candidate"}
            </Button>

            <div className="mt-3 flex items-center justify-center gap-2">
              <span className="inline-block px-2 py-1 rounded bg-gradient-to-r from-blue-100 to-blue-200 dark:from-blue-800 dark:to-indigo-900 text-blue-800 dark:text-blue-200 font-semibold shadow-sm text-base">
                Profile Score
              </span>
              <span className={`inline-block px-2 py-1 rounded font-bold text-base
    ${candidate.resumeScore >= 80
                  ? "bg-green-100 text-green-700 dark:bg-green-900 dark:text-green-200"
                  : candidate.resumeScore >= 60
                    ? "bg-yellow-100 text-yellow-800 dark:bg-yellow-800 dark:text-yellow-200"
                    : "bg-red-100 text-red-700 dark:bg-red-900 dark:text-red-200"
                }`
              }>
                {candidate.resumeScore ?? "N/A"}
              </span>
            </div>

          </div>
        </div>

        {/* Description */}
        <p className="text-slate-600 dark:text-slate-300 mb-6 line-clamp-3 leading-relaxed text-sm sm:text-base">
          {candidate.writeUp}
        </p>

        {/* Skills */}
        <div className="mb-6">
          <h4 className="text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
            Skills & Technologies
          </h4>
          <div className="flex flex-wrap gap-2">
            {candidate.skills?.slice(0, 6).map((skill, idx) => (
              <Badge
                key={idx}
                className="bg-slate-100 text-slate-700 dark:bg-slate-700 dark:text-slate-300 hover:bg-blue-100 hover:text-blue-800 transition-colors"
              >
                {skill}
              </Badge>
            ))}
            {candidate.skills && candidate.skills.length > 6 && (
              <Badge
                onClick={() => setDialog(true)}
                variant="secondary"
                className="cursor-pointer border"
              >
                +{candidate.skills.length - 6} more
              </Badge>
            )}
          </div>
        </div>

        {/* Experience */}
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
          <div>
            <h4 className="flex items-center text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
              <Briefcase className="h-4 w-4 mr-1" />
              Companies
            </h4>
            <div className="flex flex-wrap gap-2">
              {candidate.companies?.slice(0, 2).map((company, idx) => (
                <Badge variant="secondary" key={idx} className="border text-xs">
                  {company}
                </Badge>
              ))}
            </div>
          </div>

          <div>
            <h4 className="flex items-center text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
              <GraduationCap className="h-4 w-4 mr-1" />
              Education
            </h4>
            <div className="flex flex-wrap gap-2">
              {candidate.institutes?.slice(0, 2).map((institute, idx) => (
                <Badge variant="secondary" key={idx} className="border text-xs">
                  {institute}
                </Badge>
              ))}
            </div>
          </div>
        </div>

        {/* Actions */}
        <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3 pt-4 border-t border-slate-200 dark:border-slate-700">
          <Dialog open={dialog} onOpenChange={setDialog}>
            <DialogTrigger asChild>
              <Button
                variant="outline"
                className="border-slate-200 dark:border-slate-600 hover:bg-slate-50 dark:hover:bg-slate-700"
              >
                <Eye className="h-4 w-4 mr-2" />
                View Full Profile
              </Button>
            </DialogTrigger>
            <DialogContent className="max-w-4xl max-h-[90vh] overflow-y-auto">
              <DialogHeader>
                <DialogTitle className="text-2xl font-bold">
                  {candidate.name} - Complete Profile
                </DialogTitle>
              </DialogHeader>

              <div className="space-y-8 py-6">
                {/* Contact Info */}
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div className="space-y-4">
                    <div>
                      <p className="text-sm font-semibold text-slate-700 dark:text-slate-300">
                        Email
                      </p>
                      <p className="text-slate-900 dark:text-white break-all">
                        {candidate.emailId}
                      </p>
                    </div>
                    <div>
                      <p className="text-sm font-semibold text-slate-700 dark:text-slate-300">
                        Phone
                      </p>
                      <p className="text-slate-900 dark:text-white">
                        {candidate.phoneNumber}
                      </p>
                    </div>
                  </div>
                  <div className="space-y-4">
                    <div>
                      <p className="text-sm font-semibold text-slate-700 dark:text-slate-300">
                        Discipline
                      </p>
                      <p className="text-slate-900 dark:text-white">
                        {candidate.discipline}
                      </p>
                    </div>
                    <div>
                      <p className="text-sm font-semibold text-slate-700 dark:text-slate-300">
                        Experience
                      </p>
                      <p className="text-slate-900 dark:text-white">
                        {formatExperience(candidate.totalYearsOfExperience!)}
                      </p>
                      {typeof candidate.resumeScore !== "undefined" && (
                        <div className="mt-2">
                          <span className="inline-block text-sm font-semibold text-slate-700 dark:text-slate-300 mr-2">
                            Profile Score
                          </span>
                          <span
                            className={`inline-block px-2 py-1 rounded font-bold text-base
          ${candidate.resumeScore >= 80
                                ? "bg-green-100 text-green-700 dark:bg-green-900 dark:text-green-200"
                                : candidate.resumeScore >= 60
                                  ? "bg-yellow-100 text-yellow-800 dark:bg-yellow-800 dark:text-yellow-200"
                                  : "bg-red-100 text-red-700 dark:bg-red-900 dark:text-red-200"
                              }`
                            }
                          >
                            {candidate.resumeScore}
                          </span>
                        </div>
                      )}
                    </div>
                  </div>
                </div>

                {/* About */}
                <div>
                  <p className="text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
                    About
                  </p>
                  <p className="text-slate-600 dark:text-slate-300 leading-relaxed">
                    {candidate.writeUp}
                  </p>
                </div>

                {/* Skills */}
                <div>
                  <p className="text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
                    Skills & Technologies
                  </p>
                  <div className="flex flex-wrap gap-2">
                    {candidate.skills?.map((skill, idx) => (
                      <Badge
                        key={idx}
                        className="bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200"
                      >
                        {skill}
                      </Badge>
                    ))}
                  </div>
                </div>

                {/* Experience */}
                <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div>
                    <p className="text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
                      Previous Companies
                    </p>
                    <div className="space-y-2">
                      {candidate.companies?.map((company, idx) => (
                        <div
                          key={idx}
                          className="p-3 bg-slate-50 dark:bg-slate-700 rounded-lg"
                        >
                          {company}
                        </div>
                      ))}
                    </div>
                  </div>
                  <div>
                    <p className="text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
                      Education
                    </p>
                    <div className="space-y-2">
                      {candidate.institutes?.map((institute, idx) => (
                        <div
                          key={idx}
                          className="p-3 bg-slate-50 dark:bg-slate-700 rounded-lg"
                        >
                          {institute}
                        </div>
                      ))}
                    </div>
                  </div>
                </div>

                {/* LinkedIn */}
                {candidate.linkedInUrl && (
                  <div>
                    <p className="text-sm font-semibold text-slate-700 dark:text-slate-300 mb-2">
                      LinkedIn Profile
                    </p>
                    <a
                      href={candidate.linkedInUrl}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="inline-flex items-center text-blue-600 hover:text-blue-800 dark:text-blue-400 dark:hover:text-blue-300 transition-colors"
                    >
                      <ExternalLink className="h-4 w-4 mr-2" />
                      View LinkedIn Profile
                    </a>
                  </div>
                )}
              </div>
            </DialogContent>
          </Dialog>

          {candidate.linkedInUrl && (
            <a
              href={candidate.linkedInUrl}
              target="_blank"
              rel="noopener noreferrer"
              className="inline-flex items-center text-blue-600 hover:text-blue-800 dark:text-blue-400 dark:hover:text-blue-300 text-sm font-medium"
            >
              <ExternalLink className="h-4 w-4 mr-1" />
              LinkedIn
            </a>
          )}
        </div>
      </CardContent>
    </Card>
  );
}