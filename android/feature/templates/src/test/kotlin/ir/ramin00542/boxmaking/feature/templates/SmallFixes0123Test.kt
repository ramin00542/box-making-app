package ir.ramin00542.boxmaking.feature.templates

import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.templateCustomerNameForSave
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SmallFixes0123Test {

    @Test
    fun dimensionsTextHasNoFloatNoiseOrScientificNotation() {
        val template = CuttingTemplate(
            code = "D-1",
            name = "جعبه",
            boxType = "درب‌دار",
            lengthMm = 0.1 + 0.2,
            widthMm = 12.5,
            heightMm = 200.0,
        )
        assertEquals("۰٫۳×۱۲٫۵×۲۰۰", template.dimensionsText)
    }

    @Test
    fun removingRegisteredCustomerDoesNotTurnSnapshotIntoFreeText() {
        assertNull(
            templateCustomerNameForSave(
                formCustomerName = "علی · برند",
                formCustomerId = null,
                existingCustomerName = "علی · برند",
                existingCustomerId = 5,
            ),
        )
        // متن تازه‌ای که کاربر خودش نوشته می‌ماند.
        assertEquals(
            "مشتری تازه",
            templateCustomerNameForSave(
                formCustomerName = "مشتری تازه",
                formCustomerId = null,
                existingCustomerName = "علی · برند",
                existingCustomerId = 5,
            ),
        )
        assertEquals(
            "متن آزاد",
            templateCustomerNameForSave("متن آزاد", null, null, null),
        )
    }
}
