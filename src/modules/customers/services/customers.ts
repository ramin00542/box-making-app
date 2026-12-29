import { prisma } from "@/core/db";
import type { CustomerInput } from "../types";
import { normalizePhone } from "../validation";

/** شرط جستجوی مشتری؛ جدا و قابل تست */
export function buildCustomerSearchWhere(q?: string) {
  const term = q?.trim();
  if (!term) return {};
  const digits = normalizePhone(term);
  const or: Record<string, unknown>[] = [
    { name: { contains: term } }, { brand: { contains: term } },
    { address: { contains: term } },
  ];
  if (/\d{3,}/.test(digits)) {
    or.push({ mobile: { contains: digits } }, { phone: { contains: digits } });
  }
  return { OR: or };
}

export async function listCustomers(q?: string) {
  return prisma.customer.findMany({
    where: buildCustomerSearchWhere(q),
    include: { _count: { select: { templates: true } } },
    orderBy: [{ isSample: "asc" }, { name: "asc" }],
  });
}
export async function getCustomer(id: string) {
  return prisma.customer.findUnique({
    where: { id },
    include: {
      templates: {
        include: { files: { where: { kind: "photo" }, take: 1, orderBy: { createdAt: "asc" } }, customer: { select: { id: true, name: true, brand: true } } },
        orderBy: [{ status: "asc" }, { updatedAt: "desc" }],
      },
    },
  });
}
export async function countCustomers() {
  return prisma.customer.count();
}
/** رابط ماژول برای انتخاب مشتری در فرم قالب */
export async function listCustomerOptions() {
  return prisma.customer.findMany({
    select: { id: true, name: true, brand: true },
    orderBy: [{ isSample: "asc" }, { name: "asc" }],
  });
}
export async function createCustomer(data: CustomerInput) {
  return prisma.customer.create({ data });
}
export async function updateCustomer(id: string, data: CustomerInput) {
  return prisma.customer.update({ where: { id }, data });
}
/** حذف مشتری قالب و فاکتورهایش را حذف نمی‌کند؛ فقط اتصالشان جدا می‌شود */
export async function deleteCustomer(id: string) {
  await prisma.$transaction([
    prisma.cuttingTemplate.updateMany({ where: { customerId: id }, data: { customerId: null } }),
    prisma.invoice.updateMany({ where: { customerId: id }, data: { customerId: null } }),
    prisma.customer.delete({ where: { id } }),
  ]);
}
