import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { AlertCircle, CheckCircle2, Loader2 } from "lucide-react";
import AuthLayout from "../../components/auth/AuthLayout";
import PasswordInput from "../../components/auth/PasswordInput";
import { authApi } from "../../api/authApi";

function RegisterPage() {
  const navigate = useNavigate();

  const [formData, setFormData] = useState({
    fullName: "",
    email: "",
    organizationName: "",
    organizationType: "",
    password: "",
    confirmPassword: "",
  });

  const [message, setMessage] = useState("");
  const [isSuccess, setIsSuccess] = useState(false);
  const [loading, setLoading] = useState(false);

  function handleChange(event) {
    const { name, value } = event.target;

    setFormData((previousData) => ({
      ...previousData,
      [name]: value,
    }));

    setMessage("");
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage("");

    if (formData.password !== formData.confirmPassword) {
      setIsSuccess(false);
      setMessage("Passwords do not match.");
      return;
    }

    if (formData.password.length < 8) {
      setIsSuccess(false);
      setMessage("Password must contain at least 8 characters.");
      return;
    }

    setLoading(true);

    // Map UI values to backend enum format
    const orgTypeMap = {
      "educational-institution": "EDUCATIONAL_INSTITUTION",
      "company": "COMPANY",
      "business": "BUSINESS",
      "other": "OTHER",
    };

    try {
      await authApi.registerAdmin({
        fullName: formData.fullName.trim(),
        email: formData.email.trim(),
        organizationName: formData.organizationName.trim(),
        organizationType: orgTypeMap[formData.organizationType] || formData.organizationType,
        password: formData.password,
        confirmPassword: formData.confirmPassword,
      });

      setIsSuccess(true);
      setMessage("Organization and Administrator account created successfully! Redirecting to login...");
      setTimeout(() => {
        navigate("/login");
      }, 2000);
    } catch (err) {
      setIsSuccess(false);
      setMessage(err.message || "Registration failed. Please check the provided information.");
    } finally {
      setLoading(false);
    }
  }

  const inputClass =
    "w-full px-3.5 py-2.5 rounded border border-border bg-surface text-on-surface font-body text-body-md placeholder:text-text-secondary focus:outline-none focus:border-border-focus focus:ring-2 focus:ring-primary-container transition-colors duration-state-change ease-state-change";

  const labelClass =
    "font-label text-label-lg text-on-surface";

  return (
    <AuthLayout>
      <article className="w-full max-w-lg bg-surface border border-border rounded-md p-6 sm:p-8 shadow-sm flex flex-col gap-6">
        {/* Header */}
        <header className="flex flex-col items-center text-center gap-3">
          <div className="inline-flex items-center gap-2">
            <span className="w-8 h-8 rounded bg-primary text-on-primary flex items-center justify-center">
              <svg
                className="w-4 h-4"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
              >
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
                <path d="M8 10h8" />
                <path d="M8 14h4" />
              </svg>
            </span>

            <span className="font-headline text-title-md text-on-surface">
              FeedbackAI
            </span>
          </div>

          <div className="flex flex-col gap-1">
            <h1 className="font-headline text-headline-lg text-on-surface">
              Create Your Account
            </h1>

            <p className="font-body text-body-md text-text-secondary">
              Get started with smarter feedback management.
            </p>
          </div>
        </header>

        {/* Registration Form */}
        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          {/* Full Name and Email */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <label className="flex flex-col gap-1.5">
              <span className={labelClass}>Full Name</span>

              <input
                type="text"
                name="fullName"
                value={formData.fullName}
                onChange={handleChange}
                placeholder="Alex Rivera"
                autoComplete="name"
                required
                className={inputClass}
              />
            </label>

            <label className="flex flex-col gap-1.5">
              <span className={labelClass}>Email Address</span>

              <input
                type="email"
                name="email"
                value={formData.email}
                onChange={handleChange}
                placeholder="alex@organization.com"
                autoComplete="email"
                required
                className={inputClass}
              />
            </label>
          </div>

          {/* Organization Name and Type */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <label className="flex flex-col gap-1.5">
              <span className={labelClass}>Organization Name</span>

              <input
                type="text"
                name="organizationName"
                value={formData.organizationName}
                onChange={handleChange}
                placeholder="Northbridge University"
                autoComplete="organization"
                required
                className={inputClass}
              />
            </label>

            <label className="flex flex-col gap-1.5">
              <span className={labelClass}>Organization Type</span>

              <select
                name="organizationType"
                value={formData.organizationType}
                onChange={handleChange}
                required
                className={inputClass}
              >
                <option value="" disabled>
                  Select type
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

          {/* Password and Confirm Password */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <PasswordInput
              id="reg-password"
              name="password"
              label="Password"
              placeholder="Create password"
              value={formData.password}
              onChange={handleChange}
              autoComplete="new-password"
              required
            />

            <PasswordInput
              id="reg-confirm-password"
              name="confirmPassword"
              label="Confirm Password"
              placeholder="Confirm password"
              value={formData.confirmPassword}
              onChange={handleChange}
              autoComplete="new-password"
              required
            />
          </div>

          {/* Validation Message */}
          {message && (
            <div
              className={`flex items-center gap-2 p-3 text-body-sm rounded-md border ${
                isSuccess
                  ? "text-feedback-positive bg-feedback-positive/10 border-feedback-positive/20"
                  : "text-feedback-negative bg-feedback-negative/10 border-feedback-negative/20"
              }`}
            >
              {isSuccess ? (
                <CheckCircle2 size={16} className="shrink-0" />
              ) : (
                <AlertCircle size={16} className="shrink-0" />
              )}
              <span>{message}</span>
            </div>
          )}

          {/* Submit */}
          <button
            type="submit"
            disabled={loading}
            className="w-full mt-2 inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded bg-primary text-on-primary hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors duration-state-change ease-state-change cursor-pointer disabled:opacity-60 disabled:cursor-not-allowed"
          >
            {loading && <Loader2 size={16} className="animate-spin" />}
            <span className="font-label text-label-lg">
              {loading ? "Creating Account..." : "Create Account"}
            </span>
          </button>
        </form>

        {/* Links */}
        <div className="flex flex-col gap-2 text-center font-body text-body-sm text-text-secondary">
          <p>
            Already part of an organization?
            <Link
              to="/join-organization"
              className="font-label text-label-lg text-primary hover:text-primary-hover hover:underline ml-1 whitespace-nowrap"
            >
              Join your organization
            </Link>
          </p>

          <p>
            Already have an account?
            <Link
              to="/login"
              className="font-label text-label-lg text-primary hover:text-primary-hover hover:underline ml-1 whitespace-nowrap"
            >
              Sign In
            </Link>
          </p>
        </div>
      </article>
    </AuthLayout>
  );
}

export default RegisterPage;