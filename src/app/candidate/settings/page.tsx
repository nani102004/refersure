"use client";

import type React from "react";
import { useEffect, useState } from "react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Badge } from "@/components/ui/badge";
import { AlertTriangle, Crown, Info, Lock, Save, Sparkles, Upload } from "lucide-react";
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/components/ui/tooltip";
import { toast } from "sonner";
import { useRouter } from "next/navigation";
import { useCurrentUser } from "@/api/auth/auth.query";
import { useUpdateCandidateProfile } from "@/api/profile/profile.query";
import { useSubscriptionPlan } from "@/api/subscription/subscription.query";
import { type ClassValue, clsx } from "clsx";
import { twMerge } from "tailwind-merge";
import { useResume } from "@/api/resume/resume.query";
import Link from "next/link";
import { CurrentPlanCard } from "@/components/current-plan-card";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog";

export function cn(...inputs: ClassValue[]) {
  return twMerge(clsx(inputs));
}

export default function SettingsPage() {
  const router = useRouter();
  const { data: user } = useCurrentUser();
  const { mutate: updateProfile, isPending: isUpdating } = useUpdateCandidateProfile();
  const { data: plans = [] } = useSubscriptionPlan();
  const { data: resume, isLoading: isLoadingResume } = useResume(user?.resumeId);
  const plan = plans[0];
  
  const [profileData, setProfileData] = useState({
    name: "",
    email: "",
    phone: "",
    originalName: "",
  });
  
  const [resumeFile, setResumeFile] = useState<File | null>(null);
  
  useEffect(() => {
    if (user) {
      setProfileData({
        name: user.name || "",
        email: user.emailId || "",
        phone: user.phoneNumber || "",
        originalName: user.name || "",
      });
    }
  }, [user]);
  
  const handleFileUpload = async (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) return;
    
    if (file.type !== "application/pdf" && !file.type.includes("document")) {
      toast.error("Invalid file type. Please upload a PDF or Word document");
      return;
    }
    
    if (file.size > 5 * 1024 * 1024) {
      toast.error("File too large. Please upload a file smaller than 5MB");
      return;
    }
    
    setResumeFile(file);
    toast.success("Resume selected. Click Save to upload.");
  };
  
  const handleSaveProfile = async () => {
    if (!user?.userId) {
      toast.error("User not found");
      return;
    }
    
    try {
      updateProfile({
        userId: user.userId,
        data: {
          name: profileData.name,
        },
        resumeFile: resumeFile ?? undefined,
      });
      setResumeFile(null);
    } catch (err) {
      console.error(err);
      toast.error("Failed to save profile");
    }
  };
  
  const isProfileChanged = profileData.name !== profileData.originalName || resumeFile !== null;
  
  return (
    <TooltipProvider>
      <div className="space-y-6">
        {/* Header */}
        <div>
          <h1 className="text-3xl font-bold text-slate-900 dark:text-white">Settings</h1>
          <p className="text-slate-600 dark:text-slate-300 mt-1">Manage your account settings and preferences</p>
        </div>
        
        <CurrentPlanCard />
        
        {/* Profile Information */}
        <Card>
          <CardHeader>
            <CardTitle>Profile Information</CardTitle>
            <CardDescription>Update your personal information</CardDescription>
          </CardHeader>
          <CardContent className="space-y-6 p-4 sm:p-6">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="name">Name</Label>
                <Input
                  id="name"
                  value={profileData.name}
                  onChange={(e) => setProfileData({ ...profileData, name: e.target.value })}
                />
              </div>
              <div className="space-y-2">
                <div className="flex items-center space-x-2">
                  <Label htmlFor="phone">Phone Number</Label>
                  <Tooltip>
                    <TooltipTrigger>
                      <Info className="h-4 w-4 text-slate-400" />
                    </TooltipTrigger>
                    <TooltipContent>
                      <p>Phone number cannot be changed</p>
                    </TooltipContent>
                  </Tooltip>
                </div>
                <Input id="phone" value={profileData.phone} disabled className="bg-slate-50" />
                <p className="text-xs text-slate-500">Phone number cannot be changed</p>
              </div>
              <div className="space-y-2 md:col-span-2">
                <div className="flex items-center space-x-2">
                  <Label htmlFor="email">Email</Label>
                  <Tooltip>
                    <TooltipTrigger>
                      <Info className="h-4 w-4 text-slate-400" />
                    </TooltipTrigger>
                    <TooltipContent>
                      <p>Email can&apos;t be changed</p>
                    </TooltipContent>
                  </Tooltip>
                </div>
                <Input id="email" type="email" value={profileData.email} disabled className="bg-slate-50" />
                <p className="text-xs text-slate-500">Email cannot be changed</p>
              </div>
              <div className="space-y-3 md:col-span-2">
                <Label htmlFor="name">Resume</Label>
                <div
                  className="border-2 border-dashed border-slate-300 dark:border-slate-600 rounded-lg p-6 text-center">
                  <Upload className="h-8 w-8 text-slate-400 mx-auto mb-2" />
                  <p className="text-sm text-slate-600 dark:text-slate-300 mb-2">
                    Drag and drop your resume here, or click to browse
                  </p>
                  <div className="relative">
                    <Button variant="outline" className="bg-transparent" disabled={isUpdating}>
                      {isUpdating ? "Processing..." : "Choose File"}
                    </Button>
                    <input
                      type="file"
                      accept=".pdf,.doc,.docx"
                      onChange={handleFileUpload}
                      className="absolute inset-0 w-full h-full opacity-0 cursor-pointer"
                      disabled={isUpdating}
                    />
                  </div>
                  <p className="text-xs text-slate-500 dark:text-slate-400 mt-2">
                    Supported formats: PDF, DOC, DOCX (Max 5MB)
                  </p>
                </div>
                
                {/* Selected File */}
                {resumeFile && (
                  <div className="flex items-center justify-between p-3 border rounded-lg bg-blue-50 border-blue-200">
                    <div className="flex items-center space-x-3">
                      <div className="w-8 h-8 bg-blue-100 dark:bg-blue-900 rounded flex items-center justify-center">
                        <span className="text-xs font-medium text-blue-600">NEW</span>
                      </div>
                      <div>
                        <p className="text-sm font-medium">{resumeFile.name}</p>
                        <p className="text-xs text-slate-500">
                          Selected • {(resumeFile.size / 1024 / 1024).toFixed(1)} MB
                        </p>
                      </div>
                    </div>
                    <Badge className="bg-blue-100 text-blue-800 hover:bg-blue-100 hover:text-blue-800">Ready to
                      upload</Badge>
                  </div>
                )}
                
                {/* Current Resume */}
                <div className="flex sm:items-center flex-col sm:flex-row gap-3 justify-between p-3 border rounded-lg">
                  <div className="flex items-center space-x-3">
                    <div className="w-8 h-8 bg-red-100 dark:bg-red-900 rounded flex items-center justify-center">
                      <span className="text-xs font-medium text-red-600">PDF</span>
                    </div>
                    <div>
                      <p className="text-sm font-medium">
                        {user?.resumeUrl?.split("/").pop()?.split("_").slice(1).join("_")}
                      </p>
                      <p className="text-xs text-slate-500">Current resume • 1.2 MB</p>
                    </div>
                  </div>
                  <div className="flex gap-2">
                    <Button variant="outline" asChild>
                      <Link href={user?.resumeUrl || ""} target="_blank">
                        View Resume
                      </Link>
                    </Button>
                    <Dialog>
                      <DialogTrigger asChild>
                        <Button>View Insights</Button>
                      </DialogTrigger>
                      <DialogContent
                        className="border-2 border-purple-200 bg-gradient-to-br from-purple-50 to-blue-50 max-h-[600px] overflow-y-auto">
                        <DialogHeader>
                          <DialogTitle className="flex items-center space-x-2 text-lg">
                            <div className={cn(
                              "p-2 rounded-lg",
                              plan?.planName === "Basic" ? "bg-slate-100" : "bg-purple-100",
                            )}>
                              <Sparkles className={cn(
                                "h-6 w-6",
                                plan?.planName === "Basic" ? "text-slate-600" : "text-purple-600",
                              )} />
                            </div>
                            <span className={plan?.planName === "Basic" ? "text-slate-900" : "text-purple-900"}>
                          AI Resume Insights
                        </span>
                          </DialogTitle>
                          <DialogDescription>AI-powered analysis of your resume with actionable
                            recommendations</DialogDescription>
                        </DialogHeader>
                        {plan?.planName === "Basic" ? (
                          <div className="p-6 text-center">
                            <Lock className="h-12 w-12 text-slate-400 mx-auto mb-3" />
                            <h3 className="text-lg font-semibold text-slate-900 mb-2">
                              Upgrade to Pro for AI Resume Insights
                            </h3>
                            <p className="text-sm text-slate-600 mb-4">
                              Get personalized feedback on your resume and improve your chances of getting referred
                            </p>
                            <Button
                              className="mt-4 bg-gradient-to-r from-purple-600 to-blue-600 text-white"
                              onClick={() => router.push("/candidate/plans")}
                            >
                              <Crown className="h-4 w-4 mr-2" />
                              Upgrade to Pro
                            </Button>
                          </div>
                        ) : isLoadingResume ? (
                          <div className="flex items-center justify-center py-8">
                            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-purple-600"></div>
                          </div>
                        ) : resume?.resumeFeedback?.length ? (
                          <div className="space-y-4">
                            {resume.resumeFeedback.map((feedback, index) => (
                              <div
                                key={index}
                                className="flex items-start space-x-3 p-4 bg-white rounded-lg border border-purple-100"
                              >
                                <div
                                  className="flex-shrink-0 w-6 h-6 bg-purple-100 rounded-full flex items-center justify-center mt-0.5">
                                  <span className="text-xs font-bold text-purple-600">{index + 1}</span>
                                </div>
                                <p className="text-sm text-slate-700 leading-relaxed">{feedback}</p>
                              </div>
                            ))}
                            <div
                              className="flex items-center justify-between mt-6 p-3 bg-amber-50 border border-amber-200 rounded-lg">
                              <div className="flex items-center space-x-2">
                                <AlertTriangle className="h-4 w-4 text-amber-600" />
                                <span className="text-xs text-amber-700 font-medium">
                                  AI-generated insights may be inaccurate
                                </span>
                              </div>
                            </div>
                          </div>
                        ) : (
                          <div className="text-center py-8">
                            <p className="text-sm text-slate-600">No insights available yet.</p>
                          </div>
                        )}
                      </DialogContent>
                    </Dialog>
                  </div>
                </div>
                
                <div className="flex justify-end">
                  <Button onClick={handleSaveProfile} disabled={!isProfileChanged || isUpdating}
                          className="min-w-[120px]">
                    <Save className="h-4 w-4 mr-2" />
                    {isUpdating ? "Saving..." : "Save Changes"}
                  </Button>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>
    </TooltipProvider>
  );
}
