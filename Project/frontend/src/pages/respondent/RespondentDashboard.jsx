
import { useState, useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Bell, MessageSquare, Loader2, AlertCircle, LogOut } from "lucide-react";
import { respondentApi } from "../../api/respondentApi";
import { useAuth } from "../../context/AuthContext";

function FeedbackFormCard({ form }) {
  return (
    <article className="h-full bg-surface border border-border rounded-md p-6 flex flex-col justify-between gap-5">
      <div className="flex flex-col gap-3">
        <div className="flex items-center justify-between gap-2">
          <span className="inline-flex items-center px-2.5 py-0.5 rounded-full bg-primary-container text-on-primary-container font-label text-label-sm">
            {form.category}
          </span>

          <span className="font-body text-body-sm text-text-secondary whitespace-nowrap">
            {form.estimatedTime}
          </span>
        </div>

        <div>
          <h3 className="font-title text-title-md text-on-surface">
            {form.title}
          </h3>

          <p className="font-body text-body-sm text-text-secondary">
            {form.organizationName}
          </p>
        </div>

        <p className="font-body text-body-md text-text-secondary">
          {form.description}
        </p>
      </div>

      <Link
        to={`/respondent/feedback-form/${form.id}`}
        className="w-full inline-flex items-center justify-center px-4 py-2.5 rounded bg-primary text-on-primary hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors duration-state-change"
      >
        <span className="font-label text-label-lg">Fill Feedback</span>
      </Link>
    </article>
  );
}

function SubmissionRow({ submission }) {
  return (
    <div className="px-6 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
      <div className="flex flex-col gap-0.5">
        <span className="font-label text-label-lg text-on-surface">
          {submission.title}
        </span>

        <span className="font-body text-body-sm text-text-secondary">
          {submission.organizationName} · {submission.category} · Submitted{" "}
          {submission.submittedAt}
        </span>
      </div>

      <span className="inline-flex items-center self-start sm:self-center px-2.5 py-0.5 rounded-full bg-success-container text-on-success-container font-label text-label-sm whitespace-nowrap">
        Completed
      </span>
    </div>
  );
}

