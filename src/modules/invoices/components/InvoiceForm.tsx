"use client";
import { useActionState, useMemo, useState } from "react";
import Link from "next/link";
import type { InvoiceFormState, InvoiceItemRow } from "../actions";
import { INVOICE_STATUS_CHOICES, INVOICE_TYPES } from "../types";
import { parseMoney } from "../validation";
import { faNumber } from "@/shared/format";
import { IconPlus, IconTrash } from "@/shared/icons";

export interface TemplateOption {
  id: string; code: string; name: string;
  lengthMm: number | null; widthMm: number | null; heightMm: number | null;
}
function templateDescription(t: TemplateOption): string {
  const dims = [t.lengthMm, t.widthMm, t.heightMm];
  const dimsText = dims.every((d) => d !== null) ? ` — ${dims.map((d) => faNumber(d)).join("×")} میلی‌متر` : "";
  return `${t.name} (${t.code})${dimsText}`;
}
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
const emptyRow: InvoiceItemRow = { templateId: "", description: "", quantity: "", unitPrice: "" };

export function InvoiceForm({ action, initial, initialItems, submitLabel, cancelHref, customers = [], templates = [] }: {
  action: (prev: InvoiceFormState, formData: FormData) => Promise<InvoiceFormState>;
  initial: Record<string, string>; initialItems: InvoiceItemRow[];
  submitLabel: string; cancelHref: string;
  customers?: { id: string; name: string; brand: string | null }[];
  templates?: TemplateOption[];
}) {
  const [state, formAction, pending] = useActionState(action, { errors: {}, values: initial, items: initialItems });
  const v = { ...initial, ...state.values };
  const e = state.errors;
  const [rows, setRows] = useState<InvoiceItemRow[]>(initialItems.length ? initialItems : [emptyRow]);
  const [discount, setDiscount] = useState(v.discount ?? "");
  const [paid, setPaid] = useState(v.paidAmount ?? "");

  const totals = useMemo(() => {
    const subtotal = rows.reduce((sum, r) => {
      const q = parseMoney(r.quantity); const p = parseMoney(r.unitPrice);
      return sum + (q && p && q > 0 && p >= 0 ? q * p : 0);
    }, 0);
    const d = parseMoney(discount) ?? 0;
    const total = Math.max(0, subtotal - (d > 0 ? d : 0));
    const paidN = parseMoney(paid) ?? 0;
    return { subtotal, total, remaining: Math.max(0, total - (paidN > 0 ? paidN : 0)) };
  }, [rows, discount, paid]);

  const setRow = (i: number, patch: Partial<InvoiceItemRow>) =>
    setRows((prev) => prev.map((r, idx) => (idx === i ? { ...r, ...patch } : r)));
  const pickTemplate = (i: number, templateId: string) => {
    const t = templates.find((x) => x.id === templateId);
    setRow(i, { templateId, ...(t ? { description: templateDescription(t) } : {}) });
  };
  const inp = (name: string, props: React.InputHTMLAttributes<HTMLInputElement> = {}) => (
    <input id={name} name={name} defaultValue={v[name] ?? ""} aria-invalid={!!e[name]} aria-describedby={e[name] ? `${name}-error` : undefined} {...props} />
  );

  return (
    <form action={formAction} className="template-form" noValidate>
      <fieldset>
        <legend>مشخصات سند</legend>
        <div className="form-grid">
          <Field name="number" label="شماره سند *" errors={e} hint="شماره بعدی خودکار پیشنهاد شده؛ قابل ویرایش است">
            {inp("number", { dir: "ltr", className: "num-input", autoComplete: "off" })}
          </Field>
          <Field name="type" label="نوع سند" errors={e}>
            <select id="type" name="type" defaultValue={v.type ?? "invoice"}>
              {INVOICE_TYPES.map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
            </select>
          </Field>
          <Field name="customerId" label="مشتری ثبت‌شده" errors={e} hint="اگر مشتری در فهرست نیست، اول از بخش مشتری‌ها ثبتش کن">
            <select id="customerId" name="customerId" defaultValue={v.customerId ?? ""}>
              <option value="">بدون مشتری ثبت‌شده</option>
              {customers.map((c) => <option key={c.id} value={c.id}>{c.brand ? `${c.name} · ${c.brand}` : c.name}</option>)}
            </select>
          </Field>
          <Field name="customerName" label="مشتری (متن آزاد)" errors={e} hint="فقط وقتی مشتری ثبت‌شده انتخاب نشده">
            {inp("customerName", { placeholder: "نام مشتری…" })}
          </Field>
          <Field name="issuedAt" label="تاریخ صدور *" errors={e}>{inp("issuedAt", { type: "date" })}</Field>
          <Field name="dueAt" label="تاریخ سررسید" errors={e}>{inp("dueAt", { type: "date" })}</Field>
          <Field name="status" label="وضعیت" errors={e} hint="پرداخت‌شده و مانده‌دار از مبلغ پرداخت خودکار حساب می‌شود">
            <select id="status" name="status" defaultValue={v.status ?? "issued"}>
              {INVOICE_STATUS_CHOICES.map((s) => <option key={s.value} value={s.value}>{s.label}</option>)}
            </select>
          </Field>
        </div>
      </fieldset>

      <fieldset>
        <legend>ردیف‌های کالا / خدمت</legend>
        {e.items && <p className="field-error" role="alert">{e.items}</p>}
        <div className="invoice-rows">
          {rows.map((row, i) => {
            const q = parseMoney(row.quantity); const p = parseMoney(row.unitPrice);
            const line = q && p && q > 0 && p >= 0 ? q * p : 0;
            return (
              <div className="invoice-row" key={i}>
                <div className="field invoice-row-template">
                  <label htmlFor={`itemTemplateId-${i}`}>قالب برش (اختیاری)</label>
                  <select id={`itemTemplateId-${i}`} name="itemTemplateId" value={row.templateId}
                    onChange={(ev) => pickTemplate(i, ev.target.value)}>
                    <option value="">بدون قالب — شرح دستی</option>
                    {templates.map((t) => <option key={t.id} value={t.id}>{t.name} ({t.code})</option>)}
                  </select>
                </div>
                <div className="field invoice-row-desc">
                  <label htmlFor={`itemDescription-${i}`}>شرح *</label>
                  <input id={`itemDescription-${i}`} name="itemDescription" value={row.description}
                    onChange={(ev) => setRow(i, { description: ev.target.value })}
                    placeholder="مثلاً جعبه درب‌دار شیرینی…" aria-invalid={!!e[`item-${i}`]} />
                </div>
                <div className="field">
                  <label htmlFor={`itemQuantity-${i}`}>تعداد *</label>
                  <input id={`itemQuantity-${i}`} name="itemQuantity" value={row.quantity} inputMode="numeric" dir="ltr" className="num-input"
                    onChange={(ev) => setRow(i, { quantity: ev.target.value })} placeholder="1000" />
                </div>
                <div className="field">
                  <label htmlFor={`itemUnitPrice-${i}`}>قیمت واحد (تومان) *</label>
                  <input id={`itemUnitPrice-${i}`} name="itemUnitPrice" value={row.unitPrice} inputMode="numeric" dir="ltr" className="num-input"
                    onChange={(ev) => setRow(i, { unitPrice: ev.target.value })} placeholder="8500" />
                </div>
                <div className="invoice-row-line" aria-label={`جمع ردیف ${i + 1}`}>
                  <span>جمع ردیف</span><strong>{faNumber(line)} تومان</strong>
                </div>
                <button type="button" className="btn btn-text-danger invoice-row-remove"
                  aria-label={`حذف ردیف ${i + 1}`} disabled={rows.length === 1}
                  onClick={() => setRows((prev) => prev.filter((_, idx) => idx !== i))}>
                  <IconTrash className="icon" /> حذف ردیف
                </button>
                {e[`item-${i}`] && <p className="field-error invoice-row-error" role="alert">{e[`item-${i}`]}</p>}
              </div>
            );
          })}
        </div>
        <button type="button" className="btn btn-secondary" onClick={() => setRows((prev) => [...prev, emptyRow])}>
          <IconPlus className="icon" /> افزودن ردیف
        </button>
      </fieldset>

      <fieldset>
        <legend>مبلغ‌ها (تومان)</legend>
        <div className="form-grid">
          <Field name="discount" label="تخفیف" errors={e} hint="رقم فارسی و جداکننده هم قبول است">
            <input id="discount" name="discount" value={discount} inputMode="numeric" dir="ltr" className="num-input"
              onChange={(ev) => setDiscount(ev.target.value)} placeholder="0" aria-invalid={!!e.discount} />
          </Field>
          <Field name="paidAmount" label="پرداخت‌شده تا حالا" errors={e}>
            <input id="paidAmount" name="paidAmount" value={paid} inputMode="numeric" dir="ltr" className="num-input"
              onChange={(ev) => setPaid(ev.target.value)} placeholder="0" aria-invalid={!!e.paidAmount} />
          </Field>
        </div>
        <dl className="invoice-totals" aria-live="polite">
          <div><dt>جمع ردیف‌ها</dt><dd>{faNumber(totals.subtotal)} تومان</dd></div>
          <div className="invoice-totals-grand"><dt>جمع کل</dt><dd>{faNumber(totals.total)} تومان</dd></div>
          <div><dt>مانده</dt><dd>{faNumber(totals.remaining)} تومان</dd></div>
        </dl>
        <Field name="notes" label="توضیحات" errors={e}>
          <textarea id="notes" name="notes" rows={3} defaultValue={v.notes ?? ""} placeholder="شرایط پرداخت، تحویل و هر نکته‌ای…" />
        </Field>
      </fieldset>

      <div className="form-actions">
        <button type="submit" className="btn btn-primary" disabled={pending}>{pending ? "در حال ذخیره…" : submitLabel}</button>
        <Link href={cancelHref} className="btn btn-ghost">انصراف</Link>
      </div>
    </form>
  );
}
