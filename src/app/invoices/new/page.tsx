import { InvoiceForm } from "@/modules/invoices/components/InvoiceForm";
import { createInvoiceAction } from "@/modules/invoices/actions";
import { suggestNextInvoiceNumber } from "@/modules/invoices/services/invoices";
import { listCustomerOptions } from "@/modules/customers/services/customers";
import { listTemplateOptions } from "@/modules/cutting-templates/services/templates";
export const dynamic = "force-dynamic";
export default async function NewInvoicePage({ searchParams }: { searchParams: Promise<{ customerId?: string }> }) {
  const { customerId } = await searchParams;
  const [number, customers, templates] = await Promise.all([
    suggestNextInvoiceNumber(), listCustomerOptions(), listTemplateOptions(),
  ]);
  const today = new Date().toISOString().slice(0, 10);
  return (
    <div className="page page-narrow">
      <header className="page-head"><div><h1>صدور فاکتور تازه</h1>
      <p className="page-sub">ردیف‌ها را از قالب‌های برش انتخاب کن یا دستی بنویس؛ جمع‌ها خودکار حساب می‌شوند.</p></div></header>
      <InvoiceForm action={createInvoiceAction}
        initial={{ number, type: "invoice", status: "issued", issuedAt: today, customerId: customerId ?? "" }}
        initialItems={[{ templateId: "", description: "", quantity: "", unitPrice: "" }]}
        submitLabel="ثبت فاکتور" cancelHref="/invoices" customers={customers} templates={templates} />
    </div>
  );
}
