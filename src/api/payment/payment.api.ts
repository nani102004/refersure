import axios from "@/lib/axios";

export interface PaymentRequest {
  planId: string;
  international?: boolean;
}

export interface PaymentResponse {
  orderId: string;
  amount: number;
  currency: string;
  key: string;
}

export const createPayment = async (data: PaymentRequest): Promise<PaymentResponse> => {
  const res = await axios.post<PaymentResponse>("/payment/create", data);
  return res.data;
};

export const verifyPayment = async (paymentDetails: Record<string, string>): Promise<boolean> => {
  const res = await axios.post<boolean>("/payment/verify", paymentDetails);
  return res.data;
};
