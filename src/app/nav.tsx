"use client";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { IconInvoice, IconOrder, IconScissors, IconSettings, IconUsers } from "@/shared/icons";

const NAV = [
  { href: "/templates", label: "قالب‌های برش", Icon: IconScissors },
  { href: "/customers", label: "مشتری‌ها", Icon: IconUsers },
  { href: "/invoices", label: "فاکتور", Icon: IconInvoice },
  { href: "/orders", label: "سفارش‌ها", Icon: IconOrder },
  { href: "/settings", label: "تنظیمات", Icon: IconSettings },
];

function isActive(pathname: string, href: string) {
  return pathname === href || pathname.startsWith(`${href}/`);
}

export function SideNav() {
  const pathname = usePathname();
  return (
    <nav aria-label="ناوبری اصلی" className="side-nav">
      {NAV.map(({ href, label, Icon }) => (
        <Link
          key={href}
          href={href}
          className={`nav-link${isActive(pathname, href) ? " active" : ""}`}
          aria-current={isActive(pathname, href) ? "page" : undefined}
        >
          <Icon className="icon" />
          {label}
        </Link>
      ))}
    </nav>
  );
}

export function BottomNav() {
  const pathname = usePathname();
  return (
    <nav aria-label="ناوبری اصلی" className="bottom-nav">
      {NAV.map(({ href, label, Icon }) => (
        <Link
          key={href}
          href={href}
          className={`bottom-link${isActive(pathname, href) ? " active" : ""}`}
          aria-current={isActive(pathname, href) ? "page" : undefined}
        >
          <Icon className="icon" />
          <span>{label}</span>
        </Link>
      ))}
    </nav>
  );
}
