import { useState, useEffect } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import { MessageSquare, Star, Loader2, AlertCircle } from "lucide-react";
import { respondentApi } from "../../api/respondentApi";
import { useAuth } from "../../context/AuthContext";

function FeedbackFormPage({ form: initialForm = null, user: initialUser = null, onSubmit }) {
  const { formId } = useParams();
  const navigate = useNavigate();
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [formData, setFormData] = useState(initialForm);
  const [answers, setAnswers] = useState({});
  const [anonymous, setAnonymous] = useState(false);
  const [errors, setErrors] = useState({});
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState("");

  useEffect(() => {
    if (initialForm) {
      setFormData(initialForm);
      return;
    }
    if (!formId) return;

    let isMounted = true;
    setLoading(true);

    respondentApi
      .getFormDetails(formId)
      .then((data) => {
        if (!isMounted) return;
        setFormData(data);
      })
      .catch((err) => {
        if (!isMounted) return;
        setSubmitError(err.message || "Failed to load feedback form.");
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [formId, initialForm]);

  const questions = formData?.questions || [];

  const handleAnswerChange = (questionId, value) => {
    setAnswers((prev) => ({
      ...prev,
      [questionId]: value,
    }));
    setErrors((prev) => ({
      ...prev,
      [questionId]: "",
    }));
  };

  const handleCheckboxToggle = (questionId, option) => {
    setAnswers((prev) => {
      let currentList = [];
      try {
        currentList = Array.isArray(prev[questionId]) ? prev[questionId] : JSON.parse(prev[questionId] || "[]");
      } catch {
        currentList = [];
      }
      const updated = currentList.includes(option)
        ? currentList.filter((item) => item !== option)
        : [...currentList, option];
      return {
        ...prev,
        [questionId]: JSON.stringify(updated),
      };
    });
    setErrors((prev) => ({
      ...prev,
      [questionId]: "",
    }));
  };

  const requiredQuestions = questions.filter((q) => q.required);
  const answeredRequiredCount = requiredQuestions.filter((q) => {
    const val = answers[q.id];
    return val !== undefined && val !== null && String(val).trim() !== "" && val !== "[]";
  }).length;

  const progress = requiredQuestions.length > 0
    ? (answeredRequiredCount / requiredQuestions.length) * 100
    : 100;

  const userName = currentUser?.name || currentUser?.fullName || "Respondent";
  const initials = userName
    .split(" ")
    .map((part) => part[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();

  async function handleSubmit(event) {
    event.preventDefault();
    setSubmitError("");

    const newErrors = {};
    requiredQuestions.forEach((q) => {
      const val = answers[q.id];
      if (val === undefined || val === null || String(val).trim() === "" || val === "[]") {
        newErrors[q.id] = "This question is required.";
      }
    });

    setErrors(newErrors);
    if (Object.keys(newErrors).length > 0) {
      return;
    }

    const answerPayload = questions.map((q) => ({
      questionId: q.id,
      answerText: answers[q.id] !== undefined ? String(answers[q.id]) : "",
    }));

    const feedbackPayload = {
      anonymous,
      answers: answerPayload,
    };

    setSubmitting(true);

    try {
      if (onSubmit) {
        await onSubmit(feedbackPayload);
      } else if (currentUser?.userId && formId) {
        await respondentApi.submitFeedback(formId, currentUser.userId, feedbackPayload);
      }

      navigate("/respondent/submission-confirmation", {
        state: {
          formTitle: formData?.title,
          organizationName: formData?.organizationName,
          anonymous,
        },
      });
    } catch (err) {
      setSubmitError(err.message || "Failed to submit feedback. Please try again.");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="min-h-screen flex flex-col bg-surface-subtle">
      {/* Header */}
      <header className="sticky top-0 z-20 bg-surface border-b border-border">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
          <Link
            to="/respondent/dashboard"
            className="inline-flex items-center gap-2.5 shrink-0 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary rounded"
          >
            <span className="w-8 h-8 rounded bg-primary text-on-primary flex items-center justify-center shrink-0">
              <MessageSquare className="w-4 h-4" />
            </span>
            <span className="font-headline text-title-md text-on-surface">
              FeedbackAI
            </span>
          </Link>

          <div className="flex items-center gap-3 shrink-0">
            <div className="flex items-center gap-2.5 pl-3 border-l border-border">
              <span className="w-8 h-8 rounded-full bg-primary-container text-primary font-label text-label-sm flex items-center justify-center shrink-0">
                {initials}
              </span>
              <span className="hidden sm:inline text-label-lg text-on-surface">
                {userName}
              </span>
            </div>
          </div>
        </div>
      </header>

      {/* Main Feedback Form */}
      <main className="flex-1 max-w-2xl w-full mx-auto px-4 sm:px-6 py-10 flex flex-col gap-6">
        <Link
          to="/respondent/dashboard"
          className="text-label-lg text-text-secondary hover:text-on-surface self-start"
        >
          ← Back to Dashboard
        </Link>

        {loading ? (
          <div className="flex min-h-[300px] flex-col items-center justify-center gap-3">
            <Loader2 size={32} className="animate-spin text-primary" />
            <p className="text-sm text-text-secondary">Loading feedback form...</p>
          </div>
        ) : (
          <article className="bg-surface border border-border rounded-md p-6 sm:p-8 shadow-sm flex flex-col gap-6">
            {submitError && (
              <div className="flex items-center gap-2 rounded-lg border border-feedback-negative/20 bg-feedback-negative/10 p-3 text-sm text-feedback-negative">
                <AlertCircle size={16} className="shrink-0" />
                <span>{submitError}</span>
              </div>
            )}

            {/* Form Header and Progress */}
            <header className="flex flex-col gap-3 pb-5 border-b border-border">
              <div className="flex items-center justify-between gap-2">
                <span className="text-label-sm text-primary uppercase tracking-wider font-semibold">
                  {formData?.organizationName || "Organization"}
                </span>

                <span className="text-label-sm text-text-secondary">
                  {questions.length} questions · ~{formData?.estimatedTime || 3} min
                </span>
              </div>

              <h1 className="text-headline-lg text-on-surface font-semibold">
                {formData?.title || "Feedback Form"}
              </h1>

              {formData?.description && (
                <p className="text-body-md text-text-secondary">
                  {formData.description}
                </p>
              )}

              {/* Progress Indicator */}
              {requiredQuestions.length > 0 && (
                <div className="flex flex-col gap-1.5 pt-2">
                  <div className="flex justify-between">
                    <span className="text-label-sm text-text-secondary">
                      Progress
                    </span>

                    <span className="text-label-sm text-primary tabular-nums">
                      {answeredRequiredCount} of {requiredQuestions.length} required answered
                    </span>
                  </div>

                  <div
                    className="w-full h-2 rounded-full bg-surface-subtle border border-border overflow-hidden"
                    role="progressbar"
                    aria-label="Required questions answered"
                    aria-valuenow={answeredRequiredCount}
                    aria-valuemin={0}
                    aria-valuemax={requiredQuestions.length}
                  >
                    <div
                      className="h-full bg-primary rounded-full transition-all duration-150"
                      style={{ width: `${progress}%` }}
                    />
                  </div>
                </div>
              )}
            </header>

            <form onSubmit={handleSubmit} className="flex flex-col gap-6">
              {questions.map((question, index) => {
                const qType = question.questionType || "SHORT_TEXT";
                const isRating = qType === "RATING" || qType === "STAR_RATING";
                const isLongText = qType === "LONG_TEXT";
                const isShortText = qType === "SHORT_TEXT";
                const isChoice = qType === "MULTIPLE_CHOICE" || qType === "SINGLE_CHOICE";
                const isCheckbox = qType === "CHECKBOX";
                const isYesNo = qType === "YES_NO";

                let currentCheckbox = [];
                if (isCheckbox) {
                  try {
                    currentCheckbox = Array.isArray(answers[question.id])
                      ? answers[question.id]
                      : JSON.parse(answers[question.id] || "[]");
                  } catch {
                    currentCheckbox = [];
                  }
                }

                return (
                  <fieldset key={question.id} className="flex flex-col gap-2.5">
                    <legend className="text-label-lg text-on-surface">
                      {index + 1}. {question.questionText}{" "}
                      {question.required && <span className="text-error">*</span>}
                    </legend>

                    {/* Star Rating */}
                    {isRating && (
                      <div className="flex items-center gap-2">
                        {[1, 2, 3, 4, 5].map((val) => {
                          const currentVal = Number(answers[question.id]) || 0;
                          return (
                            <button
                              key={val}
                              type="button"
                              onClick={() => handleAnswerChange(question.id, String(val))}
                              aria-label={`${val} star${val > 1 ? "s" : ""}`}
                              className={`p-1.5 rounded hover:bg-surface-subtle ${
                                val <= currentVal ? "text-primary" : "text-border"
                              }`}
                            >
                              <Star
                                size={26}
                                fill={val <= currentVal ? "currentColor" : "none"}
                                strokeWidth={1.75}
                              />
                            </button>
                          );
                        })}
                      </div>
                    )}

                    {/* Short Text */}
                    {isShortText && (
                      <input
                        type="text"
                        value={answers[question.id] || ""}
                        onChange={(e) => handleAnswerChange(question.id, e.target.value)}
                        placeholder="Enter your response..."
                        className="w-full px-3.5 py-2.5 rounded border border-border bg-surface text-on-surface text-body-md placeholder:text-text-secondary focus:outline-none focus:border-border-focus focus-visible:ring-2 focus-visible:ring-primary"
                      />
                    )}

                    {/* Long Text */}
                    {isLongText && (
                      <textarea
                        rows={4}
                        value={answers[question.id] || ""}
                        onChange={(e) => handleAnswerChange(question.id, e.target.value)}
                        placeholder="Share your detailed feedback..."
                        className="w-full px-3.5 py-2.5 rounded border border-border bg-surface text-on-surface text-body-md placeholder:text-text-secondary focus:outline-none focus:border-border-focus focus-visible:ring-2 focus-visible:ring-primary"
                      />
                    )}

                    {/* Multiple Choice */}
                    {isChoice && question.options && (
                      <div className="flex flex-col gap-2">
                        {question.options.map((opt) => (
                          <label
                            key={opt}
                            className={`flex items-center gap-3 p-3 rounded border cursor-pointer transition-colors ${
                              answers[question.id] === opt
                                ? "border-primary bg-primary-container"
                                : "border-border hover:bg-surface-subtle"
                            }`}
                          >
                            <input
                              type="radio"
                              name={`question-${question.id}`}
                              value={opt}
                              checked={answers[question.id] === opt}
                              onChange={(e) => handleAnswerChange(question.id, e.target.value)}
                              className="text-primary focus:ring-primary"
                            />
                            <span className="text-body-md text-on-surface">{opt}</span>
                          </label>
                        ))}
                      </div>
                    )}

                    {/* Checkbox */}
                    {isCheckbox && question.options && (
                      <div className="flex flex-col gap-2">
                        {question.options.map((opt) => (
                          <label
                            key={opt}
                            className={`flex items-center gap-3 p-3 rounded border cursor-pointer transition-colors ${
                              currentCheckbox.includes(opt)
                                ? "border-primary bg-primary-container"
                                : "border-border hover:bg-surface-subtle"
                            }`}
                          >
                            <input
                              type="checkbox"
                              checked={currentCheckbox.includes(opt)}
                              onChange={() => handleCheckboxToggle(question.id, opt)}
                              className="w-4 h-4 rounded text-primary focus:ring-primary"
                            />
                            <span className="text-body-md text-on-surface">{opt}</span>
                          </label>
                        ))}
                      </div>
                    )}

                    {/* Yes / No */}
                    {isYesNo && (
                      <div className="grid grid-cols-2 gap-3">
                        {["Yes", "No"].map((choice) => (
                          <button
                            key={choice}
                            type="button"
                            onClick={() => handleAnswerChange(question.id, choice)}
                            className={`py-3 px-4 rounded border text-body-md font-medium transition-colors ${
                              answers[question.id] === choice
                                ? "border-primary bg-primary text-white"
                                : "border-border text-on-surface hover:bg-surface-subtle"
                            }`}
                          >
                            {choice}
                          </button>
                        ))}
                      </div>
                    )}

                    {errors[question.id] && (
                      <span className="text-label-sm text-error">
                        {errors[question.id]}
                      </span>
                    )}
                  </fieldset>
                );
              })}

              {/* Anonymous Submission */}
              {formData?.allowAnonymous !== false && (
                <label className="inline-flex items-center gap-2.5 pt-2 border-t border-border cursor-pointer select-none">
                  <input
                    type="checkbox"
                    checked={anonymous}
                    onChange={(event) => setAnonymous(event.target.checked)}
                    className="w-4 h-4 rounded-sm border-border text-primary focus:ring-2 focus:ring-primary"
                  />
                  <span className="text-body-sm text-on-surface">
                    Submit anonymously (your name and email will be hidden)
                  </span>
                </label>
              )}

              {/* Submit Button */}
              <button
                type="submit"
                disabled={submitting}
                className="w-full inline-flex items-center justify-center gap-2 px-5 py-2.5 rounded bg-primary text-white hover:bg-primary-hover focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-primary focus-visible:ring-offset-2 transition-colors cursor-pointer disabled:opacity-60 disabled:cursor-not-allowed"
              >
                {submitting && <Loader2 size={16} className="animate-spin" />}
                <span className="text-label-lg">
                  {submitting ? "Submitting..." : "Submit Feedback"}
                </span>
              </button>
            </form>
          </article>
        )}
      </main>

      {/* Footer */}
      <footer className="bg-surface border-t border-border">
        <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-6 flex flex-col sm:flex-row items-center justify-between gap-4">
          <span className="text-body-sm text-text-secondary">
            © {new Date().getFullYear()} FeedbackAI. All rights reserved.
          </span>

          <nav aria-label="Footer" className="flex items-center gap-6">
            <Link
              to="/respondent/dashboard"
              className="text-body-sm text-text-secondary hover:text-on-surface"
            >
              Dashboard
            </Link>
          </nav>
        </div>
      </footer>
    </div>
  );
}

export default FeedbackFormPage;
