import { apiClient } from './client';

export const adminApi = {
  // Dashboard
  getDashboard: (userId) =>
    apiClient('/admin/dashboard', {
      params: { userId },
    }),

  // Organization
  getOrganization: (userId) =>
    apiClient('/admin/organization', {
      params: { userId },
    }),
  updateOrganization: (userId, data) =>
    apiClient('/admin/organization', {
      method: 'PUT',
      params: { userId },
      body: data,
    }),

  // Users
  getUsers: (userId, params = {}) =>
    apiClient('/admin/users', {
      params: { userId, ...params },
    }),
  createUser: (userId, data) =>
    apiClient('/admin/users', {
      method: 'POST',
      params: { userId },
      body: data,
    }),
  updateUser: (userId, targetUserId, data) =>
    apiClient(`/admin/users/${targetUserId}`, {
      method: 'PUT',
      params: { userId },
      body: data,
    }),
  deleteUser: (userId, targetUserId) =>
    apiClient(`/admin/users/${targetUserId}`, {
      method: 'DELETE',
      params: { userId },
    }),

  // Categories
  getCategories: (userId, activeOnly = false) =>
    apiClient('/admin/categories', {
      params: { userId, activeOnly },
    }),
  createCategory: (userId, data) =>
    apiClient('/admin/categories', {
      method: 'POST',
      params: { userId },
      body: data,
    }),
  updateCategory: (userId, categoryId, data) =>
    apiClient(`/admin/categories/${categoryId}`, {
      method: 'PUT',
      params: { userId },
      body: data,
    }),
  deleteCategory: (userId, categoryId) =>
    apiClient(`/admin/categories/${categoryId}`, {
      method: 'DELETE',
      params: { userId },
    }),

  // Feedback Forms
  getForms: (userId) =>
    apiClient('/admin/feedback-forms', {
      params: { userId },
    }),
  getFormById: (userId, formId) =>
    apiClient(`/admin/feedback-forms/${formId}`, {
      params: { userId },
    }),
  createForm: (userId, data) =>
    apiClient('/admin/feedback-forms', {
      method: 'POST',
      params: { userId },
      body: data,
    }),
  updateForm: (userId, formId, data) =>
    apiClient(`/admin/feedback-forms/${formId}`, {
      method: 'PUT',
      params: { userId },
      body: data,
    }),

  // Responses
  getResponses: (userId, params = {}) =>
    apiClient('/admin/responses', {
      params: { userId, ...params },
    }),
  getResponseDetails: (userId, submissionId) =>
    apiClient(`/admin/responses/${submissionId}`, {
      params: { userId },
    }),

  // AI Analytics
  getAnalytics: (userId, params = {}) =>
    apiClient('/admin/ai-analytics', {
      params: { userId, ...params },
    }),
  getAnalyticsStatus: (userId, params = {}) =>
    apiClient('/admin/ai-analytics/status', {
      params: { userId, ...params },
    }),
  generateAnalytics: (userId, data) =>
    apiClient('/admin/ai-analytics/generate', {
      method: 'POST',
      params: { userId },
      body: data,
    }),

  // Reports
  getReports: (userId, params = {}) =>
    apiClient('/admin/reports', {
      params: { userId, ...params },
    }),

  // Notifications
  getNotifications: (userId) =>
    apiClient('/admin/notifications', {
      params: { userId },
    }),
  markNotificationRead: (userId, notificationId) =>
    apiClient(`/admin/notifications/${notificationId}/read`, {
      method: 'PUT',
      params: { userId },
    }),
  markAllNotificationsRead: (userId) =>
    apiClient('/admin/notifications/read-all', {
      method: 'PUT',
      params: { userId },
    }),

  // Profile / Settings
  getSettings: (userId) =>
    apiClient('/admin/settings', {
      params: { userId },
    }),
  updateProfile: (userId, data) =>
    apiClient('/admin/settings/profile', {
      method: 'PUT',
      params: { userId },
      body: data,
    }),
  updatePreferences: (userId, data) =>
    apiClient('/admin/settings/preferences', {
      method: 'PUT',
      params: { userId },
      body: data,
    }),
  updatePassword: (userId, data) =>
    apiClient('/admin/settings/password', {
      method: 'PUT',
      params: { userId },
      body: data,
    }),
};

