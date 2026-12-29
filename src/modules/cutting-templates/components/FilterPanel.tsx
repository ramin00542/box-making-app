"use client";
import { useState } from "react";
import { IconFilter } from "@/shared/icons";
import { BOX_TYPES, TEMPLATE_STATUSES, statusLabel } from "../types";
export function FilterPanel({ status, boxType, q }: { status?: string; boxType?: string; q?: string }) {
  const [open, setOpen] = useState(false);
  const active = [status ? statusLabel(status) : null, boxType || null].filter(Boolean) as string[];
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
              {TEMPLATE_STATUSES.map((s) => <option key={s.value} value={s.value}>{s.label}</option>)}
            </select>
          </div>
          <div className="field">
            <label htmlFor="boxType">نوع جعبه</label>
            <select id="boxType" name="boxType" defaultValue={boxType ?? ""}>
              <option value="">همه نوع‌ها</option>
              {BOX_TYPES.map((t) => <option key={t} value={t}>{t}</option>)}
            </select>
          </div>
          <div className="filter-actions">
            <button type="submit" className="btn btn-primary">اعمال فیلتر</button>
            <a href="/templates" className="btn btn-ghost">حذف فیلترها</a>
          </div>
        </form>
      )}
    </div>
  );
}
