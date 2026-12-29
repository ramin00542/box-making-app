import Link from "next/link";
import { notFound } from "next/navigation";
import { getInvoice } from "@/modules/invoices/services/invoices";
import { invoiceCustomerName } from "@/modules/invoices/components/InvoiceCard";
import { PrintButton } from "@/modules/invoices/components/PrintButton";
import { invoiceRemaining, invoiceStatusLabel, invoiceTypeLabel } from "@/modules/invoices/types";
import { faDate, faNumber } from "@/shared/format";
export const dynamic = "force-dynamic";

export default async function InvoicePrintPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const inv = await getInvoice(id);
  if (!inv) notFound();
  const remaining = invoiceRemaining(inv);
  return (
    <div className="page print-page">
      <div className="print-toolbar no-print">
        <PrintButton />
        <Link href={`/invoices/${inv.id}`} className="btn btn-ghost">برگشت به سند</Link>
        <p className="muted">برای PDF، در پنجره چاپ «ذخیره به‌صورت PDF» را انتخاب کن.</p>
      </div>
      <article className="invoice-sheet" aria-label={`${invoiceTypeLabel(inv.type)} ${inv.number}`}>
        <header className="invoice-sheet-head">
          <div>
            <p className="invoice-sheet-brand">کارگاه جعبه‌سازی</p>
            <p className="muted">نام، نشانی و شماره تماس کارگاه — در تنظیمات کامل می‌شود</p>
          </div>
          <div className="invoice-sheet-meta">
            <h1>{invoiceTypeLabel(inv.type)}</h1>
            <p>شماره: <bdi dir="ltr">{inv.number}</bdi></p>
            <p>تاریخ صدور: {faDate(inv.issuedAt)}</p>
            {inv.dueAt && <p>سررسید: {faDate(inv.dueAt)}</p>}
            <p>وضعیت: {invoiceStatusLabel(inv.status)}</p>
          </div>
        </header>
        <section className="invoice-sheet-customer">
          <h2>مشتری</h2>
          <p><strong>{invoiceCustomerName(inv)}</strong>
            {inv.customer?.name && inv.customer.brand ? ` · ${inv.customer.name}` : ""}</p>
          {inv.customer?.mobile && <p>موبایل: <bdi dir="ltr">{inv.customer.mobile}</bdi></p>}
          {inv.customer?.phone && <p>تلفن: <bdi dir="ltr">{inv.customer.phone}</bdi></p>}
          {inv.customer?.address && <p>نشانی: {inv.customer.address}</p>}
        </section>
        <table className="invoice-table invoice-sheet-table">
          <thead><tr><th>ردیف</th><th>شرح</th><th>تعداد</th><th>قیمت واحد (تومان)</th><th>جمع (تومان)</th></tr></thead>
          <tbody>
            {inv.items.map((item, i) => (
              <tr key={item.id}>
                <td>{faNumber(i + 1)}</td>
                <td>{item.description}</td>
                <td>{faNumber(item.quantity)}</td>
                <td>{faNumber(item.unitPrice)}</td>
                <td>{faNumber(item.lineTotal)}</td>
              </tr>
            ))}
          </tbody>
        </table>
        <dl className="invoice-totals invoice-sheet-totals">
          <div><dt>جمع ردیف‌ها</dt><dd>{faNumber(inv.subtotal)} تومان</dd></div>
          {inv.discount > 0 && <div><dt>تخفیف</dt><dd>− {faNumber(inv.discount)} تومان</dd></div>}
          <div className="invoice-totals-grand"><dt>جمع کل</dt><dd>{faNumber(inv.total)} تومان</dd></div>
          <div><dt>پرداخت‌شده</dt><dd>{faNumber(inv.paidAmount)} تومان</dd></div>
          <div><dt>مانده</dt><dd>{faNumber(remaining)} تومان</dd></div>
        </dl>
        {inv.notes && <section className="invoice-sheet-notes"><h2>توضیحات</h2><p className="notes">{inv.notes}</p></section>}
        <footer className="invoice-sheet-sign">
          <span>امضای فروشنده</span>
          <span>امضای خریدار</span>
        </footer>
      </article>
    </div>
  );
}
