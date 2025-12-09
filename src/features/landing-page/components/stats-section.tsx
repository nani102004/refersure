"use client"

export default function StatsSection() {
  const stats = [
    { value: "50,000+", label: "Active Users", color: "text-blue-600" },
    { value: "87%", label: "Success Rate", color: "text-green-600" },
    { value: "500+", label: "Partner Companies", color: "text-purple-600" },
    { value: "$5M+", label: "Paid in Rewards", color: "text-orange-600" },
  ]

  return (
    <section className="py-16 bg-white dark:bg-slate-900">
      <div className="container mx-auto px-4">
        <div className="grid grid-cols-2 md:grid-cols-4 gap-8">
          {stats.map((stat, index) => (
            <div key={index} className="text-center">
              <div className={`text-3xl font-bold ${stat.color} mb-2`}>{stat.value}</div>
              <div className="text-slate-600 dark:text-slate-300">{stat.label}</div>
            </div>
          ))}
        </div>
      </div>
    </section>
  )
}