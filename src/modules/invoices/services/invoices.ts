import { prisma } from "@/core/db";
import { deriveStatus, invoiceRemaining, type InvoiceInput } from "../types";
import { normalizeMoneyText } from "../validation";

export interface InvoiceListFilter { q?: string; status?: string; type?: string }

/** ساخت شرط جستجو؛ جدا و قابل تست */
export function buildInvoiceSearchWhere(filter: InvoiceListFilter) {
  const where: Record<string, unknown> = {};
  if (filter.status) where.status = filter.status;
  if (filter.type) where.type = filter.type;
  const q = filter.q?.trim();
  if (q) {
    const digits = normalizeMoneyText(q);
    where.OR = [
      { number: { contains: q } },
      ...(digits !== q ? [{ number: { contains: digits } }] : []),
      { customerName: { contains: q } },
      { customer: { is: { name: { contains: q } } } },
      { customer: { is: { brand: { contains: q } } } },
      { customer: { is: { mobile: { contains: digits } } } },
      { items: { some: { description: { contains: q } } } },
    ];
  }
  return where;
}

export async function listInvoices(filter: InvoiceListFilter) {
  return prisma.invoice.findMany({
    where: buildInvoiceSearchWhere(filter),
    include: {
      customer: { select: { id: true, name: true, brand: true } },
      _count: { select: { items: true } },
    },
    orderBy: [{ issuedAt: "desc" }, { createdAt: "desc" }],
  });
}
export async function getInvoice(id: string) {
  return prisma.invoice.findUnique({
    where: { id },
    include: {
      customer: { select: { id: true, name: true, brand: true, mobile: true, phone: true, address: true } },
      items: { orderBy: { sortOrder: "asc" }, include: { template: { select: { id: true, code: true, name: true } } } },
    },
  });
}
/** شماره پیشنهادی بعدی: بزرگ‌ترین شماره عددی موجود + یک (از ۱۰۰۱ شروع می‌شود) */
export async function suggestNextInvoiceNumber(): Promise<string> {
  const rows = await prisma.invoice.findMany({ where: { isSample: false }, select: { number: true } });
  let max = 1000;
  for (const r of rows) {
    const m = r.number.match(/(\d+)\s*$/);
    if (m) max = Math.max(max, Number(m[1]));
  }
  return String(max + 1);
}
function itemRows(data: InvoiceInput) {
  return data.items.map((i, idx) => ({ ...i, sortOrder: idx }));
}
export async function createInvoice(data: InvoiceInput) {
  const { items, ...rest } = data;
  return prisma.invoice.create({ data: { ...rest, items: { create: itemRows(data) } } });
}
export async function updateInvoice(id: string, data: InvoiceInput) {
  const { items, ...rest } = data;
  return prisma.$transaction(async (tx) => {
    await tx.invoiceItem.deleteMany({ where: { invoiceId: id } });
    return tx.invoice.update({ where: { id }, data: { ...rest, items: { create: itemRows(data) } } });
  });
}
export async function deleteInvoice(id: string) {
  await prisma.invoice.delete({ where: { id } });
}
/** ثبت یک پرداخت؛ مانده و وضعیت دوباره از مبلغ‌ها حساب می‌شود */
export async function recordPayment(id: string, amount: number) {
  const inv = await prisma.invoice.findUniqueOrThrow({ where: { id } });
  const paidAmount = Math.min(inv.total, inv.paidAmount + amount);
  return prisma.invoice.update({
    where: { id },
    data: { paidAmount, status: deriveStatus("issued", inv.total, paidAmount) },
  });
}
export async function markInvoicePaid(id: string) {
  const inv = await prisma.invoice.findUniqueOrThrow({ where: { id } });
  return prisma.invoice.update({
    where: { id },
    data: { paidAmount: inv.total, status: deriveStatus("issued", inv.total, inv.total) },
  });
}
/** تغییر وضعیت دستی: صدور، لغو یا برگرداندن از لغو */
export async function setInvoiceStatus(id: string, choice: "draft" | "issued" | "cancelled") {
  const inv = await prisma.invoice.findUniqueOrThrow({ where: { id } });
  return prisma.invoice.update({
    where: { id },
    data: { status: deriveStatus(choice, inv.total, inv.paidAmount) },
  });
}
/** خلاصه برای فهرست و خانه: شمار و مانده کل سندهای صادرشده/مانده‌دار */
export async function invoiceSummary() {
  const [count, open] = await Promise.all([
    prisma.invoice.count(),
    prisma.invoice.findMany({
      where: { status: { in: ["issued", "partial"] } },
      select: { total: true, paidAmount: true },
    }),
  ]);
  const totalRemaining = open.reduce((sum, i) => sum + invoiceRemaining(i), 0);
  return { count, openCount: open.length, totalRemaining };
}
/** رابط ماژول برای صفحه مشتری: فاکتورهای او و مانده‌اش */
export async function listInvoicesForCustomer(customerId: string) {
  const invoices = await prisma.invoice.findMany({
    where: { customerId },
    include: { _count: { select: { items: true } } },
    orderBy: [{ issuedAt: "desc" }, { createdAt: "desc" }],
  });
  const totalRemaining = invoices
    .filter((i) => i.status === "issued" || i.status === "partial")
    .reduce((sum, i) => sum + invoiceRemaining(i), 0);
  return { invoices, totalRemaining };
}
export function isUniqueNumberError(e: unknown): boolean {
  return typeof e === "object" && e !== null && "code" in e && (e as { code?: string }).code === "P2002";
}
