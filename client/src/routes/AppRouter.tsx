import { Navigate, Route, Routes } from "react-router-dom";
import { useAuth } from "@/context/AuthContext";
import { ProtectedRoute } from "./ProtectedRoute";
import { LoginPage } from "@/pages/LoginPage";
import { RegisterBusinessPage } from "@/pages/RegisterBusinessPage";
import { NotFoundPage } from "@/pages/NotFoundPage";
import { OwnerLayout } from "@/layouts/OwnerLayout";
import { OwnerDashboardPage } from "@/pages/owner/OwnerDashboardPage";
import { EmployeesPage } from "@/pages/owner/EmployeesPage";
import { LocationsPage } from "@/pages/owner/LocationsPage";
import { DepartmentsPage } from "@/pages/owner/DepartmentsPage";
import { ShiftsPage } from "@/pages/owner/ShiftsPage";
import { ApprovalsPage } from "@/pages/owner/ApprovalsPage";
import { InsightsPage } from "@/pages/owner/InsightsPage";
import { StaffLayout } from "@/layouts/StaffLayout";
import { StaffDashboardPage } from "@/pages/staff/StaffDashboardPage";
import { StaffProfilePage } from "@/pages/staff/StaffProfilePage";
import { StaffSchedulePage } from "@/pages/staff/StaffSchedulePage";
import { StaffAvailabilityPage } from "@/pages/staff/StaffAvailabilityPage";
import { StaffRequestsPage } from "@/pages/staff/StaffRequestsPage";

function HomeRedirect() {
  const { isAuthenticated, session } = useAuth();
  if (!isAuthenticated || !session) return <Navigate to="/login" replace />;
  return <Navigate to={session.role === "STAFF" ? "/staff" : "/owner"} replace />;
}

export function AppRouter() {
  return (
    <Routes>
      <Route path="/" element={<HomeRedirect />} />
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterBusinessPage />} />

      <Route element={<ProtectedRoute allowedRoles={["OWNER", "MANAGER"]} />}>
        <Route element={<OwnerLayout />}>
          <Route path="/owner" element={<OwnerDashboardPage />} />
          <Route path="/owner/employees" element={<EmployeesPage />} />
          <Route path="/owner/locations" element={<LocationsPage />} />
          <Route path="/owner/departments" element={<DepartmentsPage />} />
          <Route path="/owner/shifts" element={<ShiftsPage />} />
          <Route path="/owner/approvals" element={<ApprovalsPage />} />
          <Route path="/owner/insights" element={<InsightsPage />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute allowedRoles={["STAFF"]} />}>
        <Route element={<StaffLayout />}>
          <Route path="/staff" element={<StaffDashboardPage />} />
          <Route path="/staff/schedule" element={<StaffSchedulePage />} />
          <Route path="/staff/availability" element={<StaffAvailabilityPage />} />
          <Route path="/staff/requests" element={<StaffRequestsPage />} />
          <Route path="/staff/profile" element={<StaffProfilePage />} />
        </Route>
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}
