import { Card } from "@/components/ui/Card";
import { useAuth } from "@/context/AuthContext";

export function StaffProfilePage() {
  const { session } = useAuth();

  return (
    <div className="flex flex-col gap-5">
      <h1 className="text-xl font-bold text-slate-900">Your profile</h1>
      <Card>
        <dl className="flex flex-col gap-3 text-sm">
          <div>
            <dt className="text-slate-400">Full name</dt>
            <dd className="font-medium text-slate-800">{session?.fullName}</dd>
          </div>
          <div>
            <dt className="text-slate-400">Email</dt>
            <dd className="font-medium text-slate-800">{session?.email}</dd>
          </div>
          <div>
            <dt className="text-slate-400">Business</dt>
            <dd className="font-medium text-slate-800">{session?.businessName}</dd>
          </div>
          <div>
            <dt className="text-slate-400">Role</dt>
            <dd className="font-medium text-slate-800">{session?.role}</dd>
          </div>
        </dl>
      </Card>
    </div>
  );
}
