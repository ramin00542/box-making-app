import { TemplateForm } from "@/modules/cutting-templates/components/TemplateForm";
import { createTemplateAction } from "@/modules/cutting-templates/actions";
export default function NewTemplatePage() {
  return (
    <div className="page page-narrow">
      <header className="page-head"><div><h1>ثبت قالب برش تازه</h1>
      <p className="page-sub">فقط کد، نام و نوع جعبه لازم است؛ بقیه را هر وقت داشتی کامل کن.</p></div></header>
      <TemplateForm action={createTemplateAction} initial={{ status: "active", usageCount: "0" }} submitLabel="ذخیره قالب" cancelHref="/templates" />
    </div>
  );
}
