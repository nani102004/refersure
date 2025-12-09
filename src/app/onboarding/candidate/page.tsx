"use client";

import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import { useEffect, useState } from "react";
import { AnimatePresence, motion } from "framer-motion";
import { Form, FormControl, FormDescription, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader } from "@/components/ui/card";
import { ArrowLeft, ArrowRight, CheckCircle, Phone, Upload } from "lucide-react";
import { useRouter } from "next/navigation";
import { Stepper } from "@/components/stepper/stepper";
import { useCurrentUser } from "@/api/auth/auth.query";
import { useRegisterCandidate, useSendPhoneOtp, useVerifyPhoneOtp } from "@/api/registration/registration.query";
import { PhoneInput } from "@/components/phone-input";
import { isValidPhoneNumber } from "react-phone-number-input";
import { InputOTP, InputOTPGroup, InputOTPSlot } from "@/components/ui/input-otp";

const candidateSchema = z.object({
  name: z.string().min(2, "Name is required"),
  email: z.string().email(),
  phone: z
    .string()
    .refine((val) => isValidPhoneNumber(val || ""), {
      message: "Enter a valid phone number",
    }),
  linkedin: z.string().optional(),
  resume: z.instanceof(File, { message: "Resume is required" }),
  verificationCode: z.string().min(6, "Enter 6-digit code"),
});

type CandidateFormData = z.infer<typeof candidateSchema>;

