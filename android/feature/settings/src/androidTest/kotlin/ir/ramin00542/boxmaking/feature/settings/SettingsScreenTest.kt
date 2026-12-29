package ir.ramin00542.boxmaking.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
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
        composeRule.onNodeWithText("نام کارگاه").assertIsDisplayed()
        composeRule.onNodeWithText("تم برنامه").assertIsDisplayed()
        composeRule.onNodeWithText("واحد پول").assertIsDisplayed()
    }
}
