export const TEMPLATE_STATUSES = [
  { value: "active", label: "فعال" },
  { value: "repair", label: "در تعمیر" },
  { value: "archived", label: "بایگانی" },
  { value: "lost", label: "گم‌شده" },
] as const;
export type TemplateStatus = (typeof TEMPLATE_STATUSES)[number]["value"];
export function statusLabel(value: string): string {
  return TEMPLATE_STATUSES.find((s) => s.value === value)?.label ?? value;
}
export const BOX_TYPES = ["درب‌دار", "کشویی", "کیبوردی", "ته‌چسبی", "پنجره‌دار", "دسته‌دار", "سایر"] as const;

export interface TemplateInput {
  code: string; name: string; customerName: string | null; customerId: string | null; boxType: string; status: string;
  lengthMm: number | null; widthMm: number | null; heightMm: number | null;
  sheetWidthMm: number | null; sheetHeightMm: number | null; perSheet: number | null;
  material: string | null; thicknessMm: number | null; printCoating: string | null;
  storageLocation: string | null; madeAt: Date | null; maker: string | null;
  madeCost: number | null; usageCount: number; lastUsedAt: Date | null;
  notes: string | null; tags: string | null;
}
export type FieldErrors = Record<string, string>;
