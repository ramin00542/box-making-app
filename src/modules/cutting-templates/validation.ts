import { BOX_TYPES, TEMPLATE_STATUSES, type FieldErrors, type TemplateInput } from "./types";

/** تبدیل رقم‌های فارسی/عربی و جداکننده‌ها به عدد لاتین قابل خواندن */
export function normalizeNumberText(raw: string): string {
  return raw
    .replace(/[۰-۹]/g, (d) => String("۰۱۲۳۴۵۶۷۸۹".indexOf(d)))
    .replace(/[٠-٩]/g, (d) => String("٠١٢٣٤٥٦٧٨٩".indexOf(d)))
    .replace(/[٬,\s]/g, "")
    .replace("٫", ".");
}

function text(v: FormDataEntryValue | string | null | undefined): string {
  return typeof v === "string" ? v.trim() : "";
}
function optText(v: FormDataEntryValue | string | null | undefined): string | null {
  const t = text(v); return t === "" ? null : t;
}

export function parseTemplateForm(get: (name: string) => FormDataEntryValue | string | null):
  { data: TemplateInput; errors: FieldErrors } {
  const errors: FieldErrors = {};
  const code = text(get("code"));
  const name = text(get("name"));
  const boxType = text(get("boxType"));
  const status = text(get("status")) || "active";

  if (!code) errors.code = "کد قالب را وارد کن.";
  else if (!/^[A-Za-z0-9][A-Za-z0-9_-]*$/.test(code)) errors.code = "کد قالب فقط حرف و عدد انگلیسی، خط تیره و زیرخط می‌تواند باشد.";
  if (!name) errors.name = "نام قالب یا جعبه را وارد کن.";
  if (!boxType) errors.boxType = "نوع جعبه را انتخاب کن.";
  else if (!(BOX_TYPES as readonly string[]).includes(boxType)) errors.boxType = "نوع جعبه انتخاب‌شده معتبر نیست.";
  if (!TEMPLATE_STATUSES.some((s) => s.value === status)) errors.status = "وضعیت انتخاب‌شده معتبر نیست.";

  const num = (field: string, label: string, opts: { int?: boolean; min?: number } = {}): number | null => {
    const raw = text(get(field));
    if (raw === "") return null;
    const n = Number(normalizeNumberText(raw));
    if (!Number.isFinite(n)) { errors[field] = `${label} باید عدد باشد.`; return null; }
    if (opts.int && !Number.isInteger(n)) { errors[field] = `${label} باید عدد صحیح باشد.`; return null; }
    if (n < (opts.min ?? 0)) { errors[field] = `${label} نمی‌تواند منفی باشد.`; return null; }
    if ((opts.min ?? 0) === 0 && ["lengthMm","widthMm","heightMm","sheetWidthMm","sheetHeightMm","thicknessMm"].includes(field) && n === 0) {
      errors[field] = `${label} باید بزرگ‌تر از صفر باشد.`; return null;
    }
    return n;
  };
  const date = (field: string, label: string): Date | null => {
    const raw = text(get(field));
    if (raw === "") return null;
    const d = new Date(raw + "T00:00:00");
    if (Number.isNaN(d.getTime())) { errors[field] = `${label} معتبر نیست.`; return null; }
    return d;
  };

  const usage = num("usageCount", "تعداد استفاده", { int: true });
  const data: TemplateInput = {
    code, name, customerName: optText(get("customerName")), customerId: optText(get("customerId")), boxType, status,
    lengthMm: num("lengthMm", "طول"), widthMm: num("widthMm", "عرض"), heightMm: num("heightMm", "ارتفاع"),
    sheetWidthMm: num("sheetWidthMm", "عرض ورق"), sheetHeightMm: num("sheetHeightMm", "طول ورق"),
    perSheet: num("perSheet", "تعداد در هر ورق", { int: true }),
    material: optText(get("material")), thicknessMm: num("thicknessMm", "ضخامت"),
    printCoating: optText(get("printCoating")), storageLocation: optText(get("storageLocation")),
    madeAt: date("madeAt", "تاریخ ساخت"), maker: optText(get("maker")),
    madeCost: num("madeCost", "هزینه ساخت", { int: true }),
    usageCount: usage ?? 0, lastUsedAt: date("lastUsedAt", "آخرین استفاده"),
    notes: optText(get("notes")), tags: optText(get("tags")),
  };
  return { data, errors };
}

export const MAX_FILE_BYTES = 10 * 1024 * 1024;
const PHOTO_EXT = ["jpg", "jpeg", "png", "webp"];
const DRAWING_EXT = ["pdf", "dxf", "ai", "eps", "dwg", "svg"];
export function validateUpload(kind: string, fileName: string, sizeBytes: number): string | null {
  if (kind !== "photo" && kind !== "drawing") return "نوع فایل مشخص نیست.";
  if (sizeBytes === 0) return "فایل خالی است.";
  if (sizeBytes > MAX_FILE_BYTES) return "حجم فایل بیشتر از ۱۰ مگابایت است.";
  const ext = fileName.split(".").pop()?.toLowerCase() ?? "";
  if (kind === "photo" && !PHOTO_EXT.includes(ext)) return "عکس باید JPG یا PNG یا WebP باشد.";
  if (kind === "drawing" && !DRAWING_EXT.includes(ext)) return "فایل نقشه باید PDF یا DXF یا AI یا EPS یا DWG یا SVG باشد.";
  return null;
}
