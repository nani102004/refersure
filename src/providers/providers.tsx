"use client";
import React, { ReactNode } from "react";
import { TanStackProvider } from "./tanstack-provider";

export default function Providers({ children }: { children: ReactNode }) {
  return (
    <TanStackProvider>
      {children}
    </TanStackProvider>
  );
}
