"use client"

import { Card, CardContent } from "@/components/ui/card"
import { Star } from "lucide-react"
import { motion } from "framer-motion"

const testimonials = [
  {
    name: "Sarah Chen",
    role: "Software Engineer at Google",
    avatar: "SC",
    rating: 5,
    content:
      "Got my dream job at Google through Refersure! The process was smooth and the referrer was incredibly helpful. Highly recommend to anyone looking for their next opportunity.",
    gradient: "from-blue-400 to-purple-500",
  },
  {
    name: "Mike Rodriguez",
    role: "Senior Engineer at Amazon",
    avatar: "MR",
    rating: 5,
    content:
      "I've earned over $8,000 referring qualified candidates. It's a great way to help others while earning extra income. The platform makes it so easy to manage everything.",
    gradient: "from-green-400 to-blue-500",
  },
  {
    name: "Alex Thompson",
    role: "Product Manager at Microsoft",
    avatar: "AT",
    rating: 5,
    content:
      "The platform is user-friendly and the verification process gives me confidence in the quality of candidates. I've made 15 successful referrals so far!",
    gradient: "from-purple-400 to-pink-500",
  },
  {
    name: "Emily Davis",
    role: "Data Scientist at Meta",
    avatar: "ED",
    rating: 5,
    content:
      "Found my current role through a referral on Refersure. The referrer provided great insights about the company culture and interview process.",
    gradient: "from-orange-400 to-red-500",
  },
  {
    name: "David Kim",
    role: "DevOps Engineer at Netflix",
    avatar: "DK",
    rating: 5,
    content:
      "As a referrer, I love how the platform matches me with relevant candidates. The quality of applicants is consistently high.",
    gradient: "from-teal-400 to-blue-500",
  },
  {
    name: "Lisa Wang",
    role: "UX Designer at Spotify",
    avatar: "LW",
    rating: 5,
    content:
      "The referral process was transparent and efficient. Got multiple interview opportunities within a month of joining.",
    gradient: "from-pink-400 to-purple-500",
  },
]

export default function TestimonialsSection() {
  return (
    <section id="testimonials" className="py-20 bg-slate-50 dark:bg-slate-800">
      <div className="container mx-auto px-4">
        <div className="text-center mb-16">
          <h2 className="text-3xl md:text-4xl font-bold text-slate-900 dark:text-white mb-4">Success Stories</h2>
          <p className="text-xl text-slate-600 dark:text-slate-300">
            Hear from professionals who transformed their careers
          </p>
        </div>
        
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8">
          {testimonials.map((testimonial, index) => (
            <motion.div
              key={index}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ duration: 0.5, delay: index * 0.1 }}
            >
              <Card className="p-6 h-full hover:shadow-lg transition-all duration-300">
                <CardContent className="p-0">
                  <div className="flex items-center mb-4">
                    {[...Array(testimonial.rating)].map((_, i) => (
                      <Star key={i} className="h-4 w-4 text-yellow-400 fill-current" />
                    ))}
                  </div>
                  <p className="text-slate-600 dark:text-slate-300 mb-4 line-clamp-4">&quot;{testimonial.content}&quot;</p>
                  <div className="flex items-center">
                    <div
                      className={`w-10 h-10 bg-gradient-to-r ${testimonial.gradient} rounded-full flex items-center justify-center text-white font-bold`}
                    >
                      {testimonial.avatar}
                    </div>
                    <div className="ml-3">
                      <div className="font-semibold">{testimonial.name}</div>
                      <div className="text-sm text-slate-500">{testimonial.role}</div>
                    </div>
                  </div>
                </CardContent>
              </Card>
            </motion.div>
          ))}
        </div>
      </div>
    </section>
  )
}