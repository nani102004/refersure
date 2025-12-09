import { cn } from "@/lib/utils";
import { CheckCircle } from "lucide-react";

function Stepper({ step }: { step: number }) {
  return (
    <div className="flex items-center justify-center space-x-4 text-sm">
      <StepDot active={step === 1} complete={step > 1}>1</StepDot>
      <StepBar complete={step > 1} />
      <StepDot active={step === 2} complete={false}>2</StepDot>
    </div>
  )
}

function StepDot({ children, active, complete }: { children: React.ReactNode, active?: boolean, complete?: boolean }) {
  const base = "w-8 h-8 rounded-full flex items-center justify-center font-medium transition-colors"
  const cls = complete
    ? "bg-green-600 text-white"
    : active
      ? "bg-blue-600 text-white"
      : "bg-slate-200 text-slate-600"
  return <div className={cn(base, cls)}>{complete ? <CheckCircle className="h-4 w-4" /> : children}</div>
}

function StepBar({ complete }: { complete?: boolean }) {
  return (
    <div className={cn("w-16 h-1 mx-2", complete ? "bg-green-600" : "bg-slate-200")} />
  )
}


export { Stepper  }