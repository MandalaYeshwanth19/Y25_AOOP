
import { useState } from "react";
import { Eye, EyeOff } from "lucide-react";

function PasswordInput({
  id,
  name,
  label = "Password",
  placeholder = "Enter your password",
  value,
  onChange,
  autoComplete = "current-password",
  required = true,
}) {
  const [showPassword, setShowPassword] = useState(false);

  return (
    <div className="flex flex-col gap-1.5">
      <label
        htmlFor={id}
        className="font-label text-label-lg text-on-surface"
      >
        {label}
      </label>

      <div className="relative">
        <input
          id={id}
          type={showPassword ? "text" : "password"}
          name={name}
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          autoComplete={autoComplete}
          required={required}
          className="w-full pl-3.5 pr-10 py-2.5 rounded border border-border bg-surface text-on-surface font-body text-body-md placeholder:text-text-secondary focus:outline-none focus:border-border-focus focus:ring-2 focus:ring-primary-container transition-colors duration-state-change ease-state-change"
        />

        <button
          type="button"
          aria-label={showPassword ? "Hide password" : "Show password"}
          onClick={() => setShowPassword((previous) => !previous)}
          className="absolute inset-y-0 right-0 flex items-center px-3 text-text-secondary hover:text-on-surface transition-colors duration-state-change"
        >
          {showPassword ? (
            <EyeOff size={16} strokeWidth={1.75} />
          ) : (
            <Eye size={16} strokeWidth={1.75} />
          )}
        </button>
      </div>
    </div>
  );
}

export default PasswordInput;
