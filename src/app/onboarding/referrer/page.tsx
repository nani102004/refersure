"use client";

import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { AnimatePresence, motion } from "framer-motion";
import { Form, FormControl, FormDescription, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader } from "@/components/ui/card";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { ArrowLeft, ArrowRight, Check, CheckCircle, ChevronsUpDown, Mail } from "lucide-react";
import { Stepper } from "@/components/stepper/stepper";
import { useCurrentUser } from "@/api/auth/auth.query";
import {
  useReferrerMetadata,
  useRegisterReferrer,
  useSendEmailOtp,
  useVerifyWorkEmail,
} from "@/api/registration/registration.query";
import { useCompanies } from "@/api/company/company.query";
import { PhoneInput } from "@/components/phone-input";
import { isValidPhoneNumber } from "react-phone-number-input";
import { InputOTP, InputOTPGroup, InputOTPSlot } from "@/components/ui/input-otp";
import { Popover, PopoverContent, PopoverTrigger } from "@/components/ui/popover";
import { Command, CommandEmpty, CommandGroup, CommandInput, CommandItem, CommandList } from "@/components/ui/command";
import { cn } from "@/lib/utils";


const referrerSchema = z.object({
  name: z.string().min(2, "Name is required"),
  email: z.string().email(),
  workEmail: z.string().email("Enter a valid work email"),
  phone: z
    .string()
    .optional()
    .refine(
      (val) => !val || isValidPhoneNumber(val),
      { message: "Enter a valid phone number" },
    ),
  company: z.string().min(1, "Select a company"),
  country: z.string().min(1, "Select a country"),
  department: z.string().min(1, "Select a department"),
  applicationsPerWeek: z
    .number()
    .min(3, "Minimum is 3")
    .max(20, "Maximum is 20"),
  verificationCode: z.string().min(6, "Enter the 6-digit code").optional(),
});

type ReferrerFormData = z.infer<typeof referrerSchema>

