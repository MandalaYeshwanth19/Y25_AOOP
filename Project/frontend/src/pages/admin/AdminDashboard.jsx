
import { useMemo, useState, useEffect } from "react";
import {
  MessageSquare,
  ClipboardList,
  Star,
  Users,
  TrendingUp,
  TrendingDown,
  Minus,
  FileText,
  ArrowUpRight,
  Loader2,
  AlertCircle,
  Copy,
  Check,
} from "lucide-react";
import { Link } from "react-router-dom";

import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

// Dashboard-only component: Metric Card
function MetricCard({
  title,
  value,
  description,
  icon: Icon,
  trend,
  trendValue,
}) {
  const TrendIcon =
    trend === "up"
      ? TrendingUp
      : trend === "down"
        ? TrendingDown
        : Minus;

  const trendColor =
    trend === "up"
      ? "text-success"
      : trend === "down"
        ? "text-error"
        : "text-text-secondary";

  return (
    <div className="rounded-xl border border-border bg-white p-5">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-sm font-medium text-text-secondary">{title}</p>
          <h3 className="mt-2 text-2xl font-bold text-text-primary">
            {value ?? "—"}
          </h3>
        </div>

        <div className="rounded-lg bg-primary-container p-2.5 text-primary">
          <Icon size={21} />
        </div>
      </div>

      <div className="mt-4 flex flex-wrap items-center gap-2 text-xs">
        {trendValue && (
          <span className={`flex items-center gap-1 font-semibold ${trendColor}`}>
            <TrendIcon size={14} />
            {trendValue}
          </span>
        )}

        {description && (
          <span className="text-text-secondary">{description}</span>
        )}
      </div>
    </div>
  );
}

// Dashboard-only component: Activity Chart
function ActivityChart({ activity = [] }) {
  const maxCount = Math.max(
    1,
    ...activity.map((item) => Number(item.count) || 0)
  );

  if (!activity.length) {
    return (
      <div className="flex h-64 items-center justify-center rounded-lg bg-surface-subtle">
        <p className="text-sm text-text-secondary">
          No activity data available yet.
        </p>
      </div>
    );
  }

  return (
    <div className="flex h-64 items-end justify-between gap-3 pt-6">
      {activity.map((item, index) => {
        const count = Number(item.count) || 0;
        const height = `${Math.max((count / maxCount) * 100, count > 0 ? 4 : 0)}%`;

        return (
          <div
            key={item.day ?? index}
            className="flex h-full flex-1 flex-col items-center justify-end gap-2"
          >
            <div className="flex h-full w-full items-end">
              <div
                title={`${count} responses`}
                className="w-full rounded-t-md bg-primary transition-all"
                style={{ height }}
              />
            </div>

            <span className="text-xs text-text-secondary">
              {item.day}
            </span>
          </div>
        );
      })}
    </div>
  );
}

// Dashboard-only component: Sentiment Bar
function SentimentBar({ label, percentage, count, color }) {
  const safePercentage = Math.min(
    100,
    Math.max(0, Number(percentage) || 0)
  );

  return (
    <div>
      <div className="mb-2 flex items-center justify-between gap-3">
        <span className="text-sm font-medium text-text-primary">{label}</span>

        <span className="text-sm text-text-secondary">
          {percentage ?? "—"}%
          {count !== undefined && ` (${count})`}
        </span>
      </div>

      <div className="h-2 overflow-hidden rounded-full bg-surface-subtle">
        <div
          className={`h-full rounded-full ${color}`}
          style={{ width: `${safePercentage}%` }}
        />
      </div>
    </div>
  );
}

// Dashboard-only component: Sentiment Distribution
function SentimentDistribution({ sentiment = {} }) {
  const sentimentItems = [
    {
      label: "Positive",
      ...sentiment.positive,
      color: "bg-success",
    },
    {
      label: "Neutral",
      ...sentiment.neutral,
      color: "bg-amber-500",
    },
    {
      label: "Negative",
      ...sentiment.negative,
      color: "bg-error",
    },
  ];

  const hasData = sentimentItems.some(
    (item) => item.percentage !== undefined
  );

  return (
    <div className="space-y-5">
      {hasData ? (
        sentimentItems.map((item) => (
          <SentimentBar
            key={item.label}
            label={item.label}
            percentage={item.percentage}
            count={item.count}
            color={item.color}
          />
        ))
      ) : (
        <div className="flex h-48 items-center justify-center rounded-lg bg-surface-subtle">
          <p className="text-sm text-text-secondary">
            Sentiment data is not available yet.
          </p>
        </div>
      )}
    </div>
  );
}

// Dashboard-only component: Sentiment Badge
function SentimentBadge({ sentiment }) {
  const styles = {
    positive: "bg-green-50 text-success",
    neutral: "bg-amber-50 text-amber-700",
    negative: "bg-red-50 text-error",
  };

  const normalizedSentiment = sentiment?.toLowerCase();

  return (
    <span
      className={`inline-flex rounded-full px-2.5 py-1 text-xs font-medium ${
        styles[normalizedSentiment] || "bg-surface-subtle text-text-secondary"
      }`}
    >
      {sentiment || "Not analyzed"}
    </span>
  );
}

