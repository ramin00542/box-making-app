package ir.ramin00542.boxmaking.feature.templates

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.presentation.list.TemplateListScreen
import ir.ramin00542.boxmaking.feature.templates.presentation.list.TemplateListTestTags
import ir.ramin00542.boxmaking.feature.templates.presentation.list.TemplateListUiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TemplateListScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun listShowsTemplatesAndAddButtonWorks() {
        var addClicked = false
        var openedTemplateId: Long? = null
        composeRule.setContent {
            BoxMakingTheme {
                TemplateListScreen(
                    uiState = TemplateListUiState(
                        isLoading = false,
                        hasAnyData = true,
                        templates = listOf(
                            CuttingTemplate(
                                id = 1,
                                code = "D-1024",
                                name = "جعبه درب‌دار نمونه",
                                boxType = "درب‌دار",
                                lengthMm = 200.0,
                                widthMm = 150.0,
                                heightMm = 80.0,
                                storageLocation = "قفسه ۲، ردیف ۳",
                            ),
                        ),
                    ),
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddTemplate = { addClicked = true },
                    onOpenTemplate = { openedTemplateId = it },
                    onEditTemplate = {},
                    onDeleteTemplate = {},
                )
            }
        }

        composeRule.onNodeWithText("قالب‌های برش").assertIsDisplayed()
        composeRule.onNodeWithText("جعبه درب‌دار نمونه").assertIsDisplayed()
        composeRule.onNodeWithText("D-1024").assertIsDisplayed()
        // بازطراحی: کلید دوحالته، کشویی نوع جعبه با شمار و کارت فشرده.
        composeRule.onNodeWithText("همه قالب‌ها").assertIsDisplayed()
        composeRule.onNodeWithText("فقط ستاره‌دارها").assertIsDisplayed()
        composeRule.onNodeWithText("همه نوع‌های جعبه").assertIsDisplayed()
        composeRule.onNodeWithText("۱ قالب").assertIsDisplayed()
        composeRule.onNodeWithTag(TemplateListTestTags.SEARCH_FIELD).assertIsDisplayed()
        composeRule.onNodeWithTag(TemplateListTestTags.ADD_BUTTON).performClick()
        assertTrue(addClicked)
        composeRule.onNodeWithText("بدون مشتری · درب‌دار")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ابعاد").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۲۰۰×۱۵۰×۸۰ میلی‌متر").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("تیغه").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("فعال").assertIsDisplayed()
        // بقیه مشخصات فعلی در «جزئیات بیشتر» جمع‌شونده‌اند.
        composeRule.onNodeWithText("محل نگهداری").assertDoesNotExist()
        composeRule.onNodeWithContentDescription(
            "جزئیات بیشتر قالب جعبه درب‌دار نمونه",
        ).performScrollTo().performClick()
        composeRule.onNodeWithText("مشتری").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("نوع جعبه").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("محل نگهداری").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("قفسه ۲، ردیف ۳")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("استفاده").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۰ بار").performScrollTo().assertIsDisplayed()

        // زدن خود کارت جزئیات نمایش را باز می‌کند، نه ویرایش را.
        composeRule.onNodeWithContentDescription(
            "جزئیات بیشتر قالب جعبه درب‌دار نمونه",
        ).performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("جعبه درب‌دار نمونه")
            .performScrollTo().performClick()
        assertTrue(openedTemplateId == 1L)
    }

    @Test
    fun starButtonAndStarredFilterWork() {
        var toggledTemplateId: Long? = null
        var starredOnly: Boolean? = null
        composeRule.setContent {
            BoxMakingTheme {
                TemplateListScreen(
                    uiState = TemplateListUiState(
                        isLoading = false,
                        hasAnyData = true,
                        templates = listOf(
                            CuttingTemplate(
                                id = 1,
                                code = "D-1024",
                                name = "جعبه نمونه",
                                boxType = "درب‌دار",
                            ),
                        ),
                    ),
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddTemplate = {},
                    onOpenTemplate = {},
                    onEditTemplate = {},
                    onDeleteTemplate = {},
                    starredOnly = false,
                    onStarredOnlyChange = { starredOnly = it },
                    onToggleStarred = { toggledTemplateId = it.id },
                )
            }
        }

        composeRule.onNodeWithText("فقط ستاره‌دارها").assertIsDisplayed()
        composeRule.onNodeWithTag(TemplateListTestTags.STARRED_FILTER).performClick()
        assertTrue(starredOnly == true)

        composeRule.onNodeWithContentDescription("ستاره‌دار کردن قالب").performClick()
        assertTrue(toggledTemplateId == 1L)
    }

    @Test
    fun segmentedFilterAndBoxTypeDropdownWork() {
        var starredOnly: Boolean? = null
        var boxType: String? = "نشده"
        composeRule.setContent {
            BoxMakingTheme {
                TemplateListScreen(
                    uiState = TemplateListUiState(
                        isLoading = false,
                        hasAnyData = true,
                        availableBoxTypes = listOf("درب‌دار", "کشویی"),
                        templates = listOf(
                            CuttingTemplate(
                                id = 1,
                                code = "D-1",
                                name = "قالب درب‌دار",
                                boxType = "درب‌دار",
                                isStarred = true,
                            ),
                            CuttingTemplate(
                                id = 2,
                                code = "K-2",
                                name = "قالب کشویی",
                                boxType = "کشویی",
                            ),
                        ),
                    ),
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddTemplate = {},
                    onOpenTemplate = {},
                    onEditTemplate = {},
                    onDeleteTemplate = {},
                    starredOnly = true,
                    onStarredOnlyChange = { starredOnly = it },
                    onBoxTypeFilterChange = { boxType = it },
                )
            }
        }

        composeRule.onNodeWithText("۲ قالب ستاره‌دار").assertIsDisplayed()
        composeRule.onNodeWithTag(TemplateListTestTags.ALL_FILTER)
            .performClick()
        assertTrue(starredOnly == false)
        composeRule.onNodeWithTag(TemplateListTestTags.STARRED_FILTER)
            .performClick()
        assertTrue(starredOnly == true)

        // کشویی نوع جعبه برگه انتخاب را باز می‌کند و نوع را برمی‌گرداند.
        composeRule.onNodeWithTag(TemplateListTestTags.BOX_TYPE_FILTER)
            .assertIsDisplayed()
        composeRule.onNodeWithText("همه نوع‌های جعبه").performClick()
        composeRule.onNodeWithText("کشویی").assertIsDisplayed()
        composeRule.onNodeWithText("کشویی").performClick()
        assertTrue(boxType == "کشویی")
    }

    @Test
    fun emptyStateIsShownWhenThereAreNoTemplates() {
        composeRule.setContent {
            BoxMakingTheme {
                TemplateListScreen(
                    uiState = TemplateListUiState(isLoading = false, templates = emptyList()),
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddTemplate = {},
                    onOpenTemplate = {},
                    onEditTemplate = {},
                    onDeleteTemplate = {},
                )
            }
        }

        composeRule.onNodeWithTag(TemplateListTestTags.EMPTY).assertIsDisplayed()
        composeRule.onNodeWithText("هنوز قالبی ثبت نشده").assertIsDisplayed()
    }

    @Test
    fun editAndDeleteIconsWorkWithoutOpeningDetail() {
        var editedTemplateId: Long? = null
        var deletedTemplateId: Long? = null
        var openedTemplateId: Long? = null
        composeRule.setContent {
            BoxMakingTheme {
                TemplateListScreen(
                    uiState = TemplateListUiState(
                        isLoading = false,
                        hasAnyData = true,
                        templates = listOf(
                            CuttingTemplate(
                                id = 7,
                                code = "D-7",
                                name = "قالب نمونه",
                                boxType = "درب‌دار",
                            ),
                        ),
                    ),
                    searchQuery = "",
                    onSearchQueryChange = {},
                    onAddTemplate = {},
                    onOpenTemplate = { openedTemplateId = it },
                    onEditTemplate = { editedTemplateId = it },
                    onDeleteTemplate = { deletedTemplateId = it.id },
                )
            }
        }

        composeRule.onNodeWithContentDescription("ویرایش قالب")
            .performScrollTo().performClick()
        assertTrue(editedTemplateId == 7L)
        assertTrue(openedTemplateId == null)

        composeRule.onNodeWithContentDescription("حذف قالب")
            .performScrollTo().performClick()
        composeRule.onNodeWithText("حذف کن").assertIsDisplayed()
        composeRule.onNodeWithText("حذف کن").performClick()
        assertTrue(deletedTemplateId == 7L)
        assertTrue(openedTemplateId == null)
    }
}
