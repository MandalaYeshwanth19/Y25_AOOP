
import { useState, useEffect } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Bell, ShieldCheck, UserRound, Loader2, AlertCircle, CheckCircle2 } from "lucide-react";
import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

const inputClass =
  "w-full px-3.5 py-2.5 rounded border border-border bg-surface text-on-surface text-sm focus:outline-none focus:border-border-focus focus:ring-2 focus:ring-primary";

const labelClass = "flex flex-col gap-1.5";

const DEFAULT_PREFERENCES = Object.freeze({
  emailNotifications: true,
  feedbackReminders: true,
});

export default function AdminProfileSettings({
  user: initialUser = null,
  initialPreferences = DEFAULT_PREFERENCES,
  onSaveProfile,
  onSavePreferences,
  onChangePassword,
  onSignOut,
}) {
  const navigate = useNavigate();
  const { user: authUser, updateUser, logout } = useAuth();
  const currentUser = initialUser || authUser;

  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const [profile, setProfile] = useState({
    fullName: currentUser?.name || currentUser?.fullName || "",
    email: currentUser?.email || "",
  });

  const [preferences, setPreferences] = useState(initialPreferences);
  const [prevUser, setPrevUser] = useState(currentUser);
  const [prevPreferences, setPrevPreferences] = useState(initialPreferences);

  const [passwords, setPasswords] = useState({
    currentPassword: "",
    newPassword: "",
  });

  const [profileMessage, setProfileMessage] = useState("");
  const [preferenceMessage, setPreferenceMessage] = useState("");
  const [securityMessage, setSecurityMessage] = useState("");

  const [savingProfile, setSavingProfile] = useState(false);
  const [savingPassword, setSavingPassword] = useState(false);
  const [loading, setLoading] = useState(false);

  const role = currentUser?.role || "Administrator";
  const organizationName = currentUser?.organizationName || "";

  useEffect(() => {
    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);

    adminApi
      .getSettings(currentUser.userId)
      .then((data) => {
        if (!isMounted) return;
        setProfile({
          fullName: data.name || currentUser?.name || "",
          email: data.email || currentUser?.email || "",
        });
        setPreferences({
          emailNotifications: data.emailNotifications ?? true,
          feedbackReminders: data.feedbackReminders ?? true,
        });
      })
      .catch((err) => {
        console.error("Failed to load admin settings", err);
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId]);

  if (currentUser !== prevUser) {
    setPrevUser(currentUser);
    setProfile({
      fullName: currentUser?.name || currentUser?.fullName || "",
      email: currentUser?.email || "",
    });
  }

  if (initialPreferences !== prevPreferences) {
    setPrevPreferences(initialPreferences);
    setPreferences(initialPreferences);
  }

  const initials = profile.fullName
    ? profile.fullName
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map((part) => part[0])
        .join("")
        .toUpperCase()
    : "U";

  const handleProfileChange = (event) => {
    const { name, value } = event.target;

    setProfile((current) => ({
      ...current,
      [name]: value,
    }));
  };

  const handleSaveProfile = async (event) => {
    event.preventDefault();
    setProfileMessage("");

    if (!profile.fullName.trim() || !profile.email.trim()) {
      setProfileMessage("Please enter your name and email address.");
      return;
    }

    setSavingProfile(true);

    try {
      if (onSaveProfile) {
        await onSaveProfile({
          name: profile.fullName.trim(),
          email: profile.email.trim(),
        });
      } else if (currentUser?.userId) {
        await adminApi.updateProfile(currentUser.userId, {
          name: profile.fullName.trim(),
          email: profile.email.trim(),
        });
        updateUser({ fullName: profile.fullName.trim(), email: profile.email.trim() });
      }

      setProfileMessage("Profile updated successfully.");
    } catch (error) {
      setProfileMessage(
        error?.message || "Unable to update your profile. Please try again."
      );
    } finally {
      setSavingProfile(false);
    }
  };

  const handlePreferenceChange = async (name, checked) => {
    const updatedPreferences = {
      ...preferences,
      [name]: checked,
    };

    setPreferences(updatedPreferences);
    setPreferenceMessage("");

    try {
      if (onSavePreferences) {
        await onSavePreferences(updatedPreferences);
      } else if (currentUser?.userId) {
        await adminApi.updatePreferences(currentUser.userId, updatedPreferences);
      }
      setPreferenceMessage("Notification preferences updated.");
    } catch {
      setPreferences(preferences);
      setPreferenceMessage("Unable to save preferences. Please try again.");
    }
  };

  const handlePasswordChange = (event) => {
    const { name, value } = event.target;

    setPasswords((current) => ({
      ...current,
      [name]: value,
    }));
  };

  const handleChangePassword = async (event) => {
    event.preventDefault();
    setSecurityMessage("");

    if (!passwords.currentPassword || !passwords.newPassword) {
      setSecurityMessage("Please fill in both password fields.");
      return;
    }

    if (passwords.newPassword.length < 8) {
      setSecurityMessage("Your new password must contain at least 8 characters.");
      return;
    }

    if (passwords.currentPassword === passwords.newPassword) {
      setSecurityMessage("Your new password must be different from the current password.");
      return;
    }

    setSavingPassword(true);

    try {
      if (onChangePassword) {
        await onChangePassword(passwords);
      } else if (currentUser?.userId) {
        await adminApi.updatePassword(currentUser.userId, passwords);
      }

      setPasswords({
        currentPassword: "",
        newPassword: "",
      });

      setSecurityMessage("Password changed successfully.");
    } catch (error) {
      setSecurityMessage(
        error?.message || "Unable to change your password. Please try again."
      );
    } finally {
      setSavingPassword(false);
    }
  };

  const handleSignOut = async () => {
    if (onSignOut) {
      await onSignOut();
    } else {
      logout();
      navigate("/login");
    }
  };

  return (
    <div className="flex min-h-screen bg-surface-subtle">
      <AdminSidebar
        activeItem="Settings"
        mobileOpen={mobileMenuOpen}
        onClose={() => setMobileMenuOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <AdminHeader
          title="Profile & Settings"
          user={currentUser}
          onMenuClick={() => setMobileMenuOpen(true)}
        />

        <main className="mx-auto flex w-full max-w-4xl flex-1 flex-col gap-6 p-4 sm:p-6 lg:p-8">
          {loading && (
            <div className="flex items-center gap-2 text-sm text-text-secondary">
              <Loader2 size={16} className="animate-spin text-primary" />
              <span>Loading profile settings...</span>
            </div>
          )}
          {/* Page heading */}
          <div>
            <h2 className="text-2xl font-semibold text-on-surface">
              Profile & Settings
            </h2>

            <p className="text-sm text-text-secondary mt-1">
              Manage your personal details, notification preferences, and
              account security.
            </p>
          </div>

          {/* Profile section */}
          <section className="bg-surface border border-border rounded-md p-5 sm:p-6 flex flex-col gap-5">
            <div className="flex items-center gap-2 pb-3 border-b border-border">
              <UserRound size={18} className="text-text-secondary" />
              <h3 className="text-base font-semibold text-on-surface">
                Profile
              </h3>
            </div>

            <div className="flex items-center gap-4">
              <span className="w-14 h-14 rounded-full bg-primary-container text-primary font-semibold text-xl flex items-center justify-center shrink-0">
                {initials}
              </span>

              <div className="flex flex-col gap-0.5 min-w-0">
                <span className="font-medium text-sm text-on-surface">
                  {profile.fullName || "Your name"}
                </span>

                <span className="text-sm text-text-secondary">
                  {role}
                  {organizationName ? ` · ${organizationName}` : ""}
                </span>
              </div>
            </div>

            <form onSubmit={handleSaveProfile} className="flex flex-col gap-5">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <label className={labelClass}>
                  <span className="text-sm font-medium text-on-surface">
                    Full Name
                  </span>

                  <input
                    type="text"
                    name="fullName"
                    value={profile.fullName}
                    onChange={handleProfileChange}
                    placeholder="Enter your full name"
                    className={inputClass}
                    required
                  />
                </label>

                <label className={labelClass}>
                  <span className="text-sm font-medium text-on-surface">
                    Email Address
                  </span>

                  <input
                    type="email"
                    name="email"
                    value={profile.email}
                    onChange={handleProfileChange}
                    placeholder="Enter your email address"
                    className={inputClass}
                    required
                  />
                </label>
              </div>

              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <label className={labelClass}>
                  <span className="text-sm font-medium text-on-surface">
                    Role
                  </span>

                  <input
                    type="text"
                    value={role}
                    disabled
                    className={`${inputClass} bg-surface-subtle text-text-secondary cursor-not-allowed`}
                  />
                </label>
              </div>

              {profileMessage && (
                <p role="status" className="text-sm text-text-secondary">
                  {profileMessage}
                </p>
              )}

              <div className="flex justify-end">
                <button
                  type="submit"
                  disabled={savingProfile}
                  className="px-5 py-2.5 rounded bg-primary text-on-primary text-sm font-medium hover:bg-primary-hover disabled:opacity-60 transition-colors"
                >
                  {savingProfile ? "Saving..." : "Save Changes"}
                </button>
              </div>
            </form>
          </section>

          {/* Notification preferences */}
          <section className="bg-surface border border-border rounded-md p-5 sm:p-6 flex flex-col gap-4">
            <div className="flex items-center gap-2 pb-3 border-b border-border">
              <Bell size={18} className="text-text-secondary" />
              <h3 className="text-base font-semibold text-on-surface">
                Notification Preferences
              </h3>
            </div>

            <label className="flex items-center justify-between gap-4 py-1 cursor-pointer">
              <div className="flex flex-col gap-0.5">
                <span className="text-sm font-medium text-on-surface">
                  Email Notifications
                </span>

                <span className="text-sm text-text-secondary">
                  Receive email updates when new feedback responses arrive.
                </span>
              </div>

              <input
                type="checkbox"
                checked={Boolean(preferences.emailNotifications)}
                onChange={(event) =>
                  handlePreferenceChange(
                    "emailNotifications",
                    event.target.checked
                  )
                }
                className="w-4 h-4 rounded-sm border-border text-primary focus:ring-primary cursor-pointer shrink-0"
              />
            </label>

            <label className="flex items-center justify-between gap-4 py-1 cursor-pointer">
              <div className="flex flex-col gap-0.5">
                <span className="text-sm font-medium text-on-surface">
                  Feedback Reminders
                </span>

                <span className="text-sm text-text-secondary">
                  Get reminded before scheduled feedback forms close.
                </span>
              </div>

              <input
                type="checkbox"
                checked={Boolean(preferences.feedbackReminders)}
                onChange={(event) =>
                  handlePreferenceChange(
                    "feedbackReminders",
                    event.target.checked
                  )
                }
                className="w-4 h-4 rounded-sm border-border text-primary focus:ring-primary cursor-pointer shrink-0"
              />
            </label>

            {preferenceMessage && (
              <p role="status" className="text-xs text-text-secondary">
                {preferenceMessage}
              </p>
            )}
          </section>

          {/* Security section */}
          <section className="bg-surface border border-border rounded-md p-5 sm:p-6 flex flex-col gap-5">
            <div className="flex items-center gap-2 pb-3 border-b border-border">
              <ShieldCheck size={18} className="text-text-secondary" />
              <h3 className="text-base font-semibold text-on-surface">
                Security
              </h3>
            </div>

            <form onSubmit={handleChangePassword} className="flex flex-col gap-5">
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <label className={labelClass}>
                  <span className="text-sm font-medium text-on-surface">
                    Current Password
                  </span>

                  <input
                    type="password"
                    name="currentPassword"
                    value={passwords.currentPassword}
                    onChange={handlePasswordChange}
                    placeholder="Enter current password"
                    autoComplete="current-password"
                    className={inputClass}
                    required
                  />
                </label>

                <label className={labelClass}>
                  <span className="text-sm font-medium text-on-surface">
                    New Password
                  </span>

                  <input
                    type="password"
                    name="newPassword"
                    value={passwords.newPassword}
                    onChange={handlePasswordChange}
                    placeholder="Enter new password"
                    autoComplete="new-password"
                    minLength={8}
                    className={inputClass}
                    required
                  />
                </label>
              </div>

              {securityMessage && (
                <p role="status" className="text-sm text-text-secondary">
                  {securityMessage}
                </p>
              )}

              <div className="flex flex-wrap items-center justify-between gap-4 pt-4 border-t border-border">
                <button
                  type="submit"
                  disabled={savingPassword}
                  className="px-4 py-2.5 rounded bg-surface text-on-surface border border-border text-sm font-medium hover:bg-surface-subtle disabled:opacity-60 transition-colors"
                >
                  {savingPassword ? "Changing..." : "Change Password"}
                </button>

                <Link
                  to="/login"
                  onClick={handleSignOut}
                  className="inline-flex items-center justify-center px-4 py-2.5 rounded border border-error text-error text-sm font-medium hover:bg-error-container transition-colors"
                >
                  Sign Out
                </Link>
              </div>
            </form>
          </section>
        </main>
      </div>
    </div>
  );
}
