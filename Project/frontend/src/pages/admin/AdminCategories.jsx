
import { useMemo, useState, useEffect } from "react";
import {
  Plus,
  Pencil,
  Trash2,
  X,
  Tag,
  Loader2,
  AlertCircle,
} from "lucide-react";
import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

const emptyCategory = {
  name: "",
  description: "",
  organizationType: "educational",
  status: "ACTIVE",
};

const organizationTypes = [
  { value: "educational", label: "Educational Institution" },
  { value: "company", label: "Company" },
  { value: "business", label: "Business" },
];

function StatusBadge({ status }) {
  const isActive = status === "ACTIVE";

  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${
        isActive
          ? "bg-success-container text-on-success-container"
          : "border border-border bg-surface-subtle text-text-secondary"
      }`}
    >
      {isActive ? "Active" : "Inactive"}
    </span>
  );
}

function CategoryModal({ category, onClose, onSave, saving }) {
  const [formData, setFormData] = useState(category || emptyCategory);
  const [error, setError] = useState("");

  function handleChange(event) {
    const { name, value } = event.target;

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }));
  }

  function handleSubmit(event) {
    event.preventDefault();

    if (!formData.name.trim()) {
      setError("Category name is required.");
      return;
    }

    if (!formData.description.trim()) {
      setError("Category description is required.");
      return;
    }

    setError("");
    onSave({
      ...formData,
      name: formData.name.trim(),
      description: formData.description.trim(),
    });
  }

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
      <div className="w-full max-w-lg rounded-md border border-border bg-white shadow-xl">
        <div className="flex items-center justify-between border-b border-border px-6 py-4">
          <div>
            <h2 className="text-lg font-semibold text-text-primary">
              {category ? "Edit Category" : "Add Category"}
            </h2>
            <p className="mt-1 text-sm text-text-secondary">
              Configure a feedback category for your organization.
            </p>
          </div>

          <button
            type="button"
            onClick={onClose}
            className="rounded-lg p-2 text-text-secondary hover:bg-surface-subtle"
            aria-label="Close modal"
          >
            <X size={20} />
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-5 p-6">
          <div>
            <label
              htmlFor="category-name"
              className="mb-1.5 block text-sm font-medium text-text-primary"
            >
              Category Name
            </label>
            <input
              id="category-name"
              name="name"
              type="text"
              value={formData.name}
              onChange={handleChange}
              placeholder="Enter category name"
              className="w-full rounded-lg border border-border px-3.5 py-2.5 text-sm outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              required
            />
          </div>

          <div>
            <label
              htmlFor="category-description"
              className="mb-1.5 block text-sm font-medium text-text-primary"
            >
              Description
            </label>
            <textarea
              id="category-description"
              name="description"
              value={formData.description}
              onChange={handleChange}
              placeholder="Describe what this category covers"
              rows={3}
              className="w-full resize-none rounded-lg border border-border px-3.5 py-2.5 text-sm outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              required
            />
          </div>

          <div>
            <label
              htmlFor="organization-type"
              className="mb-1.5 block text-sm font-medium text-text-primary"
            >
              Organization Type
            </label>
            <select
              id="organization-type"
              name="organizationType"
              value={formData.organizationType}
              onChange={handleChange}
              className="w-full rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
            >
              {organizationTypes.map((type) => (
                <option key={type.value} value={type.value}>
                  {type.label}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="category-status"
              className="mb-1.5 block text-sm font-medium text-text-primary"
            >
              Status
            </label>
            <select
              id="category-status"
              name="status"
              value={formData.status}
              onChange={handleChange}
              className="w-full rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
            >
              <option value="ACTIVE">Active</option>
              <option value="INACTIVE">Inactive</option>
            </select>
          </div>

          {error && (
            <p className="text-sm text-error" role="alert">
              {error}
            </p>
          )}

          <div className="flex justify-end gap-3 border-t border-border pt-4">
            <button
              type="button"
              onClick={onClose}
              className="rounded-lg border border-border px-4 py-2.5 text-sm font-medium text-text-secondary hover:bg-surface-subtle"
            >
              Cancel
            </button>

            <button
              type="submit"
              disabled={saving}
              className="rounded-lg bg-primary px-4 py-2.5 text-sm font-medium text-white transition hover:bg-primary-hover disabled:cursor-not-allowed disabled:opacity-60"
            >
              {saving
                ? "Saving..."
                : category
                  ? "Save Changes"
                  : "Add Category"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

const DEFAULT_CATEGORIES = [];

export default function AdminCategories({
  user: initialUser = null,
  initialCategories = DEFAULT_CATEGORIES,
  onAddCategory,
  onUpdateCategory,
  onDeleteCategory,
}) {
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [categories, setCategories] = useState(initialCategories);
  const [prevInitialCategories, setPrevInitialCategories] = useState(initialCategories);
  const [organizationFilter, setOrganizationFilter] = useState("all");
  const [modalOpen, setModalOpen] = useState(false);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [saving, setSaving] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [isError, setIsError] = useState(false);

  useEffect(() => {
    if (initialCategories.length > 0) return;
    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);

    adminApi
      .getCategories(currentUser.userId)
      .then((data) => {
        if (!isMounted) return;
        setCategories(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        if (!isMounted) return;
        setMessage(err.message || "Failed to load categories.");
        setIsError(true);
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId]);

  if (initialCategories !== prevInitialCategories) {
    setPrevInitialCategories(initialCategories);
    setCategories(initialCategories);
  }

  const filteredCategories = useMemo(() => {
    if (organizationFilter === "all") {
      return categories;
    }

    return categories.filter(
      (category) => category.organizationType === organizationFilter
    );
  }, [categories, organizationFilter]);

  function openAddModal() {
    setSelectedCategory(null);
    setModalOpen(true);
    setMessage("");
  }

  function openEditModal(category) {
    setSelectedCategory(category);
    setModalOpen(true);
    setMessage("");
  }

  function closeModal() {
    if (saving) return;

    setModalOpen(false);
    setSelectedCategory(null);
  }

  async function handleSave(categoryData) {
    setSaving(true);
    setMessage("");
    setIsError(false);

    try {
      if (selectedCategory) {
        let updatedCategory = null;
        if (onUpdateCategory) {
          updatedCategory = await onUpdateCategory({
            ...selectedCategory,
            ...categoryData,
          });
        } else if (currentUser?.userId) {
          updatedCategory = await adminApi.updateCategory(
            currentUser.userId,
            selectedCategory.id,
            {
              name: categoryData.name,
              description: categoryData.description,
              status: categoryData.status || "ACTIVE",
            }
          );
        }

        setCategories((previous) =>
          previous.map((category) =>
            category.id === selectedCategory.id
              ? updatedCategory || { ...category, ...categoryData }
              : category
          )
        );
        setMessage("Category updated successfully.");
      } else {
        let newCategory = null;
        if (onAddCategory) {
          newCategory = await onAddCategory(categoryData);
        } else if (currentUser?.userId) {
          newCategory = await adminApi.createCategory(currentUser.userId, {
            name: categoryData.name,
            description: categoryData.description,
            status: categoryData.status || "ACTIVE",
          });
        }

        if (newCategory) {
          setCategories((previous) => [...previous, newCategory]);
        } else {
          setCategories((previous) => [
            ...previous,
            { ...categoryData, id: Date.now() },
          ]);
        }
        setMessage("Category added successfully.");
      }

      setModalOpen(false);
      setSelectedCategory(null);
    } catch (error) {
      setMessage(
        error?.message || "Unable to save the category. Please try again."
      );
      setIsError(true);
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(category) {
    const confirmed = window.confirm(
      `Are you sure you want to delete "${category.name}"?`
    );

    if (!confirmed) return;

    try {
      if (onDeleteCategory) {
        await onDeleteCategory(category.id);
      } else if (currentUser?.userId) {
        await adminApi.deleteCategory(currentUser.userId, category.id);
      }

      setCategories((previous) =>
        previous.filter((item) => item.id !== category.id)
      );

      setMessage("Category deleted successfully.");
      setIsError(false);
    } catch (error) {
      setMessage(
        error?.message || "Unable to delete the category. Please try again."
      );
      setIsError(true);
    }
  }

  return (
    <div className="flex min-h-screen bg-surface-subtle">
      <AdminSidebar
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <AdminHeader
          user={currentUser}
          title="Categories"
          showSearch={false}
          onMenuClick={() => setSidebarOpen(true)}
        />

        <main className="mx-auto flex w-full max-w-6xl flex-1 flex-col gap-6 p-4 sm:p-6 lg:p-8">
          {loading && (
            <div className="flex items-center gap-2 text-sm text-text-secondary">
              <Loader2 size={16} className="animate-spin text-primary" />
              <span>Loading categories...</span>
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
          {/* Page heading */}
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <h2 className="text-2xl font-semibold tracking-tight text-text-primary">
                Categories
              </h2>
              <p className="mt-1 text-sm text-text-secondary">
                Configure feedback categories tailored to your organization
                type.
              </p>
            </div>

            <div className="flex flex-col gap-3 sm:flex-row sm:items-center">
              <select
                aria-label="Filter by organization type"
                value={organizationFilter}
                onChange={(event) =>
                  setOrganizationFilter(event.target.value)
                }
                className="rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm text-text-primary outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              >
                <option value="all">All Organization Types</option>
                {organizationTypes.map((type) => (
                  <option key={type.value} value={type.value}>
                    {type.label}
                  </option>
                ))}
              </select>

              <button
                type="button"
                onClick={openAddModal}
                className="inline-flex items-center justify-center gap-2 rounded-lg bg-primary px-4 py-2.5 text-sm font-medium text-white transition hover:bg-primary-hover"
              >
                <Plus size={17} />
                Add Category
              </button>
            </div>
          </div>

          {message && (
            <div
              role="status"
              className="rounded-lg border border-border bg-white px-4 py-3 text-sm text-text-secondary"
            >
              {message}
            </div>
          )}

          {/* Categories table */}
          <section className="overflow-hidden rounded-md border border-border bg-white">
            <div className="overflow-x-auto">
              <table className="w-full border-collapse text-left">
                <thead>
                  <tr className="border-b border-border bg-surface-subtle">
                    <th className="whitespace-nowrap px-6 py-3 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                      Category Name
                    </th>
                    <th className="min-w-64 px-6 py-3 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                      Description
                    </th>
                    <th className="whitespace-nowrap px-6 py-3 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                      Status
                    </th>
                    <th className="whitespace-nowrap px-6 py-3 text-right text-xs font-semibold uppercase tracking-wider text-text-secondary">
                      Actions
                    </th>
                  </tr>
                </thead>

                <tbody className="divide-y divide-border">
                  {filteredCategories.length > 0 ? (
                    filteredCategories.map((category) => (
                      <tr
                        key={category.id}
                        className="transition-colors hover:bg-surface-subtle"
                      >
                        <td className="whitespace-nowrap px-6 py-4 text-sm font-medium text-text-primary">
                          {category.name}
                        </td>

                        <td className="px-6 py-4 text-sm text-text-secondary">
                          {category.description}
                        </td>

                        <td className="whitespace-nowrap px-6 py-4">
                          <StatusBadge status={category.status} />
                        </td>

                        <td className="whitespace-nowrap px-6 py-4 text-right">
                          <div className="inline-flex items-center gap-2">
                            <button
                              type="button"
                              onClick={() => openEditModal(category)}
                              aria-label={`Edit ${category.name}`}
                              className="rounded-lg p-1.5 text-text-secondary transition hover:bg-surface-subtle hover:text-text-primary"
                            >
                              <Pencil size={16} />
                            </button>

                            <button
                              type="button"
                              onClick={() => handleDelete(category)}
                              aria-label={`Delete ${category.name}`}
                              className="rounded-lg p-1.5 text-text-secondary transition hover:bg-error-container hover:text-error"
                            >
                              <Trash2 size={16} />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan={4} className="px-6 py-16 text-center">
                        <div className="flex flex-col items-center">
                          <div className="mb-3 flex h-12 w-12 items-center justify-center rounded-full bg-primary-container text-primary">
                            <Tag size={22} />
                          </div>

                          <h3 className="text-sm font-semibold text-text-primary">
                            No categories found
                          </h3>

                          <p className="mt-1 max-w-sm text-sm text-text-secondary">
                            {categories.length === 0
                              ? "Add your first feedback category to get started."
                              : "There are no categories for the selected organization type."}
                          </p>

                          {categories.length === 0 && (
                            <button
                              type="button"
                              onClick={openAddModal}
                              className="mt-4 inline-flex items-center gap-2 text-sm font-medium text-primary hover:text-primary-hover"
                            >
                              <Plus size={16} />
                              Add Category
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </section>
        </main>
      </div>

      {modalOpen && (
        <CategoryModal
          category={selectedCategory}
          onClose={closeModal}
          onSave={handleSave}
          saving={saving}
        />
      )}
    </div>
  );
}
