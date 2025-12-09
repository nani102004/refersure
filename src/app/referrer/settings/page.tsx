"use client"

import { useState, useEffect } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { User, Save, Info } from "lucide-react"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/components/ui/tooltip"
import { toast } from "sonner"
import { useCompanies } from "@/api/company/company.query";
import { useCurrentUser } from "@/api/auth/auth.query"
import { useUpdateProfile } from "@/api/profile/profile.query"

import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select"

export default function ReferrerSettingsPage() {
  const { data: user, isLoading: isLoadingUser } = useCurrentUser();
  const { mutate: updateProfile, isPending: isUpdating } = useUpdateProfile();
  const { data: companies } = useCompanies();
  
  const [profileData, setProfileData] = useState({
    name: "",
    email: "",
    phone: "",
    workEmailId: "",
    companyId: "",
    maxRequestsPerWeek: 5,
    originalName: "",
    originalMaxRequests: 5,
  });
  
  useEffect(() => {
    if (user) {
      setProfileData({
        name: user.name || "",
        email: user.emailId || "",
        phone: user.phoneNumber || "",
        workEmailId: user.workEmailId || "",
        companyId: user.companyId || "",
        maxRequestsPerWeek: user.maxRequestsPerWeek ?? 3,
        originalName: user.name || "",
        originalMaxRequests: user.maxRequestsPerWeek ?? 3,
      });
    }
  }, [user]);
  
  const companyName = companies?.find(c => c.companyId === profileData.companyId)?.name || "";
  
  const handleSaveProfile = () => {
    if (!user?.userId) {
      toast.error("User not found");
      return;
    }
    if (profileData.maxRequestsPerWeek < 3) {
      toast.error("Minimum 3 applications per week required");
      return;
    }
    if (profileData.maxRequestsPerWeek > 99) {
      toast.error("Maximum 99 applications per week allowed");
      return;
    }
    updateProfile({
      userId: user.userId,
      data: {
        name: profileData.name,
        maxRequestsPerWeek: profileData.maxRequestsPerWeek,
      },
    }, {
      onSuccess: () => {
        toast.success("Your profile information has been saved successfully");
        setProfileData((prev) => ({
          ...prev,
          originalName: prev.name,
          originalMaxRequests: prev.maxRequestsPerWeek,
        }));
      },
      onError: () => {
        toast.error("Failed to update profile");
      }
    });
  };
  
  const isProfileChanged =
    profileData.name !== profileData.originalName ||
    profileData.maxRequestsPerWeek !== profileData.originalMaxRequests;
  
  const isValidMaxApplications = profileData.maxRequestsPerWeek >= 3 && profileData.maxRequestsPerWeek <= 99;
  
  if (isLoadingUser) {
    return <div className="flex items-center justify-center py-8">Loading...</div>;
  }
  
  return (
    <TooltipProvider>
      <div className="space-y-6">
        {/* Header */}
        <div>
          <h1 className="text-3xl font-bold text-slate-900 dark:text-white">Settings</h1>
          <p className="text-slate-600 dark:text-slate-300 mt-1">Manage your account settings and preferences</p>
        </div>
        
        {/* Profile Information */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center space-x-2">
              <User className="h-5 w-5" />
              <span>Profile Information</span>
            </CardTitle>
            <CardDescription>Update your personal information</CardDescription>
          </CardHeader>
          <CardContent className="space-y-6">
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
              {/* Name */}
              <div className="space-y-2">
                <Label htmlFor="name">Name</Label>
                <Input
                  id="name"
                  value={profileData.name}
                  onChange={(e) => setProfileData({ ...profileData, name: e.target.value })}
                />
              </div>
              
              <div className="space-y-2">
                <Label htmlFor="maxApplications">Max Applications per Week</Label>
                <Select
                  value={profileData.maxRequestsPerWeek.toString()}
                  onValueChange={(val) =>
                    setProfileData({ ...profileData, maxRequestsPerWeek: Number(val) })
                  }
                >
                  <SelectTrigger className="w-[220px]">
                    <SelectValue placeholder="Select number of applications" />
                  </SelectTrigger>
                  <SelectContent>
                    {Array.from({ length: 18 }, (_, i) => {
                      const value = i + 3;
                      return (
                        <SelectItem key={value} value={value.toString()}>
                          {value} per week
                        </SelectItem>
                      );
                    })}
                  </SelectContent>
                </Select>
              </div>
              
              
              {/* Email (disabled) */}
              <div className="space-y-2">
                <Label htmlFor="email">Email</Label>
                <Input id="email" type="email" value={profileData.email} disabled className="bg-slate-50" />
                <p className="text-xs text-slate-500">Email cannot be changed</p>
              </div>
              
              {/* Phone (disabled) */}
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
              </div>
              
              {/* Work Email (disabled) */}
              <div className="space-y-2">
                <div className="flex items-center space-x-2">
                  <Label htmlFor="workEmail">Work Email</Label>
                  <Tooltip>
                    <TooltipTrigger>
                      <Info className="h-4 w-4 text-slate-400" />
                    </TooltipTrigger>
                    <TooltipContent>
                      <p>Work email cannot be changed</p>
                    </TooltipContent>
                  </Tooltip>
                </div>
                <Input id="workEmail" type="email" value={profileData.workEmailId} disabled className="bg-slate-50" />
              </div>
              
              {/* Company (disabled) */}
              <div className="space-y-2">
                <div className="flex items-center space-x-2">
                  <Label htmlFor="company">Company</Label>
                  <Tooltip>
                    <TooltipTrigger>
                      <Info className="h-4 w-4 text-slate-400" />
                    </TooltipTrigger>
                    <TooltipContent>
                      <p>Company cannot be changed</p>
                    </TooltipContent>
                  </Tooltip>
                </div>
                <Input id="company" value={companyName} disabled className="bg-slate-50" />
              </div>
              
              {/* Save button */}
              <div className="flex items-end justify-end">
                <Button onClick={handleSaveProfile} disabled={!isProfileChanged || !isValidMaxApplications || isUpdating}>
                  <Save className="h-4 w-4 mr-2" />
                  {isUpdating ? "Saving..." : "Save Profile"}
                </Button>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>
    </TooltipProvider>
  );
}
