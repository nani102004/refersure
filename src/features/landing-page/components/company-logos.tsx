"use client"

import Image from "next/image"
import { Splide, SplideSlide } from '@splidejs/react-splide';
import { AutoScroll } from '@splidejs/splide-extension-auto-scroll';
import '@splidejs/react-splide/css/core';

const companies = [
  "Google.jpeg",
  "Amazon.jpg",
  "Microsoft.jpg",
  "Apple.png",
  "Meta.png",
  "Netflix.png",
  "Tesla.png",
  "Uber.png",
  "Airbnb.png",
  "Flipkart.jpg",
  "Spotify.png",
  "Adobe.png",
  "Salesforce.png",
  "Oracle.jpg",
  "IBM.png",
  "Intel.png",
  "Nvidia.png",
  "Paypal.png",
  "Zoom.png",
  "Slack.png",
  "Dropbox.png",
  "X.webp",
  "Linkedin.png",
  "Pinterest.png",
  "Snapchat.jpg",
  "Reddit.png",
  "Discord.png",
  "AMD.jpg",
  "Notion.png",
  "Canva.png",
]

export default function CompanyLogos() {
  return (
    <section className="py-12 bg-white/50 dark:bg-slate-900/50">
      <div className="container mx-auto ">
        <div className="text-center mb-8">
          <p className="text-slate-600 dark:text-slate-300 text-xl font-medium">
            Trusted by employees at top companies worldwide
          </p>
        </div>
        <div className="relative">
          <Splide
            options={{
              type: "loop",
              drag: false,
              arrows: false,
              pagination: false,
              autoScroll: {
                pauseOnHover: true,
                pauseOnFocus: false,
                rewind: true,
                speed: 1,
              },
              fixedWidth: "250px"
            }}
            extensions={{ AutoScroll }}
            aria-label="Company Logos"
          >
            {companies.map((company, index) => (
              <SplideSlide key={`logo-${company}-${index}`}>
                <div className="h-16 w-32  flex justify-center items-center">
                  <Image
                    src={`/running-logos/${company}`}
                    alt={`${company} logo`}
                    width={150}
                    height={105}
                    className="h-full w-full object-contain px-1"
                    onError={(e) => {
                      const target = e.target as HTMLImageElement;
                      target.style.display = "none";
                      const parent = target.parentElement;
                      if (parent) {
                        parent.innerHTML = `<div class="h-full w-full px-3 bg-slate-200 dark:bg-slate-700 rounded flex items-center justify-center text-xs font-medium text-slate-600 dark:text-slate-300 truncate">${company}</div>`;
                      }
                    }}
                  />
                </div>
              </SplideSlide>
            ))}
          </Splide>
        </div>
      </div>
    </section>
  )
}