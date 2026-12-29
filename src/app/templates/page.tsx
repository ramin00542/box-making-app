import Link from "next/link";
import { listTemplates } from "@/modules/cutting-templates/services/templates";
import { TemplateCard } from "@/modules/cutting-templates/components/TemplateCard";
import { FilterPanel } from "@/modules/cutting-templates/components/FilterPanel";
import { IconPlus, IconSearch, IconScissors } from "@/shared/icons";
import { faNumber } from "@/shared/format";
export const dynamic = "force-dynamic";
export default async function TemplatesPage({ searchParams }: { searchParams: Promise<{ q?: string; status?: string; boxType?: string }> }) {
  const { q, status, boxType } = await searchParams;
  const templates = await listTemplates({ q, status, boxType });
  const hasFilter = Boolean(q || status || boxType);
  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>قالب‌های برش</h1>
          <p className="page-sub">{faNumber(templates.length)} قالب{hasFilter ? " با این جستجو و فیلتر" : ""}</p>
        </div>
        <Link href="/templates/new" className="btn btn-primary"><IconPlus className="icon" /> قالب تازه</Link>
      </header>
      <div className="toolbar">
        <form method="get" className="search-form" role="search">
          {status && <input type="hidden" name="status" value={status} />}
          {boxType && <input type="hidden" name="boxType" value={boxType} />}
          <label htmlFor="q" className="sr-only">جستجوی قالب</label>
          <IconSearch className="icon search-icon" />
          <input id="q" name="q" type="search" defaultValue={q ?? ""} placeholder="نام، کد، مشتری یا ابعاد…" autoComplete="off" />
          <button type="submit" className="btn btn-secondary">جستجو</button>
        </form>
        <FilterPanel status={status} boxType={boxType} q={q} />
      </div>
      {templates.length === 0 ? (
        <div className="empty-state">
          <IconScissors className="icon-xl" />
          {hasFilter ? (
            <><h2>قالبی با این مشخصات پیدا نشد</h2><p>جستجو را ساده‌تر کن یا فیلترها را بردار.</p>
            <Link href="/templates" className="btn btn-secondary">دیدن همه قالب‌ها</Link></>
          ) : (
            <><h2>هنوز قالبی ثبت نشده است</h2><p>اولین قالب برش کارگاه را ثبت کن تا همیشه در دسترس باشد.</p>
            <Link href="/templates/new" className="btn btn-primary">ثبت اولین قالب</Link></>
          )}
        </div>
      ) : (
        <section className="card-grid" aria-label="فهرست قالب‌ها">
          {templates.map((t) => <TemplateCard key={t.id} template={t} />)}
        </section>
      )}
    </div>
  );
}
