import Link from "next/link";
import { faNumber } from "@/shared/format";
import { statusLabel } from "../types";

type CardTemplate = {
  id: string; code: string; name: string; customerName: string | null; boxType: string; status: string;
  customer?: { id: string; name: string; brand: string | null } | null;
  lengthMm: number | null; widthMm: number | null; heightMm: number | null;
  storageLocation: string | null; isSample: boolean;
  files: { id: string }[];
};
export function dims(t: { lengthMm: number | null; widthMm: number | null; heightMm: number | null }): string {
  const parts = [t.lengthMm, t.widthMm, t.heightMm];
  if (parts.every((p) => p === null)) return "ابعاد ثبت نشده";
  return parts.map((p) => (p === null ? "—" : faNumber(p))).join(" × ") + " میلی‌متر";
}
export function TemplateCard({ template }: { template: CardTemplate }) {
  const photo = template.files[0];
  return (
    <Link href={`/templates/${template.id}`} className="template-card">
      <span className="cut-line" aria-hidden="true" />
      <span className="card-top">
        <span className="card-code" dir="ltr">{template.code}</span>
        <span className={`status-badge status-${template.status}`}>{statusLabel(template.status)}</span>
      </span>
      {photo ? (
        // eslint-disable-next-line @next/next/no-img-element
        <img className="card-photo" src={`/api/files/${photo.id}`} alt={`عکس ${template.name}`} width={640} height={360} loading="lazy" />
      ) : (
        <span className="card-photo card-photo-empty" aria-hidden="true">
          <svg viewBox="0 0 140 84" className="die-sketch">
            <path d="M34 26 Q34 18 42 18 L98 18 Q106 18 106 26 L106 58 Q106 66 98 66 L42 66 Q34 66 34 58 Z" />
            <path d="M34 34 Q70 26 106 34 M52 18 Q50 42 52 66 M88 18 Q90 42 88 66" strokeDasharray="4 4" />
            <path d="M20 74 H120 M20 70 v8 M120 70 v8" opacity=".55" />
            <circle cx="70" cy="42" r="3" />
          </svg>
        </span>
      )}
      <span className="card-name">{template.name}</span>
      <span className="card-meta">{template.customer ? (template.customer.brand ?? template.customer.name) : (template.customerName ?? "بدون مشتری")} · {template.boxType}</span>
      <span className="card-dims"><bdi dir="ltr">{dims(template)}</bdi></span>
      <span className="card-meta">محل نگهداری: {template.storageLocation ?? "ثبت نشده"}</span>
      {template.isSample && <span className="sample-tag">داده نمونه — قابل حذف</span>}
    </Link>
  );
}
