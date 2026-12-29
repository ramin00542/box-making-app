import { PrismaClient } from "@prisma/client";
const prisma = new PrismaClient();
const samples = [
  { code: "SAMPLE-01", name: "جعبه درب‌دار شیرینی (نمونه)", customerName: "شیرینی نمونه", boxType: "درب‌دار", status: "active", lengthMm: 200, widthMm: 150, heightMm: 60, sheetWidthMm: 700, sheetHeightMm: 500, perSheet: 4, material: "مقوای ایندربرد", thicknessMm: 0.5, printCoating: "چاپ چهاررنگ + سلفون مات", storageLocation: "قفسه ۱، ردیف ۲، جا ۳", maker: "قالب‌سازی نمونه", madeCost: 850000, usageCount: 12, notes: "داده نمونه برای دیدن و تست برنامه است؛ هر وقت خواستی حذفش کن.", tags: "نمونه، شیرینی", isSample: true },
  { code: "SAMPLE-02", name: "جعبه کشویی عطر (نمونه)", customerName: "برند نمونه", boxType: "کشویی", status: "active", lengthMm: 90, widthMm: 60, heightMm: 140, sheetWidthMm: 500, sheetHeightMm: 350, perSheet: 6, material: "مقوای پشت‌طوسی", thicknessMm: 0.4, printCoating: "طلاکوب + یووی موضعی", storageLocation: "قفسه ۲، ردیف ۱، جا ۵", maker: "قالب‌سازی نمونه", madeCost: 620000, usageCount: 5, notes: "داده نمونه برای دیدن و تست برنامه است؛ هر وقت خواستی حذفش کن.", tags: "نمونه، عطر", isSample: true },
  { code: "SAMPLE-03", name: "کارتن حمل کیبوردی (نمونه)", customerName: "فروشگاه نمونه", boxType: "کیبوردی", status: "repair", lengthMm: 400, widthMm: 300, heightMm: 250, sheetWidthMm: 1000, sheetHeightMm: 700, perSheet: 1, material: "کارتن سه‌لایه", thicknessMm: 3, printCoating: "چاپ تک‌رنگ", storageLocation: "قفسه ۳، ردیف ۴، جا ۱", maker: "قالب‌سازی نمونه", madeCost: 1400000, usageCount: 30, notes: "داده نمونه برای دیدن و تست برنامه است؛ هر وقت خواستی حذفش کن.", tags: "نمونه، کارتن", isSample: true },
];
const sampleCustomers = [
  { brand: "شیرینی نمونه", name: "مشتری نمونه شیرینی", mobile: "09120000001", templateCode: "SAMPLE-01" },
  { brand: "برند نمونه", name: "مشتری نمونه عطر", mobile: "09120000002", templateCode: "SAMPLE-02" },
  { brand: "فروشگاه نمونه", name: "مشتری نمونه فروشگاه", mobile: "09120000003", templateCode: "SAMPLE-03" },
];
async function main() {
  for (const s of samples) {
    await prisma.cuttingTemplate.upsert({ where: { code: s.code }, update: {}, create: s });
  }
  for (const c of sampleCustomers) {
    let customer = await prisma.customer.findFirst({ where: { brand: c.brand, isSample: true } });
    if (!customer) {
      customer = await prisma.customer.create({
        data: { name: c.name, brand: c.brand, mobile: c.mobile, isSample: true, notes: "مشتری نمونه برای دیدن و تست برنامه است؛ هر وقت خواستی حذفش کن." },
      });
    }
    // فقط قالب نمونه‌ای که هنوز مشتری ندارد وصل می‌شود تا اتصال دستی کاربر بازنویسی نشود
    await prisma.cuttingTemplate.updateMany({
      where: { code: c.templateCode, customerId: null },
      data: { customerId: customer.id },
    });
  }
  const sampleInvoices = [
    {
      number: "SAMPLE-INV-01", type: "invoice", status: "partial",
      customerBrand: "شیرینی نمونه", templateCode: "SAMPLE-01",
      description: "جعبه درب‌دار شیرینی (نمونه) (SAMPLE-01) — ۲۰۰×۱۵۰×۶۰ میلی‌متر",
      quantity: 1000, unitPrice: 8500, discount: 500000, paidAmount: 4000000,
      notes: "فاکتور نمونه برای دیدن و تست برنامه است؛ هر وقت خواستی حذفش کن.",
    },
    {
      number: "SAMPLE-INV-02", type: "proforma", status: "draft",
      customerBrand: "برند نمونه", templateCode: "SAMPLE-02",
      description: "جعبه کشویی عطر (نمونه) (SAMPLE-02) — ۹۰×۶۰×۱۴۰ میلی‌متر",
      quantity: 500, unitPrice: 12000, discount: 0, paidAmount: 0,
      notes: "پیش‌فاکتور نمونه برای دیدن و تست برنامه است؛ هر وقت خواستی حذفش کن.",
    },
  ];
  for (const inv of sampleInvoices) {
    const existing = await prisma.invoice.findUnique({ where: { number: inv.number } });
    if (existing) continue; // seed دوباره تکراری نمی‌سازد و سند ویرایش‌شده را بازنویسی نمی‌کند
    const customer = await prisma.customer.findFirst({ where: { brand: inv.customerBrand, isSample: true } });
    const template = await prisma.cuttingTemplate.findUnique({ where: { code: inv.templateCode } });
    const subtotal = inv.quantity * inv.unitPrice;
    const total = subtotal - inv.discount;
    const dueAt = new Date(); dueAt.setDate(dueAt.getDate() + 14);
    await prisma.invoice.create({
      data: {
        number: inv.number, type: inv.type, status: inv.status, dueAt,
        customerId: customer?.id ?? null, customerName: customer ? null : inv.customerBrand,
        discount: inv.discount, subtotal, total, paidAmount: inv.paidAmount,
        notes: inv.notes, isSample: true,
        items: { create: [{ templateId: template?.id ?? null, description: inv.description, quantity: inv.quantity, unitPrice: inv.unitPrice, lineTotal: subtotal, sortOrder: 0 }] },
      },
    });
  }
  console.log("seed: 3 sample templates + 3 sample customers + 2 sample invoices ready");
}
main().finally(() => prisma.$disconnect());
