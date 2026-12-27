
import { useState, useEffect } from "react";
import {
  Sparkles,
  AlertCircle,
  Lightbulb,
  MessageSquare,
  Loader2,
} from "lucide-react";

import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

function formatNumber(value) {
  return typeof value === "number"
    ? value.toLocaleString()
    : "—";
}

function SentimentBar({ label, percentage, colorClass }) {
  const validPercentage =
    typeof percentage === "number"
      ? Math.min(100, Math.max(0, percentage))
      : 0;

  return (
    <div className="flex flex-col gap-1.5">
      <div className="flex justify-between gap-3">
        <span className="text-sm font-medium text-on-surface">
          {label}
        </span>
        <span className="text-sm font-medium text-text-secondary tabular-nums">
          {typeof percentage === "number" ? `${percentage}%` : "—"}
        </span>
      </div>

      <div className="h-3 w-full overflow-hidden rounded-full border border-border bg-surface-subtle">
        <div
          className={`h-full rounded-full ${colorClass}`}
          style={{ width: `${validPercentage}%` }}
        />
      </div>
    </div>
  );
}

function EmptyMessage({ message }) {
  return (
    <p className="py-5 text-center text-sm text-text-secondary">
      {message}
    </p>
  );
}

function AnalyticsMetric({ label, value, colorClass = "text-on-surface" }) {
  return (
    <article className="flex flex-col gap-1.5 rounded-md border border-border bg-surface p-5">
      <span className="text-sm font-medium text-text-secondary">
        {label}
      </span>
      <span className={`text-2xl font-semibold tabular-nums ${colorClass}`}>
        {value ?? "—"}
      </span>
    </article>
  );
}

