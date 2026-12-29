import { notFound } from "next/navigation";
import { getCustomer } from "@/modules/customers/services/customers";
import { CustomerForm } from "@/modules/customers/components/CustomerForm";
import { updateCustomerAction } from "@/modules/customers/actions";
export const dynamic = "force-dynamic";
const s = (v: string | null) => v ?? "";
export default async function EditCustomerPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const c = await getCustomer(id);
  if (!c) notFound();
  const initial = { name: c.name, brand: s(c.brand), mobile: s(c.mobile), phone: s(c.phone), address: s(c.address), notes: s(c.notes) };
  return (
    <div className="page page-narrow">
      <header className="page-head"><div><h1>ویرایش مشتری</h1><p className="page-sub">{c.name}</p></div></header>
      <CustomerForm action={updateCustomerAction.bind(null, c.id)} initial={initial} submitLabel="ذخیره تغییرات" cancelHref={`/customers/${c.id}`} />
    </div>
  );
}
