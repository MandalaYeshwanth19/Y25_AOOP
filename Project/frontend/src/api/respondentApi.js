import { apiClient } from './client';

export const respondentApi = {
  getDashboard: (userId) =>
    apiClient('/respondent/dashboard', {
      params: { userId },
    }),

  getFormDetails: (formId) =>
    apiClient(`/feedback-forms/${formId}`),

  submitFeedback: (formId, userId, data) =>
    apiClient(`/feedback-forms/${formId}/submit`, {
      method: 'POST',
      params: { userId },
      body: data,
    }),
};
