"use client"

interface StepProps {
  step: number
  title: string
  description: string
  color: string
}

function Step({ step, title, description, color }: StepProps) {
  return (
    <div className="flex items-start space-x-4">
      <div className={`w-8 h-8 ${color} text-white rounded-full flex items-center justify-center font-bold flex-shrink-0`}>
        {step}
      </div>
      <div>
        <h4 className="font-semibold mb-1">{title}</h4>
        <p className="text-slate-600 dark:text-slate-300">{description}</p>
      </div>
    </div>
  )
}

export default function HowItWorksSection() {
  const candidateSteps = [
    {
      step: 1,
      title: "Sign Up & Create Profile",
      description: "Create your profile, upload your resume, and set your preferences",
    },
    {
      step: 2,
      title: "Browse & Register",
      description: "Explore companies and register for referrals at your target organizations",
    },
    {
      step: 3,
      title: "Get Referred",
      description: "Connect with referrers and get your application submitted with insider support",
    },
  ]

  const referrerSteps = [
    {
      step: 1,
      title: "Verify Employment",
      description: "Verify your work email and company details to join our trusted network",
    },
    {
      step: 2,
      title: "Review Candidates",
      description: "Browse qualified candidates and review their profiles and applications",
    },
    {
      step: 3,
      title: "Earn Rewards",
      description: "Get paid up to $2,000 when your referrals get hired successfully",
    },
  ]

  return (
    <section className="py-20 bg-white dark:bg-slate-900">
      <div className="container mx-auto px-4">
        <div className="text-center mb-16">
          <h2 className="text-3xl md:text-4xl font-bold text-slate-900 dark:text-white mb-4">How It Works</h2>
          <p className="text-xl text-slate-600 dark:text-slate-300">
            Simple steps to get your dream job or start earning
          </p>
        </div>
        
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-12">
          {/* For Candidates */}
          <div>
            <h3 className="text-2xl font-bold mb-6 text-center text-blue-600">For Job Seekers</h3>
            <div className="space-y-6">
              {candidateSteps.map((item) => (
                <Step
                  key={item.step}
                  step={item.step}
                  title={item.title}
                  description={item.description}
                  color="bg-blue-600"
                />
              ))}
            </div>
          </div>
          
          {/* For Referrers */}
          <div>
            <h3 className="text-2xl font-bold mb-6 text-center text-green-600">For Referrers</h3>
            <div className="space-y-6">
              {referrerSteps.map((item) => (
                <Step
                  key={item.step}
                  step={item.step}
                  title={item.title}
                  description={item.description}
                  color="bg-green-600"
                />
              ))}
            </div>
          </div>
        </div>
      </div>
    </section>
  )
}