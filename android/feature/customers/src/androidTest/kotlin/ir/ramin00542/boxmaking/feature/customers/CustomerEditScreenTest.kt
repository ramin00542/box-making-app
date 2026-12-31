package ir.ramin00542.boxmaking.feature.customers

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.customers.presentation.edit.CustomerEditScreen
import ir.ramin00542.boxmaking.feature.customers.presentation.edit.CustomerEditUiState
import org.junit.Rule
import org.junit.Test

/**
 * فرم مشتری تازه و ویرایش هر چهار فیلد تماس را دارد؛ این فیلدها زیر
 * نام و برند و با اسکرول دیده می‌شوند و نباید دوباره گم شوند.
 */
class CustomerEditScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun editFormShowsContactFields() {
        composeRule.setContent {
            BoxMakingTheme {
                CustomerEditScreen(
                    uiState = CustomerEditUiState(
                        customerId = 1,
                        name = "مشتری نمونه",
                        brand = "برند نمونه",
                        mobile = "09123456789",
                        phone = "02112345678",
                        address = "تهران، خیابان نمونه",
                        notes = "توضیح نمونه",
                    ),
                    onUpdate = {},
                    onSave = {},
                    onBack = {},
                )
            }
        }
        listOf("موبایل", "تلفن ثابت", "نشانی", "توضیحات").forEach { label ->
            composeRule.onNodeWithContentDescription(label)
                .performScrollTo()
                .assertIsDisplayed()
        }
    }
}
