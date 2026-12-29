import type { Metadata, Viewport } from "next";
import { Vazirmatn } from "next/font/google";
import Link from "next/link";
import { IconBox } from "@/shared/icons";
import { BottomNav, SideNav } from "./nav";
import "./globals.css";

const vazir = Vazirmatn({ subsets: ["arabic"], variable: "--font-vazir", display: "swap" });
export const metadata: Metadata = { title: "کارگاه جعبه‌سازی", description: "مدیریت قالب‌های برش، مشتری، فاکتور و تولید" };
export const viewport: Viewport = { width: "device-width", initialScale: 1, themeColor: "#2b2620" };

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
            <SideNav />
            <p className="side-note">قدم ۳: فاکتور و پیش‌فاکتور<br />بخش‌های بعدی به‌مرور اضافه می‌شوند.</p>
          </aside>
          <main id="main" className="main">{children}</main>
          <BottomNav />
        </div>
      </body>
    </html>
  );
}
