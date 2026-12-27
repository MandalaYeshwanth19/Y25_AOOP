
import { useState, useEffect } from "react";
import { Link, useParams, useNavigate } from "react-router-dom";
import {
  Plus,
  ChevronUp,
  ChevronDown,
  Trash2,
  X,
  Loader2,
  AlertCircle,
  CheckCircle2,
} from "lucide-react";

import AdminSidebar from "../../components/admin/AdminSidebar";
import AdminHeader from "../../components/admin/AdminHeader";
import { adminApi } from "../../api/adminApi";
import { useAuth } from "../../context/AuthContext";

const questionTypes = [
  { value: "short-text", label: "Short Text" },
  { value: "long-text", label: "Long Text" },
  { value: "star-rating", label: "Star Rating" },
  { value: "multiple-choice", label: "Multiple Choice" },
  { value: "checkbox", label: "Checkbox" },
  { value: "yes-no", label: "Yes/No" },
  { value: "rating-scale", label: "Rating Scale" },
];

const createQuestion = () => ({
  id: crypto.randomUUID(),
  prompt: "",
  type: "short-text",
  required: true,
  options: [""],
});

const initialForm = {
  title: "",
  categoryId: "",
  description: "",
  questions: [],
};

const DEFAULT_CATEGORIES = [];

