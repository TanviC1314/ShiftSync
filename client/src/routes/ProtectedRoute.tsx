import { Navigate, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "@/context/AuthContext";
import type { RoleName } from "@/types/auth";

export function ProtectedRoute({ allowedRoles }: { allowedRoles?: RoleName[] }) {
  const { session, isAuthenticated } = useAuth();
  const location = useLocation();

  if (!isAuthenticated || !session) {
    return <Navigate to="/login" state={{ from: location.pathname }} replace />;
  }

  if (allowedRoles && !allowedRoles.includes(session.role)) {
    return <Navigate to={session.role === "STAFF" ? "/staff" : "/owner"} replace />;
  }

  return <Outlet />;
}
