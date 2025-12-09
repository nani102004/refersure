"use client"

import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { ArrowRight } from "lucide-react"
import Link from "next/link"
import { HeroHighlight, Highlight } from "@/components/ui/hero-highlight"
import { motion } from "framer-motion"

export default function HeroSection() {
  return (
    <section className="relative">
      <HeroHighlight>
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5 }}
          className="text-center py-20 px-4"
        >
          <Badge variant="secondary" className="mb-4">
            🚀 Trusted by 50,000+ professionals
          </Badge>
          <h1 className="text-4xl md:text-6xl font-bold text-slate-900 dark:text-white mb-6">
            Get Your Dream Job Through{" "}
            <Highlight className="text-black dark:text-white">Employee Referrals</Highlight>
          </h1>
          <p className="text-xl text-slate-600 dark:text-slate-300 mb-8 max-w-3xl mx-auto">
            Connect with employees at top companies. Get referred to your dream job or earn money by referring
            qualified candidates. Join the most trusted referral platform.
          </p>
          <div className="flex flex-col sm:flex-row gap-4 justify-center">
            <Link href="/auth">
              <Button size="lg" className="text-lg px-8">
                Start Your Journey <ArrowRight className="ml-2 h-5 w-5" />
              </Button>
            </Link>
            <Button size="lg" variant="outline" className="text-lg px-8 bg-transparent">
              Watch Demo
            </Button>
          </div>
        </motion.div>
      </HeroHighlight>
    </section>
  )
}