export default function AdminFormBuilder({
  form = null,
  categories: initialCategories = DEFAULT_CATEGORIES,
  user: initialUser = null,
  onSave,
  onPublish,
}) {
  const { formId } = useParams();
  const navigate = useNavigate();
  const { user: authUser } = useAuth();
  const currentUser = initialUser || authUser;

  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [categoriesList, setCategoriesList] = useState(initialCategories);
  const [formData, setFormData] = useState(() =>
    form
      ? {
          title: form.title || "",
          categoryId: form.categoryId || "",
          description: form.description || "",
          questions: (form.questions || []).map((question) => ({
            id: question.id || crypto.randomUUID(),
            prompt: question.prompt || "",
            type: question.type || "short-text",
            required: question.required ?? true,
            options: question.options?.length ? [...question.options] : [""],
          })),
        }
      : initialForm
  );
  const [prevForm, setPrevForm] = useState(form);
  const [saving, setSaving] = useState(false);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  // Fetch available categories if not provided
  useEffect(() => {
    if (initialCategories.length > 0) return;
    if (!currentUser?.userId) return;

    adminApi
      .getCategories(currentUser.userId, true)
      .then((data) => {
        setCategoriesList(Array.isArray(data) ? data : []);
      })
      .catch((err) => {
        console.error("Failed to load categories", err);
      });
  }, [currentUser?.userId]);

  // Fetch form details if editing an existing form
  useEffect(() => {
    if (!formId || form) return;
    if (!currentUser?.userId) return;

    let isMounted = true;
    setLoading(true);

    adminApi
      .getFormById(currentUser.userId, formId)
      .then((data) => {
        if (!isMounted) return;
        setFormData({
          title: data.title || "",
          categoryId: data.categoryId ? String(data.categoryId) : "",
          description: data.description || "",
          questions: (data.questions || []).map((q) => {
            let qType = q.questionType?.toLowerCase().replace(/_/g, "-") || "short-text";
            if (qType === "rating") qType = "star-rating";
            return {
              id: q.id,
              prompt: q.questionText || "",
              type: qType,
              required: q.required ?? true,
              options: q.options?.length ? [...q.options] : [""],
            };
          }),
        });
      })
      .catch((err) => {
        if (!isMounted) return;
        setError(err.message || "Failed to load form details.");
      })
      .finally(() => {
        if (isMounted) setLoading(false);
      });

    return () => {
      isMounted = false;
    };
  }, [formId, currentUser?.userId]);

  if (form !== prevForm) {
    setPrevForm(form);
    if (form) {
      setFormData({
        title: form.title || "",
        categoryId: form.categoryId || "",
        description: form.description || "",
        questions: (form.questions || []).map((question) => ({
          id: question.id || crypto.randomUUID(),
          prompt: question.prompt || "",
          type: question.type || "short-text",
          required: question.required ?? true,
          options: question.options?.length ? [...question.options] : [""],
        })),
      });
    }
  }

  const updateFormField = (field, value) => {
    setFormData((previous) => ({
      ...previous,
      [field]: value,
    }));
  };

  const addQuestion = () => {
    setFormData((previous) => ({
      ...previous,
      questions: [...previous.questions, createQuestion()],
    }));
    setMessage("");
    setError("");
  };

  const updateQuestion = (questionId, field, value) => {
    setFormData((previous) => ({
      ...previous,
      questions: previous.questions.map((question) =>
        question.id === questionId
          ? { ...question, [field]: value }
          : question
      ),
    }));
  };

  const removeQuestion = (questionId) => {
    setFormData((previous) => ({
      ...previous,
      questions: previous.questions.filter(
        (question) => question.id !== questionId
      ),
    }));
  };

  const moveQuestion = (index, direction) => {
    const newIndex = index + direction;

    if (newIndex < 0 || newIndex >= formData.questions.length) {
      return;
    }

    setFormData((previous) => {
      const questions = [...previous.questions];

      [questions[index], questions[newIndex]] = [
        questions[newIndex],
        questions[index],
      ];

      return { ...previous, questions };
    });
  };

  const changeQuestionType = (questionId, type) => {
    updateQuestion(questionId, "type", type);

    if (type === "multiple-choice" || type === "checkbox") {
      const question = formData.questions.find(
        (item) => item.id === questionId
      );

      if (!question?.options?.length) {
        updateQuestion(questionId, "options", [""]);
      }
    }
  };

  const updateOption = (questionId, optionIndex, value) => {
    setFormData((previous) => ({
      ...previous,
      questions: previous.questions.map((question) => {
        if (question.id !== questionId) return question;

        const options = [...question.options];
        options[optionIndex] = value;

        return { ...question, options };
      }),
    }));
  };

  const addOption = (questionId) => {
    setFormData((previous) => ({
      ...previous,
      questions: previous.questions.map((question) =>
        question.id === questionId
          ? { ...question, options: [...question.options, ""] }
          : question
      ),
    }));
  };

  const removeOption = (questionId, optionIndex) => {
    setFormData((previous) => ({
      ...previous,
      questions: previous.questions.map((question) => {
        if (question.id !== questionId) return question;

        return {
          ...question,
          options: question.options.filter(
            (_, index) => index !== optionIndex
          ),
        };
      }),
    }));
  };

  const validateForm = (isPublishing) => {
    if (!formData.title.trim()) {
      setError("Please enter a form title.");
      return false;
    }

    if (isPublishing && !formData.categoryId) {
      setError("Please select a category before publishing.");
      return false;
    }

    if (isPublishing && formData.questions.length === 0) {
      setError("Add at least one question before publishing.");
      return false;
    }

    if (
      isPublishing &&
      formData.questions.some((question) => !question.prompt.trim())
    ) {
      setError("Please enter text for every question.");
      return false;
    }

    if (
      isPublishing &&
      formData.questions.some(
        (question) =>
          ["multiple-choice", "checkbox"].includes(question.type) &&
          (!question.options.length ||
            question.options.some((option) => !option.trim()))
      )
    ) {
      setError("Please complete or remove empty question options.");
      return false;
    }

    return true;
  };

  const handleSave = async (status) => {
    const isPublishing = status === "Published";

    setError("");
    setMessage("");

    if (!validateForm(isPublishing)) return;

    const payload = {
      title: formData.title.trim(),
      categoryId: Number(formData.categoryId),
      description: formData.description.trim(),
      status,
      questions: formData.questions.map((question, index) => {
        let questionType = question.type;
        if (questionType === "star-rating") questionType = "RATING";
        return {
          id: typeof question.id === "number" ? question.id : null,
          prompt: question.prompt.trim(),
          type: questionType,
          required: Boolean(question.required),
          order: index + 1,
          options: ["multiple-choice", "checkbox"].includes(question.type)
            ? question.options.filter((opt) => opt.trim())
            : [],
        };
      }),
    };

    try {
      setSaving(true);

      const callback = isPublishing ? onPublish : onSave;

      if (callback) {
        await callback(payload);
        setMessage(
          isPublishing
            ? "Form published successfully."
            : "Draft saved successfully."
        );
      } else if (currentUser?.userId) {
        if (formId) {
          await adminApi.updateForm(currentUser.userId, formId, payload);
          setMessage(
            isPublishing
              ? "Form published and updated successfully."
              : "Draft saved successfully."
          );
        } else {
          await adminApi.createForm(currentUser.userId, payload);
          setMessage(
            isPublishing
              ? "Form created and published successfully!"
              : "Form draft created successfully!"
          );
        }
        setTimeout(() => {
          navigate("/admin/forms");
        }, 1500);
      } else {
        setMessage(
          isPublishing
            ? "Form is ready to publish."
            : "Draft is ready."
        );
      }
    } catch (err) {
      setError(err?.message || "Something went wrong. Please try again.");
    } finally {
      setSaving(false);
    }
  };

  const inputClass =
    "w-full rounded border border-border bg-surface px-3.5 py-2.5 text-sm text-on-surface outline-none transition focus:border-border-focus focus:ring-2 focus:ring-primary-container";

  const selectClass =
    "rounded border border-border bg-surface-subtle px-3 py-2 text-sm text-on-surface outline-none focus:border-border-focus focus:ring-2 focus:ring-primary-container";

  return (
    <div className="flex min-h-screen bg-surface-subtle">
      <AdminSidebar
        activeItem="Feedback Forms"
        mobileOpen={mobileMenuOpen}
        onClose={() => setMobileMenuOpen(false)}
      />

      <div className="flex min-w-0 flex-1 flex-col">
        <AdminHeader
          title={formId ? "Edit Feedback Form" : "Form Builder"}
          user={currentUser}
          onMenuClick={() => setMobileMenuOpen(true)}
        />

        <main className="mx-auto flex w-full max-w-4xl flex-1 flex-col gap-6 p-4 sm:p-6 lg:p-8">
          {loading && (
            <div className="flex items-center gap-2 text-sm text-text-secondary">
              <Loader2 size={16} className="animate-spin text-primary" />
              <span>Loading form details...</span>
            </div>
          )}
          {/* Builder Actions */}
          <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <Link
              to="/admin/forms"
              className="text-sm font-medium text-text-secondary hover:text-on-surface"
            >
              ← Back to Forms
            </Link>

            <div className="flex items-center gap-3">
              <button
                type="button"
                disabled={saving}
                onClick={() => handleSave("Draft")}
                className="flex-1 rounded border border-border bg-surface px-4 py-2.5 text-sm font-medium text-on-surface transition hover:bg-surface-subtle disabled:cursor-not-allowed disabled:opacity-60 sm:flex-none"
              >
                Save Draft
              </button>

              <button
                type="button"
                disabled={saving}
                onClick={() => handleSave("Published")}
                className="flex-1 rounded bg-primary px-5 py-2.5 text-sm font-medium text-white transition hover:bg-primary-hover disabled:cursor-not-allowed disabled:opacity-60 sm:flex-none"
              >
                {saving ? "Saving..." : "Publish Form"}
              </button>
            </div>
          </div>

          {/* Feedback Messages */}
          {error && (
            <div
              role="alert"
              className="rounded border border-error/20 bg-error-container px-4 py-3 text-sm text-on-error-container"
            >
              {error}
            </div>
          )}

          {message && (
            <div
              role="status"
              className="rounded border border-success/20 bg-success-container px-4 py-3 text-sm text-on-success-container"
            >
              {message}
            </div>
          )}

          {/* Form Details */}
          <section className="flex flex-col gap-4 rounded-md border border-border bg-surface p-5 sm:p-6">
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
              <label className="flex flex-col gap-1.5 sm:col-span-2">
                <span className="text-sm font-medium text-on-surface">
                  Form Title
                </span>
                <input
                  type="text"
                  value={formData.title}
                  onChange={(event) =>
                    updateFormField("title", event.target.value)
                  }
                  placeholder="Enter form title"
                  className={inputClass}
                />
              </label>

              <label className="flex flex-col gap-1.5">
                <span className="text-sm font-medium text-on-surface">
                  Category
                </span>
                <select
                  value={formData.categoryId}
                  onChange={(event) =>
                    updateFormField("categoryId", event.target.value)
                  }
                  className={inputClass}
                >
                  <option value="">Select category</option>
                  {categoriesList.map((category) => (
                    <option
                      key={category.id || category.value}
                      value={category.id || category.value}
                    >
                      {category.name || category.label}
                    </option>
                  ))}
                </select>
              </label>
            </div>

            <label className="flex flex-col gap-1.5">
              <span className="text-sm font-medium text-on-surface">
                Form Description
              </span>
              <textarea
                rows={3}
                value={formData.description}
                onChange={(event) =>
                  updateFormField("description", event.target.value)
                }
                placeholder="Describe the purpose of this feedback form"
                className={inputClass}
              />
            </label>
          </section>

          {/* Questions */}
          <section className="flex flex-col gap-4">
            <div className="flex items-center justify-between gap-3">
              <div>
                <h2 className="text-xl font-semibold text-on-surface">
                  Questions
                </h2>
                <p className="mt-1 text-sm text-text-secondary">
                  Add and organize the questions respondents will answer.
                </p>
              </div>

              <button
                type="button"
                onClick={addQuestion}
                className="inline-flex shrink-0 items-center gap-2 rounded border border-border bg-surface px-3 py-2.5 text-sm font-medium text-on-surface transition hover:bg-surface-subtle sm:px-4"
              >
                <Plus size={16} />
                <span className="hidden sm:inline">Add Question</span>
                <span className="sm:hidden">Add</span>
              </button>
            </div>

            {formData.questions.length === 0 && (
              <div className="rounded-md border border-dashed border-border bg-surface px-5 py-12 text-center">
                <h3 className="text-sm font-semibold text-on-surface">
                  No questions added yet
                </h3>
                <p className="mt-2 text-sm text-text-secondary">
                  Start building your form by adding your first question.
                </p>
                <button
                  type="button"
                  onClick={addQuestion}
                  className="mt-4 inline-flex items-center gap-2 rounded bg-primary px-4 py-2 text-sm font-medium text-white hover:bg-primary-hover"
                >
                  <Plus size={16} />
                  Add First Question
                </button>
              </div>
            )}

            {formData.questions.map((question, index) => {
              const hasOptions = ["multiple-choice", "checkbox"].includes(
                question.type
              );

              return (
                <article
                  key={question.id}
                  className="flex flex-col gap-4 rounded-md border border-border bg-surface p-5 sm:p-6"
                >
                  <div className="flex flex-col gap-3 border-b border-border pb-3 sm:flex-row sm:items-center sm:justify-between">
                    <span className="text-sm font-semibold text-primary">
                      Question {index + 1}
                    </span>

                    <div className="flex flex-wrap items-center gap-2">
                      <select
                        aria-label={`Question ${index + 1} type`}
                        value={question.type}
                        onChange={(event) =>
                          changeQuestionType(question.id, event.target.value)
                        }
                        className={selectClass}
                      >
                        {questionTypes.map((type) => (
                          <option key={type.value} value={type.value}>
                            {type.label}
                          </option>
                        ))}
                      </select>

                      <div className="inline-flex items-center gap-1">
                        <button
                          type="button"
                          aria-label="Move question up"
                          disabled={index === 0}
                          onClick={() => moveQuestion(index, -1)}
                          className="rounded border border-border p-2 text-text-secondary hover:bg-surface-subtle hover:text-on-surface disabled:cursor-not-allowed disabled:opacity-30"
                        >
                          <ChevronUp size={15} />
                        </button>

                        <button
                          type="button"
                          aria-label="Move question down"
                          disabled={index === formData.questions.length - 1}
                          onClick={() => moveQuestion(index, 1)}
                          className="rounded border border-border p-2 text-text-secondary hover:bg-surface-subtle hover:text-on-surface disabled:cursor-not-allowed disabled:opacity-30"
                        >
                          <ChevronDown size={15} />
                        </button>
                      </div>
                    </div>
                  </div>

                  <label className="flex flex-col gap-1.5">
                    <span className="text-sm font-medium text-on-surface">
                      Question text
                    </span>
                    <input
                      type="text"
                      value={question.prompt}
                      onChange={(event) =>
                        updateQuestion(
                          question.id,
                          "prompt",
                          event.target.value
                        )
                      }
                      placeholder="Enter your question"
                      className={inputClass}
                    />
                  </label>

                  {hasOptions && (
                    <div className="flex flex-col gap-2">
                      <span className="text-sm font-medium text-on-surface">
                        Answer options
                      </span>

                      {question.options.map((option, optionIndex) => (
                        <div
                          key={`${question.id}-option-${optionIndex}`}
                          className="flex max-w-xl items-center gap-2"
                        >
                          <input
                            type="text"
                            value={option}
                            onChange={(event) =>
                              updateOption(
                                question.id,
                                optionIndex,
                                event.target.value
                              )
                            }
                            placeholder={`Option ${optionIndex + 1}`}
                            aria-label={`Question ${index + 1}, option ${optionIndex + 1}`}
                            className={`${inputClass} bg-surface-subtle`}
                          />

                          <button
                            type="button"
                            onClick={() =>
                              removeOption(question.id, optionIndex)
                            }
                            disabled={question.options.length === 1}
                            aria-label="Remove option"
                            className="rounded p-2 text-text-secondary hover:bg-error-container hover:text-error disabled:cursor-not-allowed disabled:opacity-30"
                          >
                            <X size={17} />
                          </button>
                        </div>
                      ))}

                      <button
                        type="button"
                        onClick={() => addOption(question.id)}
                        className="mt-1 inline-flex w-fit items-center gap-1 text-sm font-medium text-primary hover:underline"
                      >
                        <Plus size={15} />
                        Add option
                      </button>
                    </div>
                  )}

                  <div className="flex items-center justify-between border-t border-border pt-3">
                    <label className="inline-flex cursor-pointer items-center gap-2">
                      <input
                        type="checkbox"
                        checked={question.required}
                        onChange={(event) =>
                          updateQuestion(
                            question.id,
                            "required",
                            event.target.checked
                          )
                        }
                        className="h-4 w-4 rounded border-border text-primary focus:ring-primary"
                      />
                      <span className="text-sm text-on-surface">
                        Required
                      </span>
                    </label>

                    <button
                      type="button"
                      onClick={() => removeQuestion(question.id)}
                      className="inline-flex items-center gap-1.5 text-xs font-medium text-error hover:underline"
                    >
                      <Trash2 size={14} />
                      Remove
                    </button>
                  </div>
                </article>
              );
            })}
          </section>

          {/* Bottom Actions */}
          <div className="flex flex-col-reverse justify-between gap-3 border-t border-border pt-5 sm:flex-row sm:items-center">
            <Link
              to="/admin/forms"
              className="text-center text-sm font-medium text-text-secondary hover:text-on-surface sm:text-left"
            >
              Cancel and return to forms
            </Link>

            <div className="flex gap-3">
              <button
                type="button"
                disabled={saving}
                onClick={() => handleSave("Draft")}
                className="flex-1 rounded border border-border bg-surface px-4 py-2.5 text-sm font-medium text-on-surface hover:bg-surface-subtle disabled:opacity-60 sm:flex-none"
              >
                Save Draft
              </button>

              <button
                type="button"
                disabled={saving}
                onClick={() => handleSave("Published")}
                className="flex-1 rounded bg-primary px-5 py-2.5 text-sm font-medium text-white hover:bg-primary-hover disabled:opacity-60 sm:flex-none"
              >
                Publish Form
              </button>
            </div>
          </div>
        </main>
      </div>
    </div>
  );
}
