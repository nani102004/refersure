import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle
} from "@/components/ui/alert-dialog";
import { Company } from "@/types/company";

export function RegisterDialog({
                                 company,
                                 open,
                                 onOpenChange,
                                 onConfirm,
                                 isLoading,
                               }: {
  company: Company | null
  open: boolean
  onOpenChange: (v: boolean) => void
  onConfirm: () => void
  isLoading: boolean
}) {
  return (
    <AlertDialog open={open} onOpenChange={onOpenChange}>
      <AlertDialogContent className="max-w-xl">
        <AlertDialogHeader>
          <AlertDialogTitle>
            Are you sure you want to register to {company?.name}?
          </AlertDialogTitle>
          <AlertDialogDescription>
            This will consume one credit from your company’s registration quota.
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel disabled={isLoading}>No</AlertDialogCancel>
          <AlertDialogAction
            onClick={onConfirm}
            disabled={isLoading}
          >
            {isLoading ? "Registering..." : "Yes, Register"}
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  );
}
