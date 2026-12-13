import { EmptyState } from "@/components/ui/EmptyState";

export function StaffPlaceholderPage({ title, description }: { title: string; description: string }) {
  return (
    <div className="pt-6">
      <EmptyState title={title} description={description} />
    </div>
  );
}
