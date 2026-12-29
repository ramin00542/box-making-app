import Link from "next/link";
import { faDate, faNumber } from "@/shared/format";
import { invoiceRemaining, invoiceStatusLabel, invoiceTypeLabel } from "../types";

type CardInvoice = {
  id: string; number: string; type: string; status: string;
  issuedAt: Date; dueAt: Date | null; customerName: string | null;
  customer?: { id: string; name: string; brand: string | null } | null;
  total: number; paidAmount: number; isSample: boolean;
  _count: { items: number };
};
export function invoiceCustomerName(inv: {
  customerName: string | null;
  customer?: { name: string; brand: string | null } | null;
}): string {
  if (inv.customer) return inv.customer.brand ?? inv.customer.name;
  return inv.customerName ?? "بدون مشتری";
}
export function InvoiceCard({ invoice }: { invoice: CardInvoice }) {
  const remaining = invoiceRemaining(invoice);
  const overdue = invoice.dueAt !== null && remaining > 0 &&
    (invoice.status === "issued" || invoice.status === "partial") &&
    invoice.dueAt.getTime() < Date.now();
  return (
    <Link href={`/invoices/${invoice.id}`} className="template-card invoice-card">
      <span className="cut-line" aria-hidden="true" />
      <span className="card-top">
        <span className="card-code" dir="ltr">{invoice.number}</span>
        <span className={`status-badge status-inv-${invoice.status}`}>{invoiceStatusLabel(invoice.status)}</span>
      </span>
      <span className="card-name">{invoiceTypeLabel(invoice.type)} · {invoiceCustomerName(invoice)}</span>
      <span className="card-meta">
        {faDate(invoice.issuedAt)} · {faNumber(invoice._count.items)} ردیف
        {invoice.dueAt ? ` · سررسید ${faDate(invoice.dueAt)}` : ""}
      </span>
      <span className="invoice-card-money">
        <span>جمع کل <strong>{faNumber(invoice.total)} تومان</strong></span>
        {remaining > 0 && invoice.status !== "cancelled" && invoice.status !== "draft" ? (
          <span className={overdue ? "money-overdue" : "money-remaining"}>
            مانده {faNumber(remaining)} تومان{overdue ? " · سررسید گذشته" : ""}
          </span>
        ) : invoice.status === "paid" ? (
          <span className="money-paid">تسویه‌شده</span>
        ) : null}
      </span>
      {invoice.isSample && <span className="sample-tag">داده نمونه — قابل حذف</span>}
    </Link>
  );
}
