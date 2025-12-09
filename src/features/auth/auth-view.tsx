"use client";

import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import Link from "next/link";
import { motion } from "framer-motion";
import { Briefcase, Loader2, TrendingUp, Users } from "lucide-react";
import { useLoginWithGoogle, useLoginWithLinkedIn } from "@/api/auth/auth.query";
import Image from "next/image";
import { toast } from "sonner";

export default function AuthView() {
  const loginGoogle = useLoginWithGoogle();
  const loginLinkedIn = useLoginWithLinkedIn();
  
  const isGoogleLoading = loginGoogle.isPending;
  const isLinkedInLoading = loginLinkedIn.isPending;
  const isLoading = isGoogleLoading || isLinkedInLoading;
  
  const handleGoogleLogin = async () => {
    try {
      await loginGoogle.mutateAsync();
      toast.success("Welcome", {
        description: "You have been successfully authenticated with Google.",
      });
    } catch (error) {
      console.error(error);
      toast.error("Authentication failed", {
        description: "Google authentication failed. Please try again.",
      });
    }
  };
  
  const handleLinkedInLogin = async () => {
    try {
      await loginLinkedIn.mutateAsync();
      toast.success("Welcome!", {
        description: "You have been successfully authenticated with LinkedIn.",
      });
    } catch (error) {
      console.error(error);
      toast.error("Authentication failed", {
        description: "LinkedIn authentication failed. Please try again.",
      });
    }
  };
  
  return (
    <div
      className="min-h-dvh bg-gradient-to-br from-slate-50 via-white to-slate-100 dark:from-slate-900 dark:via-slate-900 dark:to-slate-800">
      <div className="grid lg:grid-cols-2 min-h-dvh">
        
        <motion.div
          initial={{ opacity: 0, x: -50 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.8 }}
          className="hidden lg:flex flex-col justify-center items-center bg-gradient-to-br from-blue-600 via-purple-600 to-indigo-700 text-white p-12 relative overflow-hidden"
        >
          {/* Background Pattern */}
          <div
            className={`absolute inset-0 bg-[url('data:image/svg+xml,%3Csvg width="60" height="60" viewBox="0 0 60 60" xmlns="http://www.w3.org/2000/svg"%3E%3Cg fill="none" fill-rule="evenodd"%3E%3Cg fill="%23ffffff" fill-opacity="0.1"%3E%3Ccircle cx="30" cy="30" r="2"/%3E%3C/g%3E%3C/g%3E%3C/svg%3E')] opacity-20`} />
          
          <div className="relative z-10 max-w-md text-center">
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.8, delay: 0.2 }}
              className="mb-8"
            >
              <h1 className="text-4xl font-bold mb-6 leading-tight">
                Your Dream Job Awaits
              </h1>
              <p className="text-xl text-blue-100 leading-relaxed">
                Connect with top professionals and unlock exclusive job opportunities through trusted referrals
              </p>
            </motion.div>
        
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.8, delay: 0.4 }}
              className="space-y-6"
            >
              <div className="flex items-center justify-center space-x-8">
                <div className="text-center">
                  <div className="bg-white/10 backdrop-blur-sm rounded-full p-4 mb-2 inline-block">
                    <Users className="h-8 w-8" />
                  </div>
                  <p className="text-sm text-blue-100">10,000+ Professionals</p>
                </div>
                <div className="text-center">
                  <div className="bg-white/10 backdrop-blur-sm rounded-full p-4 mb-2 inline-block">
                    <Briefcase className="h-8 w-8" />
                  </div>
                  <p className="text-sm text-blue-100">500+ Companies</p>
                </div>
                <div className="text-center">
                  <div className="bg-white/10 backdrop-blur-sm rounded-full p-4 mb-2 inline-block">
                    <TrendingUp className="h-8 w-8" />
                  </div>
                  <p className="text-sm text-blue-100">95% Success Rate</p>
                </div>
              </div>
              
              <div className="bg-white/10 backdrop-blur-sm rounded-lg p-6 border border-white/20">
                <p className="text-sm italic text-blue-100 mb-2">
                  &#34;Refersure helped me land my dream job at a Fortune 500 company within 2 weeks!&#34;
                </p>
                <p className="text-xs text-blue-200">- Sarah K., Software Engineer</p>
              </div>
            </motion.div>
          </div>
        </motion.div>
        
        {/* Right Side - Authentication Card */}
        <div className="flex items-center justify-center p-4 lg:p-8">
          <div className="w-full max-w-lg">
            <motion.div
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.6 }}
            >
              <Card className="border-0 shadow-xl backdrop-blur-sm dark:bg-slate-800/90">
                <CardHeader className="text-center pb-8 pt-12">
                  <div className="flex flex-col items-center justify-center space-y-4 mb-6">
                    <div className="bg-gradient-to-r from-blue-600 to-purple-600 p-3 rounded-2xl">
                      <Image
                        src="/logo.png"
                        alt="Refersure Logo"
                        height={48}
                        width={48}
                        className="brightness-0 invert"
                      />
                    </div>
                    <span
                      className="text-3xl font-bold bg-gradient-to-r from-blue-600 to-purple-600 bg-clip-text text-transparent">
                      Refersure
                    </span>
                  </div>
                  <CardTitle className="text-2xl lg:text-3xl font-bold text-slate-800 dark:text-white mb-3">
                    Get started
                  </CardTitle>
                  <CardDescription className="text-base text-slate-600 dark:text-slate-400 leading-relaxed">
                    Connect with your professional account to join thousands of professionals finding their dream jobs
                  </CardDescription>
                </CardHeader>
                
                <CardContent className="px-8 lg:px-12 pb-12">
                  <div className="space-y-4">
                    {/* Google Login Button */}
                    <Button
                      variant="outline"
                      size="lg"
                      className="w-full h-14 text-base font-medium border-2 border-gray-200 hover:border-gray-300 hover:bg-gray-50 dark:border-slate-700 dark:hover:border-slate-600 dark:hover:bg-slate-700 bg-white dark:bg-slate-800 transition-all duration-200 hover:shadow-lg hover:scale-[1.02] active:scale-[0.98]"
                      onClick={handleGoogleLogin}
                      disabled={isLoading}
                    >
                      {isGoogleLoading ? (
                        <Loader2 className="mr-3 h-5 w-5 animate-spin" />
                      ) : (
                        <svg className="mr-3 h-6 w-6" viewBox="0 0 24 24">
                          <path
                            fill="#4285F4"
                            d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"
                          />
                          <path
                            fill="#34A853"
                            d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"
                          />
                          <path
                            fill="#FBBC05"
                            d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"
                          />
                          <path
                            fill="#EA4335"
                            d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"
                          />
                        </svg>
                      )}
                      Continue with Google
                    </Button>
                    
                    {/* LinkedIn Login Button */}
                    <Button
                      size="lg"
                      className="w-full h-14 text-base font-medium bg-[#0A66C2] hover:bg-[#004182] text-white transition-all duration-200 hover:shadow-lg hover:scale-[1.02] active:scale-[0.98]"
                      onClick={handleLinkedInLogin}
                      disabled={isLoading}
                    >
                      {isLinkedInLoading ? (
                        <Loader2 className="mr-3 h-5 w-5 animate-spin" />
                      ) : (
                        <svg
                          className="mr-3 h-6 w-6"
                          fill="currentColor"
                          viewBox="0 0 24 24"
                        >
                          <path
                            d="M20.447 20.452h-3.554v-5.569c0-1.328-.027-3.037-1.852-3.037-1.853 0-2.136 1.445-2.136 2.939v5.667H9.351V9h3.414v1.561h.046c.477-.9 1.637-1.85 3.37-1.85 3.601 0 4.267 2.37 4.267 5.455v6.286zM5.337 7.433c-1.144 0-2.063-.926-2.063-2.065 0-1.138.92-2.063 2.063-2.063 1.14 0 2.064.925 2.064 2.063 0 1.139-.925 2.065-2.064 2.065zm1.782 13.019H3.555V9h3.564v11.452zM22.225 0H1.771C.792 0 0 .774 0 1.729v20.542C0 23.227.792 24 1.771 24h20.451C23.2 24 24 23.227 24 22.271V1.729C24 .774 23.2 0 22.222 0h.003z"
                          />
                        </svg>
                      )}
                      Continue with LinkedIn
                    </Button>
                  </div>
                  
                  <div className="text-center text-xs text-slate-500 dark:text-slate-400 mt-8 leading-relaxed">
                    By continuing, you agree to our{" "}
                    <Link href="/terms"
                          className="text-blue-600 hover:text-blue-800 dark:text-blue-400 dark:hover:text-blue-300 hover:underline font-medium">
                      Terms of Service
                    </Link>{" "}
                    and{" "}
                    <Link href="/privacy"
                          className="text-blue-600 hover:text-blue-800 dark:text-blue-400 dark:hover:text-blue-300 hover:underline font-medium">
                      Privacy Policy
                    </Link>
                  </div>
                </CardContent>
              </Card>
            </motion.div>
          </div>
        </div>
      </div>
    </div>
  );
}