export default function AdminAIAnalytics({
  user: initialUser = null,
  metrics: initialMetrics = null,
  sentiment: initialSentiment = null,
  summary: initialSummary = null,
  topics: initialTopics = null,
  concerns: initialConcerns = null,
  suggestions: initialSuggestions = null,
  categories: initialCategories = [],
  initialFilters = {},
  onFilterChange,
  onGenerateAnalysis,
}) {
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [dateRange, setDateRange] = useState(
    initialFilters.dateRange || "30d"
  );
  const [categoryId, setCategoryId] = useState(
    initialFilters.categoryId || "all"
  );
  const [categoriesList, setCategoriesList] = useState(initialCategories);

  const [analyticsData, setAnalyticsData] = useState({
    metrics: initialMetrics || {},
    sentiment: initialSentiment || {},
    summary: initialSummary || null,
    topics: initialTopics || [],
    concerns: initialConcerns || [],
    suggestions: initialSuggestions || [],
  });

  const [loading, setLoading] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [message, setMessage] = useState("");
  const [isError, setIsError] = useState(false);

  // Load active categories for filter
  useEffect(() => {
    if (initialCategories.length > 0) return;
    if (!currentUser?.userId) return;

    adminApi.getCategories(currentUser.userId, true).then((data) => {
      setCategoriesList(Array.isArray(data) ? data : []);
    }).catch(console.error);
  }, [currentUser?.userId]);

  // Load cached analytics on filter change
  useEffect(() => {
    if (initialMetrics) return;
    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);
    setMessage("");

    const params = {
      dateRange,
      categoryId: categoryId === "all" ? undefined : categoryId,
    };

    adminApi
      .getAnalytics(currentUser.userId, params)
      .then((data) => {
        if (!isMounted) return;
        setAnalyticsData({
          metrics: data.metrics || {},
          sentiment: data.sentiment || {},
          summary: data.summary ? (typeof data.summary === "string" ? { text: data.summary } : data.summary) : null,
          topics: data.topics || [],
          concerns: data.concerns || [],
          suggestions: data.suggestions || [],
        });
      })
      .catch((err) => {
        if (!isMounted) return;
        setMessage(err.message || "Failed to load analytics.");
        setIsError(true);
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId, dateRange, categoryId, initialMetrics]);

  // Automatically check for new feedback every 30 seconds.
  useEffect(() => {
    if (!currentUser?.userId || generating || loading) return;

    let isChecking = false;

    const checkForNewFeedback = async () => {
      if (isChecking) return;

      isChecking = true;

      try {
        const params = {
          dateRange,
          categoryId: categoryId === "all" ? undefined : categoryId,
        };

        const status = await adminApi.getAnalyticsStatus(
          currentUser.userId,
          params
        );

        if (!status?.needsRefresh) return;

        setGenerating(true);
        setMessage("");
        setIsError(false);

        try {
          const payload = {
            dateRange,
            categoryId: categoryId === "all" ? null : categoryId,
          };

          const data = await adminApi.generateAnalytics(
            currentUser.userId,
            payload
          );

          if (data) {
            setAnalyticsData({
              metrics: data.metrics || {},
              sentiment: data.sentiment || {},
              summary: data.summary
                ? (typeof data.summary === "string"
                    ? { text: data.summary }
                    : data.summary)
                : null,
              topics: data.topics || [],
              concerns: data.concerns || [],
              suggestions: data.suggestions || [],
            });
          }

          setMessage("AI analytics automatically updated with new feedback.");
        } catch (error) {
          setMessage(
            error?.message || "Automatic analytics refresh failed."
          );
          setIsError(true);
        } finally {
          setGenerating(false);
        }
      } catch (error) {
        console.error("Unable to check analytics freshness:", error);
      } finally {
        isChecking = false;
      }
    };

    const intervalId = setInterval(checkForNewFeedback, 30000);

    return () => clearInterval(intervalId);
  }, [
    currentUser?.userId,
    dateRange,
    categoryId,
    generating,
    loading,
  ]);

  const handleFilterChange = (nextDateRange, nextCategoryId) => {
    onFilterChange?.({
      dateRange: nextDateRange,
      categoryId: nextCategoryId,
    });
  };

  const handleDateChange = (value) => {
    setDateRange(value);
    handleFilterChange(value, categoryId);
  };

  const handleCategoryChange = (value) => {
    setCategoryId(value);
    handleFilterChange(dateRange, value);
  };

  const handleGenerateAnalysis = async () => {
    setGenerating(true);
    setMessage("");
    setIsError(false);

    try {
      if (onGenerateAnalysis) {
        await onGenerateAnalysis({ dateRange, categoryId });
        setMessage("Analysis generation completed.");
      } else if (currentUser?.userId) {
        const payload = {
          dateRange,
          categoryId: categoryId === "all" ? null : categoryId,
        };
        const data = await adminApi.generateAnalytics(currentUser.userId, payload);
        if (data) {
          setAnalyticsData({
            metrics: data.metrics || {},
            sentiment: data.sentiment || {},
            summary: data.summary ? (typeof data.summary === "string" ? { text: data.summary } : data.summary) : null,
            topics: data.topics || [],
            concerns: data.concerns || [],
            suggestions: data.suggestions || [],
          });
        }
        setMessage("Fresh AI analysis generated successfully!");
      } else {
        setMessage("Analysis generated.");
      }
    } catch (error) {
      setMessage(
        error?.message || "Unable to generate analysis. Please try again."
      );
      setIsError(true);
    } finally {
      setGenerating(false);
    }
  };

  const { metrics, sentiment, summary, topics, concerns, suggestions } = analyticsData;

  const sentimentItems = [
    {
      label: "Positive",
      percentage: sentiment.positive?.percentage,
      colorClass: "bg-success",
    },
    {
      label: "Neutral",
      percentage: sentiment.neutral?.percentage,
      colorClass: "bg-text-secondary",
    },
    {
      label: "Negative",
      percentage: sentiment.negative?.percentage,
      colorClass: "bg-error",
    },
  ];

  const hasSummary = Boolean(summary?.text);

  return (
    <div className="flex min-h-screen bg-surface-subtle text-on-surface">
      <AdminSidebar
        activeItem="AI Analytics"
        mobileOpen={mobileMenuOpen}
        onClose={() => setMobileMenuOpen(false)}
      />

        <div className="flex min-w-0 flex-1 flex-col">
          <AdminHeader
            title="AI Analytics"
            user={currentUser}
            onMenuClick={() => setMobileMenuOpen(true)}
          />

          <main className="mx-auto flex w-full max-w-6xl flex-1 flex-col gap-6 p-4 sm:p-6 lg:p-8">
            {loading && (
              <div className="flex items-center gap-2 text-sm text-text-secondary">
                <Loader2 size={16} className="animate-spin text-primary" />
                <span>Loading analytics...</span>
              </div>
            )}

            {message && (
              <div
                className={`flex items-center gap-2 rounded-lg p-3 text-sm border ${
                  isError
                    ? "text-feedback-negative bg-feedback-negative/10 border-feedback-negative/20"
                    : "text-feedback-positive bg-feedback-positive/10 border-feedback-positive/20"
                }`}
              >
                {isError && <AlertCircle size={16} className="shrink-0" />}
                <span>{message}</span>
              </div>
            )}
            {/* Page heading and filters */}
            <section className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
              <div>
                <h2 className="text-2xl font-semibold tracking-tight text-on-surface">
                  AI Analytics
                </h2>
                <p className="mt-1 text-sm text-text-secondary">
                  Automated sentiment analysis, topic clustering, and
                  actionable recommendations.
                </p>
              </div>

              <div className="flex flex-wrap items-center gap-3">
                <select
                  aria-label="Filter by date"
                  value={dateRange}
                  onChange={(event) => handleDateChange(event.target.value)}
                  className="rounded border border-border bg-surface px-3 py-2.5 text-sm text-on-surface outline-none focus:border-border-focus focus:ring-2 focus:ring-primary"
                >
                  <option value="30d">Last 30 days</option>
                  <option value="90d">Last 90 days</option>
                  <option value="all">All time</option>
                </select>

                <select
                  aria-label="Filter by category"
                  value={categoryId}
                  onChange={(event) =>
                    handleCategoryChange(event.target.value)
                  }
                  className="rounded border border-border bg-surface px-3 py-2.5 text-sm text-on-surface outline-none focus:border-border-focus focus:ring-2 focus:ring-primary"
                >
                  <option value="all">All Categories</option>
                  {categoriesList.map((category) => (
                    <option
                      key={category.id}
                      value={category.id}
                    >
                      {category.name}
                    </option>
                  ))}
                </select>

                <button
                  type="button"
                  onClick={handleGenerateAnalysis}
                  disabled={generating}
                  className="inline-flex shrink-0 items-center justify-center gap-2 rounded bg-primary px-4 py-2.5 text-sm font-medium text-on-primary transition-colors hover:bg-primary-hover disabled:cursor-not-allowed disabled:opacity-60"
                >
                  <Sparkles size={16} />
                  {generating ? "Generating..." : "Generate Analysis"}
                </button>
              </div>
            </section>

            {/* Summary metrics */}
            <section className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
              <AnalyticsMetric
                label="Analyzed Responses"
                value={formatNumber(metrics.analyzedResponses)}
              />

              <AnalyticsMetric
                label="Positive Sentiment"
                value={
                  typeof sentiment.positive?.percentage === "number"
                    ? `${sentiment.positive.percentage}%`
                    : "—"
                }
                colorClass="text-success"
              />

              <AnalyticsMetric
                label="Neutral Sentiment"
                value={
                  typeof sentiment.neutral?.percentage === "number"
                    ? `${sentiment.neutral.percentage}%`
                    : "—"
                }
                colorClass="text-text-secondary"
              />

              <AnalyticsMetric
                label="Negative Sentiment"
                value={
                  typeof sentiment.negative?.percentage === "number"
                    ? `${sentiment.negative.percentage}%`
                    : "—"
                }
                colorClass="text-error"
              />
            </section>

            {/* Sentiment distribution and AI summary */}
            <section className="grid grid-cols-1 gap-6 lg:grid-cols-12">
              <article className="flex flex-col gap-5 rounded-md border border-border bg-surface p-6 lg:col-span-5">
                <h3 className="text-base font-semibold text-on-surface">
                  Sentiment Distribution
                </h3>

                <div className="flex flex-col gap-5">
                  {sentimentItems.map((item) => (
                    <SentimentBar
                      key={item.label}
                      label={item.label}
                      percentage={item.percentage}
                      colorClass={item.colorClass}
                    />
                  ))}
                </div>

                {typeof metrics.analyzedResponses === "number" && (
                  <p className="border-t border-border pt-3 text-xs text-text-secondary">
                    Based on {formatNumber(metrics.analyzedResponses)} analyzed
                    answers
                  </p>
                )}
              </article>

              <article className="flex flex-col gap-3 rounded-md border border-border bg-primary-container p-6 lg:col-span-7">
                <div className="flex items-center gap-2 text-primary">
                  <Sparkles size={20} />
                  <h3 className="text-base font-semibold text-on-primary-container">
                    AI-Generated Feedback Summary
                  </h3>
                </div>

                {hasSummary ? (
                  <>
                    <p className="text-sm leading-7 text-on-primary-container">
                      {summary.text}
                    </p>

                    <span className="text-xs text-primary">
                      {summary.updatedAt
                        ? `Updated ${summary.updatedAt}`
                        : "AI-generated summary"}
                      {typeof summary.responseCount === "number" &&
                        ` · Based on ${formatNumber(summary.responseCount)} analyzed answers`}
                    </span>
                  </>
                ) : (
                  <EmptyMessage message="No AI summary is available for the selected filters. Generate an analysis to view insights here." />
                )}
              </article>
            </section>

            {/* Topics, concerns and suggestions */}
            <section className="grid grid-cols-1 items-stretch gap-6 lg:grid-cols-3">
              {/* Common topics */}
              <article className="flex flex-col gap-4 rounded-md border border-border bg-surface p-6">
                <div className="flex items-center gap-2">
                  <MessageSquare size={18} className="text-primary" />
                  <h3 className="text-base font-semibold text-on-surface">
                    Commonly Discussed Topics
                  </h3>
                </div>

                {topics.length > 0 ? (
                  <ul className="flex flex-col">
                    {topics.map((topic) => (
                      <li
                        key={topic.id}
                        className="flex items-center justify-between gap-3 border-b border-border py-3 last:border-0"
                      >
                        <span className="text-sm text-on-surface">
                          {topic.name}
                        </span>
                        <span className="shrink-0 whitespace-nowrap text-xs font-medium text-primary tabular-nums">
                          {typeof topic.mentions === "number"
                            ? `${formatNumber(topic.mentions)} mentions`
                            : "—"}
                        </span>
                      </li>
                    ))}
                  </ul>
                ) : (
                  <EmptyMessage message="No topics identified yet." />
                )}
              </article>

              {/* Recurring concerns */}
              <article className="flex flex-col gap-4 rounded-md border border-border bg-surface p-6">
                <div className="flex items-center gap-2">
                  <AlertCircle size={18} className="text-warning" />
                  <h3 className="text-base font-semibold text-on-surface">
                    Recurring Concerns
                  </h3>
                </div>

                {concerns.length > 0 ? (
                  <ul className="flex flex-col">
                    {concerns.map((concern) => (
                      <li
                        key={concern.id}
                        className="flex items-center justify-between gap-3 border-b border-border py-3 last:border-0"
                      >
                        <span className="text-sm text-on-surface">
                          {concern.name}
                        </span>
                        <span
                          className={`shrink-0 rounded px-2 py-0.5 text-xs font-medium tabular-nums ${
                            concern.severity === "high"
                              ? "bg-error-container text-on-error-container"
                              : "bg-warning-container text-on-warning-container"
                          }`}
                        >
                          {typeof concern.count === "number"
                            ? formatNumber(concern.count)
                            : "—"}
                        </span>
                      </li>
                    ))}
                  </ul>
                ) : (
                  <EmptyMessage message="No recurring concerns identified." />
                )}
              </article>

              {/* Improvement suggestions */}
              <article className="flex flex-col gap-4 rounded-md border border-border bg-surface p-6">
                <div className="flex items-center gap-2">
                  <Lightbulb size={18} className="text-primary" />
                  <h3 className="text-base font-semibold text-on-surface">
                    Improvement Suggestions
                  </h3>
                </div>

                {suggestions.length > 0 ? (
                  <ul className="flex flex-col">
                    {suggestions.map((suggestion, index) => (
                      <li
                        key={suggestion.id}
                        className="border-b border-border py-3 text-sm leading-6 text-text-secondary last:border-0"
                      >
                        <span className="mr-2 font-medium text-primary">
                          {index + 1}.
                        </span>
                        {suggestion.text}
                      </li>
                    ))}
                  </ul>
                ) : (
                  <EmptyMessage message="No improvement suggestions available yet." />
                )}
              </article>
            </section>
          </main>
        </div>
    </div>
  );
}
