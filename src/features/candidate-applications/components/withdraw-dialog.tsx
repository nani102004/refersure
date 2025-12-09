import { Button } from "@/components/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog"
import { LoadingButton } from "@/components/ui/loading-button"
import { X } from "lucide-react"
import type { WithdrawDialogState } from "@/types/candidate-application"

interface WithdrawDialogProps {
  withdrawDialog: WithdrawDialogState
  onClose: () => void
  onConfirm: () => void
  isWithdrawing: boolean
}

export function WithdrawDialog({ 
  withdrawDialog, 
  onClose, 
  onConfirm, 
  isWithdrawing 
}: WithdrawDialogProps) {
  return (
    <Dialog open={withdrawDialog.open} onOpenChange={(open) => !open && onClose()}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle>Withdraw Application</DialogTitle>
          <DialogDescription>
            Are you sure you want to withdraw your referral application to{" "}
            {withdrawDialog.application?.company.name}? This action cannot be undone.
          </DialogDescription>
        </DialogHeader>
        <DialogFooter>
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <LoadingButton
            variant="destructive"
            onClick={onConfirm}
            loading={isWithdrawing}
            disabled={isWithdrawing}
          >
            <X className="h-4 w-4 mr-2" />
            Withdraw Application
          </LoadingButton>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}