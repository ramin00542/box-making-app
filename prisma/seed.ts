import { PrismaClient } from "@prisma/client";
const prisma = new PrismaClient();
const samples = [
  { code: "SAMPLE-01", name: "جعبه درب‌دار شیرینی (نمونه)", customerName: "شیرینی نمونه", boxType: "درب‌دار", status: "active", lengthMm: 200, widthMm: 150, heightMm: 60, sheetWidthMm: 700, sheetHeightMm: 500, perSheet: 4, material: "مقوای ایندربرد", thicknessMm: 0.5, printCoating: "چاپ چهاررنگ + سلفون مات", storageLocation: "قفسه ۱، ردیف ۲، جا ۳", maker: "قالب‌سازی نمونه", madeCost: 850000, usageCount: 12, notes: "داده نمونه برای دیدن و تست برنامه است؛ هر وقت خواستی حذفش کن.", tags: "نمونه، شیرینی", isSample: true },
  { code: "SAMPLE-02", name: "جعبه کشویی عطر (نمونه)", customerName: "برند نمونه", boxType: "کشویی", status: "active", lengthMm: 90, widthMm: 60, heightMm: 140, sheetWidthMm: 500, sheetHeightMm: 350, perSheet: 6, material: "مقوای پشت‌طوسی", thicknessMm: 0.4, printCoating: "طلاکوب + یووی موضعی", storageLocation: "قفسه ۲، ردیف ۱، جا ۵", maker: "قالب‌سازی نمونه", madeCost: 620000, usageCount: 5, notes: "داده نمونه برای دیدن و تست برنامه است؛ هر وقت خواستی حذفش کن.", tags: "نمونه، عطر", isSample: true },
  { code: "SAMPLE-03", name: "کارتن حمل کیبوردی (نمونه)", customerName: "فروشگاه نمونه", boxType: "کیبوردی", status: "repair", lengthMm: 400, widthMm: 300, heightMm: 250, sheetWidthMm: 1000, sheetHeightMm: 700, perSheet: 1, material: "کارتن سه‌لایه", thicknessMm: 3, printCoating: "چاپ تک‌رنگ", storageLocation: "قفسه ۳، ردیف ۴، جا ۱", maker: "قالب‌سازی نمونه", madeCost: 1400000, usageCount: 30, notes: "داده نمونه برای دیدن و تست برنامه است؛ هر وقت خواستی حذفش کن.", tags: "نمونه، کارتن", isSample: true },
];
async function main() {
  for (const s of samples) {
    await prisma.cuttingTemplate.upsert({ where: { code: s.code }, update: {}, create: s });
  }
  console.log("seed: 3 sample templates ready");
}
main().finally(() => prisma.$disconnect());
