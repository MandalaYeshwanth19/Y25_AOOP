
import { useState } from "react";
import { Link } from "react-router-dom";
import { ArrowLeft, AlertCircle, CheckCircle2, Loader2 } from "lucide-react";
import AuthLayout from "../../components/auth/AuthLayout";
import { authApi } from "../../api/authApi";

function ForgotPasswordPage() {
  const [email, setEmail] = useState("");
  const [message, setMessage] = useState("");
  const [isSuccess, setIsSuccess] = useState(false);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    if (!email.trim()) return;

    setLoading(true);
    setMessage("");

    try {
      const res = await authApi.forgotPassword(email.trim());
      setIsSuccess(true);
      setMessage(
        typeof res === "string"
          ? res
          : res.message || "A password reset link or instructions have been sent to your email address."
      );
    } catch (err) {
      setIsSuccess(false);
      setMessage(err.message || "Failed to process password reset request.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <AuthLayout>
      <article className="w-full max-w-md bg-surface border border-border rounded-md p-6 sm:p-8 shadow-sm flex flex-col gap-6">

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

          <div className="flex flex-col gap-1.5">
            <h1 className="font-headline text-headline-lg text-on-surface">
              Forgot Your Password?
            </h1>

            <p className="font-body text-body-md text-text-secondary text-pretty">
              Enter your registered email address and we'll send you a
              password reset link.
            </p>
          </div>
        </header>

        {/* Reset Form */}
        <form onSubmit={handleSubmit} className="flex flex-col gap-4">
          <label className="flex flex-col gap-1.5">
            <span className="font-label text-label-lg text-on-surface">
              Email address
            </span>

            <input
              type="email"
              name="email"
              value={email}
              onChange={(event) => {
                setEmail(event.target.value);
                setMessage("");
              }}
              placeholder="you@organization.com"
              autoComplete="email"
              required
              className="w-full px-3.5 py-2.5 rounded border border-border bg-surface text-on-surface font-body text-body-md placeholder:text-text-secondary focus:outline-none focus:border-border-focus focus:ring-2 focus:ring-primary-container transition-colors duration-state-change ease-state-change"
            />
          </label>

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

          <button
            type="submit"
            disabled={loading}
            className="w-full mt-1 inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded bg-primary text-on-primary hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors duration-state-change ease-state-change cursor-pointer disabled:opacity-60 disabled:cursor-not-allowed"
          >
            {loading && <Loader2 size={16} className="animate-spin" />}
            <span className="font-label text-label-lg">
              {loading ? "Sending..." : "Send Reset Link"}
            </span>
          </button>
        </form>

        {/* Back to Login */}
        <div className="flex justify-center">
          <Link
            to="/login"
            className="inline-flex items-center gap-1.5 font-label text-label-lg text-primary hover:text-primary-hover hover:underline transition-colors duration-state-change"
          >
            <ArrowLeft className="w-4 h-4" />
            <span>Back to Login</span>
          </Link>
        </div>

      </article>
    </AuthLayout>
  );
}

export default ForgotPasswordPage;
