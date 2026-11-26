import { type InputHTMLAttributes, forwardRef } from "react";
import { cn } from "../../utils/cn";

interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  icon?: React.ReactNode;
}

export const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ className, label, error, icon, id, ...props }, ref) => {
    const inputId = id || props.name;
    return (
      <div className="space-y-1.5">
        {label && (
          <label
            htmlFor={inputId}
            className="block text-sm font-medium text-slate-700 dark:text-slate-300"
          >
            {label}
          </label>
        )}
        <div className="relative">
          {icon && (
            <span className="absolute inset-y-0 left-0 flex items-center pl-3 text-slate-400 pointer-events-none">
              {icon}
            </span>
          )}
          <input
            ref={ref}
            id={inputId}
            className={cn(
              "w-full h-11 rounded-lg border bg-white px-3.5 text-sm transition-all",
              "placeholder:text-slate-400 text-slate-900",
              "focus:border-brand-500 focus:ring-2 focus:ring-brand-500/20 focus:outline-none",
              "dark:bg-slate-900 dark:text-slate-100 dark:border-slate-700",
              error &&
                "border-red-500 focus:border-red-500 focus:ring-red-500/20",
              icon ? "pl-10" : "",
              className,
            )}
            {...props}
          />
        </div>
        {error && <p className="text-xs font-medium text-red-500">{error}</p>}
      </div>
    );
  },
);
Input.displayName = "Input";
