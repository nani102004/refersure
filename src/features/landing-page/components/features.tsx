"use client"

import { Card, CardContent } from "@/components/ui/card"
import { Users, TrendingUp, Shield, DollarSign, Building2, Zap } from "lucide-react"
import { motion } from "framer-motion"

const features = [
  {
    icon: Users,
    title: "Verified Network",
    description: "Connect with verified employees from top companies like Google, Amazon, Microsoft, and more.",
    color: "text-blue-600",
    bgColor: "bg-blue-100 dark:bg-blue-900",
  },
  {
    icon: TrendingUp,
    title: "Higher Success Rate",
    description: "85% of referred candidates get interviews compared to 3% through traditional applications.",
    color: "text-green-600",
    bgColor: "bg-green-100 dark:bg-green-900",
  },
  {
    icon: Shield,
    title: "Secure & Trusted",
    description: "All referrers are verified employees. Your data is protected with enterprise-grade security.",
    color: "text-purple-600",
    bgColor: "bg-purple-100 dark:bg-purple-900",
  },
  {
    icon: DollarSign,
    title: "Earn Rewards",
    description: "Referrers earn up to $2,000 per successful hire. Multiple payout options available.",
    color: "text-orange-600",
    bgColor: "bg-orange-100 dark:bg-orange-900",
  },
  {
    icon: Building2,
    title: "Top Companies",
    description: "Access to 500+ partner companies including FAANG and Fortune 500 organizations.",
    color: "text-indigo-600",
    bgColor: "bg-indigo-100 dark:bg-indigo-900",
  },
  {
    icon: Zap,
    title: "Fast Process",
    description: "Get referred within 48 hours. Average time to interview is just 2 weeks.",
    color: "text-pink-600",
    bgColor: "bg-pink-100 dark:bg-pink-900",
  },
]

export default function FeaturesSection() {
  return (
    <section id="features" className="py-20 bg-slate-50 dark:bg-slate-800">
      <div className="container mx-auto px-4">
        <div className="text-center mb-16">
          <h2 className="text-3xl md:text-4xl font-bold text-slate-900 dark:text-white mb-4">
            Why Choose Refersure?
          </h2>
          <p className="text-xl text-slate-600 dark:text-slate-300 max-w-2xl mx-auto">
            The most trusted platform connecting job seekers with employee referrers
          </p>
        </div>
        
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
          {features.map((feature, index) => (
            <motion.div
              key={index}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: index * 0.1 }}
            >
              <Card className="p-6 hover:shadow-lg transition-all duration-300 hover:-translate-y-1">
                <CardContent className="p-0">
                  <div className={`w-12 h-12 ${feature.bgColor} rounded-lg flex items-center justify-center mb-4`}>
                    <feature.icon className={`h-6 w-6 ${feature.color}`} />
                  </div>
                  <h3 className="text-xl font-semibold mb-2">{feature.title}</h3>
                  <p className="text-slate-600 dark:text-slate-300">{feature.description}</p>
                </CardContent>
              </Card>
            </motion.div>
          ))}
        </div>
      </div>
    </section>
  )
}