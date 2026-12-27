
function DashboardPreview({ data }) {
  const positive = data?.positivePercentage;
  const neutral = data?.neutralPercentage;
  const themes = data?.themeCount;
  const responseCount = data?.responseCount;
  const insights = data?.insights ?? [];

  return (
    <article
      className="bg-surface border border-border rounded-md p-6 shadow-sm flex flex-col gap-5"
      aria-label="Feedback analytics dashboard preview"
    >
      {/* Preview Header */}
      <div className="flex items-center justify-between gap-3 border-b border-border pb-4">
        <div className="flex flex-col gap-0.5 min-w-0">
          <span className="font-title text-title-md text-on-surface">
            Sentiment Overview
          </span>

          <span className="font-body text-body-sm text-text-secondary">
            Feedback Analytics
          </span>
        </div>

        {responseCount != null && (
          <span className="inline-flex items-center px-2.5 py-1 rounded-full bg-primary-container text-on-primary-container font-label text-label-sm tabular-nums shrink-0">
            {responseCount} responses
          </span>
        )}
      </div>

      {/* Analytics Statistics */}
      <div className="grid grid-cols-3 gap-3 sm:gap-4">
        <div className="bg-surface-subtle border border-border rounded p-3.5 flex flex-col gap-1">
          <span className="font-label text-label-sm text-text-secondary">
            Positive
          </span>

          <span className="font-headline text-headline-md text-on-surface tabular-nums">
            {positive != null ? `${positive}%` : "—"}
          </span>
        </div>

        <div className="bg-surface-subtle border border-border rounded p-3.5 flex flex-col gap-1">
          <span className="font-label text-label-sm text-text-secondary">
            Neutral
          </span>

          <span className="font-headline text-headline-md text-on-surface tabular-nums">
            {neutral != null ? `${neutral}%` : "—"}
          </span>
        </div>

        <div className="bg-surface-subtle border border-border rounded p-3.5 flex flex-col gap-1">
          <span className="font-label text-label-sm text-text-secondary">
            Themes
          </span>

          <span className="font-headline text-headline-md text-on-surface tabular-nums">
            {themes ?? "—"}
          </span>
        </div>
      </div>

      {/* Sentiment Distribution */}
      <div className="flex flex-col gap-2">
        <div className="flex items-center justify-between gap-2">
          <span className="font-label text-label-sm text-text-secondary">
            Sentiment Breakdown
          </span>

          {data?.comparison && (
            <span className="font-label text-label-sm text-primary tabular-nums shrink-0">
              {data.comparison}
            </span>
          )}
        </div>

        <div className="w-full h-2.5 rounded-full bg-surface-subtle border border-border overflow-hidden flex">
          <div
            className="h-full bg-primary transition-all duration-300"
            style={{ width: `${positive ?? 0}%` }}
          />

          <div
            className="h-full bg-border transition-all duration-300"
            style={{ width: `${neutral ?? 0}%` }}
          />
        </div>
      </div>

      {/* AI Insights */}
      {insights.length > 0 && (
        <div className="flex flex-col gap-2.5 pt-1">
          {insights.map((insight) => (
            <div
              key={insight.id}
              className="flex items-center justify-between gap-3 px-3.5 py-2.5 rounded border border-border bg-surface"
            >
              <div className="flex items-center gap-2.5 min-w-0">
                <span
                  className={`w-2 h-2 rounded-full shrink-0 ${
                    insight.type === "positive"
                      ? "bg-success"
                      : "bg-warning"
                  }`}
                />

                <span className="font-body text-body-sm text-on-surface truncate">
                  {insight.title}
                </span>
              </div>

              <span
                className={`inline-flex items-center px-2 py-0.5 rounded font-label text-label-sm shrink-0 tabular-nums ${
                  insight.type === "positive"
                    ? "bg-success-container text-on-success-container"
                    : "bg-warning-container text-on-warning-container"
                }`}
              >
                {insight.mentions} mentions
              </span>
            </div>
          ))}
        </div>
      )}
    </article>
  );
}

export default DashboardPreview;
