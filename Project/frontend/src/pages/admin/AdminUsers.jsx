
import { useMemo, useState, useEffect } from "react";
import {
  Plus,
  Search,
  Pencil,
  Trash2,
  X,
  Users,
  Loader2,
  AlertCircle,
} from "lucide-react";

import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

const emptyUser = {
  name: "",
  email: "",
  role: "RESPONDENT",
  status: "ACTIVE",
};

const roleOptions = [
  { value: "ADMIN", label: "Administrator" },
  { value: "MEMBER", label: "Member" },
  { value: "RESPONDENT", label: "Respondent" },
];

function RoleBadge({ role }) {
  const styles = {
    ADMIN: "bg-primary-container text-on-primary-container",
    MEMBER: "border border-border bg-surface-subtle text-text-primary",
    RESPONDENT: "bg-surface-subtle text-text-secondary",
  };

  const labels = {
    ADMIN: "Administrator",
    MEMBER: "Member",
    RESPONDENT: "Respondent",
  };

  return (
    <span
      className={`inline-flex items-center rounded px-2.5 py-1 text-xs font-medium ${
        styles[role] || styles.RESPONDENT
      }`}
    >
      {labels[role] || role}
    </span>
  );
}

function StatusBadge({ status }) {
  const isActive = status === "ACTIVE";

  return (
    <span
      className={`inline-flex items-center rounded-full px-2.5 py-1 text-xs font-medium ${
        isActive
          ? "bg-success-container text-on-success-container"
          : "border border-border bg-surface-subtle text-text-secondary"
      }`}
    >
      {isActive ? "Active" : "Inactive"}
    </span>
  );
}

