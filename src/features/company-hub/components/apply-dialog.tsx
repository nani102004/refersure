"use client";

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Upload, Loader2, Sparkles, Pencil } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Company } from "@/types/company";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import {
  applicationSchema,
  ApplicationFormValues,
} from "@/schema/validation/application";
import {
  Form,
  FormField,
  FormItem,
  FormLabel,
  FormControl,
  FormMessage,
} from "@/components/ui/form";
import {
  Tooltip,
  TooltipProvider,
  TooltipTrigger,
  TooltipContent,
} from "@/components/ui/tooltip";
import Link from "next/link";
import {useGenerateWriteup} from "@/api/writeup/writeup.query";
import { getErrorMessage } from "@/utils/get-error-message";

export function ApplyDialog({
                              company,
                              open,
                              onOpenChange,
                              onSubmit,
                              isLoading,
                              resumeURL,
                            }: {
  company: Company | null;
  open: boolean;
  onOpenChange: (v: boolean) => void;
  onSubmit: (data: ApplicationFormValues) => void;
  isLoading: boolean;
  resumeURL: string | null | undefined;
}) {
  const form = useForm<ApplicationFormValues>({
    resolver: zodResolver(applicationSchema),
    defaultValues: {
      jobUrl: "",
      writeup: "",
      resume: null,
    },
  });
  
  const {
    mutate: generateWriteup,
    isPending: isGenerating,
  } = useGenerateWriteup();
  
  const handleSubmit = (data: ApplicationFormValues) => {
    if (!data.resume && !resumeURL) {
      form.setError("resume", {
        type: "manual",
        message: "Resume is required",
      });
      return;
    }
    onSubmit(data);
    form.reset({
      jobUrl: "",
      writeup: "",
      resume: null,
    });
  };
  
  const handleAIClick = () => {
    if (!company?.companyId) return;
    generateWriteup(company.companyId, {
      onSuccess: (response) => {
        form.setValue("writeup", response, { shouldValidate: true });
      },
      onError: (error) => {
        form.setError("writeup", {
          type: "manual",
          message: getErrorMessage(error, "Failed to generate write-up. Please try again."),
        });
      },
    });
  };
  
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent>
        <DialogHeader>
          <DialogTitle className="font-medium">
            Apply to <span className="font-bold">{company?.name}</span>
          </DialogTitle>
          <DialogDescription>
            This will consume <b className="text-primary">one</b> credit from your application’s quota.
          </DialogDescription>
        </DialogHeader>
        
        <Form {...form}>
          <form
            onSubmit={form.handleSubmit(handleSubmit)}
            className="space-y-4 mt-2"
          >
            {/* Job URL */}
            <FormField
              control={form.control}
              name="jobUrl"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Job URL</FormLabel>
                  <FormControl>
                    <Input placeholder="https://..." {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            
            {/* Write-up with AI */}
            <FormField
              control={form.control}
              name="writeup"
              render={({ field }) => (
                <FormItem>
                  <div className="flex items-center justify-between">
                    <FormLabel>AI generated write-up</FormLabel>
                    <TooltipProvider>
                      <Tooltip>
                        <TooltipTrigger asChild>
                          <button
                            type="button"
                            onClick={handleAIClick}
                            disabled={isGenerating}
                            className="text-muted-foreground hover:text-primary"
                          >
                            {isGenerating ? (
                              <Loader2 className="h-4 w-4 animate-spin" />
                            ) : (
                              <svg
                                className="w-4 h-4"
                                viewBox="0 0 24 24"
                                fill="none"
                              >
                                <defs>
                                  <linearGradient
                                    id="sparkleGradient"
                                    x1="0%"
                                    y1="0%"
                                    x2="100%"
                                    y2="0%"
                                  >
                                    <stop offset="0%" stopColor="#a855f7" />
                                    <stop offset="50%" stopColor="#ec4899" />
                                    <stop offset="100%" stopColor="#3b82f6" />
                                  </linearGradient>
                                </defs>
                                <Sparkles stroke="url(#sparkleGradient)" />
                              </svg>
                            )}
                          </button>
                        </TooltipTrigger>
                        <TooltipContent side="top">
                          <p>Generate write-up with AI</p>
                        </TooltipContent>
                      </Tooltip>
                    </TooltipProvider>
                  </div>
                  <FormControl>
                    <Textarea
                      placeholder="Tell us why you're interested..."
                      rows={6}
                      {...field}
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <FormField
              control={form.control}
              name="resume"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Resume</FormLabel>
                  <FormControl>
                    <div className="flex flex-col gap-2">
                      {resumeURL && !field.value ? (
                        <div className="flex items-center gap-2">
                          <Link
                            href={resumeURL}
                            target="_blank"
                            rel="noopener noreferrer"
                            className="text-sm text-blue-600 underline"
                          >
                            {resumeURL.split("/").pop()?.split("_").slice(1).join("_")}
                          </Link>
                          
                          <Input
                            id="resume-upload"
                            type="file"
                            accept=".pdf,.doc,.docx"
                            onChange={(e) => field.onChange(e.target.files?.[0] ?? null)}
                            className="hidden"
                          />
                          
                          <TooltipProvider>
                            <Tooltip>
                              <TooltipTrigger asChild>
                                <Button
                                  type="button"
                                  variant="ghost"
                                  size="icon"
                                  className="h-5 w-5 text-muted-foreground p-0"
                                  onClick={() => document.getElementById("resume-upload")?.click()}
                                >
                                  <Pencil className="h-4 w-4" />
                                  <span className="sr-only">Update Resume</span>
                                </Button>
                              </TooltipTrigger>
                              <TooltipContent side="top">
                                <p>Update resume</p>
                              </TooltipContent>
                            </Tooltip>
                          </TooltipProvider>
                        </div>
                      ) : (
                        <label
                          htmlFor="resume-upload"
                          className="flex items-center gap-2 cursor-pointer text-sm font-medium"
                        >
                          <Upload className="h-4 w-4" />
                          {field.value?.name || "Upload Resume"}
                          <Input
                            id="resume-upload"
                            type="file"
                            accept=".pdf,.doc,.docx"
                            onChange={(e) => field.onChange(e.target.files?.[0] ?? null)}
                            className="hidden"
                          />
                        </label>
                      )}
                    </div>
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />
            <div className="flex justify-end gap-3 pt-2">
              <Button variant="outline" type="button" onClick={() => {
                form.reset()
                onOpenChange(false)
              }}>
                Cancel
              </Button>
              <Button type="submit" disabled={isLoading}>
                {isLoading && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                Submit Application
              </Button>
            </div>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  );
}
