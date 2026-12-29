import Link from "next/link";
import { faNumber } from "@/shared/format";
import { IconUsers } from "@/shared/icons";

type CardCustomer = {
  id: string; name: string; brand: string | null; mobile: string | null;
  phone: string | null; isSample: boolean; _count: { templates: number };
};
export function CustomerCard({ customer }: { customer: CardCustomer }) {
  const initial = customer.name.trim().charAt(0) || "؟";
  return (
    <Link href={`/customers/${customer.id}`} className="template-card customer-card">
      <span className="cut-line" aria-hidden="true" />
      <span className="customer-top">
        <span className="customer-avatar" aria-hidden="true">{initial}</span>
        <span className="customer-head">
          <span className="card-name">{customer.name}</span>
          <span className="card-meta">{customer.brand ?? "بدون برند"}</span>
        </span>
        <IconUsers className="icon customer-icon" />
      </span>
      <span className="card-meta">
        {customer.mobile ? <bdi dir="ltr">{customer.mobile}</bdi> : customer.phone ? <bdi dir="ltr">{customer.phone}</bdi> : "شماره تماس ثبت نشده"}
      </span>
      <span className="card-dims">{faNumber(customer._count.templates)} قالب برش</span>
      {customer.isSample && <span className="sample-tag">داده نمونه — قابل حذف</span>}
    </Link>
  );
}
