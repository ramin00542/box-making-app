import Link from "next/link";
import { listCustomers } from "@/modules/customers/services/customers";
import { CustomerCard } from "@/modules/customers/components/CustomerCard";
import { IconPlus, IconSearch, IconUsers } from "@/shared/icons";
import { faNumber } from "@/shared/format";
export const dynamic = "force-dynamic";
export default async function CustomersPage({ searchParams }: { searchParams: Promise<{ q?: string }> }) {
  const { q } = await searchParams;
  const customers = await listCustomers(q);
  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>مشتری‌ها</h1>
          <p className="page-sub">{faNumber(customers.length)} مشتری{q ? " با این جستجو" : ""}</p>
        </div>
        <Link href="/customers/new" className="btn btn-primary"><IconPlus className="icon" /> مشتری تازه</Link>
      </header>
      <div className="toolbar">
        <form method="get" className="search-form" role="search">
          <label htmlFor="q" className="sr-only">جستجوی مشتری</label>
          <IconSearch className="icon search-icon" />
          <input id="q" name="q" type="search" defaultValue={q ?? ""} placeholder="جستجوی مشتری…" autoComplete="off" />
          <button type="submit" className="btn btn-secondary">جستجو</button>
        </form>
      </div>
      {customers.length === 0 ? (
        <div className="empty-state">
          <IconUsers className="icon-xl" />
          {q ? (
            <><h2>مشتری‌ای با این مشخصات پیدا نشد</h2><p>نام، برند یا شماره را ساده‌تر جستجو کن.</p>
            <Link href="/customers" className="btn btn-secondary">دیدن همه مشتری‌ها</Link></>
          ) : (
            <><h2>هنوز مشتری‌ای ثبت نشده است</h2><p>اولین مشتری کارگاه را ثبت کن تا قالب‌هایش به او وصل شوند.</p>
            <Link href="/customers/new" className="btn btn-primary">ثبت اولین مشتری</Link></>
          )}
        </div>
      ) : (
        <section className="card-grid" aria-label="فهرست مشتری‌ها">
          {customers.map((c) => <CustomerCard key={c.id} customer={c} />)}
        </section>
      )}
    </div>
  );
}
