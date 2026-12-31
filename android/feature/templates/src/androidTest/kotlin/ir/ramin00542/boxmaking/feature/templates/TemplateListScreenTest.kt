package ir.ramin00542.boxmaking.feature.templates

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
        // کارت تازه: شاخص‌های KPI و وضعیت نقطه‌ای روی کارت هستند.
        composeRule.onNodeWithText("ابعاد").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("۲۰۰×۱۵۰×۸۰ میلی‌متر").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("محل نگهداری").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("فعال").assertIsDisplayed()
        composeRule.onNodeWithTag(TemplateListTestTags.SEARCH_FIELD).assertIsDisplayed()

        composeRule.onNodeWithTag(TemplateListTestTags.ADD_BUTTON).performClick()
        assertTrue(addClicked)

        // زدن خود کارت جزئیات نمایش را باز می‌کند، نه ویرایش را.
        composeRule.onNodeWithText("جعبه درب‌دار نمونه").performClick()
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

        composeRule.onNodeWithContentDescription("ویرایش قالب").performClick()
        assertTrue(editedTemplateId == 7L)
        assertTrue(openedTemplateId == null)

        composeRule.onNodeWithContentDescription("حذف قالب").performClick()
        composeRule.onNodeWithText("حذف قالب").assertIsDisplayed()
        composeRule.onNodeWithText("حذف کن").performClick()
        assertTrue(deletedTemplateId == 7L)
        assertTrue(openedTemplateId == null)
    }
}
