import { Button } from "@/components/ui/button"
import { Clock, XCircle, CheckCircle, FileX } from "lucide-react"
import Link from "next/link"

interface EmptyStateProps {
  tab: string
}

export function EmptyState({ tab }: EmptyStateProps) {
  const getEmptyStateContent = () => {
    switch (tab) {
      case "active":
        return {
          icon: <Clock className="h-12 w-12 text-slate-400" />,
          title: "You do not have any active apps",
          description: "Apply to more jobs",
          buttonText: "Apply to more jobs",
          buttonLink: "/candidate/marketplace",
        }
      case "inactive":
        return {
          icon: <XCircle className="h-12 w-12 text-slate-400" />,
          title: "You do not have any inactive apps",
          description: null,
          buttonText: null,
          buttonLink: null,
        }
      case "completed":
        return {
          icon: <CheckCircle className="h-12 w-12 text-slate-400" />,
          title: "Check back again to see your completed referrals.",
          description: "Apply to more jobs",
          buttonText: "Apply to more jobs",
          buttonLink: "/candidate/marketplace",
        }
      default:
        return {
          icon: <FileX className="h-12 w-12 text-slate-400" />,
          title: "No applications found",
          description: null,
          buttonText: null,
          buttonLink: null,
        }
    }
  }

  const content = getEmptyStateContent()

  return (
    <div className="flex flex-col items-center justify-center py-12 px-4">
      {content.icon}
      <h3 className="mt-4 text-lg font-medium text-slate-900 dark:text-white">
        {content.title}
      </h3>
      {content.description && (
        <p className="mt-2 text-sm text-slate-500 dark:text-slate-400">
          {content.description}
        </p>
      )}
      {content.buttonText && content.buttonLink && (
        <Link href={content.buttonLink} className="mt-4">
          <Button>{content.buttonText}</Button>
        </Link>
      )}
    </div>
  )
}