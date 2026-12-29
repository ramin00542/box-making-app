import { prisma } from "@/core/db";
import type { TemplateInput } from "../types";

export interface ListFilter { q?: string; status?: string; boxType?: string }

/** ساخت شرط جستجو؛ جدا و قابل تست */
export function buildSearchWhere(filter: ListFilter) {
  const where: Record<string, unknown> = {};
  if (filter.status) where.status = filter.status;
  if (filter.boxType) where.boxType = filter.boxType;
  const q = filter.q?.trim();
  if (q) {
    const or: Record<string, unknown>[] = [
      { name: { contains: q } }, { code: { contains: q } },
      { customerName: { contains: q } }, { tags: { contains: q } },
      { customer: { is: { name: { contains: q } } } },
      { customer: { is: { brand: { contains: q } } } },
      { customer: { is: { mobile: { contains: q } } } },
      { storageLocation: { contains: q } },
    ];
    const pair = q.replace(/[×xX*]/g, " ").split(/\s+/).map(Number).filter((n) => Number.isFinite(n) && n > 0);
    if (pair.length >= 2) {
      or.push({ AND: [{ lengthMm: pair[0] }, { widthMm: pair[1] }] });
      or.push({ AND: [{ widthMm: pair[0] }, { lengthMm: pair[1] }] });
    } else if (pair.length === 1) {
      or.push({ lengthMm: pair[0] }, { widthMm: pair[0] }, { heightMm: pair[0] });
    }
    where.OR = or;
  }
  return where;
}

export async function listTemplates(filter: ListFilter) {
  return prisma.cuttingTemplate.findMany({
    where: buildSearchWhere(filter),
    include: { files: { where: { kind: "photo" }, take: 1, orderBy: { createdAt: "asc" } }, customer: { select: { id: true, name: true, brand: true } } },
    orderBy: [{ status: "asc" }, { updatedAt: "desc" }],
  });
}
export async function getTemplate(id: string) {
  return prisma.cuttingTemplate.findUnique({
    where: { id },
    include: { files: { orderBy: { createdAt: "asc" } }, customer: { select: { id: true, name: true, brand: true } } },
  });
}
export async function countTemplates() {
  const [total, active] = await Promise.all([
    prisma.cuttingTemplate.count(),
    prisma.cuttingTemplate.count({ where: { status: "active" } }),
  ]);
  return { total, active };
}
export async function createTemplate(data: TemplateInput) {
  return prisma.cuttingTemplate.create({ data });
}
export async function updateTemplate(id: string, data: TemplateInput) {
  return prisma.cuttingTemplate.update({ where: { id }, data });
}
export async function archiveTemplate(id: string) {
  return prisma.cuttingTemplate.update({ where: { id }, data: { status: "archived" } });
}
export async function deleteTemplate(id: string) {
  const files = await prisma.templateFile.findMany({ where: { templateId: id } });
  await prisma.cuttingTemplate.delete({ where: { id } });
  return files;
}
export function isUniqueCodeError(e: unknown): boolean {
  return typeof e === "object" && e !== null && "code" in e && (e as { code?: string }).code === "P2002";
}

/** رابط ماژول برای انتخاب قالب در ردیف فاکتور */
export async function listTemplateOptions() {
  return prisma.cuttingTemplate.findMany({
    select: { id: true, code: true, name: true, lengthMm: true, widthMm: true, heightMm: true, customerId: true },
    orderBy: [{ status: "asc" }, { name: "asc" }],
  });
}
