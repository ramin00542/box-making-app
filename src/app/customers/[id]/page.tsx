import Link from "next/link";
import { notFound } from "next/navigation";
import { getCustomer } from "@/modules/customers/services/customers";
import { deleteCustomerAction } from "@/modules/customers/actions";
import { TemplateCard } from "@/modules/cutting-templates/components/TemplateCard";
import { ConfirmButton } from "@/modules/cutting-templates/components/ConfirmButton";
import { faDate, faNumber } from "@/shared/format";
import { IconScissors } from "@/shared/icons";
export const dynamic = "force-dynamic";

function Row({ label, value }: { label: string; value: React.ReactNode }) {
  return <div className="detail-row"><dt>{label}</dt><dd>{value ?? "—"}</dd></div>;
}
export default async function CustomerDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const c = await getCustomer(id);
  if (!c) notFound();
  return (
    <div className="page">
      <p className="crumb"><Link href="/customers">مشتری‌ها</Link> / {c.name}</p>
      <header className="page-head">
        <div>
          <h1>{c.name}</h1>
          <p className="page-sub">{c.brand ?? "بدون برند"} · {faNumber(c.templates.length)} قالب برش</p>
        </div>
        <Link href={`/customers/${c.id}/edit`} className="btn btn-primary">ویرایش مشتری</Link>
      </header>
      {c.isSample && <p className="sample-banner">این یک مشتری نمونه برای دیدن و تست برنامه است؛ از پایین صفحه می‌توانی حذفش کنی. قالب‌هایش حذف نمی‌شوند.</p>}

      <section className="detail-grid">
        <div className="panel">
          <h2>اطلاعات تماس</h2>
          <dl>
            <Row label="موبایل" value={c.mobile ? <a href={`tel:${c.mobile}`} dir="ltr">{c.mobile}</a> : null} />
            <Row label="تلفن ثابت" value={c.phone ? <a href={`tel:${c.phone}`} dir="ltr">{c.phone}</a> : null} />
            <Row label="نشانی" value={c.address} />
          </dl>
        </div>
        <div className="panel">
          <h2>سابقه</h2>
          <dl>
            <Row label="نام برند" value={c.brand} />
            <Row label="تعداد قالب" value={faNumber(c.templates.length)} />
            <Row label="ثبت در برنامه" value={faDate(c.createdAt)} />
          </dl>
        </div>
      </section>
      {c.notes && <section className="panel"><h2>توضیحات</h2><p className="notes">{c.notes}</p></section>}

      <section aria-label="قالب‌های این مشتری">
        <h2 className="section-title">قالب‌های این مشتری</h2>
        {c.templates.length === 0 ? (
          <div className="empty-state">
            <IconScissors className="icon-xl" />
            <h2>هنوز قالبی به این مشتری وصل نیست</h2>
            <p>در فرم ثبت یا ویرایش قالب، این مشتری را انتخاب کن تا اینجا دیده شود.</p>
            <Link href="/templates/new" className="btn btn-primary">ثبت قالب تازه</Link>
          </div>
        ) : (
          <div className="card-grid">
            {c.templates.map((t) => <TemplateCard key={t.id} template={t} />)}
          </div>
        )}
      </section>

      <section className="detail-actions">
        <ConfirmButton label="حذف مشتری" className="btn btn-danger"
          confirmText={`مشتری «${c.name}» حذف شود؟ قالب‌هایش حذف نمی‌شوند و فقط اتصالشان جدا می‌شود.`}
          action={deleteCustomerAction.bind(null, c.id)} />
      </section>
    </div>
  );
}
