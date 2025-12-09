"use client"

import { useState } from "react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Button } from "@/components/ui/button"
import { Badge } from "@/components/ui/badge"
import { Input } from "@/components/ui/input"
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select"
import {
  DollarSign,
  TrendingUp,
  Calendar,
  Download,
  Filter,
  Search,
  CreditCard,
  BanknoteIcon as Bank,
  Wallet,
  CheckCircle,
  Clock,
  AlertCircle,
  Plus,
  ExternalLink,
} from "lucide-react"
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table"
import { Progress } from "@/components/ui/progress"
import { motion } from "framer-motion"

export function PayoutsPage() {
  const [searchTerm, setSearchTerm] = useState("")
  const [statusFilter, setStatusFilter] = useState("all")
  const [timeFilter, setTimeFilter] = useState("all")

  const payoutStats = {
    totalEarnings: 12450,
    pendingPayouts: 2800,
    thisMonth: 3200,
    lastPayout: 1500,
    successfulReferrals: 18,
    averageBonus: 692,
  }

  const payouts = [
    {
      id: 1,
      candidate: "Sarah Johnson",
      position: "Senior Software Engineer",
      company: "Google",
      amount: 2000,
      status: "paid",
      requestDate: "2024-01-10",
      paidDate: "2024-01-25",
      paymentMethod: "Bank Transfer",
      transactionId: "TXN-2024-001",
      referralBonus: true,
    },
    {
      id: 2,
      candidate: "Michael Chen",
      position: "Product Manager",
      company: "Google",
      amount: 1800,
      status: "pending",
      requestDate: "2024-01-15",
      paidDate: null,
      paymentMethod: "PayPal",
      transactionId: null,
      referralBonus: true,
    },
    {
      id: 3,
      candidate: "Emily Davis",
      position: "UX Designer",
      company: "Google",
      amount: 1500,
      status: "processing",
      requestDate: "2024-01-12",
      paidDate: null,
      paymentMethod: "Bank Transfer",
      transactionId: null,
      referralBonus: true,
    },
    {
      id: 4,
      candidate: "David Park",
      position: "Backend Engineer",
      company: "Google",
      amount: 2200,
      status: "paid",
      requestDate: "2024-12-20",
      paidDate: "2024-01-05",
      paymentMethod: "Stripe",
      transactionId: "TXN-2024-002",
      referralBonus: true,
    },
    {
      id: 5,
      candidate: "Lisa Wang",
      position: "Frontend Developer",
      company: "Google",
      amount: 1600,
      status: "failed",
      requestDate: "2024-01-08",
      paidDate: null,
      paymentMethod: "Bank Transfer",
      transactionId: null,
      referralBonus: true,
    },
    {
      id: 6,
      candidate: "Alex Rodriguez",
      position: "Data Scientist",
      company: "Google",
      amount: 1900,
      status: "paid",
      requestDate: "2023-12-15",
      paidDate: "2023-12-30",
      paymentMethod: "PayPal",
      transactionId: "TXN-2023-045",
      referralBonus: true,
    },
  ]

  const paymentMethods = [
    {
      id: 1,
      type: "Bank Transfer",
      details: "Chase Bank ****1234",
      isDefault: true,
      icon: Bank,
    },
    {
      id: 2,
      type: "PayPal",
      details: "sarah.chen@gmail.com",
      isDefault: false,
      icon: Wallet,
    },
    {
      id: 3,
      type: "Stripe",
      details: "****4242",
      isDefault: false,
      icon: CreditCard,
    },
  ]

  const getStatusColor = (status: string) => {
    switch (status) {
      case "paid":
        return "bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-300"
      case "pending":
        return "bg-yellow-100 text-yellow-800 dark:bg-yellow-900 dark:text-yellow-300"
      case "processing":
        return "bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-300"
      case "failed":
        return "bg-red-100 text-red-800 dark:bg-red-900 dark:text-red-300"
      default:
        return "bg-gray-100 text-gray-800 dark:bg-gray-900 dark:text-gray-300"
    }
  }

  const getStatusIcon = (status: string) => {
    switch (status) {
      case "paid":
        return <CheckCircle className="h-4 w-4" />
      case "pending":
      case "processing":
        return <Clock className="h-4 w-4" />
      case "failed":
        return <AlertCircle className="h-4 w-4" />
      default:
        return <Clock className="h-4 w-4" />
    }
  }

  const filteredPayouts = payouts.filter((payout) => {
    const matchesSearch =
      payout.candidate.toLowerCase().includes(searchTerm.toLowerCase()) ||
      payout.position.toLowerCase().includes(searchTerm.toLowerCase()) ||
      payout.company.toLowerCase().includes(searchTerm.toLowerCase())
    const matchesStatus = statusFilter === "all" || payout.status === statusFilter
    const matchesTime =
      timeFilter === "all" ||
      (timeFilter === "this_month" && payout.requestDate.includes("2024-01")) ||
      (timeFilter === "last_month" && payout.requestDate.includes("2023-12"))
    return matchesSearch && matchesStatus && matchesTime
  })

  const statusCounts = {
    all: payouts.length,
    paid: payouts.filter((p) => p.status === "paid").length,
    pending: payouts.filter((p) => p.status === "pending").length,
    processing: payouts.filter((p) => p.status === "processing").length,
    failed: payouts.filter((p) => p.status === "failed").length,
  }

  return (
      <div className="space-y-6">
        {/* Header */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5 }}
          className="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4"
        >
          <div>
            <h1 className="text-3xl font-bold text-slate-900 dark:text-white">Payouts & Earnings</h1>
            <p className="text-slate-600 dark:text-slate-300 mt-1">Track your referral earnings and payment history</p>
          </div>
          <div className="flex gap-3">
            <Button variant="outline">
              <Download className="h-4 w-4 mr-2" />
              Export
            </Button>
            <Button>
              <Plus className="h-4 w-4 mr-2" />
              Add Payment Method
            </Button>
          </div>
        </motion.div>

        {/* Earnings Overview */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.1 }}
          className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6"
        >
          <Card>
            <CardContent className="p-6">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-slate-600 dark:text-slate-300">Total Earnings</p>
                  <p className="text-2xl font-bold text-slate-900 dark:text-white">
                    ${payoutStats.totalEarnings.toLocaleString()}
                  </p>
                  <p className="text-xs text-green-600 mt-1">+15% from last month</p>
                </div>
                <div className="p-3 rounded-full bg-green-100 dark:bg-green-900">
                  <DollarSign className="h-6 w-6 text-green-600" />
                </div>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-6">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-slate-600 dark:text-slate-300">Pending Payouts</p>
                  <p className="text-2xl font-bold text-slate-900 dark:text-white">
                    ${payoutStats.pendingPayouts.toLocaleString()}
                  </p>
                  <p className="text-xs text-yellow-600 mt-1">2 payments processing</p>
                </div>
                <div className="p-3 rounded-full bg-yellow-100 dark:bg-yellow-900">
                  <Clock className="h-6 w-6 text-yellow-600" />
                </div>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-6">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-slate-600 dark:text-slate-300">This Month</p>
                  <p className="text-2xl font-bold text-slate-900 dark:text-white">
                    ${payoutStats.thisMonth.toLocaleString()}
                  </p>
                  <p className="text-xs text-blue-600 mt-1">3 successful referrals</p>
                </div>
                <div className="p-3 rounded-full bg-blue-100 dark:bg-blue-900">
                  <TrendingUp className="h-6 w-6 text-blue-600" />
                </div>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-6">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-slate-600 dark:text-slate-300">Average Bonus</p>
                  <p className="text-2xl font-bold text-slate-900 dark:text-white">
                    ${payoutStats.averageBonus.toLocaleString()}
                  </p>
                  <p className="text-xs text-purple-600 mt-1">Per successful hire</p>
                </div>
                <div className="p-3 rounded-full bg-purple-100 dark:bg-purple-900">
                  <CheckCircle className="h-6 w-6 text-purple-600" />
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Monthly Goal Progress */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.2 }}
        >
          <Card>
            <CardHeader>
              <CardTitle>Monthly Earnings Goal</CardTitle>
              <CardDescription>Track your progress towards your monthly earning target</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <div className="flex justify-between text-sm">
                  <span>Progress</span>
                  <span>${payoutStats.thisMonth.toLocaleString()} / $5,000</span>
                </div>
                <Progress value={(payoutStats.thisMonth / 5000) * 100} className="h-3" />
                <div className="flex justify-between text-xs text-slate-500">
                  <span>64% complete</span>
                  <span>${5000 - payoutStats.thisMonth} remaining</span>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Payment Methods */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.3 }}
        >
          <Card>
            <CardHeader>
              <CardTitle>Payment Methods</CardTitle>
              <CardDescription>Manage how you receive your referral payments</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                {paymentMethods.map((method) => (
                  <div
                    key={method.id}
                    className={`p-4 border rounded-lg ${method.isDefault ? "border-green-500 bg-green-50 dark:bg-green-950" : ""}`}
                  >
                    <div className="flex items-center justify-between mb-2">
                      <div className="flex items-center space-x-2">
                        <method.icon className="h-5 w-5 text-slate-600" />
                        <span className="font-medium">{method.type}</span>
                      </div>
                      {method.isDefault && <Badge className="bg-green-500">Default</Badge>}
                    </div>
                    <p className="text-sm text-slate-600 dark:text-slate-300 mb-3">{method.details}</p>
                    <div className="flex space-x-2">
                      <Button variant="outline" size="sm" className="flex-1 bg-transparent">
                        Edit
                      </Button>
                      {!method.isDefault && (
                        <Button variant="outline" size="sm" className="bg-transparent">
                          Set Default
                        </Button>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Status Overview */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.4 }}
          className="grid grid-cols-2 md:grid-cols-5 gap-4"
        >
          {[
            { key: "all", label: "Total", count: statusCounts.all, color: "bg-slate-100 text-slate-800" },
            { key: "paid", label: "Paid", count: statusCounts.paid, color: "bg-green-100 text-green-800" },
            { key: "pending", label: "Pending", count: statusCounts.pending, color: "bg-yellow-100 text-yellow-800" },
            {
              key: "processing",
              label: "Processing",
              count: statusCounts.processing,
              color: "bg-blue-100 text-blue-800",
            },
            { key: "failed", label: "Failed", count: statusCounts.failed, color: "bg-red-100 text-red-800" },
          ].map((status) => (
            <Card
              key={status.key}
              className="cursor-pointer hover:shadow-md transition-shadow"
              onClick={() => setStatusFilter(status.key)}
            >
              <CardContent className="p-4 text-center">
                <div className="text-2xl font-bold text-slate-900 dark:text-white">{status.count}</div>
                <div className="text-sm text-slate-600 dark:text-slate-300">{status.label}</div>
              </CardContent>
            </Card>
          ))}
        </motion.div>

        {/* Filters */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.5 }}
        >
          <Card>
            <CardContent className="p-6">
              <div className="flex flex-col sm:flex-row gap-4">
                <div className="flex-1">
                  <div className="relative">
                    <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-slate-400 h-4 w-4" />
                    <Input
                      placeholder="Search payouts..."
                      value={searchTerm}
                      onChange={(e) => setSearchTerm(e.target.value)}
                      className="pl-10"
                    />
                  </div>
                </div>
                <Select value={statusFilter} onValueChange={setStatusFilter}>
                  <SelectTrigger className="w-full sm:w-48">
                    <SelectValue placeholder="Filter by status" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Status</SelectItem>
                    <SelectItem value="paid">Paid</SelectItem>
                    <SelectItem value="pending">Pending</SelectItem>
                    <SelectItem value="processing">Processing</SelectItem>
                    <SelectItem value="failed">Failed</SelectItem>
                  </SelectContent>
                </Select>
                <Select value={timeFilter} onValueChange={setTimeFilter}>
                  <SelectTrigger className="w-full sm:w-48">
                    <SelectValue placeholder="Filter by time" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Time</SelectItem>
                    <SelectItem value="this_month">This Month</SelectItem>
                    <SelectItem value="last_month">Last Month</SelectItem>
                    <SelectItem value="this_year">This Year</SelectItem>
                  </SelectContent>
                </Select>
                <Button variant="outline">
                  <Filter className="h-4 w-4 mr-2" />
                  More Filters
                </Button>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Payouts Table */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.6 }}
        >
          <Card>
            <CardHeader>
              <CardTitle>Payment History ({filteredPayouts.length})</CardTitle>
              <CardDescription>Complete history of your referral payments</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="overflow-x-auto">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Referral</TableHead>
                      <TableHead>Amount</TableHead>
                      <TableHead>Status</TableHead>
                      <TableHead>Payment Method</TableHead>
                      <TableHead>Request Date</TableHead>
                      <TableHead>Paid Date</TableHead>
                      <TableHead className="text-right">Actions</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {filteredPayouts.map((payout) => (
                      <TableRow key={payout.id} className="hover:bg-slate-50 dark:hover:bg-slate-800">
                        <TableCell>
                          <div>
                            <div className="font-semibold text-slate-900 dark:text-white">{payout.candidate}</div>
                            <div className="text-sm text-slate-600 dark:text-slate-300">{payout.position}</div>
                            <div className="text-xs text-slate-500 dark:text-slate-400">{payout.company}</div>
                          </div>
                        </TableCell>
                        <TableCell>
                          <div className="font-semibold text-green-600">${payout.amount.toLocaleString()}</div>
                          {payout.referralBonus && <div className="text-xs text-slate-500">Referral Bonus</div>}
                        </TableCell>
                        <TableCell>
                          <Badge className={getStatusColor(payout.status)}>
                            <div className="flex items-center space-x-1">
                              {getStatusIcon(payout.status)}
                              <span>{payout.status.charAt(0).toUpperCase() + payout.status.slice(1)}</span>
                            </div>
                          </Badge>
                        </TableCell>
                        <TableCell>
                          <div className="text-sm">{payout.paymentMethod}</div>
                        </TableCell>
                        <TableCell>
                          <div className="flex items-center text-sm text-slate-600 dark:text-slate-300">
                            <Calendar className="h-4 w-4 mr-1" />
                            {payout.requestDate}
                          </div>
                        </TableCell>
                        <TableCell>
                          {payout.paidDate ? (
                            <div className="flex items-center text-sm text-slate-600 dark:text-slate-300">
                              <Calendar className="h-4 w-4 mr-1" />
                              {payout.paidDate}
                            </div>
                          ) : (
                            <span className="text-sm text-slate-400">-</span>
                          )}
                        </TableCell>
                        <TableCell className="text-right">
                          <div className="flex justify-end space-x-2">
                            <Button variant="outline" size="sm" className="bg-transparent">
                              <ExternalLink className="h-4 w-4" />
                            </Button>
                            {payout.transactionId && (
                              <Button variant="outline" size="sm" className="bg-transparent">
                                <Download className="h-4 w-4" />
                              </Button>
                            )}
                          </div>
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Tax Information */}
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.5, delay: 0.7 }}
        >
          <Card>
            <CardHeader>
              <CardTitle>Tax Information</CardTitle>
              <CardDescription>Important tax documents and information</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <div className="flex items-center justify-between p-4 border rounded-lg">
                  <div>
                    <h4 className="font-medium">2024 Tax Year</h4>
                    <p className="text-sm text-slate-500">
                      Total earnings: ${payoutStats.totalEarnings.toLocaleString()}
                    </p>
                  </div>
                  <Button variant="outline" className="bg-transparent">
                    <Download className="h-4 w-4 mr-2" />
                    Download 1099
                  </Button>
                </div>
                <div className="flex items-center justify-between p-4 border rounded-lg">
                  <div>
                    <h4 className="font-medium">2023 Tax Year</h4>
                    <p className="text-sm text-slate-500">Total earnings: $8,750</p>
                  </div>
                  <Button variant="outline" className="bg-transparent">
                    <Download className="h-4 w-4 mr-2" />
                    Download 1099
                  </Button>
                </div>
                <div className="bg-blue-50 dark:bg-blue-950 p-4 rounded-lg">
                  <h4 className="font-medium text-blue-900 dark:text-blue-100 mb-2">Tax Reminder</h4>
                  <p className="text-sm text-blue-700 dark:text-blue-200">
                    Remember to report your referral earnings on your tax return. We&apos;ll send you a 1099 form if you earn
                    more than $600 in a tax year.
                  </p>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      </div>
  )
}
