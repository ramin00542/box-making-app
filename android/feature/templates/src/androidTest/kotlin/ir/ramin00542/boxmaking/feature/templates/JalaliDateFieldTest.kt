package ir.ramin00542.boxmaking.feature.templates

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.jalaliDisplayText
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import org.junit.Rule
import org.junit.Test

/** فیلد تاریخ: تقویم شمسی باز می‌شود و دکمه امروز تاریخ را انتخاب می‌کند. */
class JalaliDateFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun calendarOpensAndTodaySelects() {
        composeRule.setContent {
            BoxMakingTheme {
                var millis by remember { mutableStateOf<Long?>(null) }
                WorkshopDateField(
                    label = "تاریخ صدور",
                    millis = millis,
                    allowClear = true,
                    onSelect = { millis = it },
                )
            }
        }
        composeRule.onNodeWithText("انتخاب تاریخ").performClick()
        composeRule.onNodeWithText("امروز").assertIsDisplayed()
        composeRule.onNodeWithText("امروز").performClick()
        composeRule.onNodeWithText(
            jalaliDisplayText(System.currentTimeMillis()),
        ).assertIsDisplayed()
    }
}
