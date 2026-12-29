"use client";
import { useActionState } from "react";
import Link from "next/link";
import type { FormState } from "../actions";
import { BOX_TYPES, TEMPLATE_STATUSES } from "../types";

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
export function TemplateForm({ action, initial, submitLabel, cancelHref, customers = [] }: {
  action: (prev: FormState, formData: FormData) => Promise<FormState>;
  initial: Values; submitLabel: string; cancelHref: string;
  customers?: { id: string; name: string; brand: string | null }[];
}) {
  const [state, formAction, pending] = useActionState(action, { errors: {}, values: initial });
  const v = { ...initial, ...state.values };
  const e = state.errors;
  const inp = (name: string, props: React.InputHTMLAttributes<HTMLInputElement> = {}) => (
    <input id={name} name={name} defaultValue={v[name] ?? ""} aria-invalid={!!e[name]} aria-describedby={e[name] ? `${name}-error` : undefined} {...props} />
  );
  const num = (name: string, placeholder: string) => inp(name, { inputMode: "decimal", placeholder, dir: "ltr", className: "num-input" });
  return (
    <form action={formAction} className="template-form" noValidate>
      <fieldset>
        <legend>مشخصات اصلی</legend>
        <div className="form-grid">
          <Field name="code" label="کد قالب *" errors={e} hint="یکتا، مثل D-1024">{inp("code", { placeholder: "D-1024…", dir: "ltr", autoComplete: "off" })}</Field>
          <Field name="name" label="نام قالب / جعبه *" errors={e}>{inp("name", { placeholder: "مثلاً جعبه درب‌دار شیرینی…" })}</Field>
          <Field name="customerId" label="مشتری ثبت‌شده" errors={e} hint="اگر مشتری در فهرست نیست، اول از بخش مشتری‌ها ثبتش کن">
            <select id="customerId" name="customerId" defaultValue={v.customerId ?? ""}>
              <option value="">بدون مشتری ثبت‌شده</option>
              {customers.map((c) => <option key={c.id} value={c.id}>{c.brand ? `${c.name} · ${c.brand}` : c.name}</option>)}
            </select>
          </Field>
          <Field name="customerName" label="مشتری یا برند (متن آزاد)" errors={e} hint="فقط وقتی مشتری ثبت‌شده انتخاب نشده">{inp("customerName", { placeholder: "نام مشتری…" })}</Field>
          <Field name="boxType" label="نوع جعبه *" errors={e}>
            <select id="boxType" name="boxType" defaultValue={v.boxType ?? ""} aria-invalid={!!e.boxType}>
              <option value="">انتخاب کن…</option>
              {BOX_TYPES.map((t) => <option key={t} value={t}>{t}</option>)}
            </select>
          </Field>
          <Field name="status" label="وضعیت" errors={e}>
            <select id="status" name="status" defaultValue={v.status ?? "active"}>
              {TEMPLATE_STATUSES.map((s) => <option key={s.value} value={s.value}>{s.label}</option>)}
            </select>
          </Field>
        </div>
      </fieldset>
      <fieldset>
        <legend>ابعاد و برش (میلی‌متر)</legend>
        <div className="form-grid">
          <Field name="lengthMm" label="طول جعبه" errors={e}>{num("lengthMm", "200…")}</Field>
          <Field name="widthMm" label="عرض جعبه" errors={e}>{num("widthMm", "150…")}</Field>
          <Field name="heightMm" label="ارتفاع جعبه" errors={e}>{num("heightMm", "60…")}</Field>
          <Field name="sheetWidthMm" label="عرض ورق" errors={e}>{num("sheetWidthMm", "700…")}</Field>
          <Field name="sheetHeightMm" label="طول ورق" errors={e}>{num("sheetHeightMm", "500…")}</Field>
          <Field name="perSheet" label="تعداد در هر ورق" errors={e}>{num("perSheet", "4…")}</Field>
          <Field name="material" label="جنس مقوا / کارتن" errors={e}>{inp("material", { placeholder: "ایندربرد، پشت‌طوسی، کارتن سه‌لایه…" })}</Field>
          <Field name="thicknessMm" label="ضخامت (میلی‌متر)" errors={e}>{num("thicknessMm", "0.5…")}</Field>
          <Field name="printCoating" label="چاپ و روکش" errors={e}>{inp("printCoating", { placeholder: "سلفون مات، طلاکوب، یووی…" })}</Field>
        </div>
      </fieldset>
      <fieldset>
        <legend>نگهداری و سابقه</legend>
        <div className="form-grid">
          <Field name="storageLocation" label="محل نگهداری قالب" errors={e}>{inp("storageLocation", { placeholder: "قفسه ۱، ردیف ۲، جا ۳…" })}</Field>
          <Field name="madeAt" label="تاریخ ساخت قالب" errors={e}>{inp("madeAt", { type: "date" })}</Field>
          <Field name="maker" label="سازنده قالب" errors={e}>{inp("maker", { placeholder: "نام قالب‌سازی…" })}</Field>
          <Field name="madeCost" label="هزینه ساخت (تومان)" errors={e}>{num("madeCost", "850000…")}</Field>
          <Field name="usageCount" label="تعداد دفعات استفاده" errors={e}>{num("usageCount", "0…")}</Field>
          <Field name="lastUsedAt" label="آخرین استفاده" errors={e}>{inp("lastUsedAt", { type: "date" })}</Field>
          <Field name="tags" label="برچسب‌ها" errors={e}>{inp("tags", { placeholder: "با ویرگول جدا کن…" })}</Field>
        </div>
        <Field name="notes" label="توضیحات" errors={e}>
          <textarea id="notes" name="notes" rows={3} defaultValue={v.notes ?? ""} placeholder="هر نکته‌ای درباره این قالب…" />
        </Field>
      </fieldset>
      <div className="form-actions">
        <button type="submit" className="btn btn-primary" disabled={pending}>{pending ? "در حال ذخیره…" : submitLabel}</button>
        <Link href={cancelHref} className="btn btn-ghost">انصراف</Link>
      </div>
    </form>
  );
}
