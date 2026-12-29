"use client";
import { useActionState } from "react";
import Link from "next/link";
import type { CustomerFormState } from "../actions";

type Values = Record<string, string>;
function Field({ name, label, errors, children, hint }: { name: string; label: string; errors: Record<string,string>; children: React.ReactNode; hint?: string }) {
  return (
    <div className="field">
      <label htmlFor={name}>{label}</label>
      {children}
      {hint && !errors[name] && <p className="field-hint">{hint}</p>}
      {errors[name] && <p className="field-error" id={`${name}-error`} role="alert">{errors[name]}</p>}
    </div>
  );
}
export function CustomerForm({ action, initial, submitLabel, cancelHref }: {
  action: (prev: CustomerFormState, formData: FormData) => Promise<CustomerFormState>;
  initial: Values; submitLabel: string; cancelHref: string;
}) {
  const [state, formAction, pending] = useActionState(action, { errors: {}, values: initial });
  const v = { ...initial, ...state.values };
  const e = state.errors;
  const inp = (name: string, props: React.InputHTMLAttributes<HTMLInputElement> = {}) => (
    <input id={name} name={name} defaultValue={v[name] ?? ""} aria-invalid={!!e[name]} aria-describedby={e[name] ? `${name}-error` : undefined} {...props} />
  );
  return (
    <form action={formAction} className="template-form" noValidate>
      <fieldset>
        <legend>مشخصات مشتری</legend>
        <div className="form-grid">
          <Field name="name" label="نام مشتری *" errors={e}>{inp("name", { placeholder: "نام شخص یا مجموعه…", autoComplete: "name" })}</Field>
          <Field name="brand" label="نام برند" errors={e}>{inp("brand", { placeholder: "برندی که روی جعبه چاپ می‌شود…", autoComplete: "organization" })}</Field>
          <Field name="mobile" label="موبایل" errors={e} hint="رقم فارسی هم قبول است">{inp("mobile", { placeholder: "0912…", inputMode: "tel", dir: "ltr", className: "num-input", autoComplete: "tel-mobile" })}</Field>
          <Field name="phone" label="تلفن ثابت" errors={e}>{inp("phone", { placeholder: "021…", inputMode: "tel", dir: "ltr", className: "num-input", autoComplete: "tel" })}</Field>
        </div>
        <Field name="address" label="نشانی" errors={e}>{inp("address", { placeholder: "شهر، خیابان، پلاک…", autoComplete: "street-address" })}</Field>
        <Field name="notes" label="توضیحات" errors={e}>
          <textarea id="notes" name="notes" rows={3} defaultValue={v.notes ?? ""} placeholder="هر نکته‌ای درباره این مشتری…" />
        </Field>
      </fieldset>
      <div className="form-actions">
        <button type="submit" className="btn btn-primary" disabled={pending}>{pending ? "در حال ذخیره…" : submitLabel}</button>
        <Link href={cancelHref} className="btn btn-ghost">انصراف</Link>
      </div>
    </form>
  );
}
