import { Button } from "@/components/ui/button"
import { Plus } from "lucide-react"
import Link from "next/link"

export function PageHeader() {
  return (
    <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between space-y-4 sm:space-y-0">
      <div>
        <h1 className="text-3xl font-bold text-slate-900 dark:text-white">
          Applications Dashboard
        </h1>
        <p className="text-slate-600 dark:text-slate-300 mt-1">
          Track and manage your referral applications
        </p>
      </div>
      <Link href="/candidate/company">
        <Button>
          <Plus className="h-4 w-4 mr-2" />
          New Application
        </Button>
      </Link>
    </div>
  )
}