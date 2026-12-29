import Link from "next/link";
import { notFound } from "next/navigation";
import { getTemplate } from "@/modules/cutting-templates/services/templates";
import { statusLabel } from "@/modules/cutting-templates/types";
import { dims } from "@/modules/cutting-templates/components/TemplateCard";
import { archiveTemplateAction, deleteFileAction, deleteTemplateAction } from "@/modules/cutting-templates/actions";
import { ConfirmButton } from "@/modules/cutting-templates/components/ConfirmButton";
import { UploadForm } from "@/modules/cutting-templates/components/UploadForm";
import { faDate, faFileSize, faNumber } from "@/shared/format";
import { IconFile } from "@/shared/icons";
export const dynamic = "force-dynamic";

function Row({ label, value }: { label: string; value: React.ReactNode }) {
  return <div className="detail-row"><dt>{label}</dt><dd>{value ?? "—"}</dd></div>;
}
export default async function TemplateDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const t = await getTemplate(id);
  if (!t) notFound();
  const photos = t.files.filter((f) => f.kind === "photo");
  const drawings = t.files.filter((f) => f.kind === "drawing");
  return (
    <div className="page">
      <p className="crumb"><Link href="/templates">قالب‌های برش</Link> / <span dir="ltr">{t.code}</span></p>
      <header className="page-head">
        <div>
          <h1>{t.name}</h1>
          <p className="page-sub"><span className="card-code" dir="ltr">{t.code}</span> · {t.customer ? <Link href={`/customers/${t.customer.id}`} className="head-link">{t.customer.brand ?? t.customer.name}</Link> : (t.customerName ?? "بدون مشتری")} · {t.boxType}</p>
        </div>
        <span className={`status-badge status-${t.status}`}>{statusLabel(t.status)}</span>
      </header>
      {t.isSample && <p className="sample-banner">این یک داده نمونه برای دیدن و تست برنامه است؛ از پایین صفحه می‌توانی حذفش کنی.</p>}

      {photos.length > 0 && (
        <section className="photo-strip" aria-label="عکس‌های قالب">
          {photos.map((f) => (
            <figure key={f.id}>
              {/* eslint-disable-next-line @next/next/no-img-element */}
              <img src={`/api/files/${f.id}`} alt={`عکس ${t.name}`} width={640} height={420} />
              <figcaption>{f.originalName}
                <ConfirmButton label="حذف عکس" className="btn btn-text-danger" confirmText="این عکس حذف شود؟" action={deleteFileAction.bind(null, t.id, f.id)} />
              </figcaption>
            </figure>
          ))}
        </section>
      )}

      <section className="detail-grid">
        <div className="panel">
          <h2>ابعاد و برش</h2>
          <dl>
            <Row label="ابعاد جعبه" value={<bdi dir="ltr">{dims(t)}</bdi>} />
            <Row label="ابعاد ورق" value={t.sheetWidthMm || t.sheetHeightMm ? <bdi dir="ltr">{`${faNumber(t.sheetWidthMm)} × ${faNumber(t.sheetHeightMm)} میلی‌متر`}</bdi> : null} />
            <Row label="تعداد در هر ورق" value={t.perSheet !== null ? faNumber(t.perSheet) : null} />
            <Row label="جنس" value={t.material} />
            <Row label="ضخامت" value={t.thicknessMm !== null ? `${faNumber(t.thicknessMm)} میلی‌متر` : null} />
            <Row label="چاپ و روکش" value={t.printCoating} />
          </dl>
        </div>
        <div className="panel">
          <h2>نگهداری و سابقه</h2>
          <dl>
            <Row label="محل نگهداری" value={t.storageLocation} />
            <Row label="تاریخ ساخت" value={t.madeAt ? faDate(t.madeAt) : null} />
            <Row label="سازنده" value={t.maker} />
            <Row label="هزینه ساخت" value={t.madeCost !== null ? `${faNumber(t.madeCost)} تومان` : null} />
            <Row label="تعداد استفاده" value={faNumber(t.usageCount)} />
            <Row label="آخرین استفاده" value={t.lastUsedAt ? faDate(t.lastUsedAt) : null} />
            <Row label="برچسب‌ها" value={t.tags} />
          </dl>
        </div>
      </section>
      {t.notes && <section className="panel"><h2>توضیحات</h2><p className="notes">{t.notes}</p></section>}

      <section className="panel">
        <h2>فایل نقشه</h2>
        {drawings.length === 0 ? <p className="muted">هنوز فایل نقشه‌ای برای این قالب نیست.</p> : (
          <ul className="file-list">
            {drawings.map((f) => (
              <li key={f.id}>
                <IconFile className="icon" />
                <a href={`/api/files/${f.id}`} download={f.originalName}>{f.originalName}</a>
                <span className="muted">{faFileSize(f.sizeBytes)}</span>
                <ConfirmButton label="حذف" className="btn btn-text-danger" confirmText="این فایل حذف شود؟" action={deleteFileAction.bind(null, t.id, f.id)} />
              </li>
            ))}
          </ul>
        )}
        <div className="upload-grid">
          <UploadForm templateId={t.id} kind="photo" label="افزودن عکس قالب یا جعبه (JPG، PNG، WebP — تا ۱۰ مگابایت)" accept=".jpg,.jpeg,.png,.webp,image/jpeg,image/png,image/webp" />
          <UploadForm templateId={t.id} kind="drawing" label="افزودن فایل نقشه (PDF، DXF، AI — تا ۱۰ مگابایت)" accept=".pdf,.dxf,.ai,.eps,.dwg,.svg" />
        </div>
      </section>

      <section className="detail-actions">
        <Link href={`/templates/${t.id}/edit`} className="btn btn-primary">ویرایش قالب</Link>
        {t.status !== "archived" && (
          <ConfirmButton label="بایگانی" confirmText="این قالب بایگانی شود؟ بعداً از ویرایش می‌توانی فعالش کنی." action={archiveTemplateAction.bind(null, t.id)} />
        )}
        <ConfirmButton label="حذف قالب" className="btn btn-danger" confirmText={`قالب «${t.name}» و فایل‌هایش برای همیشه حذف شود؟`} action={deleteTemplateAction.bind(null, t.id)} />
      </section>
    </div>
  );
}