// Dashboard-only component: Recent Feedback Table
function RecentFeedbackTable({ submissions = [] }) {
  if (!submissions.length) {
    return (
      <div className="flex flex-col items-center justify-center py-12 text-center">
        <div className="rounded-full bg-surface-subtle p-3 text-text-secondary">
          <MessageSquare size={22} />
        </div>

        <p className="mt-3 text-sm font-semibold text-text-primary">
          No feedback received yet
        </p>

        <p className="mt-1 text-sm text-text-secondary">
          Submitted feedback will appear here.
        </p>
      </div>
    );
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[700px] text-left">
        <thead>
          <tr className="border-b border-border text-xs uppercase tracking-wide text-text-secondary">
            <th className="px-4 py-3 font-semibold">Respondent</th>
            <th className="px-4 py-3 font-semibold">Feedback Form</th>
            <th className="px-4 py-3 font-semibold">Category</th>
            <th className="px-4 py-3 font-semibold">Rating</th>
            <th className="px-4 py-3 font-semibold">Sentiment</th>
            <th className="px-4 py-3 font-semibold">Submitted</th>
          </tr>
        </thead>

        <tbody className="divide-y divide-border">
          {submissions.map((submission) => (
            <tr key={submission.id} className="hover:bg-surface-subtle">
              <td className="px-4 py-4 text-sm font-medium text-text-primary">
                {submission.isAnonymous
                  ? "Anonymous"
                  : submission.respondentName || "—"}
              </td>

              <td className="px-4 py-4 text-sm text-text-primary">
                {submission.formTitle || "—"}
              </td>

              <td className="px-4 py-4 text-sm text-text-secondary">
                {submission.category || "—"}
              </td>

              <td className="px-4 py-4 text-sm text-text-primary">
                {submission.rating != null ? (
                  <span className="inline-flex items-center gap-1">
                    <Star size={14} className="fill-amber-400 text-amber-400" />
                    {submission.rating}
                  </span>
                ) : (
                  "—"
                )}
              </td>

              <td className="px-4 py-4">
                <SentimentBadge sentiment={submission.sentiment} />
              </td>

              <td className="px-4 py-4 text-sm text-text-secondary">
                {submission.submittedAt || "—"}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

// Main Admin Dashboard
export default function AdminDashboard({
  user: initialUser = null,
  metrics: initialMetrics = null,
  activity: initialActivity = null,
  sentiment: initialSentiment = null,
  recentSubmissions: initialRecentSubmissions = null,
}) {
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [searchValue, setSearchValue] = useState("");
  const [copiedCode, setCopiedCode] = useState(false);

  const [dashboardData, setDashboardData] = useState({
    metrics: initialMetrics || {},
    activity: initialActivity || [],
    sentiment: initialSentiment || {},
    recentSubmissions: initialRecentSubmissions || [],
  });

  const [loading, setLoading] = useState(!initialMetrics && !!currentUser?.userId);
  const [error, setError] = useState("");

  useEffect(() => {
    if (initialMetrics) {
      setDashboardData({
        metrics: initialMetrics,
        activity: initialActivity || [],
        sentiment: initialSentiment || {},
        recentSubmissions: initialRecentSubmissions || [],
      });
      return;
    }

    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);
    setError("");

    adminApi
      .getDashboard(currentUser.userId)
      .then((data) => {
        if (!isMounted) return;
        setDashboardData({
          metrics: data.metrics || {},
          activity: data.activity || [],
          sentiment: data.sentiment || {},
          recentSubmissions: data.recentSubmissions || [],
        });
      })
      .catch((err) => {
        if (!isMounted) return;
        setError(err.message || "Failed to load dashboard data.");
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId, initialMetrics]);

  const { metrics, activity, sentiment, recentSubmissions } = dashboardData;

  const handleCopyCode = async () => {
    const code = currentUser?.organizationCode;
    if (!code) return;
    try {
      await navigator.clipboard.writeText(code);
      setCopiedCode(true);
      setTimeout(() => setCopiedCode(false), 2000);
    } catch {
      // fallback
    }
  };

  const filteredSubmissions = useMemo(() => {
    const query = searchValue.trim().toLowerCase();

    if (!query) return recentSubmissions;

    return recentSubmissions.filter((submission) => {
      const searchableValues = [
        submission.respondentName,
        submission.formTitle,
        submission.category,
        submission.sentiment,
        submission.submittedAt,
      ];

      return searchableValues.some((value) =>
        String(value ?? "").toLowerCase().includes(query)
      );
    });
  }, [recentSubmissions, searchValue]);

  const metricCards = [
    {
      title: "Total Feedback",
      value: metrics.totalFeedback,
      description: metrics.feedbackChange,
      icon: MessageSquare,
    },
    {
      title: "Active Forms",
      value: metrics.activeForms,
      description: metrics.activeFormsDescription,
      icon: ClipboardList,
    },
    {
      title: "Average Rating",
      value:
        metrics.averageRating != null
          ? `${metrics.averageRating}/5`
          : "—",
      description: metrics.ratingDescription,
      icon: Star,
    },
    {
      title: "Total Users",
      value: metrics.totalUsers,
      description: metrics.activeUsers != null
        ? `${metrics.activeUsers} active users`
        : metrics.userDescription,
      icon: Users,
    },
  ];

  return (
    <div className="flex min-h-screen bg-surface-subtle">
      <AdminSidebar
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <AdminHeader
          user={currentUser}
          onMenuClick={() => setSidebarOpen(true)}
          searchValue={searchValue}
          onSearchChange={setSearchValue}
        />

        <main className="min-w-0 flex-1 p-4 sm:p-6 lg:p-8">
          {error && (
            <div className="mb-6 flex items-center gap-2 rounded-lg border border-feedback-negative/20 bg-feedback-negative/10 p-4 text-sm text-feedback-negative">
              <AlertCircle size={18} className="shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {loading ? (
            <div className="flex min-h-[400px] flex-col items-center justify-center gap-3">
              <Loader2 size={32} className="animate-spin text-primary" />
              <p className="text-sm text-text-secondary">Loading dashboard data...</p>
            </div>
          ) : (
            <>
              {/* Page Heading */}
          <div className="mb-7 flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
            <div>
              <h1 className="text-2xl font-bold text-text-primary">
                Dashboard
              </h1>

              <p className="mt-1 text-sm text-text-secondary">
                Overview of your feedback activity and insights.
              </p>
            </div>

            <div className="flex flex-wrap items-center gap-3">
              {currentUser?.organizationCode && (
                <div className="flex items-center gap-2 rounded-lg border border-border bg-white px-3 py-2 text-sm shadow-xs">
                  <span className="text-text-secondary">Org Code:</span>
                  <span className="font-mono font-semibold text-text-primary">
                    {currentUser.organizationCode}
                  </span>
                  <button
                    type="button"
                    onClick={handleCopyCode}
                    title="Copy Organization Code"
                    className="inline-flex items-center gap-1 rounded p-1 text-primary hover:bg-primary-container transition-colors"
                  >
                    {copiedCode ? <Check size={16} className="text-success" /> : <Copy size={16} />}
                    <span className="text-xs">{copiedCode ? "Copied" : "Copy"}</span>
                  </button>
                </div>
              )}

              <Link
                to="/admin/reports"
                className="inline-flex items-center justify-center gap-2 rounded-lg border border-border bg-white px-4 py-2.5 text-sm font-semibold text-text-primary transition hover:bg-surface-subtle"
              >
                <FileText size={17} />
                View Reports
                <ArrowUpRight size={15} />
              </Link>
            </div>
          </div>

          {/* Metric Cards */}
          <section className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
            {metricCards.map((metric) => (
              <MetricCard key={metric.title} {...metric} />
            ))}
          </section>

          {/* Charts */}
          <section className="mt-7 grid grid-cols-1 gap-5 xl:grid-cols-3">
            <div className="rounded-xl border border-border bg-white p-5 xl:col-span-2">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                  <h2 className="font-semibold text-text-primary">
                    Feedback Activity
                  </h2>

                  <p className="mt-1 text-sm text-text-secondary">
                    Feedback submissions over time.
                  </p>
                </div>
              </div>

              <ActivityChart activity={activity} />
            </div>

            <div className="rounded-xl border border-border bg-white p-5">
              <div className="mb-6">
                <h2 className="font-semibold text-text-primary">
                  Sentiment Distribution
                </h2>

                <p className="mt-1 text-sm text-text-secondary">
                  AI-analyzed feedback sentiment.
                </p>
              </div>

              <SentimentDistribution sentiment={sentiment} />
            </div>
          </section>

          {/* Recent Feedback */}
          <section className="mt-7 rounded-xl border border-border bg-white">
            <div className="flex flex-col justify-between gap-3 border-b border-border p-5 sm:flex-row sm:items-center">
              <div>
                <h2 className="font-semibold text-text-primary">
                  Recent Feedback
                </h2>

                <p className="mt-1 text-sm text-text-secondary">
                  Latest feedback submissions from respondents.
                </p>
              </div>

              <Link
                to="/admin/responses"
                className="inline-flex items-center gap-1 text-sm font-semibold text-primary hover:underline"
              >
                View all responses
                <ArrowUpRight size={15} />
              </Link>
            </div>

            <RecentFeedbackTable submissions={filteredSubmissions} />
          </section>
            </>
          )}
        </main>
      </div>
    </div>
  );
}
