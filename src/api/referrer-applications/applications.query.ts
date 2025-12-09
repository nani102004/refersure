import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { getReferrerApplications, getResumeUrl, updateApplicationStatus } from "./applications.api";
import { Application, ApplicationStatus } from "@/types/applications";
import { toast } from "sonner";
import { getErrorMessage } from "@/utils/get-error-message";

export const useReferrerApplications = (referrerId: string | undefined) => {
  return useQuery({
    queryKey: ["referrer-applications"],
    queryFn: () => referrerId ? getReferrerApplications(referrerId).then(mapApplications) : Promise.resolve([]),
    enabled: !!referrerId,
  })
}

export const useUpdateApplicationStatus = () => {
  const queryClient = useQueryClient()
  
  return useMutation({
    mutationFn: ({ applicationId, status }: { applicationId: string; status: ApplicationStatus }) =>
      updateApplicationStatus(applicationId, status),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["referrer-applications"] });
      toast.success(`Application updated successfully!`);
    },
    onError: async (error) => {
      toast.error(getErrorMessage(error, "Something went wrong"))
    }
  })
}

export const useResumeUrl = (filename: string | undefined) => {
  return useQuery({
    queryKey: ["resume", filename],
    queryFn: () => filename ? getResumeUrl(filename) : Promise.resolve(""),
    enabled: !!filename,
  })
}

// @ts-expect-error backend
function mapApplications(backendData): Application[] {
  // @ts-expect-error backend
  return backendData.map((item) => {
    const latestEducation =
      item.education && item.education.length > 0
        ? [...item.education]
        .sort((a, b) => {
          const aEnd = a.end_date === "Present" ? "9999" : a.end_date || ""
          const bEnd = b.end_date === "Present" ? "9999" : b.end_date || ""
          return bEnd.localeCompare(aEnd)
        })[0]?.institute || ""
        : ""
    
    let linkedin: string | undefined = item.linkedInUrl || undefined
    let github: string | null = null
    let portfolio: string | undefined = undefined
    
    ;(item.socials || []).forEach((url: string) => {
      if (url.includes("github.com")) github = url
      else if (url.includes("linkedin.com")) linkedin = url
      else portfolio = url
    })
    
    const workExperience =
      // @ts-expect-error backend
      item.experience?.map((exp) => ({
        company: exp.company,
        role: exp.role,
        duration:
          exp.start_date && exp.end_date
            ? `${exp.start_date} - ${exp.end_date}`
            : "",
        location: exp.location,
        description: exp.description,
        totalMonths: exp.total_months_worked,
      })) || []
    
    return {
      id: item.applicationId,
      candidate: {
        name: item.name,
        email: item.emailId,
        phone: item.phoneNumber,
        experience: item.totalYearsOfExperience,
        education: latestEducation,
        skills: item.skills || [],
        educationList: item.education || [],
        workExperience,
        linkedin,
        github,
        portfolio,
        projects: item.projects || [],
        candidateScore: item.resumeScore,
      },
      department: item.discipline,
      status: item.status as ApplicationStatus,
      jobOpeningUrl: item.jobLink || "",
      writeUp: item.writeUp,
      requestDate: item.createdAt,
      lastUpdated: item.updatedAt,
      resume: item.resumeUrl,
      priority: undefined,
    }
  })
}