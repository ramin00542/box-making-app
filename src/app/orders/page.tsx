import Link from "next/link";
export default function Page() {
  return (
    <div className="page">
      <header className="page-head"><div><h1>سفارش‌ها</h1>
      <p className="page-sub">این بخش در قدم ۴ ساخته می‌شود؛ ماژولش از همین حالا جدا نگه داشته شده تا بدون دست‌کاری قالب‌های برش اضافه شود.</p></div></header>
      <div className="empty-state"><p>فعلاً کاری اینجا نیست.</p><Link href="/templates" className="btn btn-secondary">رفتن به قالب‌های برش</Link></div>
    </div>
  );
}
