import { notFound } from "next/navigation";
import { getTemplate } from "@/modules/cutting-templates/services/templates";
import { TemplateForm } from "@/modules/cutting-templates/components/TemplateForm";
import { updateTemplateAction } from "@/modules/cutting-templates/actions";
import { listCustomerOptions } from "@/modules/customers/services/customers";
export const dynamic = "force-dynamic";
const s = (v: string | number | null) => (v === null ? "" : String(v));
const d = (v: Date | null) => (v ? v.toISOString().slice(0, 10) : "");
export default async function EditTemplatePage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const t = await getTemplate(id);
  if (!t) notFound();
  const customers = await listCustomerOptions();
  const initial = {
    code: t.code, name: t.name, customerName: s(t.customerName), customerId: s(t.customerId), boxType: t.boxType, status: t.status,
    lengthMm: s(t.lengthMm), widthMm: s(t.widthMm), heightMm: s(t.heightMm),
    sheetWidthMm: s(t.sheetWidthMm), sheetHeightMm: s(t.sheetHeightMm), perSheet: s(t.perSheet),
    material: s(t.material), thicknessMm: s(t.thicknessMm), printCoating: s(t.printCoating),
    storageLocation: s(t.storageLocation), madeAt: d(t.madeAt), maker: s(t.maker),
    madeCost: s(t.madeCost), usageCount: s(t.usageCount), lastUsedAt: d(t.lastUsedAt),
    notes: s(t.notes), tags: s(t.tags),
  };
  return (
    <div className="page page-narrow">
      <header className="page-head"><div><h1>ویرایش قالب</h1><p className="page-sub">{t.name} · <span dir="ltr">{t.code}</span></p></div></header>
      <TemplateForm action={updateTemplateAction.bind(null, t.id)} initial={initial} submitLabel="ذخیره تغییرات" cancelHref={`/templates/${t.id}`} customers={customers} />
    </div>
  );
}
