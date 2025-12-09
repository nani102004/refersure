import { z } from "zod";

export const applicationSchema = z.object({
  jobUrl: z.string().url({ message: "Please enter a valid URL" }),
  writeup: z.string().min(1, "Write-up is required"),
  resume: z.any().optional(),
});

export type ApplicationFormValues = z.infer<typeof applicationSchema>;
