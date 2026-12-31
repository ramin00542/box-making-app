package ir.ramin00542.boxmaking.feature.templates

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import org.junit.Rule
import org.junit.Test

/** انتخاب‌گر برگه پایینی: باز می‌شود، گزینه را نشان می‌دهد و انتخاب را برمی‌گرداند. */
class WorkshopSelectorTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectorOpensSheetAndSelectsOption() {
        composeRule.setContent {
            BoxMakingTheme {
                var selected by remember { mutableStateOf("درب‌دار") }
                WorkshopDropdown(
                    label = "نوع جعبه",
                    selectedText = selected,
                    options = listOf("درب‌دار", "کشویی", "کیبوردی"),
                    onSelectIndex = { index ->
                        selected = listOf("درب‌دار", "کشویی", "کیبوردی")[index]
                    },
                )
            }
        }

        composeRule.onNodeWithText("درب‌دار").performClick()
        composeRule.onNodeWithText("کشویی").assertIsDisplayed()
        composeRule.onNodeWithText("کشویی").performClick()
        composeRule.onNodeWithText("کشویی").assertIsDisplayed()
    }
}
