"use client"

import '@splidejs/react-splide/css/core';
import CTASection from './components/call-to-action';
import CompanyLogos from './components/company-logos';
import FeaturesSection from './components/features';
import Footer from './components/footer';
import Header from './components/header';
import HeroSection from './components/hero-section';
import HowItWorksSection from './components/how-it-works';
import PricingSection from './components/pricing';
import StatsSection from './components/stats-section';
import TestimonialsSection from './components/testimonials';

export default function LandingPageView() {

  return (
<>
<Header/>
<HeroSection/>
<CompanyLogos/>
<StatsSection/>
<FeaturesSection/>
<HowItWorksSection/>
<TestimonialsSection/>
<PricingSection/>
<CTASection/>
<Footer/>
</>
  )
}