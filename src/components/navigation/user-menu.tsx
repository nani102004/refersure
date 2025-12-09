import Link from "next/link";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { CreditCard, LogOut, RefreshCw, Settings } from "lucide-react";
import { Button } from "@/components/ui/button";
import { useCurrentUser, useLogout } from "@/api/auth/auth.query";
import { Skeleton } from "@/components/ui/skeleton";
import { useRouter } from "next/navigation";
import { toast } from "sonner";
import { UserRole } from "@/types/user";

export function UserMenu({ isCandidate = false }: { isCandidate: boolean }) {
  const { data: user, isLoading } = useCurrentUser();
  
  const logout = useLogout();
  const router = useRouter();
  
  const handleLogout = () => {
    logout.mutate(
      // @ts-expect-error empty
      {},
      {
        onSuccess: () => {
          router.push("/");
        },
        onError: () => {
          toast.error("Logout failed", {
            description: "Please try again.",
          });
        },
      },
    );
  };
  
  const initials = user?.name
    ? user.name
      .split(" ")
      .map((n) => n[0])
      .join("")
      .slice(0, 2)
      .toUpperCase()
    : "?";
  
  return (
    <DropdownMenu>
      <DropdownMenuTrigger asChild>
        <Button variant="ghost" className="relative size-10 rounded-full">
          {isLoading ? (
            <Skeleton className="size-10 shrink-0 rounded-full" />
          ) : (
            <Avatar className="size-10">
              <AvatarImage src="/placeholder-avatar.jpg" alt={user?.name || "User"} />
              <AvatarFallback>{initials}</AvatarFallback>
            </Avatar>
          )}
        </Button>
      </DropdownMenuTrigger>
      
      <DropdownMenuContent className="w-56" align="end" forceMount>
        <div className="flex items-center justify-start gap-2 p-2">
          <div className="flex flex-col space-y-1 leading-none">
            {isLoading ? (
              <>
                <Skeleton className="h-4 w-24 rounded" />
                <Skeleton className="h-3 w-40 rounded" />
                <Skeleton className="h-4 w-16 rounded mt-1" />
              </>
            ) : (
              <>
                <p className="font-medium">{user?.name ?? "Unnamed User"}</p>
                <p className="w-[200px] truncate text-sm text-muted-foreground">{user?.emailId}</p>
              </>
            )}
          </div>
        </div>
        
        <DropdownMenuSeparator />
        
        {isCandidate ? <><DropdownMenuItem asChild>
            <Link href="/candidate/plans">
              <CreditCard className="mr-2 h-4 w-4" />
              <span>Upgrade Plan</span>
            </Link>
          </DropdownMenuItem>
            
            <DropdownMenuItem asChild>
              <Link href="/candidate/settings">
                <Settings className="mr-2 h-4 w-4" />
                <span>Settings</span>
              </Link>
            </DropdownMenuItem>
          </>
          : <DropdownMenuItem asChild>
            <Link href="/referrer/settings">
              <Settings className="mr-2 h-4 w-4" />
              <span>Settings</span>
            </Link>
          </DropdownMenuItem>
        }
        <DropdownMenuItem
          onClick={() => {
            if (!user) return;
            
            const targetRole: UserRole = isCandidate ? "REFERRER" : "CANDIDATE";
            
            const hasTargetRole = user.userRoles.includes(targetRole);
            
            const redirectTo = hasTargetRole
              ? `/${targetRole.toLowerCase()}`
              : `/onboarding/${targetRole.toLowerCase()}`;
            
            router.push(redirectTo);
          }}
          className="cursor-pointer"
        >
          <RefreshCw className="mr-2 h-4 w-4" />
          <span>{isCandidate ? "Switch to Referrer" : "Switch to Candidate"}</span>
        </DropdownMenuItem>
        <DropdownMenuSeparator />
        
        <DropdownMenuItem onClick={handleLogout} className="cursor-pointer">
          <LogOut className="mr-2 h-4 w-4" />
          <span>Log out</span>
        </DropdownMenuItem>
      </DropdownMenuContent>
    </DropdownMenu>
  );
}
