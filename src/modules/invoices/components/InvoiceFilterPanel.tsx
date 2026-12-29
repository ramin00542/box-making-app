"use client";
import { useState } from "react";
import { IconFilter } from "@/shared/icons";
import { INVOICE_STATUSES, INVOICE_TYPES, invoiceStatusLabel, invoiceTypeLabel } from "../types";
export function InvoiceFilterPanel({ status, type, q }: { status?: string; type?: string; q?: string }) {
  const [open, setOpen] = useState(false);
  const active = [status ? invoiceStatusLabel(status) : null, type ? invoiceTypeLabel(type) : null].filter(Boolean) as string[];
  return (
    <div className="filter-wrap">
      <button type="button" className="btn btn-ghost filter-toggle" aria-expanded={open} aria-label="فیلترها" onClick={() => setOpen(!open)}>
        <IconFilter className="icon" /> <span className="filter-label">فیلترها</span>
        {active.length > 0 && <span className="filter-active">{active.join("، ")}</span>}
      </button>
      {open && (
        <form method="get" className="filter-panel">
          {q && <input type="hidden" name="q" value={q} />}
          <div className="field">
            <label htmlFor="status">وضعیت</label>
            <select id="status" name="status" defaultValue={status ?? ""}>
              <option value="">همه وضعیت‌ها</option>
              {INVOICE_STATUSES.map((s) => <option key={s.value} value={s.value}>{s.label}</option>)}
            </select>
          </div>
          <div className="field">
            <label htmlFor="type">نوع سند</label>
            <select id="type" name="type" defaultValue={type ?? ""}>
              <option value="">فاکتور و پیش‌فاکتور</option>
              {INVOICE_TYPES.map((t) => <option key={t.value} value={t.value}>{t.label}</option>)}
            </select>
          </div>
          <div className="filter-actions">
            <button type="submit" className="btn btn-primary">اعمال فیلتر</button>
            <a href="/invoices" className="btn btn-ghost">حذف فیلترها</a>
          </div>
        </form>
      )}
    </div>
  );
}
