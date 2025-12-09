export type ApplicationStatus = 
  | "MATCHING"
  | "ASSIGNED"
  | "COMPLETED"
  | "UNFIT"
  | "JOB_EXPIRED"
  | "WITHDRAWN"
  | "REQUEST_ALREADY_PROCESSED"
  | "RETRIES_EXCEEDED"
  | "SLA_BREACHED"
  | "REFERRER_UNAVAILABLE"

export interface WorkExperience {
  company: string
  role: string
  duration: string
}

export interface Candidate {
  name: string
  email: string
  phone: string
  experience: number
  education: string
  skills: string[]
  workExperience: WorkExperience[]
  portfolio?: string
  linkedin?: string
  github?: string
  candidateScore: number 
}

export interface Application {
  id: string
  candidate: {
    name: string
    email: string
    phone: string
    experience: number
    education: string
    skills: string[]
    workExperience: {
      company: string
      role: string
      duration: string
      location?: string
      description?: string
      totalMonths?: number
    }[]
    educationList: {
      institute: string
    }[]
    portfolio?: string
    linkedin?: string
    github?: string
    projects?: {
      name: string
      skills_or_tech_used: string[]
      description: string
    }[]
    candidateScore: number   
  }
  position: string
  department: string
  status: ApplicationStatus
  jobOpeningUrl: string
  writeUp: string
  requestDate: string
  lastUpdated: string
  resume: string
  priority?: string
}