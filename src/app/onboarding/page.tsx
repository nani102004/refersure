"use client";

import { useRouter } from "next/navigation";
import { motion } from "framer-motion";
import { Card, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Briefcase, Sparkles, Users } from "lucide-react";

export default function RoleSelection() {
  const router = useRouter();
  
  return (
    <div
      className="min-h-screen bg-gradient-to-br from-slate-50 to-slate-100 dark:from-slate-900 dark:to-slate-800 flex items-center justify-center px-4 py-10">
      <div className="w-full max-w-5xl space-y-12 text-center">
        {/* Welcoming Header */}
        <motion.div
          initial={{ opacity: 0, y: 25 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.7 }}
        >
          <div className="flex justify-center mb-4">
            <div className="bg-blue-100 dark:bg-blue-900 text-blue-600 dark:text-blue-300 p-3 rounded-full shadow-md">
              <Sparkles className="h-6 w-6" />
            </div>
          </div>
          <h1 className="text-3xl md:text-4xl font-bold text-slate-800 dark:text-white mb-3">
            Welcome to Refersure ✨
          </h1>
          <p className="text-slate-600 dark:text-slate-300 text-base md:text-lg max-w-2xl mx-auto">
            Whether you&#39;re looking for your dream job or helping others find theirs, you're in the right place.
          </p>
        </motion.div>
        
        {/* Role Options */}
        <motion.div
          initial={{ opacity: 0, scale: 0.98 }}
          animate={{ opacity: 1, scale: 1 }}
          transition={{ duration: 0.5 }}
          className="grid grid-cols-1 md:grid-cols-2 gap-6"
        >
          {/* Job Seeker */}
          <Card
            onClick={() => router.push("/onboarding/candidate")}
            className="cursor-pointer hover:shadow-xl hover:-translate-y-1 transition-all duration-300 border-2 hover:border-blue-500 group"
          >
            <CardHeader className="text-center space-y-4">
              <div
                className="w-16 h-16 bg-blue-100 dark:bg-blue-900 rounded-full flex items-center justify-center mx-auto group-hover:bg-blue-200 dark:group-hover:bg-blue-800 transition-colors">
                <Users className="h-8 w-8 text-blue-600 dark:text-blue-400" />
              </div>
              <div>
                <CardTitle className="font-semibold">I&#39;m a Job Seeker</CardTitle>
                <CardDescription className="text-base text-slate-600 dark:text-slate-300">
                  Discover hidden job opportunities and get referred by insiders.
                </CardDescription>
              </div>
            </CardHeader>
          </Card>
          
          {/* Referrer */}
          <Card
            onClick={() => router.push("/onboarding/referrer")}
            className="cursor-pointer hover:shadow-xl hover:-translate-y-1 transition-all duration-300 border-2 hover:border-green-500 group"
          >
            <CardHeader className="text-center space-y-4">
              <div
                className="w-16 h-16 bg-green-100 dark:bg-green-900 rounded-full flex items-center justify-center mx-auto group-hover:bg-green-200 dark:group-hover:bg-green-800 transition-colors">
                <Briefcase className="h-8 w-8 text-green-600 dark:text-green-400" />
              </div>
              <div>
                <CardTitle className="font-semibold">I&#39;m an Employee</CardTitle>
                <CardDescription className="text-base text-slate-600 dark:text-slate-300">
                  Help talented people get hired — and earn rewards for every success.
                </CardDescription>
              </div>
            </CardHeader>
          </Card>
        </motion.div>
      </div>
    </div>
  );
}
