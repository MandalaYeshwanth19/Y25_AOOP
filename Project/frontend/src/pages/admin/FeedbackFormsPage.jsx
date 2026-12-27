
import { useMemo, useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { Plus, Search, Loader2, AlertCircle } from "lucide-react";

import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import FeedbackFormsTable from "../../components/admin/FeedbackFormsTable";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

export default function FeedbackFormsPage({
  forms: initialForms = [],
  user: initialUser = null,
}) {
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState("");
  const [formsList, setFormsList] = useState(initialForms);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (initialForms.length > 0) return;
    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);
    setError("");

    adminApi
      .getForms(currentUser.userId)
      .then((data) => {
        if (!isMounted) return;
        setFormsList(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        if (!isMounted) return;
        setError(err.message || "Failed to load feedback forms.");
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId]);

  const filteredForms = useMemo(() => {
    const query = searchQuery.trim().toLowerCase();

    if (!query) return formsList;

    return formsList.filter((form) =>
      [
        form.title,
        form.category,
        form.status,
      ].some((value) => value?.toLowerCase().includes(query))
    );
  }, [formsList, searchQuery]);

  return (
    <div className="flex min-h-screen bg-surface-subtle">
      <AdminSidebar
        activeItem="Feedback Forms"
        mobileOpen={mobileMenuOpen}
        onClose={() => setMobileMenuOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <AdminHeader
          title="Feedback Forms"
          user={currentUser}
          searchValue={searchQuery}
          onSearchChange={setSearchQuery}
          searchPlaceholder="Search forms..."
          onMenuClick={() => setMobileMenuOpen(true)}
        />

        <main className="mx-auto flex w-full max-w-6xl flex-1 flex-col gap-6 p-4 sm:p-6 lg:p-8">
          {error && (
            <div className="flex items-center gap-2 rounded-lg border border-feedback-negative/20 bg-feedback-negative/10 p-3 text-sm text-feedback-negative">
              <AlertCircle size={16} className="shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {loading && (
            <div className="flex items-center gap-2 text-sm text-text-secondary">
              <Loader2 size={16} className="animate-spin text-primary" />
              <span>Loading forms...</span>
            </div>
          )}
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <h2 className="text-2xl font-semibold tracking-tight text-on-surface">
                Feedback Forms
              </h2>
              <p className="mt-1 text-sm text-text-secondary">
                Create, publish, and manage feedback forms for your organization.
              </p>
            </div>

            <Link
              to="/admin/forms/new"
              className="inline-flex shrink-0 items-center justify-center gap-2 rounded bg-primary px-4 py-2.5 text-sm font-medium text-white transition-colors hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2"
            >
              <Plus size={17} />
              Create New Form
            </Link>
          </div>

          <div className="relative sm:hidden">
            <Search
              size={16}
              className="pointer-events-none absolute left-3 top-1/2 -translate-y-1/2 text-text-secondary"
            />
            <input
              type="search"
              aria-label="Search forms"
              placeholder="Search forms..."
              value={searchQuery}
              onChange={(event) => setSearchQuery(event.target.value)}
              className="w-full rounded border border-border bg-surface py-2 pl-9 pr-3 text-sm text-on-surface placeholder:text-text-secondary focus:border-border-focus focus:outline-none focus:ring-2 focus:ring-primary-container"
            />
          </div>

          <FeedbackFormsTable forms={filteredForms} />
        </main>
      </div>
    </div>
  );
}
