import Link from "next/link";
export default function NotFound() {
  return <div className="page"><div className="empty-state"><h1>این صفحه پیدا نشد</h1><Link href="/templates" className="btn btn-primary">رفتن به قالب‌های برش</Link></div></div>;
}
