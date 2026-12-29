import Link from "next/link";
import { faNumber } from "@/shared/format";
import { statusLabel } from "../types";

type CardTemplate = {
  id: string; code: string; name: string; customerName: string | null; boxType: string; status: string;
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
          <svg viewBox="0 0 120 68" className="die-sketch"><rect x="18" y="14" width="84" height="40" rx="3"/><path d="M18 28h84M38 14v40M82 14v40" strokeDasharray="4 4"/></svg>
        </span>
      )}
      <span className="card-name">{template.name}</span>
      <span className="card-meta">{template.customerName ?? "بدون مشتری"} · {template.boxType}</span>
      <span className="card-dims"><bdi dir="ltr">{dims(template)}</bdi></span>
      <span className="card-meta">محل نگهداری: {template.storageLocation ?? "ثبت نشده"}</span>
      {template.isSample && <span className="sample-tag">داده نمونه — قابل حذف</span>}
    </Link>
  );
}
