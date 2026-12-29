import { CustomerForm } from "@/modules/customers/components/CustomerForm";
import { createCustomerAction } from "@/modules/customers/actions";
export default function NewCustomerPage() {
  return (
    <div className="page page-narrow">
      <header className="page-head"><div><h1>ثبت مشتری تازه</h1>
      <p className="page-sub">فقط نام لازم است؛ شماره و نشانی را هر وقت داشتی کامل کن.</p></div></header>
      <CustomerForm action={createCustomerAction} initial={{}} submitLabel="ذخیره مشتری" cancelHref="/customers" />
    </div>
  );
}
