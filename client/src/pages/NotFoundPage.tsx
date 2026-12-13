import { Link } from "react-router-dom";

export function NotFoundPage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-3 bg-slate-50 text-center">
      <h1 className="text-3xl font-bold text-slate-900">404</h1>
      <p className="text-sm text-slate-500">We couldn't find that page.</p>
      <Link to="/" className="text-sm font-medium text-brand-600 hover:text-brand-700">
        Go home
      </Link>
    </div>
  );
}
