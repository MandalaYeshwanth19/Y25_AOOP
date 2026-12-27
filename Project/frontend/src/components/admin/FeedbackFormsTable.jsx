
import { Link } from "react-router-dom";

function StatusBadge({ status }) {
  const styles = {
    Published: "bg-success-container text-on-success-container",
    Draft: "bg-warning-container text-on-warning-container",
    Closed: "border border-border bg-surface-subtle text-text-secondary",
  };

  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${
        styles[status] || styles.Closed
      }`}
    >
      {status}
    </span>
  );
}

export default function FeedbackFormsTable({ forms = [] }) {
  if (forms.length === 0) {
    return (
      <div className="rounded-md border border-border bg-surface px-6 py-14 text-center">
        <h3 className="text-base font-semibold text-on-surface">
          No feedback forms found
        </h3>
        <p className="mt-2 text-sm text-text-secondary">
          Create a feedback form to start collecting responses.
        </p>
      </div>
    );
  }

  return (
    <section className="overflow-hidden rounded-md border border-border bg-surface">
      <div className="overflow-x-auto">
        <table className="w-full border-collapse text-left">
          <thead>
            <tr className="border-b border-border bg-surface-subtle">
              {[
                "Form Name",
                "Category",
                "Created Date",
                "Responses",
                "Status",
                "Actions",
              ].map((heading) => (
                <th
                  key={heading}
                  className={`whitespace-nowrap px-4 py-3 text-xs font-semibold uppercase tracking-wider text-text-secondary ${
                    heading === "Actions" ? "text-right" : ""
                  }`}
                >
                  {heading}
                </th>
              ))}
            </tr>
          </thead>

          <tbody className="divide-y divide-border">
            {forms.map((form) => (
              <tr
                key={form.id}
                className="transition-colors hover:bg-surface-subtle"
              >
                <td className="whitespace-nowrap px-4 py-3.5 text-sm font-medium text-on-surface">
                  {form.title}
                </td>

                <td className="whitespace-nowrap px-4 py-3.5 text-sm text-text-secondary">
                  {form.category || "—"}
                </td>

                <td className="whitespace-nowrap px-4 py-3.5 text-sm tabular-nums text-text-secondary">
                  {form.createdAt || "—"}
                </td>

                <td className="px-4 py-3.5 text-sm tabular-nums text-on-surface">
                  {form.responseCount ?? "—"}
                </td>

                <td className="px-4 py-3.5">
                  <StatusBadge status={form.status} />
                </td>

                <td className="whitespace-nowrap px-4 py-3.5 text-right">
                  <div className="inline-flex items-center gap-3">
                    <Link
                      to={`/admin/forms/${form.id}/edit`}
                      className="text-xs font-medium text-primary hover:underline"
                    >
                      Edit
                    </Link>

                    {form.status !== "Draft" ? (
                      <Link
                        to={`/admin/responses?formId=${form.id}`}
                        className="text-xs font-medium text-text-secondary hover:text-on-surface"
                      >
                        Responses
                      </Link>
                    ) : (
                      <span className="text-xs text-text-secondary">
                        Responses
                      </span>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
