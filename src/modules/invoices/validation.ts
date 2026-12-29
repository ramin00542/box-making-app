import {
  INVOICE_STATUS_CHOICES, INVOICE_TYPES, computeTotals, deriveStatus,
  type FieldErrors, type InvoiceInput, type InvoiceItemInput,
} from "./types";

/** رقم فارسی/عربی و جداکننده هزارگان را به عدد لاتین تمیز تبدیل می‌کند */
export function normalizeMoneyText(raw: string): string {
  return raw
    .replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d)))
    .replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d)))
    .replace(/[٬,\s]/g, "");
}
export function parseMoney(raw: string): number | null {
  const t = normalizeMoneyText(raw.trim());
  if (t === "") return null;
  const n = Number(t);
  return Number.isFinite(n) ? n : NaN;
}

function text(v: FormDataEntryValue | string | null | undefined): string {
  return typeof v === "string" ? v.trim() : "";
}
function optText(v: FormDataEntryValue | string | null | undefined): string | null {
  const t = text(v); return t === "" ? null : t;
}

export type GetFn = (name: string) => FormDataEntryValue | string | null;
export type GetAllFn = (name: string) => (FormDataEntryValue | string)[];

export function parseInvoiceForm(get: GetFn, getAll: GetAllFn):
  { data: InvoiceInput; errors: FieldErrors } {
  const errors: FieldErrors = {};
  const number = text(get("number"));
  const type = text(get("type")) || "invoice";
  const statusChoice = text(get("status")) || "issued";

  if (!number) errors.number = "شماره فاکتور را وارد کن.";
  else if (number.length > 40) errors.number = "شماره فاکتور خیلی بلند است.";
  if (!INVOICE_TYPES.some((t) => t.value === type)) errors.type = "نوع سند معتبر نیست.";
  if (!INVOICE_STATUS_CHOICES.some((s) => s.value === statusChoice)) errors.status = "وضعیت انتخاب‌شده معتبر نیست.";

  const date = (field: string, label: string, required: boolean): Date | null => {
    const raw = text(get(field));
    if (raw === "") {
      if (required) errors[field] = `${label} را وارد کن.`;
      return null;
    }
    const d = new Date(raw + "T00:00:00");
    if (Number.isNaN(d.getTime())) { errors[field] = `${label} معتبر نیست.`; return null; }
    return d;
  };
  const issuedAt = date("issuedAt", "تاریخ صدور", true) ?? new Date();
  const dueAt = date("dueAt", "تاریخ سررسید", false);
  if (dueAt && dueAt < issuedAt) errors.dueAt = "سررسید نمی‌تواند قبل از تاریخ صدور باشد.";

  const money = (field: string, label: string): number => {
    const raw = text(get(field));
    if (raw === "") return 0;
    const n = parseMoney(raw);
    if (n === null || Number.isNaN(n) || !Number.isInteger(n)) { errors[field] = `${label} باید عدد صحیح تومان باشد.`; return 0; }
    if (n < 0) { errors[field] = `${label} نمی‌تواند منفی باشد.`; return 0; }
    return n;
  };
  const discount = money("discount", "تخفیف");
  const paidAmount = money("paidAmount", "مبلغ پرداخت‌شده");

  const descriptions = getAll("itemDescription").map((v) => text(v));
  const quantities = getAll("itemQuantity").map((v) => text(v));
  const unitPrices = getAll("itemUnitPrice").map((v) => text(v));
  const templateIds = getAll("itemTemplateId").map((v) => text(v));
  const items: InvoiceItemInput[] = [];
  const rowCount = Math.max(descriptions.length, quantities.length, unitPrices.length);
  for (let i = 0; i < rowCount; i++) {
    const description = descriptions[i] ?? "";
    const qtyRaw = quantities[i] ?? "";
    const priceRaw = unitPrices[i] ?? "";
    if (!description && !qtyRaw && !priceRaw) continue; // ردیف خالی نادیده گرفته می‌شود
    const quantity = parseMoney(qtyRaw);
    const unitPrice = parseMoney(priceRaw);
    if (!description) errors[`item-${i}`] = `شرح ردیف ${i + 1} را وارد کن.`;
    else if (quantity === null || Number.isNaN(quantity) || !Number.isInteger(quantity) || quantity <= 0) {
      errors[`item-${i}`] = `تعداد ردیف ${i + 1} باید عدد صحیح بزرگ‌تر از صفر باشد.`;
    } else if (unitPrice === null || Number.isNaN(unitPrice) || !Number.isInteger(unitPrice) || unitPrice < 0) {
      errors[`item-${i}`] = `قیمت واحد ردیف ${i + 1} باید عدد صحیح تومان و نامنفی باشد.`;
    } else {
      items.push({
        templateId: templateIds[i] ? templateIds[i] : null,
        description, quantity, unitPrice, lineTotal: quantity * unitPrice,
      });
    }
  }
  if (items.length === 0 && !Object.keys(errors).some((k) => k.startsWith("item-"))) {
    errors.items = "دست‌کم یک ردیف کالا یا خدمت لازم است.";
  }

  const { subtotal, total } = computeTotals(items, discount, paidAmount);
  if (!errors.discount && discount > subtotal) errors.discount = "تخفیف نمی‌تواند از جمع ردیف‌ها بیشتر باشد.";
  if (!errors.paidAmount && paidAmount > total) errors.paidAmount = "پرداخت‌شده نمی‌تواند از جمع کل بیشتر باشد.";

  const data: InvoiceInput = {
    number, type, status: deriveStatus(statusChoice, total, paidAmount),
    issuedAt, dueAt,
    customerId: optText(get("customerId")), customerName: optText(get("customerName")),
    discount, subtotal, total, paidAmount,
    notes: optText(get("notes")), items,
  };
  return { data, errors };
}

/** بررسی مبلغ یک پرداخت تازه نسبت به مانده */
export function validatePayment(raw: string, remaining: number): { amount: number; error: string | null } {
  const n = parseMoney(raw.trim());
  if (n === null || Number.isNaN(n) || !Number.isInteger(n) || n <= 0) {
    return { amount: 0, error: "مبلغ پرداخت باید عدد صحیح تومان و بزرگ‌تر از صفر باشد." };
  }
  if (n > remaining) return { amount: 0, error: "مبلغ پرداخت از مانده فاکتور بیشتر است." };
  return { amount: n, error: null };
}
