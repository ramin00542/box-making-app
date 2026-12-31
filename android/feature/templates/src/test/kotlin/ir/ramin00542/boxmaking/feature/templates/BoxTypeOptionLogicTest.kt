package ir.ramin00542.boxmaking.feature.templates

import ir.ramin00542.boxmaking.feature.templates.data.repository.CustomOptionItem
import ir.ramin00542.boxmaking.feature.templates.data.repository.normalizeCustomOptionValue
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.boxTypeFormValues
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.displayBoxTypeValue
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.effectiveBoxTypeValue
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.isOrphanBoxTypeValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** منطق خالص لیست «نوع جعبه» ساخته کاربر و حفظ مقدار قالب‌های قبلی. */
class BoxTypeOptionLogicTest {

    private fun option(id: Long, value: String) =
        CustomOptionItem(id = id, value = value, sortOrder = id.toInt())

    @Test
    fun `option text is trimmed and arabic letters become persian`() {
        assertEquals("درب‌دار کشویی", normalizeCustomOptionValue("  درب‌دار   کشویی "))
        assertEquals("کیبوردی", normalizeCustomOptionValue("كيبوردي"))
        assertEquals("", normalizeCustomOptionValue("   "))
    }

    @Test
    fun `legacy other value reads the user text`() {
        assertEquals("بالشتی", effectiveBoxTypeValue("سایر", "بالشتی"))
        assertEquals("درب‌دار", effectiveBoxTypeValue("درب‌دار", ""))
        assertEquals("", effectiveBoxTypeValue("", ""))
    }

    @Test
    fun `stored other without separate text stays other`() {
        assertEquals("سایر", effectiveBoxTypeValue("سایر", ""))
        assertEquals("سایر" to "سایر", boxTypeFormValues("سایر"))
        assertEquals("کشویی" to "", boxTypeFormValues("کشویی"))
    }

    @Test
    fun `new template without a choice shows empty, not the old default`() {
        assertEquals(
            "",
            displayBoxTypeValue(
                isNewTemplate = true,
                effectiveValue = "درب‌دار",
                options = emptyList(),
                userChoseValue = false,
            ),
        )
    }

    @Test
    fun `user-made option with the old default name shows normally`() {
        assertEquals(
            "درب‌دار",
            displayBoxTypeValue(
                isNewTemplate = true,
                effectiveValue = "درب‌دار",
                options = listOf(option(1, "درب‌دار")),
                userChoseValue = false,
            ),
        )
        assertEquals(
            "درب‌دار",
            displayBoxTypeValue(
                isNewTemplate = true,
                effectiveValue = "درب‌دار",
                options = emptyList(),
                userChoseValue = true,
            ),
        )
    }

    @Test
    fun `existing template value outside the list is preserved`() {
        assertEquals(
            "درب‌دار",
            displayBoxTypeValue(
                isNewTemplate = false,
                effectiveValue = "درب‌دار",
                options = emptyList(),
                userChoseValue = false,
            ),
        )
        assertEquals(
            "بالشتی",
            displayBoxTypeValue(
                isNewTemplate = false,
                effectiveValue = "بالشتی",
                options = listOf(option(1, "کشویی")),
                userChoseValue = false,
            ),
        )
    }

    @Test
    fun `orphan detection only for values missing from the list`() {
        val options = listOf(option(1, "کشویی"))
        assertTrue(isOrphanBoxTypeValue("بالشتی", options))
        assertFalse(isOrphanBoxTypeValue("کشویی", options))
        assertFalse(isOrphanBoxTypeValue("", options))
    }
}
