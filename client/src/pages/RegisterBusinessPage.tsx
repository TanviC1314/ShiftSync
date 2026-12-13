import { useState, type ChangeEvent, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { AuthLayout } from "@/layouts/AuthLayout";
import { Button } from "@/components/ui/Button";
import { Input } from "@/components/ui/Input";
import { Alert } from "@/components/ui/Alert";
import { useAuth } from "@/context/AuthContext";
import { extractErrorMessage } from "@/api/client";

export function RegisterBusinessPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({
    businessName: "",
    ownerFullName: "",
    email: "",
    password: ""
  });
  const [error, setError] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  function update(field: keyof typeof form) {
    return (event: ChangeEvent<HTMLInputElement>) =>
      setForm((prev) => ({ ...prev, [field]: event.target.value }));
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    setIsSubmitting(true);
    try {
      await register({
        ...form,
        timezone: Intl.DateTimeFormat().resolvedOptions().timeZone
      });
      navigate("/owner", { replace: true });
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <AuthLayout>
      <h2 className="mb-6 text-lg font-semibold text-slate-900">Register your business</h2>
      {error && (
        <div className="mb-4">
          <Alert tone="error">{error}</Alert>
        </div>
      )}
      <form onSubmit={handleSubmit} className="flex flex-col gap-4">
        <Input label="Business name" name="businessName" required value={form.businessName} onChange={update("businessName")} />
        <Input label="Your full name" name="ownerFullName" required value={form.ownerFullName} onChange={update("ownerFullName")} />
        <Input label="Email" type="email" name="email" autoComplete="username" required value={form.email} onChange={update("email")} />
        <Input
          label="Password"
          type="password"
          name="password"
          autoComplete="new-password"
          minLength={8}
          required
          value={form.password}
          onChange={update("password")}
        />
        <Button type="submit" isLoading={isSubmitting} className="mt-2 w-full">
          Create business account
        </Button>
      </form>
      <p className="mt-6 text-center text-sm text-slate-500">
        Already have an account?{" "}
        <Link to="/login" className="font-medium text-brand-600 hover:text-brand-700">
          Log in
        </Link>
      </p>
    </AuthLayout>
  );
}