// Page-specific Add/Edit User Modal
function UserModal({ user, onClose, onSave, saving = false }) {
  const [formData, setFormData] = useState(() => ({
    ...emptyUser,
    ...(user || {}),
  }));

  const [error, setError] = useState("");

  function handleChange(event) {
    const { name, value } = event.target;

    setFormData((current) => ({
      ...current,
      [name]: value,
    }));

    setError("");
  }

  function handleSubmit(event) {
    event.preventDefault();

    if (!formData.name.trim()) {
      setError("Please enter the user's name.");
      return;
    }

    if (!formData.email.trim()) {
      setError("Please enter the user's email.");
      return;
    }

    onSave({
      ...formData,
      name: formData.name.trim(),
      email: formData.email.trim(),
    });
  }

  return (
    <div
      className="fixed inset-0 z-[60] flex items-center justify-center bg-black/40 p-4"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) onClose();
      }}
    >
      <div
        role="dialog"
        aria-modal="true"
        aria-labelledby="user-modal-title"
        className="w-full max-w-lg rounded-xl border border-border bg-white p-6 shadow-xl"
      >
        <div className="mb-5 flex items-center justify-between">
          <div>
            <h2
              id="user-modal-title"
              className="text-lg font-semibold text-text-primary"
            >
              {user ? "Edit User" : "Add User"}
            </h2>

            <p className="mt-1 text-sm text-text-secondary">
              {user
                ? "Update this user's details and access."
                : "Enter the details of the new user."}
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

        <form onSubmit={handleSubmit} className="space-y-4">
          <label className="flex flex-col gap-1.5">
            <span className="text-sm font-medium text-text-primary">
              Full Name
            </span>

            <input
              name="name"
              value={formData.name}
              onChange={handleChange}
              placeholder="Enter full name"
              required
              className="w-full rounded-lg border border-border px-3.5 py-2.5 text-sm outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
            />
          </label>

          <label className="flex flex-col gap-1.5">
            <span className="text-sm font-medium text-text-primary">
              Email Address
            </span>

            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              placeholder="Enter email address"
              required
              className="w-full rounded-lg border border-border px-3.5 py-2.5 text-sm outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
            />
          </label>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <label className="flex flex-col gap-1.5">
              <span className="text-sm font-medium text-text-primary">
                Role
              </span>

              <select
                name="role"
                value={formData.role}
                onChange={handleChange}
                className="w-full rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              >
                {roleOptions.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </label>

            <label className="flex flex-col gap-1.5">
              <span className="text-sm font-medium text-text-primary">
                Status
              </span>

              <select
                name="status"
                value={formData.status}
                onChange={handleChange}
                className="w-full rounded-lg border border-border bg-white px-3.5 py-2.5 text-sm outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
              >
                <option value="ACTIVE">Active</option>
                <option value="INACTIVE">Inactive</option>
              </select>
            </label>
          </div>

          {error && (
            <p role="alert" className="text-sm text-error">
              {error}
            </p>
          )}

          <div className="flex justify-end gap-3 border-t border-border pt-4">
            <button
              type="button"
              onClick={onClose}
              className="rounded-lg border border-border px-4 py-2.5 text-sm font-medium text-text-primary hover:bg-surface-subtle"
            >
              Cancel
            </button>

            <button
              type="submit"
              disabled={saving}
              className="rounded-lg bg-primary px-4 py-2.5 text-sm font-semibold text-white hover:bg-primary-hover disabled:cursor-not-allowed disabled:opacity-60"
            >
              {saving ? "Saving..." : user ? "Save Changes" : "Add User"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

const DEFAULT_USERS = [];

// Main Users Page
export default function AdminUsers({
  user: initialUser = null,
  initialUsers = DEFAULT_USERS,
  onAddUser,
  onUpdateUser,
  onDeleteUser,
}) {
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [searchValue, setSearchValue] = useState("");
  const [users, setUsers] = useState(initialUsers);
  const [selectedUser, setSelectedUser] = useState(null);
  const [modalOpen, setModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [isError, setIsError] = useState(false);

  useEffect(() => {
    if (initialUsers.length > 0) return;
    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);

    adminApi
      .getUsers(currentUser.userId)
      .then((data) => {
        if (!isMounted) return;
        setUsers(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        if (!isMounted) return;
        setMessage(err.message || "Failed to load users.");
        setIsError(true);
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId]);

  const filteredUsers = useMemo(() => {
    const query = searchValue.trim().toLowerCase();

    if (!query) return users;

    return users.filter((item) =>
      [item.name, item.email, item.role, item.status].some((value) =>
        String(value ?? "").toLowerCase().includes(query)
      )
    );
  }, [users, searchValue]);

  function openAddModal() {
    setSelectedUser(null);
    setModalOpen(true);
    setMessage("");
  }

  function openEditModal(item) {
    setSelectedUser(item);
    setModalOpen(true);
    setMessage("");
  }

  async function handleSave(formData) {
    setSaving(true);
    setMessage("");
    setIsError(false);

    try {
      if (selectedUser) {
        if (onUpdateUser) {
          await onUpdateUser({ ...selectedUser, ...formData });
        } else if (currentUser?.userId) {
          await adminApi.updateUser(currentUser.userId, selectedUser.id, {
            name: formData.name.trim(),
            email: formData.email.trim(),
            role: formData.role,
            status: formData.status,
          });
        }

        setUsers((current) =>
          current.map((item) =>
            item.id === selectedUser.id ? { ...item, ...formData } : item
          )
        );
        setMessage("User updated successfully.");
      } else {
        let addedUser = null;
        if (onAddUser) {
          addedUser = await onAddUser(formData);
        } else if (currentUser?.userId) {
          addedUser = await adminApi.createUser(currentUser.userId, {
            name: formData.name.trim(),
            email: formData.email.trim(),
            role: formData.role,
            status: formData.status,
          });
        }

        if (addedUser) {
          setUsers((current) => [...current, addedUser]);
        } else {
          setUsers((current) => [
            ...current,
            { ...formData, id: Date.now() },
          ]);
        }
        setMessage("User added successfully.");
      }

      setModalOpen(false);
      setSelectedUser(null);
    } catch (err) {
      setMessage(err.message || "Unable to save user. Please try again.");
      setIsError(true);
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(item) {
    const confirmed = window.confirm(
      `Are you sure you want to delete ${item.name}?`
    );

    if (!confirmed) return;

    try {
      if (onDeleteUser) {
        await onDeleteUser(item.id);
      } else if (currentUser?.userId) {
        await adminApi.deleteUser(currentUser.userId, item.id);
      }

      setUsers((current) =>
        current.filter((userItem) => userItem.id !== item.id)
      );

      setMessage("User deleted successfully.");
      setIsError(false);
    } catch (err) {
      setMessage(err.message || "Unable to delete user. Please try again.");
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
          title="Users"
          searchValue={searchValue}
          onSearchChange={setSearchValue}
          searchPlaceholder="Search users..."
          onMenuClick={() => setSidebarOpen(true)}
        />

        <main className="mx-auto flex w-full max-w-6xl flex-col gap-6 p-4 sm:p-6 lg:p-8">
          {loading && (
            <div className="flex items-center gap-2 text-sm text-text-secondary">
              <Loader2 size={16} className="animate-spin text-primary" />
              <span>Loading users...</span>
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
          {/* Page Heading */}
          <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-center">
            <div>
              <h2 className="text-2xl font-semibold tracking-tight text-text-primary">
                Users
              </h2>

              <p className="mt-1 text-sm text-text-secondary">
                Manage administrators, members, and respondents in your
                organization.
              </p>
            </div>

            <button
              type="button"
              onClick={openAddModal}
              className="inline-flex shrink-0 items-center justify-center gap-2 rounded-lg bg-primary px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2"
            >
              <Plus size={18} />
              Add User
            </button>
          </div>

          {/* Mobile Search */}
          <div className="relative sm:hidden">
            <Search
              size={17}
              className="absolute left-3 top-1/2 -translate-y-1/2 text-text-secondary"
            />

            <input
              type="search"
              value={searchValue}
              onChange={(event) => setSearchValue(event.target.value)}
              placeholder="Search users..."
              aria-label="Search users"
              className="w-full rounded-lg border border-border bg-white py-2.5 pl-9 pr-3 text-sm outline-none focus:border-primary focus:ring-2 focus:ring-primary/10"
            />
          </div>

          {message && (
            <p
              aria-live="polite"
              className="text-sm text-text-secondary"
            >
              {message}
            </p>
          )}

          {/* Users Table */}
          <section className="overflow-hidden rounded-xl border border-border bg-white">
            <div className="overflow-x-auto">
              <table className="w-full min-w-[720px] border-collapse text-left">
                <thead>
                  <tr className="border-b border-border bg-surface-subtle">
                    <th className="px-6 py-3 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                      Name
                    </th>

                    <th className="px-6 py-3 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                      Email
                    </th>

                    <th className="px-6 py-3 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                      Role
                    </th>

                    <th className="px-6 py-3 text-xs font-semibold uppercase tracking-wider text-text-secondary">
                      Status
                    </th>

                    <th className="px-6 py-3 text-right text-xs font-semibold uppercase tracking-wider text-text-secondary">
                      Actions
                    </th>
                  </tr>
                </thead>

                <tbody className="divide-y divide-border">
                  {filteredUsers.length > 0 ? (
                    filteredUsers.map((item) => (
                      <tr
                        key={item.id}
                        className="transition-colors hover:bg-surface-subtle"
                      >
                        <td className="px-6 py-4 text-sm font-medium text-text-primary">
                          {item.name}
                        </td>

                        <td className="px-6 py-4 text-sm text-text-secondary">
                          {item.email}
                        </td>

                        <td className="px-6 py-4">
                          <RoleBadge role={item.role} />
                        </td>

                        <td className="px-6 py-4">
                          <StatusBadge status={item.status} />
                        </td>

                        <td className="px-6 py-4 text-right">
                          <div className="inline-flex items-center gap-2">
                            <button
                              type="button"
                              onClick={() => openEditModal(item)}
                              aria-label={`Edit ${item.name}`}
                              className="rounded-lg p-2 text-text-secondary transition hover:bg-surface-subtle hover:text-text-primary"
                            >
                              <Pencil size={16} />
                            </button>

                            <button
                              type="button"
                              onClick={() => handleDelete(item)}
                              aria-label={`Delete ${item.name}`}
                              className="rounded-lg p-2 text-text-secondary transition hover:bg-error-container hover:text-error"
                            >
                              <Trash2 size={16} />
                            </button>
                          </div>
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan={5} className="px-6 py-16 text-center">
                        <div className="mx-auto flex max-w-sm flex-col items-center">
                          <div className="rounded-full bg-surface-subtle p-3 text-text-secondary">
                            <Users size={23} />
                          </div>

                          <p className="mt-3 text-sm font-semibold text-text-primary">
                            {searchValue
                              ? "No matching users found"
                              : "No users available"}
                          </p>

                          <p className="mt-1 text-sm text-text-secondary">
                            {searchValue
                              ? "Try another name, email, role, or status."
                              : "Users added to your organization will appear here."}
                          </p>
                        </div>
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>

            <div className="border-t border-border px-6 py-3">
              <p className="text-xs text-text-secondary">
                Showing {filteredUsers.length} of {users.length} users
              </p>
            </div>
          </section>
        </main>
      </div>

      {/* Add/Edit Modal */}
      {modalOpen && (
        <UserModal
          user={selectedUser}
          saving={saving}
          onClose={() => {
            setModalOpen(false);
            setSelectedUser(null);
          }}
          onSave={handleSave}
        />
      )}
    </div>
  );
}
