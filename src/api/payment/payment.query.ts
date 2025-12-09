import { useMutation } from "@tanstack/react-query";
import { createPayment, PaymentRequest, PaymentResponse, verifyPayment } from "@/api/payment/payment.api";
import { toast } from "sonner";

export const useCreatePayment = () => {
  return useMutation<PaymentResponse, Error, PaymentRequest>({
    mutationFn: createPayment,
    onSuccess: () => {},
    onError: () => {
      toast.error("Payment creation failed", {
        description: "Please try again later.",
      });
    },
  });
};

export const useVerifyPayment = () => {
  return useMutation<boolean, Error, Record<string, string>>({
    mutationFn: verifyPayment,
    onSuccess: (success) => {
      if (success) {
        toast.success("Payment verified successfully!");
      } else {
        toast.error("Payment verification failed", {
          description: "Invalid or tampered payment details.",
        });
      }
    },
    onError: () => {
      toast.error("Verification failed", {
        description: "Something went wrong while verifying payment.",
      });
    },
  });
};
