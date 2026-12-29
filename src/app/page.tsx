import Link from "next/link";
import { countTemplates } from "@/modules/cutting-templates/services/templates";
import { faNumber } from "@/shared/format";
import { IconInvoice, IconPlus, IconScissors, IconUsers } from "@/shared/icons";
import { countCustomers } from "@/modules/customers/services/customers";
import { invoiceSummary } from "@/modules/invoices/services/invoices";
export const dynamic = "force-dynamic";
export default async function HomePage() {
  const [{ total, active }, customers, invoices] = await Promise.all([countTemplates(), countCustomers(), invoiceSummary()]);
  return (
    <div className="page">
      <header className="page-head">
        <div>
          <h1>میز کار امروز</h1>
          <p className="page-sub">قالب برش را در چند ثانیه پیدا کن؛ کد، نام مشتری یا ابعاد را جستجو کن.</p>
        </div>
        <Link href="/templates/new" className="btn btn-primary"><IconPlus className="icon" /> قالب تازه</Link>
      </header>
      <section className="stat-strip" aria-label="خلاصه قالب‌ها">
        <div className="stat"><strong>{faNumber(total)}</strong><span>قالب ثبت‌شده</span></div>
        <div className="stat"><strong>{faNumber(active)}</strong><span>قالب فعال</span></div>
        <div className="stat"><strong>{faNumber(customers)}</strong><span>مشتری ثبت‌شده</span></div>
        <div className="stat"><strong>{faNumber(invoices.count)}</strong><span>فاکتور و پیش‌فاکتور</span></div>
        <div className="stat stat-money"><strong>{faNumber(invoices.totalRemaining)} تومان</strong><span>مانده کل حساب‌ها</span></div>
        <Link href="/templates" className="stat stat-link"><IconScissors className="icon" /><span>دیدن همه قالب‌ها</span></Link>
        <Link href="/customers" className="stat stat-link stat-link-alt"><IconUsers className="icon" /><span>دیدن همه مشتری‌ها</span></Link>
        <Link href="/invoices" className="stat stat-link"><IconInvoice className="icon" /><span>دیدن همه فاکتورها</span></Link>
      </section>
      <section className="next-steps">
        <h2>قدم‌های بعدی ساخت</h2>
        <ol>
          <li className="done">قالب‌های برش — در حال استفاده</li>
          <li className="done">مشتری‌ها و اتصال قالب به مشتری — در حال استفاده</li>
          <li className="done">فاکتور و پیش‌فاکتور — در حال استفاده</li>
          <li>سفارش و وضعیت تولید</li>
        </ol>
      </section>
    </div>
  );
}
