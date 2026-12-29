import type { CustomerInput, FieldErrors } from "./types";

/** رقم فارسی/عربی و فاصله و خط تیره را به شماره لاتین تمیز تبدیل می‌کند؛ ‎+98‎ به صفر آغازین برمی‌گردد */
export function normalizePhone(raw: string): string {
  let s = raw
    .replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d)))
    .replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d)))
    .replace(/[\s\-()]/g, "");
  if (s.startsWith("+98")) s = "0" + s.slice(3);
  else if (s.startsWith("0098")) s = "0" + s.slice(4);
  return s;
}
function text(v: FormDataEntryValue | string | null | undefined): string {
  return typeof v === "string" ? v.trim() : "";
}
function optText(v: FormDataEntryValue | string | null | undefined): string | null {
  const t = text(v); return t === "" ? null : t;
}

export function parseCustomerForm(get: (name: string) => FormDataEntryValue | string | null):
  { data: CustomerInput; errors: FieldErrors } {
  const errors: FieldErrors = {};
  const name = text(get("name"));
  if (!name) errors.name = "نام مشتری را وارد کن.";
  else if (name.length > 120) errors.name = "نام مشتری خیلی بلند است.";

  const mobileRaw = text(get("mobile"));
  const mobile = mobileRaw ? normalizePhone(mobileRaw) : null;
  if (mobile && !/^09\d{9}$/.test(mobile)) errors.mobile = "موبایل باید ۱۱ رقم و با ۰۹ شروع شود.";

  const phoneRaw = text(get("phone"));
  const phone = phoneRaw ? normalizePhone(phoneRaw) : null;
  if (phone && !/^0\d{7,10}$/.test(phone)) errors.phone = "تلفن ثابت را با کد شهر وارد کن؛ فقط رقم.";

  const data: CustomerInput = {
    name, brand: optText(get("brand")), mobile, phone,
    address: optText(get("address")), notes: optText(get("notes")),
  };
  return { data, errors };
}
