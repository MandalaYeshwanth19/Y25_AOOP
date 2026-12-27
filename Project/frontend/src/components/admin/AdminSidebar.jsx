
import { Link, useLocation } from "react-router-dom";
import {
  LayoutDashboard,
  Building2,
  Users,
  ClipboardList,
  Tags,
  MessageSquare,
  BrainCircuit,
  FileBarChart,
  Settings,
  Bell,
  X,
} from "lucide-react";

const navigationItems = [
  {
    label: "Dashboard",
    path: "/admin/dashboard",
    icon: LayoutDashboard,
  },
  {
    label: "Organization",
    path: "/admin/organization",
    icon: Building2,
  },
  {
    label: "Users",
    path: "/admin/users",
    icon: Users,
  },
  {
    label: "Feedback Forms",
    path: "/admin/forms",
    icon: ClipboardList,
  },
  {
    label: "Categories",
    path: "/admin/categories",
    icon: Tags,
  },
  {
    label: "Responses",
    path: "/admin/responses",
    icon: MessageSquare,
  },
  {
    label: "AI Analytics",
    path: "/admin/analytics",
    icon: BrainCircuit,
  },
  {
    label: "Reports",
    path: "/admin/reports",
    icon: FileBarChart,
  },
  {
    label: "Notifications",
    path: "/admin/notifications",
    icon: Bell,
  },
  {
    label: "Settings",
    path: "/admin/settings",
    icon: Settings,
  },
];

export default function AdminSidebar({
  isOpen,
  mobileOpen,
  onClose,
  activeItem,
}) {
  const location = useLocation();

  // Support both prop names used by existing admin pages.
  const sidebarOpen = mobileOpen ?? isOpen ?? false;

  function isActiveRoute(path) {
    if (path === "/admin/forms") {
      return (
        location.pathname === path ||
        location.pathname === "/admin/forms/new" ||
        /^\/admin\/forms\/[^/]+\/edit$/.test(location.pathname)
      );
    }

    return (
      location.pathname === path ||
      location.pathname.startsWith(`${path}/`)
    );
  }

  return (
    <>
      {/* Mobile Overlay */}
      {sidebarOpen && (
        <button
          type="button"
          aria-label="Close sidebar"
          onClick={onClose}
          className="fixed inset-0 z-40 bg-black/40 lg:hidden"
        />
      )}

      {/* Sidebar */}
      <aside
        className={`
          fixed inset-y-0 left-0 z-50
          flex w-64 shrink-0 flex-col
          border-r border-border bg-surface
          transition-transform duration-200 ease-out
          lg:sticky lg:top-0 lg:h-screen lg:translate-x-0
          ${
            sidebarOpen
              ? "translate-x-0"
              : "-translate-x-full"
          }
        `}
      >
        {/* Logo */}
        <div className="flex h-16 shrink-0 items-center justify-between border-b border-border px-5">
          <Link
            to="/admin/dashboard"
            onClick={onClose}
            className="flex items-center gap-2.5 rounded focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary"
          >
            <span className="flex h-8 w-8 shrink-0 items-center justify-center rounded-md bg-primary text-on-primary">
              <MessageSquare size={18} />
            </span>

            <span className="text-lg font-semibold text-on-surface">
              FeedbackAI
            </span>
          </Link>

          <button
            type="button"
            onClick={onClose}
            className="rounded-md p-2 text-text-secondary transition-colors hover:bg-surface-subtle lg:hidden"
            aria-label="Close navigation"
          >
            <X size={20} />
          </button>
        </div>

        {/* Navigation */}
        <div className="flex-1 overflow-y-auto px-4 py-5">
          <p className="mb-3 px-3 text-xs font-semibold uppercase tracking-wider text-text-secondary">
            Workspace
          </p>

          <nav className="space-y-1" aria-label="Admin navigation">
            {navigationItems.map((item) => {
              const Icon = item.icon;

              const isActive =
                activeItem === item.label || isActiveRoute(item.path);

              return (
                <Link
                  key={item.path}
                  to={item.path}
                  onClick={onClose}
                  aria-current={isActive ? "page" : undefined}
                  className={`
                    flex items-center gap-3 rounded-lg px-3 py-2.5
                    text-sm font-medium transition-colors
                    ${
                      isActive
                        ? "bg-primary-container text-primary"
                        : "text-text-secondary hover:bg-surface-subtle hover:text-on-surface"
                    }
                  `}
                >
                  <Icon size={18} className="shrink-0" />
                  <span>{item.label}</span>
                </Link>
              );
            })}
          </nav>
        </div>

        {/* Footer */}
        <div className="shrink-0 border-t border-border p-4">
          <div className="rounded-lg bg-surface-subtle p-3">
            <p className="text-sm font-semibold text-on-surface">
              FeedbackAI Admin
            </p>

            <p className="mt-1 text-xs text-text-secondary">
              Manage your feedback workspace
            </p>
          </div>
        </div>
      </aside>
    </>
  );
}
