"use client";

import { useState } from "react";
import { useMarketplaceListings } from "@/api/marketplace/marketplace.query";
import { Card, CardContent } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Search, Star, Users } from "lucide-react";
import { motion } from "framer-motion";
import MarketplaceCandidateCard from "@/components/marketplace-candidate-card";

export default function ReferrerMarketplacePage() {
  const [searchTerm, setSearchTerm] = useState("");
  const [skillFilter, setSkillFilter] = useState("");
  const [experienceFilter, setExperienceFilter] = useState("all"); // Changed to "all"
  const [disciplineFilter, setDisciplineFilter] = useState("__all__");

  const { data: listings = [], isLoading } = useMarketplaceListings();

  const filteredListings = listings.filter((listing) => {
    const matchesSearch =
      listing.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      listing.skills?.some((skill) => skill.toLowerCase().includes(searchTerm.toLowerCase())) ||
      listing.writeUp?.toLowerCase().includes(searchTerm.toLowerCase()) ||
      listing.discipline?.toLowerCase().includes(searchTerm.toLowerCase());

    const matchesSkill =
      !skillFilter || listing.skills?.some((skill) => skill.toLowerCase().includes(skillFilter.toLowerCase()));

    const matchesExperience =
      experienceFilter === "all" || // Handle "all" case
      (experienceFilter === "0-2" && (listing.totalYearsOfExperience ?? 0) <= 2) ||
      (experienceFilter === "3-5" && (listing.totalYearsOfExperience ?? 0) >= 3 && (listing.totalYearsOfExperience ?? 0) <= 5) ||
      (experienceFilter === "6-10" && (listing.totalYearsOfExperience ?? 0) >= 6 && (listing.totalYearsOfExperience ?? 0) <= 10) ||
      (experienceFilter === "10+" && (listing.totalYearsOfExperience ?? 0) > 10);

    const matchesDiscipline = disciplineFilter === "__all__" || listing.discipline === disciplineFilter;

    return matchesSearch && matchesSkill && matchesExperience && matchesDiscipline;
  })
    .sort((a, b) => {
      return (b.resumeScore ?? 0) - (a.resumeScore ?? 0);
    });

  const uniqueDisciplines = [
    ...new Set(
      listings
        .map((l) => l.discipline)
        .filter((d): d is string => typeof d === "string" && d.trim() !== ""),
    ),
  ];

  const containerVariants = {
    hidden: { opacity: 0 },
    visible: {
      opacity: 1,
      transition: {
        staggerChildren: 0.1,
      },
    },
  };

  const itemVariants = {
    hidden: { opacity: 0, y: 20 },
    visible: { opacity: 1, y: 0 },
  };

  return (
    <div className="container mx-auto space-y-8">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.6 }}
        className="text-center space-y-4"
      >
        <div
          className="inline-flex items-center justify-center w-16 h-16 bg-gradient-to-r from-blue-500 to-indigo-600 rounded-full mb-4">
          <Users className="h-8 w-8 text-white" />
        </div>
        <h1
          className="text-3xl md:text-5xl font-bold bg-gradient-to-r from-slate-900 via-blue-800 to-indigo-800 dark:from-white dark:via-blue-200 dark:to-indigo-200 bg-clip-text text-transparent">
          Referrer Marketplace
        </h1>
        <p className="text-base md:text-lg text-slate-600 dark:text-slate-300 max-w-2xl mx-auto">
          Discover talented candidates looking for referrals at your company. Connect with the best talent and help
          them land their dream job.
        </p>
        <div className="flex items-center  flex-col sm:flex-row  gap-y-3 gap-x-6 justify-center  text-sm text-slate-500 dark:text-slate-400">
          <div className="flex items-center space-x-2">
            <div className="w-2 h-2 bg-green-500 rounded-full animate-pulse"></div>
            <span>{filteredListings.length} Active Candidates</span>
          </div>
          <div className="flex items-center space-x-2">
            <Star className="h-4 w-4 text-yellow-500" />
            <span>Premium Talent Pool</span>
          </div>
        </div>
      </motion.div>

      {/* Advanced Filters */}
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.6, delay: 0.1 }}
      >
        <Card className="border-0 shadow-xl bg-white/80 dark:bg-slate-800/80 backdrop-blur-sm">
          <CardContent className="p-8">
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-5 gap-6">
              <div className="lg:col-span-2">
                <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">
                  Search Candidates
                </label>
                <div className="relative">
                  <Search className="absolute left-4 top-1/2 transform -translate-y-1/2 text-slate-400 h-5 w-5" />
                  <Input
                    placeholder="Search by name, skills, or description..."
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                    className="pl-12 h-12 border-slate-200 dark:border-slate-600 focus:border-blue-500 focus:ring-blue-500"
                  />
                </div>
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">
                  Discipline
                </label>
                <Select value={disciplineFilter} onValueChange={setDisciplineFilter}>
                  <SelectTrigger className="h-12 border-slate-200 dark:border-slate-600">
                    <SelectValue placeholder="All Disciplines" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="__all__">All Disciplines</SelectItem>
                    {uniqueDisciplines.map((discipline) => (
                      <SelectItem key={discipline} value={discipline}>
                        {discipline}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">
                  Experience
                </label>
                <Select value={experienceFilter} onValueChange={setExperienceFilter}>
                  <SelectTrigger className="h-12 border-slate-200 dark:border-slate-600">
                    <SelectValue placeholder="All Levels" />
                  </SelectTrigger>
                  <SelectContent>
                    {/* Changed value from "" to "all" */}
                    <SelectItem value="all">All Levels</SelectItem>
                    <SelectItem value="0-2">0-2 years</SelectItem>
                    <SelectItem value="3-5">3-5 years</SelectItem>
                    <SelectItem value="6-10">6-10 years</SelectItem>
                    <SelectItem value="10+">10+ years</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div>
                <label className="block text-sm font-medium text-slate-700 dark:text-slate-300 mb-2">Skills</label>
                <Input
                  placeholder="Filter by skill"
                  value={skillFilter}
                  onChange={(e) => setSkillFilter(e.target.value)}
                  className="h-12 border-slate-200 dark:border-slate-600 focus:border-blue-500 focus:ring-blue-500"
                />
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Results Summary */}
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        transition={{ duration: 0.6, delay: 0.2 }}
        className="flex items-center justify-between"
      >
        <div className="text-slate-600 dark:text-slate-300">
          Showing <span className="font-semibold text-slate-900 dark:text-white">{filteredListings.length}</span>{" "}
          candidates
        </div>
      </motion.div>

      {/* Candidates Grid */}
      <motion.div
        variants={containerVariants}
        initial="hidden"
        animate="visible"
        className="grid grid-cols-1 lg:grid-cols-2 gap-8"
      >
        {isLoading ? (
          <div className="col-span-full flex items-center justify-center py-20">
            <div className="text-center space-y-4">
              <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600 mx-auto"></div>
              <p className="text-slate-600 dark:text-slate-300">Loading candidates...</p>
            </div>
          </div>
        ) : filteredListings.length === 0 ? (
          <div className="col-span-full text-center py-20">
            <div className="space-y-4">
              <div
                className="w-16 h-16 bg-slate-100 dark:bg-slate-700 rounded-full flex items-center justify-center mx-auto">
                <Users className="h-8 w-8 text-slate-400" />
              </div>
              <h3 className="text-xl font-semibold text-slate-900 dark:text-white">No candidates found</h3>
              <p className="text-slate-500 dark:text-slate-400">Try adjusting your search criteria or filters</p>
            </div>
          </div>
        ) : (
          filteredListings.map((candidate) => (
            <motion.div key={candidate.marketplaceListingId} variants={itemVariants}>
              <MarketplaceCandidateCard candidate={candidate} />
            </motion.div>
          ))
        )}
      </motion.div>
    </div>
  );
}