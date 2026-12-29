import Link from "next/link";
import { notFound } from "next/navigation";
import { getInvoice } from "@/modules/invoices/services/invoices";
import { deleteInvoiceAction, markPaidAction, recordPaymentAction, setStatusAction } from "@/modules/invoices/actions";
import { invoiceCustomerName } from "@/modules/invoices/components/InvoiceCard";
import { PaymentForm } from "@/modules/invoices/components/PaymentForm";
import { ConfirmButton } from "@/modules/cutting-templates/components/ConfirmButton";
import { invoiceRemaining, invoiceStatusLabel, invoiceTypeLabel } from "@/modules/invoices/types";
import { faDate, faNumber } from "@/shared/format";
import { IconCheck, IconPrint } from "@/shared/icons";
export const dynamic = "force-dynamic";

function Row({ label, value }: { label: string; value: React.ReactNode }) {
  return <div className="detail-row"><dt>{label}</dt><dd>{value ?? "—"}</dd></div>;
}
export default async function InvoiceDetailPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const inv = await getInvoice(id);
  if (!inv) notFound();
  const remaining = invoiceRemaining(inv);
  const canPay = remaining > 0 && inv.status !== "cancelled";
  return (
    <div className="page">
      <p className="crumb"><Link href="/invoices">فاکتورها</Link> / <span dir="ltr">{inv.number}</span></p>
      <header className="page-head">
        <div>
          <h1>{invoiceTypeLabel(inv.type)} <span dir="ltr">{inv.number}</span></h1>
          <p className="page-sub">
            {inv.customer
              ? <Link href={`/customers/${inv.customer.id}`} className="head-link">{invoiceCustomerName(inv)}</Link>
              : invoiceCustomerName(inv)}
            {" · "}{faDate(inv.issuedAt)}
            {inv.dueAt ? ` · سررسید ${faDate(inv.dueAt)}` : ""}
          </p>
        </div>
        <span className={`status-badge status-inv-${inv.status}`}>{invoiceStatusLabel(inv.status)}</span>
      </header>
      {inv.isSample && <p className="sample-banner">این یک سند نمونه برای دیدن و تست برنامه است؛ از پایین صفحه می‌توانی حذفش کنی.</p>}

      <section className="panel">
        <h2>ردیف‌ها</h2>
        <div className="table-wrap">
          <table className="invoice-table">
            <thead><tr><th>شرح</th><th>تعداد</th><th>قیمت واحد</th><th>جمع ردیف</th></tr></thead>
            <tbody>
              {inv.items.map((item) => (
                <tr key={item.id}>
                  <td>
                    {item.description}
                    {item.template && (
                      <>{" "}<Link href={`/templates/${item.template.id}`} className="item-template-link" dir="ltr">{item.template.code}</Link></>
                    )}
                  </td>
                  <td data-label="تعداد">{faNumber(item.quantity)}</td>
                  <td data-label="قیمت واحد">{faNumber(item.unitPrice)} تومان</td>
                  <td data-label="جمع ردیف"><strong>{faNumber(item.lineTotal)} تومان</strong></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <dl className="invoice-totals">
          <div><dt>جمع ردیف‌ها</dt><dd>{faNumber(inv.subtotal)} تومان</dd></div>
          {inv.discount > 0 && <div><dt>تخفیف</dt><dd>− {faNumber(inv.discount)} تومان</dd></div>}
          <div className="invoice-totals-grand"><dt>جمع کل</dt><dd>{faNumber(inv.total)} تومان</dd></div>
          <div><dt>پرداخت‌شده</dt><dd>{faNumber(inv.paidAmount)} تومان</dd></div>
          <div><dt>مانده</dt><dd className={remaining > 0 ? "money-remaining" : "money-paid"}>{faNumber(remaining)} تومان</dd></div>
        </dl>
      </section>

      <section className="detail-grid">
        <div className="panel">
          <h2>مشخصات سند</h2>
          <dl>
            <Row label="نوع سند" value={invoiceTypeLabel(inv.type)} />
            <Row label="وضعیت" value={invoiceStatusLabel(inv.status)} />
            <Row label="تاریخ صدور" value={faDate(inv.issuedAt)} />
            <Row label="سررسید" value={inv.dueAt ? faDate(inv.dueAt) : null} />
            <Row label="مشتری" value={invoiceCustomerName(inv)} />
          </dl>
          {inv.notes && <><h2 className="panel-sub-title">توضیحات</h2><p className="notes">{inv.notes}</p></>}
        </div>
        <div className="panel">
          <h2>پرداخت</h2>
          {inv.status === "cancelled" ? (
            <p className="muted">این سند لغو شده و پرداختی روی آن ثبت نمی‌شود.</p>
          ) : remaining === 0 ? (
            <p className="field-ok"><IconCheck className="icon" /> این سند کامل تسویه شده است.</p>
          ) : (
            <>
              <PaymentForm action={recordPaymentAction.bind(null, inv.id)} remaining={remaining} />
              <div className="detail-actions">
                <ConfirmButton label="تسویه کامل" className="btn btn-secondary"
                  confirmText={`مانده ${faNumber(remaining)} تومان پرداخت‌شده ثبت شود؟`}
                  action={markPaidAction.bind(null, inv.id)} />
              </div>
            </>
          )}
        </div>
      </section>

      <section className="detail-actions">
        <Link href={`/invoices/${inv.id}/print`} className="btn btn-primary"><IconPrint className="icon" /> چاپ / PDF</Link>
        <Link href={`/invoices/${inv.id}/edit`} className="btn btn-secondary">ویرایش سند</Link>
        {inv.status === "draft" && (
          <ConfirmButton label="صدور سند" confirmText="این پیش‌نویس صادر شود؟" action={setStatusAction.bind(null, inv.id, "issued")} />
        )}
        {inv.status !== "cancelled" ? (
          <ConfirmButton label="لغو سند" confirmText="این سند لغو شود؟ بعداً می‌توانی برگردانی‌اش." action={setStatusAction.bind(null, inv.id, "cancelled")} />
        ) : (
          <ConfirmButton label="برگرداندن از لغو" confirmText="لغو این سند برگردانده شود؟" action={setStatusAction.bind(null, inv.id, "issued")} />
        )}
        <ConfirmButton label="حذف سند" className="btn btn-danger"
          confirmText={`${invoiceTypeLabel(inv.type)} ${inv.number} برای همیشه حذف شود؟`}
          action={deleteInvoiceAction.bind(null, inv.id)} />
      </section>
      {canPay && inv.status === "draft" && <p className="muted">نکته: این سند پیش‌نویس است؛ با ثبت پرداخت، صادرشده حساب می‌شود.</p>}
    </div>
  );
}
