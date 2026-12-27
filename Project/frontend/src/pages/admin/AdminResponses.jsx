
import { useMemo, useState, useEffect } from "react";
import { MessageSquare, Search, Star, Loader2, AlertCircle } from "lucide-react";
import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

function SentimentBadge({ sentiment }) {
  const value = sentiment?.toLowerCase();

  const styles = {
    positive: "bg-success-container text-on-success-container",
    neutral: "bg-surface-subtle border border-border text-text-secondary",
    negative: "bg-error-container text-on-error-container",
  };

  if (!sentiment) {
    return <span className="text-text-secondary">—</span>;
  }

  return (
    <span
      className={`inline-flex items-center px-2 py-0.5 rounded-full font-label text-xs capitalize ${
        styles[value] || styles.neutral
      }`}
    >
      {sentiment}
    </span>
  );
}

function formatDate(value, includeYear = false) {
  if (!value) return "—";

  const date = new Date(value);

  if (Number.isNaN(date.getTime())) return value;

  return new Intl.DateTimeFormat("en", {
    month: "short",
    day: "numeric",
    ...(includeYear && { year: "numeric" }),
  }).format(date);
}

function getAnswerList(response) {
  const answers = response?.answers || response?.responses || [];

  if (Array.isArray(answers)) {
    return answers.map((item, index) => ({
      id: item.id || index,
      question:
        item.question ||
        item.questionText ||
        item.prompt ||
        `Question ${index + 1}`,
      answer: item.answer ?? item.value ?? "No answer provided",
    }));
  }

  if (answers && typeof answers === "object") {
    return Object.entries(answers).map(([question, answer], index) => ({
      id: index,
      question,
      answer,
    }));
  }

  return [];
}

function ResponseDetails({ response }) {
  if (!response) {
    return (
      <aside className="lg:col-span-5 bg-surface border border-border rounded-md p-8 flex flex-col items-center justify-center text-center min-h-80">
        <MessageSquare size={32} className="text-text-secondary mb-3" />
        <h3 className="font-semibold text-on-surface">
          No response selected
        </h3>
        <p className="text-sm text-text-secondary mt-1">
          Select a submission from the table to view its details.
        </p>
      </aside>
    );
  }

  const respondentName = response.isAnonymous
    ? "Anonymous"
    : response.respondentName || response.userName || "Respondent";

  const answers = getAnswerList(response);

  return (
    <aside className="lg:col-span-5 bg-surface border border-border rounded-md p-5 sm:p-6 flex flex-col gap-5">
      <div className="flex items-start justify-between gap-3 pb-4 border-b border-border">
        <div className="flex flex-col gap-1 min-w-0">
          <span className="text-xs text-text-secondary uppercase tracking-wider">
            Selected Response
          </span>

          <h3 className="text-xl font-semibold text-on-surface break-words">
            {respondentName}
          </h3>

          <span className="text-sm text-text-secondary">
            {response.formTitle || response.formName || "Feedback Form"}
            {" · "}
            {formatDate(response.submittedAt, true)}
          </span>
        </div>

        <SentimentBadge sentiment={response.sentiment} />
      </div>

      <div className="grid grid-cols-2 gap-3 bg-surface-subtle border border-border rounded p-3.5">
        <div className="flex flex-col gap-1">
          <span className="text-xs text-text-secondary">Category</span>
          <span className="text-sm font-medium text-on-surface">
            {response.category || "—"}
          </span>
        </div>

        <div className="flex flex-col gap-1">
          <span className="text-xs text-text-secondary">Rating</span>
          <span className="text-sm font-medium text-on-surface flex items-center gap-1">
            {response.rating ?? "—"}
            {response.rating != null && (
              <>
                <span className="text-text-secondary">/ 5</span>
                <Star size={14} className="text-warning fill-warning" />
              </>
            )}
          </span>
        </div>
      </div>

      <div className="flex flex-col gap-5">
        {answers.length > 0 ? (
          answers.map((item, index) => (
            <div key={item.id} className="flex flex-col gap-1.5">
              <span className="text-xs font-medium text-text-secondary">
                {index + 1}. {item.question}
              </span>

              <p className="text-sm leading-6 text-on-surface whitespace-pre-wrap break-words">
                {typeof item.answer === "object"
                  ? JSON.stringify(item.answer)
                  : String(item.answer)}
              </p>
            </div>
          ))
        ) : (
          <p className="text-sm text-text-secondary">
            No detailed answers are available for this submission.
          </p>
        )}
      </div>

      <div className="pt-3 border-t border-border">
        <p className="text-xs leading-5 text-text-secondary">
          Anonymous submissions hide personal identifiers and display
          "Anonymous" in this panel.
        </p>
      </div>
    </aside>
  );
}

