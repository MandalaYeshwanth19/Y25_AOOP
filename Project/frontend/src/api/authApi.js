import { apiClient } from './client';

export const authApi = {
  login: (credentials) =>
    apiClient('/auth/login', {
      method: 'POST',
      body: credentials,
    }),

  registerAdmin: (data) =>
    apiClient('/auth/register/admin', {
      method: 'POST',
      body: data,
    }),

  joinOrganization: (data) =>
    apiClient('/auth/join-organization', {
      method: 'POST',
      body: data,
    }),

  forgotPassword: (email) =>
    apiClient('/auth/forgot-password', {
      method: 'POST',
      body: { email },
    }),

  resetPassword: (token, newPassword) =>
    apiClient('/auth/reset-password', {
      method: 'POST',
      body: { token, newPassword },
    }),
};
