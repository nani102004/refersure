"use client";

import { CandidateApplicationsPageView } from "@/features/candidate-applications/candidate-applications-view";
import { useEffect, useState } from "react";
import { CompanyOnboardingDialog } from "@/features/company-hub/company-onboarding-dialog";

export default function CandidateApplicationsPage() {
  const [showDialog, setShowDialog] = useState(false);
  
  useEffect(() => {
    const onboarding = sessionStorage.getItem("onboarding");
    if (onboarding === "true") {
      setShowDialog(true);
    }
  }, []);
  
  const handleComplete = () => {
    sessionStorage.removeItem("onboarding");
    setShowDialog(false);
  };
  
  return (
    <>
      <CandidateApplicationsPageView />
      
      <CompanyOnboardingDialog
        open={showDialog}
        onOpenChange={handleComplete}
        onComplete={handleComplete}
      />
    </>
  );
  
}
