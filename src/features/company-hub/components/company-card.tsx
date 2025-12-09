import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { CheckCircle, FileText, Plus } from "lucide-react";
import Image from "next/image";
import type { Company } from "@/types/company";
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/components/ui/tooltip";

export function CompanyCard({
                              company,
                              onRegister,
                              onApply,
                              disableApply = false,
                              disableRegister = false,
                            }: {
  company: Company;
  onRegister: (company: Company) => void;
  onApply: (company: Company) => void;
  disableApply?: boolean;
  disableRegister?: boolean;
}) {
  return (
    <Card className="hover:shadow-xl transition-transform duration-300 hover:scale-[1.02] cursor-pointer h-full flex flex-col">
      <CardHeader>
        <div className="flex items-start justify-between">
          <div className="flex items-center space-x-3">
            {company.logoUrl ? (
              <Image
                src={company.logoUrl}
                alt={`${company.name} logo`}
                height={48}
                width={48}
                className="w-12 h-12 rounded-lg object-cover"
              />
            ) : (
              <div className="w-12 h-12 bg-gradient-to-r from-blue-500 to-purple-600 rounded-lg flex items-center justify-center text-white font-bold text-lg">
                {company.name.charAt(0)}
              </div>
            )}
            <div>
              <CardTitle className="text-lg">{company.name}</CardTitle>
              <div className="flex items-center flex-wrap gap-2 mt-1">
                <Badge variant="secondary">{company.industryType}</Badge>
                <Badge variant="outline">{company.size}</Badge>
              </div>
            </div>
          </div>
        </div>
      </CardHeader>
      
      <CardContent className="flex flex-col flex-1">
        <div className="space-y-4 flex-1">
          <p className="text-sm text-slate-600 dark:text-slate-300 line-clamp-3">
            {company.description}
          </p>
          
          <div>
            <p className="text-sm font-medium text-slate-900 dark:text-white mb-2">Benefits:</p>
            <TooltipProvider>
              <div className="flex flex-wrap gap-1">
                {company.benefits.slice(0, 2).map((b, i) => (
                  <Badge key={i} variant="outline" className="text-xs">
                    {b}
                  </Badge>
                ))}
                {company.benefits.length > 2 && (
                  <Tooltip>
                    <TooltipTrigger asChild>
                      <Badge variant="outline" className="text-xs cursor-pointer">
                        +{company.benefits.length - 2} more
                      </Badge>
                    </TooltipTrigger>
                    <TooltipContent>
                      <div className="flex flex-col gap-1">
                        {company.benefits.slice(2).map((b, i) => (
                          <Badge key={i} variant="outline" className="text-xs">
                            {b}
                          </Badge>
                        ))}
                      </div>
                    </TooltipContent>
                  </Tooltip>
                )}
              </div>
            </TooltipProvider>
          </div>
        </div>
        
        {/* Button group pinned to bottom */}
        <div className="flex gap-2 pt-4 mt-auto">
          <Button
            className="flex-1 "
            variant="secondary"
            onClick={() => onApply(company)}
            disabled={disableApply}
          >
            <FileText className="h-4 w-4 mr-2" />
            Apply
          </Button>
          {company.isRegistered ? (
            <Button variant="outline" className="flex-1 bg-transparent" disabled>
              <CheckCircle className="h-4 w-4 mr-2" />
              Registered
            </Button>
          ) : (
            <Button
              className="flex-1"
              variant="outline"
              onClick={() => onRegister(company)}
              disabled={disableRegister}
            >
              <Plus className="h-4 w-4 mr-2" />
              Register
            </Button>
          )}
          </div>
      </CardContent>
    </Card>
  );
}
