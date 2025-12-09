export interface Company {
  name: string
  logoUrl: string
}

export interface CandidateApplication {
  applicationId: number
  companyId: string
  company: Company
  status: string
  lastUpdated: string
  jobLink: string
  originalStatus: string
}

export interface WithdrawDialogState {
  open: boolean
  application: CandidateApplication | null
}