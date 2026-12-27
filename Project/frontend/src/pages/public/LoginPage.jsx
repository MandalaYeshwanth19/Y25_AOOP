
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { MessageSquare, AlertCircle, Loader2 } from "lucide-react";

import AuthLayout from "../../components/auth/AuthLayout";
import PasswordInput from "../../components/auth/PasswordInput";
import { authApi } from "../../api/authApi";
import { useAuth } from "../../context/AuthContext";

function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();

  const [formData, setFormData] = useState({
    email: "",
    password: "",
    remember: false,
  });

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  function handleChange(event) {
    const { name, value, checked, type } = event.target;

    setFormData((previous) => ({
      ...previous,
      [name]: type === "checkbox" ? checked : value,
    }));
    if (error) setError("");
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    setLoading(true);

    try {
      const response = await authApi.login({
        email: formData.email.trim(),
        password: formData.password,
      });

      login(response);

      if (response.role === "ADMIN") {
        navigate("/admin/dashboard");
      } else {
        navigate("/respondent/dashboard");
      }
    } catch (err) {
      setError(err.message || "Failed to sign in. Please verify your credentials.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <AuthLayout>
      <article className="w-full max-w-md bg-surface border border-border rounded-md p-6 sm:p-8 shadow-sm flex flex-col gap-6">

        {/* Card Logo and Header */}
        <header className="flex flex-col items-center text-center gap-3">
          <div className="inline-flex items-center gap-2">
            <span className="w-8 h-8 rounded bg-primary text-on-primary flex items-center justify-center">
              <MessageSquare size={16} strokeWidth={2} />
            </span>

            <span className="font-headline text-title-md text-on-surface">
              FeedbackAI
            </span>
          </div>

          <div className="flex flex-col gap-1">
            <h1 className="font-headline text-headline-lg text-on-surface">
              Welcome Back
            </h1>

            <p className="font-body text-body-md text-text-secondary">
              Sign in to continue to your account.
            </p>
          </div>
        </header>

        {/* Login Form */}
        <form
          className="flex flex-col gap-4"
          onSubmit={handleSubmit}
        >
          {error && (
            <div className="flex items-center gap-2 p-3 text-body-sm text-feedback-negative bg-feedback-negative/10 border border-feedback-negative/20 rounded-md">
              <AlertCircle size={16} className="shrink-0" />
              <span>{error}</span>
            </div>
          )}
          {/* Email Address */}
          <label className="flex flex-col gap-1.5">
            <span className="font-label text-label-lg text-on-surface">
              Email address
            </span>

            <input
              type="email"
              name="email"
              value={formData.email}
              onChange={handleChange}
              placeholder="you@organization.com"
              autoComplete="email"
              inputMode="email"
              required
              className="w-full px-3.5 py-2.5 rounded border border-border bg-surface text-on-surface font-body text-body-md placeholder:text-text-secondary focus:outline-none focus:border-border-focus focus:ring-2 focus:ring-primary-container transition-colors duration-state-change ease-state-change"
            />
          </label>

          {/* Password */}
          <PasswordInput
            id="login-password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            label="Password"
            placeholder="Enter your password"
          />

          {/* Remember Me and Forgot Password */}
          <div className="flex items-center justify-between gap-4 pt-0.5">
            <label className="inline-flex items-center gap-2 cursor-pointer select-none">
              <input
                type="checkbox"
                name="remember"
                checked={formData.remember}
                onChange={handleChange}
                className="w-4 h-4 rounded-sm border-border text-primary focus:ring-2 focus:ring-primary focus:ring-offset-1 cursor-pointer"
              />

              <span className="font-body text-body-sm text-on-surface">
                Remember me
              </span>
            </label>

            <Link
              to="/forgot-password"
              className="font-label text-label-lg text-primary hover:text-primary-hover hover:underline transition-colors duration-state-change shrink-0"
            >
              Forgot Password?
            </Link>
          </div>

          {/* Submit Button */}
          <button
            type="submit"
            disabled={loading}
            className="w-full mt-2 inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded bg-primary text-on-primary hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors duration-state-change ease-state-change cursor-pointer disabled:opacity-60 disabled:cursor-not-allowed"
          >
            {loading && <Loader2 size={16} className="animate-spin" />}
            <span className="font-label text-label-lg">
              {loading ? "Signing In..." : "Sign In"}
            </span>
          </button>
        </form>

        {/* Registration Link */}
        <p className="text-center font-body text-body-sm text-text-secondary">
          Don't have an account?

          <Link
            to="/register"
            className="font-label text-label-lg text-primary hover:text-primary-hover hover:underline ml-1 whitespace-nowrap"
          >
            Create Account
          </Link>
        </p>

      </article>
    </AuthLayout>
  );
}

export default LoginPage;
