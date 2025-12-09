import ExcludeRolesLayout from "@/components/layouts/excluded-roles-layout";

export default function Layout({ children }: { children: React.ReactNode }) {
  return <ExcludeRolesLayout excludedRoles={["REFERRER"]} redirectTo="/referrer">{children}</ExcludeRolesLayout>;
}