export default function CandidateOnboarding() {
  const [step, setStep] = useState<1 | 2>(1);
  const [isVerifying, setIsVerifying] = useState(false);
  const [isVerified, setIsVerified] = useState(false);
  const [resendTimer, setResendTimer] = useState(0);
  const [resendCount, setResendCount] = useState(0);
  const router = useRouter();
  
  const { data: user } = useCurrentUser();
  const { mutateAsync: sendPhoneOtp } = useSendPhoneOtp();
  const { mutateAsync: verifyPhoneOtp } = useVerifyPhoneOtp();
  const { mutateAsync: registerCandidate, isPending: isRegistering } = useRegisterCandidate();
  
  
  const form = useForm<CandidateFormData>({
    resolver: zodResolver(candidateSchema),
    defaultValues: {
      name: "",
      email: user?.emailId,
      phone: "",
      linkedin: "",
      resume: undefined,
    },
  });
  
  useEffect(() => {
    if (!resendTimer || resendTimer <= 0) return;
    const timer = setInterval(
      () => setResendTimer((t) => t - 1),
      1000
    );
    return () => clearInterval(timer);
  }, [resendTimer]);
  
  const handleNext = async () => {
    const valid = await form.trigger(["name", "phone", "resume"]);
    if (!valid) return;
    await sendCode();
    setStep(2);
  };
  
  useEffect(() => {
    if (user) {
      form.setValue("email", user?.emailId);
    }
  }, [form, user]);
  
  const getResendTimerDuration = (count: number) => {
    return Math.min(15 * Math.pow(2, count), 300);
  };
  
  const sendCode = async () => {
    await sendPhoneOtp({ phoneNumber: form.getValues("phone"), userType: "CANDIDATE" });
    
    setResendTimer(getResendTimerDuration(resendCount));
    setResendCount(prev => prev + 1);
  };
  
  const handleVerification = async (values: CandidateFormData) => {
    setIsVerifying(true);
    
    try {
      await verifyPhoneOtp({
        phoneNumber: values.phone,
        otpCode: values.verificationCode!,
      });
    } catch {
      setIsVerifying(false);
      return;
    }
    
    try {
      await registerCandidate({
        name: values.name,
        linkedInUrl: values.linkedin,
        phoneNumber: values.phone,
        resume: values.resume,
      });
      
      setIsVerified(true);
      router.push("/candidate");
    } catch {
    } finally {
      setIsVerifying(false);
    }
  };
  
  return (
    <div
      className="min-h-screen bg-gradient-to-br from-slate-50 to-slate-100 dark:from-slate-900 dark:to-slate-800 flex flex-col items-center justify-center p-4">
      <div className="mb-8">
        <Stepper step={step} />
      </div>
      
      <AnimatePresence mode="wait">
        <motion.div
          key={step}
          initial={{ opacity: 0, y: 30 }}
          animate={{ opacity: 1, y: 0 }}
          exit={{ opacity: 0, y: -30 }}
          transition={{ duration: 0.3 }}
          className="w-full max-w-xl"
        >
          <Card className="shadow-xl">
            <CardHeader className="text-center">
              <h2 className="text-2xl font-bold">
                {step === 1 ? "Tell us about yourself" : "Verify your phone number"}
              </h2>
              <p className="text-sm text-muted-foreground mt-2">
                {step === 1
                  ? "We’ll use this info to match you with referral opportunities."
                  : <>A verification code has been sent to your <span className="font-medium">{form.watch("phone")}</span>.</>}
              </p>
            </CardHeader>
            
            <CardContent>
              <Form {...form}>
                <form className="space-y-6" onSubmit={form.handleSubmit(handleVerification)}>
                  {step === 1 && (
                    <>
                        <FormField
                          control={form.control}
                          name="name"
                          render={({ field }) => (
                            <FormItem>
                              <FormLabel>Name</FormLabel>
                              <FormControl><Input {...field} /></FormControl>
                              <FormMessage />
                            </FormItem>
                          )}
                        />
                        
                        <FormField
                          control={form.control}
                          name="phone"
                          render={({ field }) => (
                            <FormItem>
                              <FormLabel>Phone Number</FormLabel>
                              <FormControl>
                                <PhoneInput
                                  value={field.value}
                                  onChange={field.onChange}
                                  defaultCountry="IN"
                                  international={true}
                                  className="w-full"
                                />
                              </FormControl>
                              <FormMessage />
                            </FormItem>
                          )}
                        />
                      
                      <FormField
                        control={form.control}
                        name="email"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel>Email</FormLabel>
                            <FormControl>
                              <Input {...field} disabled />
                            </FormControl>
                            <FormDescription>
                              This is your account email.
                            </FormDescription>
                          </FormItem>
                        )}
                      />
                      
                      <FormField
                        control={form.control}
                        name="linkedin"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel>LinkedIn (optional)</FormLabel>
                            <FormControl><Input type="url" {...field} /></FormControl>
                          </FormItem>
                        )}
                      />
                      
                      <FormField
                        control={form.control}
                        name="resume"
                        render={({ field: { onChange, value } }) => (
                          <FormItem>
                            <FormLabel>Resume</FormLabel>
                            
                            {/* Hidden input with label as trigger */}
                            <label
                              htmlFor="resume-upload"
                              className="cursor-pointer border border-dashed border-slate-300 p-6 rounded-md bg-slate-50 hover:bg-slate-100 flex flex-col items-center text-center transition-colors"
                            >
                              <Upload className="mb-2 text-slate-500 h-6 w-6" />
                              <p className="text-sm">
                                {value ? `Selected: ${value.name}` : "Click to upload your resume (PDF, DOC)"}
                              </p>
                              <Input
                                id="resume-upload"
                                type="file"
                                accept=".pdf,.doc,.docx"
                                className="hidden"
                                onChange={(e) => onChange(e.target.files?.[0])}
                              />
                            </label>
                            <FormMessage />
                          </FormItem>
                        )}
                      />
                      <div className="flex justify-between pt-4">
                        <Button type="button" variant="outline" onClick={() => router.push("/onboarding")}>
                          <ArrowLeft className="h-4 w-4 mr-2" />
                          Back
                        </Button>
                        <Button type="button" onClick={handleNext}>
                          Continue
                          <ArrowRight className="ml-2 h-4 w-4" />
                        </Button>
                      </div>
                    </>
                  )}
                  
                  {step === 2 && (
                    <div className="space-y-6 text-center">
                      {!isVerified ? (
                        <>
                          <Phone className="h-5 w-5 mx-auto text-blue-600 mb-1" />
                          {/* OTP Input Boxes */}
                          <FormField
                            control={form.control}
                            name="verificationCode"
                            render={({ field }) => (
                              <FormItem className="flex flex-col items-center gap-2">
                                <FormControl>
                                  <InputOTP maxLength={6} {...field}>
                                    <InputOTPGroup>
                                      <InputOTPSlot index={0} />
                                      <InputOTPSlot index={1} />
                                      <InputOTPSlot index={2} />
                                      <InputOTPSlot index={3} />
                                      <InputOTPSlot index={4} />
                                      <InputOTPSlot index={5} />
                                    </InputOTPGroup>
                                  </InputOTP>
                                </FormControl>
                                <FormMessage />
                              </FormItem>
                            )}
                          />
                          
                          <div className="text-sm text-muted-foreground mt-2">
                            {resendCount > 2 ? (
                              <p className="text-red-500 text-center">
                                Limit reached. Try again after 30 minutes.
                              </p>
                            ) : resendTimer > 0 ? (
                              <p>
                                Resend otp in{" "}
                                <span className="font-medium">
                                  {resendTimer}s
                                </span>
                              </p>
                            ) : (
                              <Button
                                type="button"
                                variant="link"
                                className="p-0 h-auto"
                                onClick={sendCode}
                              >
                                Resend OTP
                              </Button>
                            )}
                          </div>
                          
                          <div className="flex justify-between pt-4">
                            <Button
                              variant="outline"
                              type="button"
                              onClick={() => setStep(1)}
                            >
                              <ArrowLeft className="h-4 w-4 mr-2" />
                              Back
                            </Button>
                            
                            <Button type="submit" disabled={isVerifying || isRegistering}>
                              {(isVerifying || isRegistering)
                                ? "Completing onboarding..."
                                : "Verify & Continue"}
                            </Button>
                          </div>
                        </>
                      ) : (
                        <>
                          <CheckCircle className="h-12 w-12 text-green-500 mx-auto" />
                          <p className="text-lg font-medium">Phone Verified!</p>
                          <p className="text-sm text-muted-foreground">Redirecting...</p>
                        </>
                      )}
                    </div>
                  )}
                
                </form>
              </Form>
            </CardContent>
          </Card>
        </motion.div>
      </AnimatePresence>
    </div>
  );
}
