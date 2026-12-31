import { NavLink, Outlet } from "react-router-dom";
import { useAuth } from "@/context/AuthContext";
import { NotificationBell } from "@/components/NotificationBell";

const NAV_ITEMS = [
  { to: "/staff", label: "Home", icon: "🏠" },
  { to: "/staff/schedule", label: "Schedule", icon: "📅" },
  { to: "/staff/availability", label: "Availability", icon: "🗓️" },
  { to: "/staff/requests", label: "Requests", icon: "✋" },
  { to: "/staff/profile", label: "Profile", icon: "👤" }
];

export function StaffLayout() {
  const { session, logout } = useAuth();

  return (
    <div className="flex min-h-screen flex-col bg-slate-50">
      <header className="flex items-center justify-between border-b border-slate-200 bg-white px-4 py-3">
        <div>
          <p className="text-base font-bold text-brand-700">ShiftSync</p>
          <p className="text-xs text-slate-500">Hi {session?.fullName?.split(" ")[0]}</p>
        </div>
        <div className="flex items-center gap-2">
          <NotificationBell />
          <button onClick={logout} className="text-sm text-slate-500 underline-offset-2 hover:underline">
            Log out
          </button>
        </div>
      </header>
      <main className="flex-1 px-4 py-5 pb-20">
        <Outlet />
      </main>
      <nav className="fixed inset-x-0 bottom-0 flex border-t border-slate-200 bg-white">
        {NAV_ITEMS.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.to === "/staff"}
            className={({ isActive }) =>
              `flex flex-1 flex-col items-center gap-0.5 py-2.5 text-xs font-medium ${
                isActive ? "text-brand-700" : "text-slate-500"
              }`
            }
          >
            <span className="text-lg leading-none">{item.icon}</span>
            {item.label}
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
