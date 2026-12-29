export const INVOICE_TYPES = [
  { value: "invoice", label: "فاکتور" },
  { value: "proforma", label: "پیش‌فاکتور" },
] as const;
export type InvoiceType = (typeof INVOICE_TYPES)[number]["value"];
export function invoiceTypeLabel(value: string): string {
  return INVOICE_TYPES.find((t) => t.value === value)?.label ?? value;
}

/** وضعیت ذخیره‌شده؛ پرداخت‌شده/مانده دارد همیشه از مبلغ‌ها حساب می‌شود */
export const INVOICE_STATUSES = [
  { value: "draft", label: "پیش‌نویس" },
  { value: "issued", label: "صادرشده" },
  { value: "partial", label: "مانده دارد" },
  { value: "paid", label: "پرداخت‌شده" },
  { value: "cancelled", label: "لغوشده" },
] as const;
export type InvoiceStatus = (typeof INVOICE_STATUSES)[number]["value"];
export function invoiceStatusLabel(value: string): string {
  return INVOICE_STATUSES.find((s) => s.value === value)?.label ?? value;
}
/** انتخاب‌های فرم؛ بقیه وضعیت‌ها خودکار از پرداخت درمی‌آیند */
export const INVOICE_STATUS_CHOICES = [
  { value: "draft", label: "پیش‌نویس" },
  { value: "issued", label: "صادرشده" },
  { value: "cancelled", label: "لغوشده" },
] as const;

export interface InvoiceItemInput {
  templateId: string | null;
  description: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
}
export interface InvoiceInput {
  number: string;
  type: string;
  status: string;
  issuedAt: Date;
  dueAt: Date | null;
  customerId: string | null;
  customerName: string | null;
  discount: number;
  subtotal: number;
  total: number;
  paidAmount: number;
  notes: string | null;
  items: InvoiceItemInput[];
}
export type FieldErrors = Record<string, string>;

export interface InvoiceTotals { subtotal: number; total: number; remaining: number }
/** همه جمع‌ها فقط اینجا و سمت سرور از ردیف‌ها حساب می‌شوند */
export function computeTotals(
  items: { quantity: number; unitPrice: number }[],
  discount: number,
  paidAmount: number,
): InvoiceTotals {
  const subtotal = items.reduce((sum, i) => sum + i.quantity * i.unitPrice, 0);
  const total = Math.max(0, subtotal - discount);
  return { subtotal, total, remaining: Math.max(0, total - paidAmount) };
}
/** وضعیت نهایی از انتخاب کاربر + مبلغ‌ها؛ پیش‌نویس و لغوشده دست‌نخورده می‌مانند */
export function deriveStatus(choice: string, total: number, paidAmount: number): string {
  if (choice === "draft" || choice === "cancelled") return choice;
  if (total > 0 && paidAmount >= total) return "paid";
  if (paidAmount > 0) return "partial";
  return "issued";
}
export function invoiceRemaining(inv: { total: number; paidAmount: number }): number {
  return Math.max(0, inv.total - inv.paidAmount);
}
