import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Search } from "lucide-react";

export function CompanyFilters({
  searchTerm,
  setSearchTerm,
  industryFilter,
  setIndustryFilter,
  sizeFilter,
  setSizeFilter,
  industryOptions,
  sizeOptions,
}: {
  searchTerm: string
  setSearchTerm: (v: string) => void
  industryFilter: string
  setIndustryFilter: (v: string) => void
  sizeFilter: string
  setSizeFilter: (v: string) => void
  industryOptions: string[]
  sizeOptions: string[]
}) {

  const validIndustryOptions = industryOptions
    .filter((i): i is string => i != null)
    .map(i => i.trim())
    .filter(i => i !== "");

  const validSizeOptions = sizeOptions
    .filter((s): s is string => s != null)
    .map(s => s.trim())
    .filter(s => s !== "");

  return (
    <div className="flex flex-col lg:flex-row gap-4">
      <div className="flex-1 relative">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 h-4 w-4" />
        <Input
          placeholder="Search companies..."
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          className="pl-10"
        />
      </div>
      
      <Select value={industryFilter} onValueChange={setIndustryFilter}>
        <SelectTrigger className="w-full lg:w-48">
          <SelectValue placeholder="Filter by Industry" />
        </SelectTrigger>
        <SelectContent>
          <SelectItem value="all">All Industries</SelectItem>
          {validIndustryOptions.map(i => (
            <SelectItem key={i} value={i.toLowerCase()}>
              {i}
            </SelectItem>
          ))}
        </SelectContent>
      </Select>
      
      <Select value={sizeFilter} onValueChange={setSizeFilter}>
        <SelectTrigger className="w-full lg:w-48">
          <SelectValue placeholder="Filter by Size" />
        </SelectTrigger>
        <SelectContent>
          <SelectItem value="all">All Sizes</SelectItem>
          {validSizeOptions.map(s => (
            <SelectItem key={s} value={s}>
              {s}
            </SelectItem>
          ))}
        </SelectContent>
      </Select>
    </div>
  );
}