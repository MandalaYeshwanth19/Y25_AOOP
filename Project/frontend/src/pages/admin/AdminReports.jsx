
import { useEffect, useMemo, useState } from "react";
import { Download, BarChart3, Loader2, AlertCircle } from "lucide-react";
import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

const dateRangeOptions = [
  { value: "6m", label: "Last 6 months" },
  { value: "30d", label: "Last 30 days" },
  { value: "1y", label: "Last 12 months" },
];

function getStartDate(range) {
  const date = new Date();

  if (range === "30d") {
    date.setDate(date.getDate() - 30);
  } else if (range === "1y") {
    date.setFullYear(date.getFullYear() - 1);
  } else {
    date.setMonth(date.getMonth() - 5);
    date.setDate(1);
  }

  date.setHours(0, 0, 0, 0);
  return date;
}

function formatNumber(value) {
  return Number(value || 0).toLocaleString();
}

function SummaryCard({ label, value, valueColor = "text-text-primary" }) {
  return (
    <article className="flex flex-col gap-1 rounded-md border border-border bg-white p-5">
      <span className="text-sm font-medium text-text-secondary">{label}</span>
      <span className={`text-2xl font-semibold tabular-nums ${valueColor}`}>
        {value}
      </span>
    </article>
  );
}

function EmptyChart({ message }) {
  return (
    <div className="flex min-h-40 flex-col items-center justify-center gap-2 text-center">
      <BarChart3 size={28} className="text-text-secondary" />
      <p className="text-sm text-text-secondary">{message}</p>
    </div>
  );
}

function RatingTrend({ data = [] }) {
  if (!data.some((item) => Number(item.count) > 0)) {
    return <EmptyChart message="No rating data available for this period." />;
  }

  return (
    <>
      <div className="grid h-40 grid-cols-6 items-end gap-3 border-b border-border pb-3 pt-4 sm:gap-4">
        {data.map((item, index) => {
          const average = Number(item.average || 0);
          const count = Number(item.count || 0);
          const height = average ? Math.max((average / 5) * 100, 4) : 0;

          return (
            <div
              key={`${item.label}-${index}`}
              className="flex h-full flex-col items-center justify-end gap-1.5"
            >
              <span className="text-xs tabular-nums text-text-secondary">
                {count ? average.toFixed(1) : "—"}
              </span>
              <div
                className="w-full max-w-10 rounded-t bg-primary"
                style={{ height: `${height}%` }}
                title={`${count} responses`}
              />
            </div>
          );
        })}
      </div>

      <div className="grid grid-cols-6 gap-3 text-center sm:gap-4">
        {data.map((item, index) => (
          <span
            key={`${item.label}-${index}`}
            className="text-xs text-text-secondary"
          >
            {item.label}
          </span>
        ))}
      </div>
    </>
  );
}

function SentimentDistribution({ sentiment }) {
  const sentiments = [
    {
      key: "positive",
      label: "Positive",
      color: "bg-success",
      textColor: "text-on-success-container",
    },
    {
      key: "neutral",
      label: "Neutral",
      color: "bg-text-secondary",
      textColor: "text-text-secondary",
    },
    {
      key: "negative",
      label: "Negative",
      color: "bg-error",
      textColor: "text-error",
    },
  ];

  const total =
    Number(sentiment?.positive || 0) +
    Number(sentiment?.neutral || 0) +
    Number(sentiment?.negative || 0);

  if (total === 0) {
    return (
      <EmptyChart message="Sentiment analysis is not available for these responses yet." />
    );
  }

  return (
    <>
      <div className="flex flex-col gap-4">
        {sentiments.map((item) => {
          const count = Number(sentiment?.[item.key] || 0);
          const percentage = Math.round((count / total) * 100);

          return (
            <div key={item.key} className="flex flex-col gap-1.5">
              <div className="flex justify-between gap-2">
                <span className="text-sm font-medium text-text-primary">
                  {item.label}
                </span>
                <span
                  className={`text-sm font-medium tabular-nums ${item.textColor}`}
                >
                  {percentage}% ({formatNumber(count)})
                </span>
              </div>

              <div className="h-2.5 w-full overflow-hidden rounded-full border border-border bg-surface-subtle">
                <div
                  className={`h-full rounded-full ${item.color}`}
                  style={{ width: `${percentage}%` }}
                />
              </div>
            </div>
          );
        })}
      </div>

      <div className="border-t border-border pt-3">
        <span className="text-xs text-text-secondary">
          Based on {formatNumber(total)} analyzed responses
        </span>
      </div>
    </>
  );
}

