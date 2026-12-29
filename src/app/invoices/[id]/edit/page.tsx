import { notFound } from "next/navigation";
import { getInvoice } from "@/modules/invoices/services/invoices";
import { InvoiceForm } from "@/modules/invoices/components/InvoiceForm";
import { updateInvoiceAction } from "@/modules/invoices/actions";
import { listCustomerOptions } from "@/modules/customers/services/customers";
import { listTemplateOptions } from "@/modules/cutting-templates/services/templates";
export const dynamic = "force-dynamic";
const s = (v: string | null) => v ?? "";
const iso = (d: Date | null) => (d ? d.toISOString().slice(0, 10) : "");
export default async function EditInvoicePage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const [inv, customers, templates] = await Promise.all([getInvoice(id), listCustomerOptions(), listTemplateOptions()]);
  if (!inv) notFound();
  const initial = {
    number: inv.number, type: inv.type,
    status: inv.status === "paid" || inv.status === "partial" ? "issued" : inv.status,
    issuedAt: iso(inv.issuedAt), dueAt: iso(inv.dueAt),
    customerId: s(inv.customerId), customerName: s(inv.customerName),
    discount: String(inv.discount), paidAmount: String(inv.paidAmount), notes: s(inv.notes),
  };
  const initialItems = inv.items.map((i) => ({
    templateId: s(i.templateId), description: i.description,
    quantity: String(i.quantity), unitPrice: String(i.unitPrice),
  }));
  return (
    <div className="page page-narrow">
      <header className="page-head"><div><h1>ویرایش سند</h1><p className="page-sub"><span dir="ltr">{inv.number}</span></p></div></header>
      <InvoiceForm action={updateInvoiceAction.bind(null, inv.id)} initial={initial} initialItems={initialItems}
        submitLabel="ذخیره تغییرات" cancelHref={`/invoices/${inv.id}`} customers={customers} templates={templates} />
    </div>
  );
}
