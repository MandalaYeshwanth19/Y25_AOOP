
import { Link, useLocation } from "react-router-dom";
import { Bell, Check, MessageSquare } from "lucide-react";

function SubmissionConfirmationPage({ user = null }) {
  const location = useLocation();

  const submission = location.state?.submission || {};

  const userName = user?.name || "Respondent";
  const initials = userName
    .split(" ")
    .map((part) => part[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();

  const formTitle = submission.formTitle || "Feedback Form";
  const organizationName = submission.organizationName || "your organization";

  return (
    <div className="min-h-screen flex flex-col bg-surface-subtle">
      {/* Top navigation */}
      <header className="sticky top-0 z-20 bg-surface border-b border-border">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
          <Link
            to="/respondent/dashboard"
            className="inline-flex items-center gap-2.5 shrink-0"
          >
            <span className="w-8 h-8 rounded bg-primary text-white flex items-center justify-center">
              <MessageSquare size={17} />
            </span>

            <span className="font-semibold text-title-md text-on-surface">
              FeedbackAI
            </span>
          </Link>

          <nav
            aria-label="Respondent navigation"
            className="hidden md:flex items-center gap-8"
          >
            <Link
              to="/respondent/dashboard"
              className="text-label-lg text-text-secondary hover:text-on-surface"
            >
              Dashboard
            </Link>

            <Link
              to="/respondent/dashboard#available-forms"
              className="text-label-lg text-text-secondary hover:text-on-surface"
            >
              Available Forms
            </Link>

            <Link
              to="/respondent/dashboard#recently-completed"
              className="text-label-lg text-text-secondary hover:text-on-surface"
            >
              My Submissions
            </Link>
          </nav>

          <div className="flex items-center gap-3 shrink-0">
            <Link
              to="/respondent/notifications"
              aria-label="Notifications"
              className="p-2 rounded text-text-secondary hover:text-on-surface hover:bg-surface-subtle"
            >
              <Bell size={20} />
            </Link>

            <div className="flex items-center gap-2.5 pl-3 border-l border-border">
              <span className="w-8 h-8 rounded-full bg-primary-container text-primary text-label-sm flex items-center justify-center">
                {initials}
              </span>

              <span className="hidden sm:inline text-label-lg text-on-surface">
                {userName}
              </span>
            </div>
          </div>
        </div>
      </header>

      {/* Confirmation card */}
      <main className="flex-1 flex items-center justify-center px-4 sm:px-6 py-12">
        <article className="w-full max-w-xl bg-surface border border-border rounded-md p-8 shadow-sm flex flex-col items-center text-center gap-5">
          <div className="w-12 h-12 rounded-full bg-success-container text-success flex items-center justify-center">
            <Check size={26} strokeWidth={2} />
          </div>

          <div className="flex flex-col gap-2">
            <h1 className="text-headline-lg text-on-surface font-semibold">
              Feedback Submitted Successfully!
            </h1>

            <p className="text-body-md text-text-secondary">
              Thank you for sharing your valuable feedback.
            </p>
          </div>

          <p className="text-body-sm text-text-secondary">
            Your response for{" "}
            <span className="font-semibold text-on-surface">
              {formTitle}
            </span>{" "}
            has been recorded and will help{" "}
            <span className="font-semibold text-on-surface">
              {organizationName}
            </span>{" "}
            improve in the future.
          </p>

          <div className="w-full flex flex-col gap-3 pt-2">
            <Link
              to="/respondent/dashboard"
              className="w-full inline-flex items-center justify-center px-5 py-2.5 rounded bg-primary text-white hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors"
            >
              <span className="text-label-lg">
                Back to Dashboard
              </span>
            </Link>

            <Link
              to="/respondent/dashboard#recently-completed"
              className="w-full inline-flex items-center justify-center px-5 py-2.5 rounded bg-surface text-on-surface border border-border hover:bg-surface-subtle focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors"
            >
              <span className="text-label-lg">
                View My Submissions
              </span>
            </Link>
          </div>
        </article>
      </main>

      {/* Footer */}
      <footer className="bg-surface border-t border-border">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-6 flex flex-col sm:flex-row items-center justify-between gap-4">
          <span className="text-body-sm text-text-secondary">
            © {new Date().getFullYear()} FeedbackAI. All rights reserved.
          </span>

          <nav aria-label="Footer" className="flex items-center gap-6">
            <Link
              to="/respondent/dashboard"
              className="text-body-sm text-text-secondary hover:text-on-surface"
            >
              Dashboard
            </Link>

            <Link
              to="/respondent/dashboard#available-forms"
              className="text-body-sm text-text-secondary hover:text-on-surface"
            >
              Available Forms
            </Link>

            <Link
              to="/respondent/dashboard#recently-completed"
              className="text-body-sm text-text-secondary hover:text-on-surface"
            >
              My Submissions
            </Link>
          </nav>
        </div>
      </footer>
    </div>
  );
}

export default SubmissionConfirmationPage;