function CategoryComparison({ categories = [] }) {
  const comparison = categories.filter(
    (category) => Number(category.count) > 0
  );

  if (comparison.length === 0) {
    return <EmptyChart message="No category comparison data available." />;
  }

  return (
    <div className="grid grid-cols-1 gap-5 md:grid-cols-2">
      {comparison.map((category) => {
        const average = Number(category.average || 0);

        return (
          <div key={category.id} className="flex flex-col gap-1.5">
            <div className="flex flex-wrap justify-between gap-2">
              <span className="text-sm font-medium text-text-primary">
                {category.name}
              </span>
              <span className="text-xs tabular-nums text-text-secondary">
                {formatNumber(category.count)} responses ·{" "}
                {average ? average.toFixed(1) : "—"} avg
              </span>
            </div>

            <div className="h-2.5 w-full overflow-hidden rounded-full border border-border bg-surface-subtle">
              <div
                className="h-full rounded-full bg-primary"
                style={{ width: `${Math.min((average / 5) * 100, 100)}%` }}
              />
            </div>
          </div>
        );
      })}
    </div>
  );
}

export default function AdminReports() {
  const { user: currentUser } = useAuth();

  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [dateRange, setDateRange] = useState("6m");
  const [categoryFilter, setCategoryFilter] = useState("all");
  const [formFilter, setFormFilter] = useState("all");

  const [report, setReport] = useState(null);
  const [exportResponses, setExportResponses] = useState([]);
  const [categoriesList, setCategoriesList] = useState([]);
  const [formsList, setFormsList] = useState([]);

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  // Load forms, categories and individual responses for CSV export.
  useEffect(() => {
    if (!currentUser?.userId) return;

    let isMounted = true;

    async function loadSupportingData() {
      const results = await Promise.allSettled([
        adminApi.getForms(currentUser.userId),
        adminApi.getCategories(currentUser.userId),
        adminApi.getResponses(currentUser.userId, { dateRange: "all" }),
      ]);

      if (!isMounted) return;

      if (results[0].status === "fulfilled") {
        setFormsList(Array.isArray(results[0].value) ? results[0].value : []);
      }

      if (results[1].status === "fulfilled") {
        setCategoriesList(
          Array.isArray(results[1].value) ? results[1].value : []
        );
      }

      if (results[2].status === "fulfilled") {
        setExportResponses(
          Array.isArray(results[2].value) ? results[2].value : []
        );
      }
    }

    loadSupportingData();

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId]);

  // Fetch aggregated report data from the dedicated Reports endpoint.
  useEffect(() => {
    if (!currentUser?.userId) return;

    let isMounted = true;

    async function loadReport() {
      setLoading(true);
      setError("");

      try {
        const data = await adminApi.getReports(currentUser.userId, {
          dateRange,
          categoryId: categoryFilter,
          formId: formFilter,
        });

        if (isMounted) {
          setReport(data);
        }
      } catch (err) {
        if (isMounted) {
          setReport(null);
          setError(err.message || "Failed to load report data.");
        }
      } finally {
        if (isMounted) {
          setLoading(false);
        }
      }
    }

    loadReport();

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId, dateRange, categoryFilter, formFilter]);

  const summary = report?.summary || {};
  const ratingTrend = report?.ratingTrend || [];
  const sentiment = report?.sentiment || {};
  const categories = report?.categories || [];

  const hasSentimentData =
    Number(sentiment.positive || 0) +
    Number(sentiment.neutral || 0) +
    Number(sentiment.negative || 0) >
    0;

  const filteredExportResponses = useMemo(() => {
    const startDate = getStartDate(dateRange);

    return exportResponses.filter((response) => {
      const submittedAt = new Date(response.submittedAt);

      if (dateRange !== "all" && submittedAt < startDate) {
        return false;
      }

      if (
        formFilter !== "all" &&
        String(response.formId) !== String(formFilter)
      ) {
        return false;
      }

      if (
        categoryFilter !== "all" &&
        String(response.categoryId) !== String(categoryFilter)
      ) {
        return false;
      }

      return true;
    });
  }, [exportResponses, dateRange, formFilter, categoryFilter]);

  function exportReport() {
    if (filteredExportResponses.length === 0) return;

    const headers = [
      "Response ID",
      "Submitted At",
      "Form",
      "Category",
      "Rating",
      "Sentiment",
      "Comments",
    ];

    const escapeCsv = (value) =>
      `"${String(value ?? "").replace(/"/g, '""')}"`;

    const rows = filteredExportResponses.map((response) => [
      response.id,
      response.submittedAt,
      response.formTitle,
      response.categoryName,
      response.rating,
      response.sentiment,
      response.comments,
    ]);

    const csv = [headers, ...rows]
      .map((row) => row.map(escapeCsv).join(","))
      .join("\n");

    const blob = new Blob(["\uFEFF", csv], {
      type: "text/csv;charset=utf-8;",
    });

    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");

    link.href = url;
    link.download = "feedbackai-detailed-report.csv";
    document.body.appendChild(link);
    link.click();
    link.remove();

    URL.revokeObjectURL(url);
  }

  return (
    <div className="flex min-h-screen bg-surface-subtle">
      <AdminSidebar
        mobileOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <AdminHeader
          title="Detailed Reports"
          user={currentUser}
          onMenuClick={() => setSidebarOpen(true)}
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
              <span>Loading reports...</span>
            </div>
          )}

          <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
            <div>
              <h2 className="text-2xl font-semibold tracking-tight text-text-primary">
                Detailed Reports
              </h2>
              <p className="mt-1 text-sm text-text-secondary">
                Explore response trends, category comparisons, and sentiment
                breakdowns.
              </p>
            </div>

            <div className="flex flex-wrap items-center gap-3">
              <select
                aria-label="Filter by date range"
                value={dateRange}
                onChange={(event) => setDateRange(event.target.value)}
                className="rounded-lg border border-border bg-white px-3 py-2.5 text-sm text-text-primary outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              >
                {dateRangeOptions.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>

              <select
                aria-label="Filter by category"
                value={categoryFilter}
                onChange={(event) => setCategoryFilter(event.target.value)}
                className="rounded-lg border border-border bg-white px-3 py-2.5 text-sm text-text-primary outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              >
                <option value="all">All Categories</option>
                {categoriesList.map((category) => (
                  <option key={category.id} value={category.id}>
                    {category.name}
                  </option>
                ))}
              </select>

              <select
                aria-label="Filter by feedback form"
                value={formFilter}
                onChange={(event) => setFormFilter(event.target.value)}
                className="rounded-lg border border-border bg-white px-3 py-2.5 text-sm text-text-primary outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              >
                <option value="all">All Forms</option>
                {formsList.map((form) => (
                  <option key={form.id} value={form.id}>
                    {form.title}
                  </option>
                ))}
              </select>

              <button
                type="button"
                onClick={exportReport}
                disabled={filteredExportResponses.length === 0}
                className="inline-flex items-center justify-center gap-2 rounded-lg bg-primary px-4 py-2.5 text-sm font-medium text-white transition hover:bg-primary-hover disabled:cursor-not-allowed disabled:opacity-50"
              >
                <Download size={16} />
                Export Report
              </button>
            </div>
          </div>

          <section className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            <SummaryCard
              label="Total Responses"
              value={formatNumber(summary.totalResponses)}
            />

            <SummaryCard
              label="Average Rating"
              value={
                summary.averageRating != null &&
                Number(summary.averageRating) > 0
                  ? `${Number(summary.averageRating).toFixed(1)} / 5.0`
                  : "—"
              }
            />

            <SummaryCard
              label="Positive Feedback"
              value={
                hasSentimentData
                  ? `${formatNumber(summary.positivePercentage)}%`
                  : "—"
              }
              valueColor="text-success"
            />
          </section>

          <section className="grid grid-cols-1 gap-6 lg:grid-cols-12">
            <article className="flex flex-col gap-5 rounded-md border border-border bg-white p-6 lg:col-span-7">
              <div className="flex items-center justify-between gap-2">
                <h3 className="text-base font-semibold text-text-primary">
                  Average Rating Trend
                </h3>
                <span className="text-xs text-text-secondary">
                  Last 6 months
                </span>
              </div>

              <RatingTrend data={ratingTrend} />
            </article>

            <article className="flex flex-col justify-between gap-5 rounded-md border border-border bg-white p-6 lg:col-span-5">
              <h3 className="text-base font-semibold text-text-primary">
                Sentiment Distribution
              </h3>
              <SentimentDistribution sentiment={sentiment} />
            </article>
          </section>

          <section className="flex flex-col gap-4 rounded-md border border-border bg-white p-6">
            <h3 className="text-base font-semibold text-text-primary">
              Category-Wise Feedback Comparison
            </h3>
            <CategoryComparison categories={categories} />
          </section>
        </main>
      </div>
    </div>
  );
}
