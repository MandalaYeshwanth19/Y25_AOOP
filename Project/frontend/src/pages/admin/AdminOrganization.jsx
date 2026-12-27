
import { useState, useEffect } from "react";
import { Building2, Loader2, AlertCircle, Copy, Check } from "lucide-react";

import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

const DEFAULT_ORGANIZATION = {};

const emptyOrganization = {
  name: "",
  type: "",
  email: "",
  description: "",
  phone: "",
  website: "",
  status: "",
  organizationCode: "",
  userCount: null,
  activeFormCount: null,
  id: "",
};

export default function AdminOrganization({
  user: initialUser = null,
  initialOrganization = DEFAULT_ORGANIZATION,
  onSave,
}) {
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [organization, setOrganization] = useState(() => ({
    ...emptyOrganization,
    ...initialOrganization,
  }));
  const [prevInitialOrg, setPrevInitialOrg] = useState(initialOrganization);

  const [saving, setSaving] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [isSuccess, setIsSuccess] = useState(false);
  const [copiedCode, setCopiedCode] = useState(false);

  useEffect(() => {
    if (!currentUser?.userId) return;
    if (Object.keys(initialOrganization).length > 0) return;

    let isMounted = true;
    setLoading(true);

    adminApi
      .getOrganization(currentUser.userId)
      .then((data) => {
        if (!isMounted) return;
        // Map backend type (e.g. EDUCATIONAL_INSTITUTION) to lowercase hyphenated format if needed
        let orgType = data.type?.toLowerCase().replace(/_/g, "-") || "";
        setOrganization({
          id: data.id || "",
          name: data.name || "",
          type: orgType,
          email: data.email || "",
          description: data.description || "",
          phone: data.phone || "",
          website: data.website || "",
          status: data.status || "Active",
          organizationCode: data.organizationCode || currentUser?.organizationCode || "",
          userCount: data.userCount ?? 0,
          activeFormCount: data.activeFormCount ?? 0,
        });
      })
      .catch((err) => {
        if (!isMounted) return;
        setMessage(err.message || "Failed to load organization details.");
        setIsSuccess(false);
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId]);

    if (initialOrganization !== prevInitialOrg) {
    setPrevInitialOrg(initialOrganization);
    setOrganization({
      ...emptyOrganization,
      ...initialOrganization,
    });
  }

  const handleCopyCode = async () => {
    const code = organization.organizationCode || currentUser?.organizationCode;
    if (!code) return;
    try {
      await navigator.clipboard.writeText(code);
      setCopiedCode(true);
      setTimeout(() => setCopiedCode(false), 2000);
    } catch {
      // fallback
    }
  };

  function handleChange(event) {
    const { name, value } = event.target;

    setOrganization((current) => ({
      ...current,
      [name]: value,
    }));

    setMessage("");
  }

  async function handleSubmit(event) {
    event.preventDefault();

    setSaving(true);
    setMessage("");

    try {
      if (onSave) {
        await onSave(organization);
        setIsSuccess(true);
        setMessage("Organization details saved successfully.");
      } else if (currentUser?.userId) {
        const typeEnumMap = {
          "educational-institution": "EDUCATIONAL_INSTITUTION",
          company: "COMPANY",
          business: "BUSINESS",
          other: "OTHER",
        };
        const updated = await adminApi.updateOrganization(currentUser.userId, {
          name: organization.name.trim(),
          type: typeEnumMap[organization.type] || organization.type,
          email: organization.email.trim(),
          description: organization.description || "",
          phone: organization.phone || "",
          website: organization.website || "",
        });
        setIsSuccess(true);
        setMessage("Organization details updated successfully.");
        if (updated) {
          setOrganization((prev) => ({
            ...prev,
            name: updated.name || prev.name,
            email: updated.email || prev.email,
          }));
        }
      } else {
        setIsSuccess(true);
        setMessage("Organization details saved locally.");
      }
    } catch (err) {
      setIsSuccess(false);
      setMessage(err.message || "Unable to save organization details. Please try again.");
    } finally {
      setSaving(false);
    }
  }

  const organizationTypeLabels = {
    "educational-institution": "Educational Institution",
    company: "Company",
    business: "Business",
    other: "Other",
  };

  const organizationType =
    organizationTypeLabels[organization.type] || "Not specified";

  return (
    <div className="flex min-h-screen bg-surface-subtle">
      <AdminSidebar
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <AdminHeader
          user={currentUser}
          title="Organization"
          showSearch={false}
          onMenuClick={() => setSidebarOpen(true)}
        />

        <main className="mx-auto flex w-full max-w-4xl flex-col gap-6 p-4 sm:p-6 lg:p-8">
          {loading && (
            <div className="flex items-center gap-2 text-sm text-text-secondary">
              <Loader2 size={16} className="animate-spin text-primary" />
              <span>Loading organization details...</span>
            </div>
          )}
          {/* Page Heading */}
          <div>
            <h2 className="text-2xl font-semibold tracking-tight text-text-primary">
              Organization
            </h2>

            <p className="mt-1 text-sm text-text-secondary">
              Manage your organization profile and primary contact details.
            </p>
          </div>

          {/* Organization Summary */}
          <article className="flex flex-col justify-between gap-4 rounded-xl border border-border bg-white p-6 sm:flex-row sm:items-center">
            <div className="flex items-center gap-4">
              <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-lg bg-primary-container text-primary">
                <Building2 size={25} />
              </div>

              <div className="min-w-0">
                <div className="flex flex-wrap items-center gap-2">
                  <h3 className="text-base font-semibold text-text-primary">
                    {organization.name || "Organization name"}
                  </h3>

                  {organization.status && (
                    <span
                      className={`inline-flex rounded-full px-2 py-0.5 text-xs font-medium ${
                        organization.status.toLowerCase() === "active"
                          ? "bg-success-container text-on-success-container"
                          : "bg-surface-subtle text-text-secondary"
                      }`}
                    >
                      {organization.status}
                    </span>
                  )}
                </div>

                <p className="mt-1 text-sm text-text-secondary">
                  {organizationType}
                  {organization.userCount != null &&
                    ` · ${organization.userCount} registered users`}
                  {organization.activeFormCount != null &&
                    ` · ${organization.activeFormCount} active forms`}
                </p>
              </div>
            </div>

            <div className="flex flex-wrap items-center gap-3">
              {(organization.organizationCode || currentUser?.organizationCode) && (
                <div className="flex items-center gap-2 rounded-lg border border-border bg-surface-subtle px-3 py-2 text-sm">
                  <span className="text-text-secondary">Invite Code:</span>
                  <span className="font-mono font-semibold text-text-primary">
                    {organization.organizationCode || currentUser?.organizationCode}
                  </span>
                  <button
                    type="button"
                    onClick={handleCopyCode}
                    title="Copy Invite Code"
                    className="inline-flex items-center gap-1 rounded p-1 text-primary hover:bg-primary-container transition-colors"
                  >
                    {copiedCode ? <Check size={16} className="text-success" /> : <Copy size={16} />}
                    <span className="text-xs">{copiedCode ? "Copied" : "Copy"}</span>
                  </button>
                </div>
              )}

              {organization.id && (
                <p className="shrink-0 text-sm tabular-nums text-text-secondary">
                  Org ID: {organization.id}
                </p>
              )}
            </div>
          </article>

          {/* Organization Details Form */}
          <form
            onSubmit={handleSubmit}
            className="flex flex-col gap-5 rounded-xl border border-border bg-white p-6"
          >
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              {/* Organization Name */}
              <label className="flex flex-col gap-1.5">
                <span className="text-sm font-medium text-text-primary">
                  Organization Name
                </span>

                <input
                  type="text"
                  name="name"
                  value={organization.name}
                  onChange={handleChange}
                  placeholder="Enter organization name"
                  required
                  className="w-full rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm text-text-primary outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
                />
              </label>

              {/* Organization Type */}
              <label className="flex flex-col gap-1.5">
                <span className="text-sm font-medium text-text-primary">
                  Organization Type
                </span>

                <select
                  name="type"
                  value={organization.type}
                  onChange={handleChange}
                  required
                  className="w-full rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm text-text-primary outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
                >
                  <option value="" disabled>
                    Select organization type
                  </option>
                  <option value="educational-institution">
                    Educational Institution
                  </option>
                  <option value="company">Company</option>
                  <option value="business">Business</option>
                  <option value="other">Other</option>
                </select>
              </label>
            </div>

            {/* Organization Email */}
            <label className="flex flex-col gap-1.5">
              <span className="text-sm font-medium text-text-primary">
                Organization Email
              </span>

              <input
                type="email"
                name="email"
                value={organization.email}
                onChange={handleChange}
                placeholder="Enter organization email"
                required
                className="w-full rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm text-text-primary outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
              />
            </label>

            {/* Description */}
            <label className="flex flex-col gap-1.5">
              <span className="text-sm font-medium text-text-primary">
                Description
              </span>

              <textarea
                name="description"
                value={organization.description}
                onChange={handleChange}
                rows={3}
                placeholder="Describe your organization..."
                className="w-full resize-y rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm text-text-primary outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
              />
            </label>

            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
              {/* Contact Phone */}
              <label className="flex flex-col gap-1.5">
                <span className="text-sm font-medium text-text-primary">
                  Contact Phone
                </span>

                <input
                  type="tel"
                  name="phone"
                  value={organization.phone}
                  onChange={handleChange}
                  placeholder="Enter contact phone"
                  className="w-full rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm text-text-primary outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
                />
              </label>

              {/* Website */}
              <label className="flex flex-col gap-1.5">
                <span className="text-sm font-medium text-text-primary">
                  Website / Address
                </span>

                <input
                  type="text"
                  name="website"
                  value={organization.website}
                  onChange={handleChange}
                  placeholder="Enter website or address"
                  className="w-full rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm text-text-primary outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10"
                />
              </label>
            </div>

            {/* Save Changes */}
            <div className="flex flex-col gap-3 border-t border-border pt-4 sm:flex-row sm:items-center sm:justify-between">
              {message && (
                <div
                  className={`flex items-center gap-1.5 text-sm ${
                    isSuccess ? "text-success" : "text-error"
                  }`}
                >
                  {!isSuccess && <AlertCircle size={15} className="shrink-0" />}
                  <span>{message}</span>
                </div>
              )}
              {!message && <div />}

              <button
                type="submit"
                disabled={saving}
                className="inline-flex items-center justify-center gap-2 rounded-lg bg-primary px-5 py-2.5 text-sm font-semibold text-white transition hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-60"
              >
                {saving && <Loader2 size={16} className="animate-spin" />}
                <span>{saving ? "Saving..." : "Save Changes"}</span>
              </button>
            </div>
          </form>
        </main>
      </div>
    </div>
  );
}
