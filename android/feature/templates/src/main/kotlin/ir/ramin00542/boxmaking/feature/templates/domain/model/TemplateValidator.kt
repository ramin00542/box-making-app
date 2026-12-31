package ir.ramin00542.boxmaking.feature.templates.domain.model

/**
 * اعتبارسنجی قالب؛ همان قواعد نسخه وب (`validation.ts`) با پیام فارسی کنار هر فیلد.
 * خروجی نقشه نام فیلد به پیام خطاست و خالی‌بودنش یعنی قالب معتبر است.
 */
object TemplateValidator {

    private val codePattern = Regex("^[A-Za-z0-9][A-Za-z0-9_-]*$")

    fun validate(template: CuttingTemplate): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        val code = template.code.trim()
        when {
            code.isEmpty() -> errors["code"] = "کد قالب را وارد کن."
            !codePattern.matches(code) ->
                errors["code"] = "کد قالب فقط حرف و عدد انگلیسی، خط تیره و زیرخط می‌تواند باشد."
        }
        if (template.name.isBlank()) errors["name"] = "نام قالب یا جعبه را وارد کن."
        // نوع سفارشی کاربر (گزینه «سایر» با متن خودش) هم معتبر است و
        // همان متن ذخیره می‌شود؛ فقط خالی‌بودن خطاست.
        if (template.boxType.isBlank()) {
            errors["boxType"] = "نوع جعبه را انتخاب کن."
        }

        fun positive(field: String, label: String, value: Double?) {
            if (value != null && (!value.isFinite() || value <= 0.0)) {
                errors[field] = "$label باید عددی بزرگ‌تر از صفر باشد."
            }
        }
        positive("lengthMm", "طول", template.lengthMm)
        positive("widthMm", "عرض", template.widthMm)
        positive("heightMm", "ارتفاع", template.heightMm)
        positive("sheetWidthMm", "عرض ورق", template.sheetWidthMm)
        positive("sheetHeightMm", "طول ورق", template.sheetHeightMm)
        positive("thicknessMm", "ضخامت", template.thicknessMm)
        positive("glossLengthMm", "طول گلاسه", template.glossLengthMm)
        positive("glossWidthMm", "عرض گلاسه", template.glossWidthMm)
        // ابعاد سلفون خالی مجاز است؛ اگر وارد شده باشد باید مثبت باشد.
        positive(
            "cellophaneLengthMm",
            "طول سلفون",
            template.cellophaneLengthMm,
        )
        positive(
            "cellophaneWidthMm",
            "عرض سلفون",
            template.cellophaneWidthMm,
        )

        if (template.perSheet != null && template.perSheet <= 0) {
            errors["perSheet"] = "تعداد در هر ورق باید بزرگ‌تر از صفر باشد."
        }
        if (template.perGloss != null && template.perGloss <= 0) {
            errors["perGloss"] =
                "تعداد از هر گلاسه باید بزرگ‌تر از صفر باشد."
        }
        if (template.madeCost != null && template.madeCost < 0) {
            errors["madeCost"] = "هزینه ساخت نمی‌تواند منفی باشد."
        }
        if (template.usageCount < 0) {
            errors["usageCount"] = "تعداد استفاده نمی‌تواند منفی باشد."
        }
        return errors
    }
}
