
import { useMemo, useState, useEffect } from "react";
import { Bell, CheckCheck, Circle, Loader2, AlertCircle } from "lucide-react";
import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

function getRelativeTime(dateValue) {
  if (!dateValue) return "Recently";

  const date = new Date(dateValue);

  if (Number.isNaN(date.getTime())) return "Recently";

  const seconds = Math.floor((Date.now() - date.getTime()) / 1000);

  if (seconds < 60) return "Just now";

  const minutes = Math.floor(seconds / 60);
  if (minutes < 60) return `${minutes} min ago`;

  const hours = Math.floor(minutes / 60);
  if (hours < 24) return `${hours} hour${hours === 1 ? "" : "s"} ago`;

  const days = Math.floor(hours / 24);
  if (days < 7) return `${days} day${days === 1 ? "" : "s"} ago`;

  return date.toLocaleDateString();
}

function NotificationItem({ notification, onMarkRead }) {
  const isRead = notification.isRead;

  return (
    <div
      className={`px-5 sm:px-6 py-4 flex items-start justify-between gap-4 ${
        isRead ? "bg-surface" : "bg-primary-container"
      }`}
    >
      <div className="flex items-start gap-3.5 min-w-0">
        <span className="mt-1.5 shrink-0">
          {isRead ? (
            <Circle
              size={10}
              className="fill-border text-border"
              aria-label="Read"
            />
          ) : (
            <Circle
              size={10}
              className="fill-primary text-primary"
              aria-label="Unread"
            />
          )}
        </span>

        <div className="flex flex-col gap-1 min-w-0">
          <h3
            className={`text-sm font-semibold ${
              isRead ? "text-on-surface" : "text-on-primary-container"
            }`}
          >
            {notification.title}
          </h3>

          <p
            className={`text-sm leading-6 ${
              isRead ? "text-text-secondary" : "text-on-primary-container"
            }`}
          >
            {notification.message}
          </p>

          {!isRead && (
            <button
              type="button"
              onClick={() => onMarkRead(notification.id)}
              className="mt-1 text-xs font-medium text-primary hover:text-primary-hover text-left"
            >
              Mark as read
            </button>
          )}
        </div>
      </div>

      <span
        className={`text-xs whitespace-nowrap shrink-0 ${
          isRead ? "text-text-secondary" : "text-on-primary-container"
        }`}
      >
        {notification.timeLabel || getRelativeTime(notification.createdAt)}
      </span>
    </div>
  );
}

const DEFAULT_NOTIFICATIONS = [];

export default function AdminNotifications({
  user: initialUser = null,
  initialNotifications = DEFAULT_NOTIFICATIONS,
  onMarkRead,
  onMarkAllRead,
}) {
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [notifications, setNotifications] = useState(initialNotifications);
  const [prevNotifications, setPrevNotifications] = useState(initialNotifications);
  const [processing, setProcessing] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [isError, setIsError] = useState(false);

  useEffect(() => {
    if (initialNotifications.length > 0) return;
    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);

    adminApi
      .getNotifications(currentUser.userId)
      .then((data) => {
        if (!isMounted) return;
        setNotifications(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        if (!isMounted) return;
        setMessage(err.message || "Failed to load notifications.");
        setIsError(true);
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [currentUser?.userId]);

  if (initialNotifications !== prevNotifications) {
    setPrevNotifications(initialNotifications);
    setNotifications(initialNotifications);
  }

  const unreadCount = useMemo(
    () => notifications.filter((notification) => !notification.isRead).length,
    [notifications]
  );

  const handleMarkRead = async (notificationId) => {
    setMessage("");
    setIsError(false);

    try {
      if (onMarkRead) {
        await onMarkRead(notificationId);
      } else if (currentUser?.userId) {
        await adminApi.markNotificationRead(currentUser.userId, notificationId);
      }

      setNotifications((current) =>
        current.map((notification) =>
          notification.id === notificationId
            ? { ...notification, isRead: true }
            : notification
        )
      );
    } catch {
      setMessage("Unable to update this notification. Please try again.");
      setIsError(true);
    }
  };

  const handleMarkAllRead = async () => {
    if (unreadCount === 0 || processing) return;

    setProcessing(true);
    setMessage("");
    setIsError(false);

    try {
      if (onMarkAllRead) {
        await onMarkAllRead();
      } else if (currentUser?.userId) {
        await adminApi.markAllNotificationsRead(currentUser.userId);
      }

      setNotifications((current) =>
        current.map((notification) => ({
          ...notification,
          isRead: true,
        }))
      );
    } catch {
      setMessage("Unable to mark notifications as read. Please try again.");
      setIsError(true);
    } finally {
      setProcessing(false);
    }
  };

  return (
    <div className="flex min-h-screen bg-surface-subtle">
      <AdminSidebar
        activeItem="Notifications"
        mobileOpen={mobileMenuOpen}
        onClose={() => setMobileMenuOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <AdminHeader
          title="Notifications"
          user={currentUser}
          onMenuClick={() => setMobileMenuOpen(true)}
        />

        <main className="mx-auto flex w-full max-w-4xl flex-1 flex-col gap-6 p-4 sm:p-6 lg:p-8">
          {loading && (
            <div className="flex items-center gap-2 text-sm text-text-secondary">
              <Loader2 size={16} className="animate-spin text-primary" />
              <span>Loading notifications...</span>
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
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <div>
              <h2 className="text-2xl font-semibold text-on-surface">
                Notifications
              </h2>

              <p className="text-sm text-text-secondary mt-1">
                Announcements, submission alerts, and analysis updates.
              </p>
            </div>

            <button
              type="button"
              onClick={handleMarkAllRead}
              disabled={unreadCount === 0 || processing}
              className="inline-flex items-center justify-center gap-2 px-4 py-2.5 rounded bg-surface text-on-surface border border-border hover:bg-surface-subtle disabled:opacity-50 disabled:cursor-not-allowed transition-colors shrink-0"
            >
              <CheckCheck size={16} />
              <span className="text-sm font-medium">
                {processing ? "Updating..." : "Mark All as Read"}
              </span>
            </button>
          </div>

          {/* Unread count */}
          {notifications.length > 0 && (
            <div className="flex items-center gap-2 text-sm text-text-secondary">
              <Bell size={16} />
              <span>
                {unreadCount} unread notification
                {unreadCount === 1 ? "" : "s"}
              </span>
            </div>
          )}

          {/* Error message */}
          {message && (
            <p
              role="alert"
              className="text-sm text-error bg-error-container rounded p-3"
            >
              {message}
            </p>
          )}

          {/* Notification list */}
          {notifications.length > 0 ? (
            <section
              aria-label="Notification list"
              className="bg-surface border border-border rounded-md divide-y divide-border overflow-hidden"
            >
              {notifications.map((notification) => (
                <NotificationItem
                  key={notification.id}
                  notification={notification}
                  onMarkRead={handleMarkRead}
                />
              ))}
            </section>
          ) : (
            /* Empty state */
            <div className="bg-surface border border-border rounded-md p-10 text-center flex flex-col items-center gap-2">
              <div className="w-12 h-12 rounded-full bg-primary-container text-primary flex items-center justify-center mb-2">
                <Bell size={22} />
              </div>

              <h3 className="text-base font-semibold text-on-surface">
                No notifications
              </h3>

              <p className="text-sm text-text-secondary">
                You're all caught up.
              </p>
            </div>
          )}
        </main>
      </div>
    </div>
  );
}
