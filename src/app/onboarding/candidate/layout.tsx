import ExcludeRolesLayout from "@/components/layouts/excluded-roles-layout";

export default function Layout({ children }: { children: React.ReactNode }) {
  return <ExcludeRolesLayout excludedRoles={["CANDIDATE"]} redirectTo="/candidate">{children}</ExcludeRolesLayout>;
}
