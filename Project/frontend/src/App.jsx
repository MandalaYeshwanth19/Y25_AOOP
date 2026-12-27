
import { BrowserRouter, Routes, Route } from "react-router-dom";
import { AuthProvider } from "./context/AuthContext";

// Public Pages
import LandingPage from "./pages/public/LandingPage";
import LoginPage from "./pages/public/LoginPage";
import RegisterPage from "./pages/public/RegisterPage";
import JoinOrganizationPage from "./pages/public/JoinOrganizationPage";
import ForgotPasswordPage from "./pages/public/ForgotPasswordPage";

// Respondent Pages
import RespondentDashboard from "./pages/respondent/RespondentDashboard";
import FeedbackFormPage from "./pages/respondent/FeedbackFormPage";
import SubmissionConfirmationPage from "./pages/respondent/SubmissionConfirmationPage";

// Admin Pages
import AdminDashboard from "./pages/admin/AdminDashboard";
import AdminOrganization from "./pages/admin/AdminOrganization";
import AdminUsers from "./pages/admin/AdminUsers";
import FeedbackFormsPage from "./pages/admin/FeedbackFormsPage";
import AdminFormBuilder from "./pages/admin/AdminFormBuilder";
import AdminCategories from "./pages/admin/AdminCategories";
import AdminResponses from "./pages/admin/AdminResponses";
import AdminAIAnalytics from "./pages/admin/AdminAIAnalytics";
import AdminReports from "./pages/admin/AdminReports";
import AdminNotifications from "./pages/admin/AdminNotifications";
import AdminProfileSettings from "./pages/admin/AdminProfileSettings";

function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
        {/* Public Pages */}
        <Route path="/" element={<LandingPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/join-organization" element={<JoinOrganizationPage />} />
        <Route path="/forgot-password" element={<ForgotPasswordPage />} />

        {/* Respondent Pages */}
        <Route
          path="/respondent/dashboard"
          element={<RespondentDashboard />}
        />

        <Route
          path="/respondent/feedback-form/:formId"
          element={<FeedbackFormPage />}
        />

        <Route
          path="/respondent/submission-confirmation"
          element={<SubmissionConfirmationPage />}
        />

        {/* Admin Pages */}
        <Route
          path="/admin/dashboard"
          element={<AdminDashboard />}
        />

        <Route
          path="/admin/organization"
          element={<AdminOrganization />}
        />

        <Route
          path="/admin/users"
          element={<AdminUsers />}
        />

        <Route
          path="/admin/forms"
          element={<FeedbackFormsPage />}
        />

        <Route
          path="/admin/forms/new"
          element={<AdminFormBuilder />}
        />

        <Route
          path="/admin/forms/:formId/edit"
          element={<AdminFormBuilder />}
        />

        <Route
          path="/admin/categories"
          element={<AdminCategories />}
        />

        <Route
          path="/admin/responses"
          element={<AdminResponses />}
        />

        <Route
          path="/admin/analytics"
          element={<AdminAIAnalytics />}
        />

        <Route
          path="/admin/reports"
          element={<AdminReports />}
        />

        <Route
          path="/admin/notifications"
          element={<AdminNotifications />}
        />

        <Route
          path="/admin/settings"
          element={<AdminProfileSettings />}
        />
      </Routes>
    </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