function RespondentDashboard({
  user: initialUser = null,
  availableForms: initialAvailableForms = [],
  recentSubmissions: initialRecentSubmissions = [],
}) {
  const navigate = useNavigate();
  const { user: authUser, logout } = useAuth();
  const currentUser = initialUser || authUser;

  const [dashboardData, setDashboardData] = useState({
    name: currentUser?.name || currentUser?.fullName || "there",
    initials: "U",
    availableForms: initialAvailableForms,
    recentSubmissions: initialRecentSubmissions,
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (initialAvailableForms.length > 0) return;
    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);
    setError("");

    respondentApi
      .getDashboard(currentUser.userId)
      .then((data) => {
        if (!isMounted) return;
        setDashboardData({
          name: data.name || currentUser?.name || "there",
          initials: data.initials || "U",
          availableForms: data.availableForms || [],
          recentSubmissions: data.recentSubmissions || [],
        });
      })
      .catch((err) => {
        if (!isMounted) return;
        setError(err.message || "Failed to load respondent dashboard.");
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId]);

  const { name: userName, initials, availableForms, recentSubmissions } = dashboardData;

  const handleSignOut = () => {
    logout();
    navigate("/login");
  };

  return (
    <div className="min-h-screen flex flex-col bg-surface-subtle">
      {/* Respondent Navigation */}
      <header className="sticky top-0 z-20 bg-surface border-b border-border">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
          <Link
            to="/respondent/dashboard"
            className="inline-flex items-center gap-2.5 shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary rounded"
          >
            <span className="w-8 h-8 rounded bg-primary text-on-primary flex items-center justify-center shrink-0">
              <MessageSquare className="w-4 h-4" />
            </span>

            <span className="font-headline text-title-md text-on-surface">
              FeedbackAI
            </span>
          </Link>

          <nav
            aria-label="Respondent navigation"
            className="hidden md:flex items-center gap-8"
          >
            <Link
              to="/respondent/dashboard"
              aria-current="page"
              className="font-label text-label-lg text-primary"
            >
              Dashboard
            </Link>

            <a
              href="#available-forms"
              className="font-label text-label-lg text-text-secondary hover:text-on-surface transition-colors duration-state-change"
            >
              Available Forms
            </a>

            <a
              href="#recently-completed"
              className="font-label text-label-lg text-text-secondary hover:text-on-surface transition-colors duration-state-change"
            >
              My Submissions
            </a>
          </nav>

          <div className="flex items-center gap-3 shrink-0">
            <Link
              to="/respondent/notifications"
              aria-label="Notifications"
              className="relative inline-flex items-center justify-center p-2 rounded text-text-secondary hover:text-on-surface hover:bg-surface-subtle transition-colors duration-state-change"
            >
              <Bell className="w-5 h-5" />
            </Link>

            <button
              type="button"
              onClick={handleSignOut}
              title="Sign Out"
              className="inline-flex items-center gap-1.5 p-2 rounded text-text-secondary hover:text-on-surface hover:bg-surface-subtle transition-colors text-sm"
            >
              <LogOut className="w-4 h-4" />
              <span className="hidden sm:inline">Sign Out</span>
            </button>

            <div className="flex items-center gap-2.5 pl-3 border-l border-border">
              <span className="w-8 h-8 rounded-full bg-primary-container text-primary font-label text-label-sm flex items-center justify-center shrink-0">
                {initials || "U"}
              </span>

              <span className="hidden sm:inline font-label text-label-lg text-on-surface">
                {userName}
              </span>
            </div>
          </div>
        </div>
      </header>

      {/* Main Content */}
      <main className="flex-1 max-w-6xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8 flex flex-col gap-8">
        {error && (
          <div className="flex items-center gap-2 rounded-lg border border-feedback-negative/20 bg-feedback-negative/10 p-3 text-sm text-feedback-negative">
            <AlertCircle size={16} className="shrink-0" />
            <span>{error}</span>
          </div>
        )}

        {loading && (
          <div className="flex items-center gap-2 text-sm text-text-secondary">
            <Loader2 size={16} className="animate-spin text-primary" />
            <span>Loading dashboard...</span>
          </div>
        )}
        {/* Welcome and Statistics */}
        <section className="flex flex-col md:flex-row md:items-center md:justify-between gap-6">
          <div className="flex flex-col gap-1">
            <h1 className="font-headline text-headline-lg text-on-surface">
              Welcome Back, {userName}
            </h1>

            <p className="font-body text-body-md text-text-secondary">
              Share your experience and help us improve.
            </p>
          </div>

          <div className="grid grid-cols-2 gap-4 sm:w-80 shrink-0">
            <div className="bg-surface border border-border rounded-md p-4 flex flex-col gap-1">
              <span className="font-label text-label-sm text-text-secondary">
                Available Forms
              </span>

              <span className="font-headline text-headline-md text-on-surface tabular-nums">
                {availableForms.length}
              </span>
            </div>

            <div className="bg-surface border border-border rounded-md p-4 flex flex-col gap-1">
              <span className="font-label text-label-sm text-text-secondary">
                Completed Forms
              </span>

              <span className="font-headline text-headline-md text-on-surface tabular-nums">
                {recentSubmissions.length}
              </span>
            </div>
          </div>
        </section>

        {/* Available Feedback Forms */}
        <section id="available-forms" className="flex flex-col gap-4">
          <h2 className="font-headline text-headline-md text-on-surface">
            Available Feedback Forms
          </h2>

          {availableForms.length > 0 ? (
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6 items-stretch">
              {availableForms.map((form) => (
                <FeedbackFormCard key={form.id} form={form} />
              ))}
            </div>
          ) : (
            <div className="bg-surface border border-border rounded-md p-8 text-center">
              <h3 className="font-title text-title-md text-on-surface">
                No feedback forms available
              </h3>

              <p className="mt-1 font-body text-body-sm text-text-secondary">
                New feedback forms will appear here when your organization
                makes them available.
              </p>
            </div>
          )}
        </section>

        {/* Recently Completed */}
        <section
          id="recently-completed"
          className="bg-surface border border-border rounded-md overflow-hidden"
        >
          <div className="px-6 py-4 border-b border-border">
            <h2 className="font-title text-title-md text-on-surface">
              Recently Completed
            </h2>
          </div>

          {recentSubmissions.length > 0 ? (
            <div className="divide-y divide-border">
              {recentSubmissions.map((submission) => (
                <SubmissionRow
                  key={submission.id}
                  submission={submission}
                />
              ))}
            </div>
          ) : (
            <div className="px-6 py-8 text-center">
              <p className="font-body text-body-sm text-text-secondary">
                You haven't submitted any feedback forms yet.
              </p>
            </div>
          )}
        </section>
      </main>

      {/* Footer */}
      <footer className="bg-surface border-t border-border">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-6 flex flex-col sm:flex-row items-center justify-between gap-4">
          <span className="font-body text-body-sm text-text-secondary">
            © {new Date().getFullYear()} FeedbackAI. All rights reserved.
          </span>

          <nav aria-label="Footer" className="flex items-center gap-6">
            <Link
              to="/respondent/dashboard"
              className="font-body text-body-sm text-text-secondary hover:text-on-surface"
            >
              Dashboard
            </Link>

            <a
              href="#available-forms"
              className="font-body text-body-sm text-text-secondary hover:text-on-surface"
            >
              Available Forms
            </a>

            <a
              href="#recently-completed"
              className="font-body text-body-sm text-text-secondary hover:text-on-surface"
            >
              My Submissions
            </a>
          </nav>
        </div>
      </footer>
    </div>
  );
}

export default RespondentDashboard;
