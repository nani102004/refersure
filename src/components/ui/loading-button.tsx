import { Button, ButtonProps } from "./button";
import { Loader2 } from "lucide-react";
import React from "react";

interface LoadingButtonProps extends ButtonProps {
  loading?: boolean;
  children: React.ReactNode;
}

export const LoadingButton = React.forwardRef<HTMLButtonElement, LoadingButtonProps>(
  ({ loading, children, disabled, ...props }, ref) => (
    <Button
      ref={ref}
      disabled={loading || disabled}
      {...props}
    >
      {loading ? (
        <Loader2 className="animate-spin h-4 w-4 mr-2" />
      ) : null}
      {children}
    </Button>
  )
);

LoadingButton.displayName = "LoadingButton"; 