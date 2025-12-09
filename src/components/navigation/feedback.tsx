import React, { useState } from "react";
import { useForm } from "react-hook-form";
import { MessageCircle } from "lucide-react";
import {
    Dialog,
    DialogTrigger,
    DialogContent,
} from "@/components/ui/dialog";
import {
    Form,
    FormField,
    FormItem,
    FormLabel,
    FormControl,
    FormDescription,
    FormMessage,
} from "@/components/ui/form";
import { Button } from "@/components/ui/button";
import { useSubmitFeedback } from "@/api/feedback/feedback.query";
import {
    Tooltip,
    TooltipProvider,
    TooltipTrigger,
    TooltipContent,
} from "@/components/ui/tooltip";
import { UserRoles } from "@/constants/userRoles";
type FeedbackFormValues = {
    feedback: string;
    userCurrentRole: string;
};

const MAX_CHARS = 160;

export function FeedBack({ isCandidate = false }: { isCandidate: boolean }) {
    const [open, setOpen] = useState(false);
    const { mutateAsync } = useSubmitFeedback();
    const userCurrentRole = isCandidate ? UserRoles.CANDIDATE : UserRoles.REFERRER;
    const form = useForm<FeedbackFormValues>({
        defaultValues: { "feedback": "", "userCurrentRole": userCurrentRole },
    });
    const feedbackValue = form.watch("feedback") || "";
    React.useEffect(() => {
        if (open) {
            form.setValue("userCurrentRole", userCurrentRole);
        }
    }, [open, isCandidate, form]);

    const onSubmit = async (data: FeedbackFormValues) => {
        await mutateAsync(data);
        setOpen(false);
        form.reset();
    };

    const handleCancel = () => {
        setOpen(false);
        form.reset();
    };

    return (
        <TooltipProvider>
            <Dialog open={open} onOpenChange={setOpen} modal={true}>
                <Tooltip>
                    <DialogTrigger asChild>
                        <TooltipTrigger asChild>
                            <Button
                                variant="ghost"
                                size="icon"
                                className="relative size-10 [&_svg]:size-[1.125rem] rounded-full hover:bg-slate-100 transition-all duration-200 group"
                                aria-label="Send Feedback"
                            >
                                <MessageCircle />
                            </Button>
                        </TooltipTrigger>
                    </DialogTrigger>
                    <TooltipContent side="top">
                        <p>Send Feedback</p>
                    </TooltipContent>
                </Tooltip>
                <DialogContent className="w-[700px] py-6 px-6 rounded-xl">
                    <Form {...form}>
                        <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
                            <FormField
                                name="feedback"
                                control={form.control}
                                rules={{
                                    required: "Please provide your feedback.",
                                    maxLength: {
                                        value: MAX_CHARS,
                                        message: `Please limit your feedback to ${MAX_CHARS} characters.`,
                                    },
                                }}
                                render={({ field, fieldState }) => (
                                    <FormItem>
                                        <FormLabel htmlFor="feedback" className="font-semibold text-base">
                                            Feedback
                                        </FormLabel>
                                        <FormControl>
                                            <textarea
                                                id="feedback"
                                                {...field}
                                                rows={4}
                                                maxLength={MAX_CHARS}
                                                className="w-full rounded-2xl border border-[#4A60A1] px-4 py-3 text-base focus:outline-none focus:border-[#4A60A1] resize-none"
                                                placeholder="We would love to hear from you!"
                                                aria-invalid={!!fieldState.error}
                                            />
                                        </FormControl>
                                        <div className="flex justify-between items-center mt-1">
                                            <FormDescription className="text-gray-400 text-sm">
                                            </FormDescription>
                                            <span className="text-gray-400 text-xs">
                                                {MAX_CHARS - feedbackValue.length} character(s) left
                                            </span>
                                        </div>
                                        <FormMessage />
                                    </FormItem>
                                )}
                            />
                            <input type="hidden" {...form.register("userCurrentRole")} />
                            <div className="flex gap-2 justify-end">
                                <Button type="button" variant="outline" onClick={handleCancel}>
                                    Cancel
                                </Button>
                                <Button type="submit" variant="default">
                                    Submit
                                </Button>
                            </div>
                        </form>
                    </Form>
                </DialogContent>
            </Dialog>
        </TooltipProvider>
    );
}