export default function AdminResponses({
  user: initialUser = null,
  responses: initialResponses = [],
  forms: initialForms = [],
  categories: initialCategories = [],
  initialFilters = {},
  onFilterChange,
}) {
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [searchValue, setSearchValue] = useState("");
  const [selectedResponseId, setSelectedResponseId] = useState(null);
  const [responseDetails, setResponseDetails] = useState(null);

  const [responsesList, setResponsesList] = useState(initialResponses);
  const [formsList, setFormsList] = useState(initialForms);
  const [categoriesList, setCategoriesList] = useState(initialCategories);

  const [formFilter, setFormFilter] = useState(
    initialFilters.formId || "all"
  );
  const [categoryFilter, setCategoryFilter] = useState(
    initialFilters.categoryId || "all"
  );
  const [dateFilter, setDateFilter] = useState(
    initialFilters.dateRange || "30d"
  );

  const [loading, setLoading] = useState(false);
  const [loadingDetails, setLoadingDetails] = useState(false);
  const [error, setError] = useState("");

  // Load forms and categories for filters if needed
  useEffect(() => {
    if (!currentUser?.userId) return;

    if (initialForms.length === 0) {
      adminApi.getForms(currentUser.userId).then((data) => {
        setFormsList(Array.isArray(data) ? data : []);
      }).catch(console.error);
    }

    if (initialCategories.length === 0) {
      adminApi.getCategories(currentUser.userId).then((data) => {
        setCategoriesList(Array.isArray(data) ? data : []);
      }).catch(console.error);
    }
  }, [currentUser?.userId]);

  // Fetch responses whenever filters change
  useEffect(() => {
    if (initialResponses.length > 0) return;
    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);
    setError("");

    const params = {};
    if (formFilter !== "all") params.formId = formFilter;
    if (categoryFilter !== "all") params.categoryId = categoryFilter;
    if (dateFilter !== "all") params.dateRange = dateFilter;

    adminApi
      .getResponses(currentUser.userId, params)
      .then((data) => {
        if (!isMounted) return;
        setResponsesList(Array.isArray(data) ? data : []);
        if (data && data.length > 0) {
          setSelectedResponseId((prev) => prev || data[0].id);
        }
      })
      .catch((err) => {
        if (!isMounted) return;
        setError(err.message || "Failed to load responses.");
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId, formFilter, categoryFilter, dateFilter]);

  // Fetch details when selected response changes
  useEffect(() => {
    if (!selectedResponseId || !currentUser?.userId) {
      setResponseDetails(null);
      return;
    }

    let isMounted = true;
    setLoadingDetails(true);

    adminApi
      .getResponseDetails(currentUser.userId, selectedResponseId)
      .then((data) => {
        if (!isMounted) return;
        setResponseDetails(data);
      })
      .catch((err) => {
        console.error("Failed to load response details", err);
      })
      .finally(() => {
        if (isMounted) setLoadingDetails(false);
      });

    return () => {
      isMounted = false;
    };
  }, [selectedResponseId, currentUser?.userId]);

  const formOptions = useMemo(() => {
    if (formsList.length > 0) {
      return formsList.map((form) => ({
        id: form.id,
        name: form.title || form.name,
      }));
    }

    const uniqueForms = new Map();
    responsesList.forEach((response) => {
      const id = response.formId || response.formTitle || response.formName;
      const name = response.formTitle || response.formName;
      if (id && name) uniqueForms.set(id, { id, name });
    });
    return Array.from(uniqueForms.values());
  }, [formsList, responsesList]);

  const categoryOptions = useMemo(() => {
    if (categoriesList.length > 0) {
      return categoriesList.map((category) => ({
        id: category.id || category.name,
        name: category.name,
      }));
    }

    const uniqueCategories = new Map();
    responsesList.forEach((response) => {
      if (response.category) {
        uniqueCategories.set(response.category, {
          id: response.category,
          name: response.category,
        });
      }
    });
    return Array.from(uniqueCategories.values());
  }, [categoriesList, responsesList]);

  const filteredResponses = useMemo(() => {
    return responsesList.filter((response) => {
      const search = searchValue.trim().toLowerCase();
      if (!search) return true;
      return [
        response.respondentName,
        response.formTitle,
        response.category,
        response.sentiment,
      ]
        .filter(Boolean)
        .some((val) => String(val).toLowerCase().includes(search));
    });
  }, [responsesList, searchValue]);

  const selectedResponse = responseDetails ||
    filteredResponses.find((r) => r.id === selectedResponseId) ||
    filteredResponses[0] || null;

  function updateFilters(nextFilters) {
    onFilterChange?.({
      formId: nextFilters.formId ?? formFilter,
      categoryId: nextFilters.categoryId ?? categoryFilter,
      dateRange: nextFilters.dateRange ?? dateFilter,
    });
  }

  function handleFormChange(value) {
    setFormFilter(value);
    updateFilters({ formId: value });
    setSelectedResponseId(null);
  }

  function handleCategoryChange(value) {
    setCategoryFilter(value);
    updateFilters({ categoryId: value });
    setSelectedResponseId(null);
  }

  function handleDateChange(value) {
    setDateFilter(value);
    updateFilters({ dateRange: value });
    setSelectedResponseId(null);
  }

  return (
    <div className="flex min-h-screen bg-surface-subtle">
      <AdminSidebar
        activeItem="Responses"
        mobileOpen={mobileMenuOpen}
        onClose={() => setMobileMenuOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <AdminHeader
          title="Feedback Responses"
          user={currentUser}
          searchValue={searchValue}
          onSearchChange={setSearchValue}
          searchPlaceholder="Search responses..."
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
              <span>Loading feedback responses...</span>
            </div>
          )}
          <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            <div>
              <h2 className="text-2xl font-semibold text-on-surface">
                Feedback Responses
              </h2>
              <p className="text-sm text-text-secondary mt-1">
                Select any submission to review full response details.
              </p>
            </div>

            <div className="flex flex-wrap items-center gap-3">
              <select
                aria-label="Filter by form"
                value={formFilter}
                onChange={(event) => handleFormChange(event.target.value)}
                className="px-3 py-2 rounded border border-border bg-surface text-on-surface text-sm focus:outline-none focus:border-border-focus focus-visible:ring-2 focus-visible:ring-primary"
              >
                <option value="all">All Forms</option>
                {formOptions.map((form) => (
                  <option key={form.id} value={form.id}>
                    {form.name}
                  </option>
                ))}
              </select>

              <select
                aria-label="Filter by category"
                value={categoryFilter}
                onChange={(event) => handleCategoryChange(event.target.value)}
                className="px-3 py-2 rounded border border-border bg-surface text-on-surface text-sm focus:outline-none focus:border-border-focus focus-visible:ring-2 focus-visible:ring-primary"
              >
                <option value="all">All Categories</option>
                {categoryOptions.map((category) => (
                  <option key={category.id} value={category.id}>
                    {category.name}
                  </option>
                ))}
              </select>

              <select
                aria-label="Filter by date"
                value={dateFilter}
                onChange={(event) => handleDateChange(event.target.value)}
                className="px-3 py-2 rounded border border-border bg-surface text-on-surface text-sm focus:outline-none focus:border-border-focus focus-visible:ring-2 focus-visible:ring-primary"
              >
                <option value="30d">Last 30 days</option>
                <option value="7d">Last 7 days</option>
                <option value="90d">Last 90 days</option>
                <option value="all">All time</option>
              </select>
            </div>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-12 gap-6 items-start">
            <section className="lg:col-span-7 bg-surface border border-border rounded-md overflow-hidden">
              <div className="px-4 py-3 border-b border-border flex items-center justify-between">
                <h3 className="font-semibold text-sm text-on-surface">
                  Submissions
                </h3>
                <span className="text-xs text-text-secondary">
                  {filteredResponses.length} results
                </span>
              </div>

              {filteredResponses.length > 0 ? (
                <div className="overflow-x-auto">
                  <table className="w-full text-left border-collapse">
                    <thead>
                      <tr className="bg-surface-subtle border-b border-border">
                        {[
                          "Respondent",
                          "Form",
                          "Category",
                          "Rating",
                          "Sentiment",
                          "Date",
                        ].map((heading) => (
                          <th
                            key={heading}
                            className="px-3.5 py-3 text-xs font-semibold text-on-surface uppercase tracking-wider whitespace-nowrap"
                          >
                            {heading}
                          </th>
                        ))}
                      </tr>
                    </thead>

                    <tbody className="divide-y divide-border">
                      {filteredResponses.map((response) => {
                        const isSelected =
                          response.id === selectedResponse?.id;

                        return (
                          <tr
                            key={response.id}
                            onClick={() =>
                              setSelectedResponseId(response.id)
                            }
                            className={`cursor-pointer transition-colors ${
                              isSelected
                                ? "bg-primary-container"
                                : "hover:bg-surface-subtle"
                            }`}
                          >
                            <td
                              className={`px-3.5 py-3.5 text-sm whitespace-nowrap ${
                                isSelected
                                  ? "font-semibold text-on-primary-container"
                                  : "text-on-surface"
                              }`}
                            >
                              {response.isAnonymous
                                ? "Anonymous"
                                : response.respondentName ||
                                  response.userName ||
                                  "Respondent"}
                            </td>

                            <td className="px-3.5 py-3.5 text-sm text-on-surface min-w-36">
                              {response.formTitle ||
                                response.formName ||
                                "—"}
                            </td>

                            <td className="px-3.5 py-3.5 text-sm text-text-secondary">
                              {response.category || "—"}
                            </td>

                            <td className="px-3.5 py-3.5 text-sm tabular-nums text-on-surface whitespace-nowrap">
                              {response.rating ?? "—"}
                            </td>

                            <td className="px-3.5 py-3.5">
                              <SentimentBadge
                                sentiment={response.sentiment}
                              />
                            </td>

                            <td className="px-3.5 py-3.5 text-sm text-text-secondary whitespace-nowrap">
                              {formatDate(response.submittedAt)}
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              ) : (
                <div className="py-14 px-6 text-center">
                  <Search
                    size={28}
                    className="mx-auto text-text-secondary mb-3"
                  />
                  <h3 className="text-sm font-semibold text-on-surface">
                    No responses found
                  </h3>
                  <p className="text-sm text-text-secondary mt-1">
                    Responses will appear here when submissions are available.
                  </p>
                </div>
              )}
            </section>

            <ResponseDetails response={selectedResponse} />
          </div>
        </main>
      </div>
    </div>
  );
}