export default function ReferrerOnboarding() {
  const router = useRouter();
  const [step, setStep] = useState<1 | 2>(1);
  const [isVerifying, setIsVerifying] = useState(false);
  const [isVerified, setIsVerified] = useState(false);
  const [resendTimer, setResendTimer] = useState(0);
  const [resendCount, setResendCount] = useState(0);
  
  const { data: user } = useCurrentUser();
  const { data: metadata, isLoading: isMetadataLoading } = useReferrerMetadata();
  const { mutateAsync: sendEmailOtp } = useSendEmailOtp();
  const { mutateAsync: verifyWorkEmail } = useVerifyWorkEmail();
  const { mutateAsync: registerReferrer, isPending: isRegistering } = useRegisterReferrer();
  const { data: companies, isLoading: isCompaniesLoading } = useCompanies();
  const companyOptions = (companies ?? []).map((company) => ({
    value: company.companyId,
    label: company.name,
  }));
  
  const departmentOptions = metadata?.disciplines ?? [];
  const countryOptions = metadata?.countries ?? [];
  
  
  const form = useForm<ReferrerFormData>({
    resolver: zodResolver(referrerSchema),
    defaultValues: {
      name: "",
      email: user?.emailId,
      workEmail: "",
      phone: "",
      company: "",
      country: "",
      department: "",
      applicationsPerWeek: 3,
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
  
  useEffect(() => {
    if (user) {
      form.setValue("email", user?.emailId);
    }
  }, [form, user]);
  
  const getResendTimerDuration = (count: number) => {
    return Math.min(15 * Math.pow(2, count), 300);
  };
  
  const sendCode = async () => {
    await sendEmailOtp({
      workEmailId: form.getValues("workEmail"),
      emailId: form.getValues("email"),
      company: form.getValues("company"),
    });
    
    setResendTimer(getResendTimerDuration(resendCount));
    setResendCount(prev => prev + 1);
  };
  
  const verifyCode = async (values: ReferrerFormData) => {
    setIsVerifying(true);
    
    try {
      await verifyWorkEmail({
        workEmailId: form.getValues("workEmail"),
        companyId: form.getValues("company"),
        otpCode: values.verificationCode!,
      });
    } catch {
      setIsVerifying(false);
      return;
    }
    
    try {
      await registerReferrer({
        name: values.name,
        companyId: values.company,
        workEmailId: values.workEmail,
        countryCode: values.country.toUpperCase(),
        discipline: values.department.toUpperCase(),
        phoneNumber: values.phone || undefined,
        applicationsPerWeek: values.applicationsPerWeek,
      });
      
      setIsVerified(true);
      router.push("/referrer");
    } catch {
    } finally {
      setIsVerifying(false);
    }
  };
  
  const handleNext = async () => {
    const valid = await form.trigger([
      "name",
      "phone",
      "workEmail",
      "company",
      "country",
      "department",
      "applicationsPerWeek",
    ]);
    if (!valid) return;
    await sendCode();
    setStep(2);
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
          exit={{ opacity: 0, y: -20 }}
          transition={{ duration: 0.3 }}
          className="w-full max-w-xl"
        >
          <Card className="shadow-xl">
            <CardHeader className="text-center">
              <h2 className="text-2xl font-bold">
                {step === 1 ? "Tell us about yourself" : "Verify your work email"}
              </h2>
              <p className="text-sm text-muted-foreground mt-2">
                {step === 1
                  ? "We just need a few details to get you started."
                  : <>A verification code has been sent to <span
                    className="font-medium">{form.watch("workEmail")}</span>.</>}
              </p>
            </CardHeader>
            
            <CardContent>
              <Form {...form}>
                <form className="space-y-6" onSubmit={form.handleSubmit(verifyCode)}>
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
                            <FormLabel>Phone Number(optional)</FormLabel>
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
                        name="workEmail"
                        render={({ field }) => (
                          <FormItem>
                            <FormLabel>Work Email</FormLabel>
                            <FormControl><Input type="email" {...field} /></FormControl>
                            <FormMessage />
                          </FormItem>
                        )}
                      />
                      
                      <div className="grid md:grid-cols-2 gap-4">
                        <FormField
                          control={form.control}
                          name="company"
                          render={({ field }) => (
                            <FormItem>
                              <FormLabel>Company</FormLabel>
                              <Popover>
                                <PopoverTrigger asChild>
                                  <FormControl>
                                    <Button
                                      variant="outline"
                                      role="combobox"
                                      className={cn(
                                        "font-normal justify-between w-full",
                                        !field.value && "text-muted-foreground",
                                      )}
                                    >
                                      <span className="truncate overflow-hidden whitespace-nowrap">
                                        {field.value
                                          ? companyOptions.find(
                                            (company) => company.value === field.value,
                                          )?.label
                                          : "Select company"}
                                      </span>
                                      <ChevronsUpDown className="opacity-50" />
                                    </Button>
                                  </FormControl>
                                </PopoverTrigger>
                                <PopoverContent className=" p-0">
                                  <Command>
                                    <CommandInput
                                      disabled={isCompaniesLoading}
                                      placeholder="Search company..."
                                      className="h-9"
                                    />
                                    <CommandList>
                                      <CommandEmpty>No company found.</CommandEmpty>
                                      <CommandGroup>
                                        {companyOptions.map((company) => (
                                          <CommandItem
                                            value={company.label}
                                            key={company.value}
                                            onSelect={() => {
                                              form.setValue("company", company.value);
                                            }}
                                          >
                                            {company.label}
                                            <Check
                                              className={cn(
                                                "ml-auto",
                                                company.value === field.value
                                                  ? "opacity-100"
                                                  : "opacity-0",
                                              )}
                                            />
                                          </CommandItem>
                                        ))}
                                      </CommandGroup>
                                    </CommandList>
                                  </Command>
                                </PopoverContent>
                              </Popover>
                              <FormMessage />
                            </FormItem>
                          )}
                        />
                        <FormField
                          control={form.control}
                          name="department"
                          render={({ field }) => (
                            <FormItem>
                              <FormLabel>Department</FormLabel>
                              <Select disabled={isMetadataLoading}
                                      onValueChange={field.onChange} value={field.value}>
                                <FormControl>
                                  <SelectTrigger><SelectValue placeholder="Select department" /></SelectTrigger>
                                </FormControl>
                                <SelectContent>
                                  {departmentOptions.map((d) => (
                                    <SelectItem key={d.value} value={d.value}>{d.label}</SelectItem>
                                  ))}
                                </SelectContent>
                              </Select>
                              <FormMessage />
                            </FormItem>
                          )}
                        />
                      </div>
                      <div className="grid md:grid-cols-2 gap-4">
                        <FormField
                          control={form.control}
                          name="country"
                          render={({ field }) => (
                            <FormItem>
                              <FormLabel>Country</FormLabel>
                              <Popover>
                                <PopoverTrigger asChild>
                                  <FormControl>
                                    <Button
                                      variant="outline"
                                      role="combobox"
                                      className={cn(
                                        "font-normal justify-between w-full",
                                        !field.value && "text-muted-foreground",
                                      )}
                                    >
                                      <span className="truncate overflow-hidden whitespace-nowrap">
                                        {field.value
                                          ? countryOptions.find(
                                            (country) => country.value === field.value,
                                          )?.label
                                          : "Select country"}
                                      </span>
                                      <ChevronsUpDown className="opacity-50" />
                                    </Button>
                                  </FormControl>
                                </PopoverTrigger>
                                <PopoverContent className=" p-0">
                                  <Command>
                                    <CommandInput
                                      disabled={isMetadataLoading}
                                      placeholder="Search country..."
                                      className="h-9"
                                    />
                                    <CommandList>
                                      <CommandEmpty>No country found.</CommandEmpty>
                                      <CommandGroup>
                                        {countryOptions.map((country) => (
                                          <CommandItem
                                            value={country.label}
                                            key={country.value}
                                            onSelect={() => {
                                              form.setValue("country", country.value);
                                            }}
                                          >
                                            {country.label}
                                            <Check
                                              className={cn(
                                                "ml-auto",
                                                country.value === field.value
                                                  ? "opacity-100"
                                                  : "opacity-0",
                                              )}
                                            />
                                          </CommandItem>
                                        ))}
                                      </CommandGroup>
                                    </CommandList>
                                  </Command>
                                </PopoverContent>
                              </Popover>
                              <FormMessage />
                            </FormItem>
                          )}
                        />
                        
                        <FormField
                          control={form.control}
                          name="applicationsPerWeek"
                          render={({ field }) => (
                            <FormItem>
                              <FormLabel>Preferred weekly applications</FormLabel>
                              <Select
                                value={field.value?.toString()}
                                onValueChange={(val) => field.onChange(Number(val))}
                              >
                                <FormControl>
                                  <SelectTrigger>
                                    <SelectValue placeholder="Select number of applications" />
                                  </SelectTrigger>
                                </FormControl>
                                <SelectContent>
                                  {Array.from({ length: 18 }, (_, i) => {
                                    const value = i + 3;
                                    return (
                                      <SelectItem key={value} value={value.toString()}>
                                        {value} per week
                                      </SelectItem>
                                    );
                                  })}
                                </SelectContent>
                              </Select>
                              <FormMessage />
                            </FormItem>
                          )}
                        />
                      </div>
                      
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
                          <Mail className="h-5 w-5 mx-auto text-blue-600 mb-1" />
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
                              {isVerifying || isRegistering ? "Completing onboarding..." : "Verify & Continue"}
                            </Button>
                          </div>
                        </>
                      ) : (
                        <>
                          <CheckCircle className="h-12 w-12 text-green-500 mx-auto" />
                          <p className="text-lg font-medium">Email Verified!</p>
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