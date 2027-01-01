package ir.ramin00542.boxmaking.feature.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.settings.presentation.SettingsScreen
import org.junit.Rule
import org.junit.Test

/** صفحه تنظیمات: تم، واحد پول و نام کارگاه دیده می‌شوند. */
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsSectionsAreDisplayed() {
        composeRule.setContent {
            BoxMakingTheme {
                SettingsScreen(
                    settings = AppSettings(),
                    onWorkshopNameChange = {},
                    onThemeModeChange = {},
                    onCurrencyUnitChange = {},
                    onDefaultBladeTypeChange = {},
                )
            }
        }
        composeRule.onNodeWithText("تنظیمات").assertIsDisplayed()
        // کارت خلاصه KPI بالای تنظیمات و وضعیت تم با نقطه و برچسب.
        composeRule.onNodeWithText("کارگاه جعبه‌سازی").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("تم سیستم").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("نام کارگاه").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("تم برنامه").performScrollTo().assertIsDisplayed()
        // «واحد پول» هم در خلاصه KPI است و هم برچسب انتخاب‌گر.
        composeRule.onAllNodesWithText("واحد پول").assertCountEquals(2)
    }
}
