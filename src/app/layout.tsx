import type { Metadata, Viewport } from "next";
import { Vazirmatn } from "next/font/google";
import Link from "next/link";
import { IconBox, IconInvoice, IconOrder, IconScissors, IconSettings, IconUsers } from "@/shared/icons";
import "./globals.css";

const vazir = Vazirmatn({ subsets: ["arabic"], variable: "--font-vazir", display: "swap" });
export const metadata: Metadata = { title: "کارگاه جعبه‌سازی", description: "مدیریت قالب‌های برش، مشتری، فاکتور و تولید" };
export const viewport: Viewport = { width: "device-width", initialScale: 1, themeColor: "#2b2620" };

const NAV = [
  { href: "/templates", label: "قالب‌های برش", Icon: IconScissors },
  { href: "/customers", label: "مشتری‌ها", Icon: IconUsers },
  { href: "/invoices", label: "فاکتور", Icon: IconInvoice },
  { href: "/orders", label: "سفارش‌ها", Icon: IconOrder },
  { href: "/settings", label: "تنظیمات", Icon: IconSettings },
];

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="fa" dir="rtl" className={vazir.variable}>
      <body>
        <a className="skip-link" href="#main">رفتن به محتوای اصلی</a>
        <div className="shell">
          <aside className="sidebar">
            <Link href="/" className="brand">
              <span className="brand-mark"><IconBox className="icon-lg" /></span>
              <span className="brand-text">کارگاه جعبه‌سازی<small>میز برش و قالب‌ها</small></span>
            </Link>
            <nav aria-label="ناوبری اصلی" className="side-nav">
              {NAV.map(({ href, label, Icon }) => (
                <Link key={href} href={href} className="nav-link"><Icon className="icon" />{label}</Link>
              ))}
            </nav>
            <p className="side-note">قدم ۱: قالب‌های برش<br />بخش‌های بعدی به‌مرور اضافه می‌شوند.</p>
          </aside>
          <main id="main" className="main">{children}</main>
          <nav aria-label="ناوبری اصلی" className="bottom-nav">
            {NAV.map(({ href, label, Icon }) => (
              <Link key={href} href={href} className="bottom-link"><Icon className="icon" /><span>{label}</span></Link>
            ))}
          </nav>
        </div>
      </body>
    </html>
  );
}
