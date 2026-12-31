package ir.ramin00542.boxmaking.feature.templates

import ir.ramin00542.boxmaking.feature.templates.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.templates.data.mapper.toEntity
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** اعتبارسنجی و نگاشت گلاسه، سلفون و نوع چاپ قالب (نسخه ۰.۱۲.۱). */
class TemplateMaterialValidationTest {

    private fun template(
        glossLengthMm: Double? = null,
        glossWidthMm: Double? = null,
        perGloss: Int? = null,
        hasCellophane: Boolean? = null,
        cellophaneLengthMm: Double? = null,
        cellophaneWidthMm: Double? = null,
        printType: String? = null,
    ) = CuttingTemplate(
        code = "D-1",
        name = "قالب نمونه",
        boxType = "کشویی",
        glossLengthMm = glossLengthMm,
        glossWidthMm = glossWidthMm,
        perGloss = perGloss,
        hasCellophane = hasCellophane,
        cellophaneLengthMm = cellophaneLengthMm,
        cellophaneWidthMm = cellophaneWidthMm,
        printType = printType,
    )

    @Test
    fun `empty gloss and cellophane fields are valid`() {
        assertTrue(TemplateValidator.validate(template()).isEmpty())
        // سلفون دارد ولی ابعادش خالی است؛ خالی مجاز است.
        assertTrue(
            TemplateValidator.validate(
                template(hasCellophane = true),
            ).isEmpty(),
        )
        assertTrue(
            TemplateValidator.validate(
                template(hasCellophane = false),
            ).isEmpty(),
        )
    }

    @Test
    fun `gloss dimensions and count must be positive`() {
        val errors = TemplateValidator.validate(
            template(glossLengthMm = 0.0, glossWidthMm = -5.0, perGloss = 0),
        )
        assertTrue("glossLengthMm" in errors)
        assertTrue("glossWidthMm" in errors)
        assertTrue("perGloss" in errors)
        assertTrue(
            TemplateValidator.validate(
                template(
                    glossLengthMm = 700.0,
                    glossWidthMm = 500.0,
                    perGloss = 6,
                ),
            ).isEmpty(),
        )
    }

    @Test
    fun `entered cellophane dimensions must be positive`() {
        val errors = TemplateValidator.validate(
            template(
                hasCellophane = true,
                cellophaneLengthMm = 0.0,
                cellophaneWidthMm = -1.0,
            ),
        )
        assertTrue("cellophaneLengthMm" in errors)
        assertTrue("cellophaneWidthMm" in errors)
        assertTrue(
            TemplateValidator.validate(
                template(
                    hasCellophane = true,
                    cellophaneLengthMm = 720.0,
                    cellophaneWidthMm = 520.0,
                ),
            ).isEmpty(),
        )
    }

    @Test
    fun `gloss cellophane and print type survive entity mapping`() {
        val original = template(
            glossLengthMm = 700.0,
            glossWidthMm = 500.5,
            perGloss = 6,
            hasCellophane = true,
            cellophaneLengthMm = 720.0,
            cellophaneWidthMm = 520.0,
            printType = "افست",
        ).copy(thicknessMm = 1.5, printCoating = "سلفون مات")
        val roundTripped = original.toEntity().toDomain()
        assertEquals(original.glossLengthMm, roundTripped.glossLengthMm)
        assertEquals(original.glossWidthMm, roundTripped.glossWidthMm)
        assertEquals(original.perGloss, roundTripped.perGloss)
        assertEquals(original.hasCellophane, roundTripped.hasCellophane)
        assertEquals(
            original.cellophaneLengthMm,
            roundTripped.cellophaneLengthMm,
        )
        assertEquals(
            original.cellophaneWidthMm,
            roundTripped.cellophaneWidthMm,
        )
        assertEquals(original.printType, roundTripped.printType)
        // داده قدیمی ضخامت و چاپ و روکش هم در نگاشت می‌ماند.
        assertEquals(1.5, roundTripped.thicknessMm ?: 0.0, 0.0)
        assertEquals("سلفون مات", roundTripped.printCoating)
    }

    @Test
    fun `unselected cellophane stays null in mapping`() {
        val roundTripped = template().toEntity().toDomain()
        assertEquals(null, roundTripped.hasCellophane)
        assertEquals(null, roundTripped.printType)
        assertEquals(null, roundTripped.perGloss)
    }
}
