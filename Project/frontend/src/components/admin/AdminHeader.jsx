
import { Bell, Menu, Search } from "lucide-react";
import { Link } from "react-router-dom";

export default function AdminHeader({
  user = null,
  onMenuClick,
  searchValue = "",
  onSearchChange,
  title = "Dashboard",
  showSearch = true,
  searchPlaceholder = "Search...",
  showNotificationIndicator = false,
}) {
  const userName = user?.name || user?.fullName || "Administrator";

  const initials = userName
    .split(" ")
    .filter(Boolean)
    .map((part) => part[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();

  return (
    <header className="sticky top-0 z-30 flex h-16 items-center justify-between gap-4 border-b border-border bg-surface px-4 sm:px-6 lg:px-8">
      {/* Left Section */}
      <div className="flex min-w-0 flex-1 items-center gap-3">
        <button
          type="button"
          onClick={onMenuClick}
          className="rounded-lg p-2 text-text-secondary transition-colors hover:bg-surface-subtle hover:text-on-surface lg:hidden"
          aria-label="Open navigation"
        >
          <Menu size={21} />
        </button>

        {title && (
          <h1 className="truncate text-xl font-semibold text-on-surface">
            {title}
          </h1>
        )}

        {/* Desktop Search */}
        {showSearch && (
          <div className="relative ml-2 hidden w-full max-w-md sm:block">
            <Search
              size={18}
              className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-text-secondary"
            />

            <input
              type="search"
              value={searchValue}
              onChange={(event) => onSearchChange?.(event.target.value)}
              placeholder={searchPlaceholder}
              aria-label={searchPlaceholder}
              className="h-10 w-full rounded-lg border border-border bg-surface-subtle pl-10 pr-4 text-sm text-on-surface placeholder:text-text-secondary outline-none transition-colors focus:border-border-focus focus:bg-surface focus:ring-2 focus:ring-primary/10"
            />
          </div>
        )}
      </div>

      {/* Right Section */}
      <div className="ml-2 flex shrink-0 items-center gap-2 sm:gap-3">
        {/* Notifications */}
        <Link
          to="/admin/notifications"
          aria-label="Notifications"
          className="relative inline-flex items-center justify-center rounded-lg p-2 text-text-secondary transition-colors hover:bg-surface-subtle hover:text-on-surface"
        >
          <Bell size={20} />

          {showNotificationIndicator && (
            <span className="absolute right-2 top-2 h-2 w-2 rounded-full bg-primary ring-2 ring-surface" />
          )}
        </Link>

        {/* Profile */}
        <div className="flex items-center gap-2 border-l border-border pl-3 sm:gap-3">
          <div className="hidden text-right sm:block">
            <p className="max-w-36 truncate text-sm font-semibold text-on-surface">
              {userName}
            </p>

            <p className="text-xs text-text-secondary">
              {user?.role || "Administrator"}
            </p>
          </div>

          <Link
            to="/admin/settings"
            aria-label="Admin profile and settings"
            className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-primary-container text-sm font-semibold text-primary transition-colors hover:bg-primary hover:text-on-primary"
          >
            {initials || "AD"}
          </Link>
        </div>
      </div>
    </header>
  );
}
