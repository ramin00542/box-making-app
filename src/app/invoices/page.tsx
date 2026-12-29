import Link from "next/link";
import { invoiceSummary, listInvoices } from "@/modules/invoices/services/invoices";
import { InvoiceCard } from "@/modules/invoices/components/InvoiceCard";
import { InvoiceFilterPanel } from "@/modules/invoices/components/InvoiceFilterPanel";
import { IconInvoice, IconPlus, IconSearch } from "@/shared/icons";
import { faNumber } from "@/shared/format";
export const dynamic = "force-dynamic";
export default async function InvoicesPage({ searchParams }: { searchParams: Promise<{ q?: string; status?: string; type?: string }> }) {
  const { q, status, type } = await searchParams;
  const [invoices, summary] = await Promise.all([listInvoices({ q, status, type }), invoiceSummary()]);
  const hasFilter = Boolean(q || status || type);
  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>فاکتورها</h1>
          <p className="page-sub">{faNumber(invoices.length)} سند{hasFilter ? " با این جستجو و فیلتر" : ""}</p>
        </div>
        <Link href="/invoices/new" className="btn btn-primary"><IconPlus className="icon" /> فاکتور تازه</Link>
      </header>
      <section className="summary-chips" aria-label="خلاصه مانده‌ها">
        <span className="summary-chip summary-chip-main">مانده کل <strong>{faNumber(summary.totalRemaining)} تومان</strong></span>
        <span className="summary-chip">{faNumber(summary.openCount)} سند مانده‌دار</span>
        <span className="summary-chip">{faNumber(summary.count)} سند ثبت‌شده</span>
      </section>
      <div className="toolbar">
        <form method="get" className="search-form" role="search">
          {status && <input type="hidden" name="status" value={status} />}
          {type && <input type="hidden" name="type" value={type} />}
          <label htmlFor="q" className="sr-only">جستجوی فاکتور</label>
          <IconSearch className="icon search-icon" />
          <input id="q" name="q" type="search" defaultValue={q ?? ""} placeholder="جستجوی فاکتور…" autoComplete="off" />
          <button type="submit" className="btn btn-secondary">جستجو</button>
        </form>
        <InvoiceFilterPanel status={status} type={type} q={q} />
      </div>
      {invoices.length === 0 ? (
        <div className="empty-state">
          <IconInvoice className="icon-xl" />
          {hasFilter ? (
            <><h2>سندی با این مشخصات پیدا نشد</h2><p>جستجو را ساده‌تر کن یا فیلترها را بردار.</p>
            <Link href="/invoices" className="btn btn-secondary">دیدن همه فاکتورها</Link></>
          ) : (
            <><h2>هنوز فاکتوری ثبت نشده است</h2><p>اولین فاکتور یا پیش‌فاکتور کارگاه را صادر کن؛ ردیف‌ها می‌توانند از قالب‌های برش پر شوند.</p>
            <Link href="/invoices/new" className="btn btn-primary">صدور اولین فاکتور</Link></>
          )}
        </div>
      ) : (
        <section className="card-grid" aria-label="فهرست فاکتورها">
          {invoices.map((inv) => <InvoiceCard key={inv.id} invoice={inv} />)}
        </section>
      )}
    </div>
  );
}
