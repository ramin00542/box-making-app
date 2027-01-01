package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** برچسب‌های تست رابط کاربری صفحه فهرست. */
object TemplateListTestTags {
    const val SEARCH_FIELD = "template_search_field"
    const val LIST = "template_list"
    const val EMPTY = "template_empty"
    const val ADD_BUTTON = "template_add_button"
    const val ALL_FILTER = "template_all_filter"
    const val STARRED_FILTER = "template_starred_filter"
    const val BOX_TYPE_FILTER = "template_box_type_filter"
    const val MORE_DETAILS = "template_more_details"
}

@Composable
fun TemplateListRoute(
    isActiveTab: Boolean = true,
    onOpenProfile: () -> Unit = {},
    onAddTemplate: () -> Unit,
    onOpenTemplate: (Long) -> Unit,
    onEditTemplate: (Long) -> Unit,
    viewModel: TemplateListViewModel = hiltViewModel(),
    // وضعیت اسکرول از بیرون پیجر نگه داشته می‌شود تا رفتن به تب دور
    // یا جزئیات و برگشت، جای فهرست را گم نکند.
    listState: LazyListState? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val starredOnly by viewModel.starredOnly.collectAsStateWithLifecycle()
    val boxTypeFilter by viewModel.boxTypeFilter.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    TemplateListScreen(
        isActiveTab = isActiveTab,
        onOpenProfile = onOpenProfile,
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onAddTemplate = onAddTemplate,
        onOpenTemplate = onOpenTemplate,
        onEditTemplate = onEditTemplate,
        starredOnly = starredOnly,
        onStarredOnlyChange = viewModel::onStarredOnlyChange,
        boxTypeFilter = boxTypeFilter,
        onBoxTypeFilterChange = viewModel::onBoxTypeFilterChange,
        onToggleStarred = viewModel::onToggleStarred,
        onDeleteTemplate = { template ->
            // عکس فقط بعد از موفقیت حذف دیتابیس پاک می‌شود؛ شکست حذف
            // قالب را با عکسش سر جایش نگه می‌دارد و خطا نشان داده می‌شود.
            viewModel.onDeleteTemplate(template) { deleted ->
                scope.launch(Dispatchers.IO) {
                    deleteWorkshopPhotoFile(context, deleted.photoPath)
                }
            }
        },
        onClearActionError = viewModel::clearActionError,
        listState = listState,
    )
}

@Composable
fun TemplateListScreen(
    isActiveTab: Boolean = true,
    onOpenProfile: () -> Unit = {},
    uiState: TemplateListUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddTemplate: () -> Unit,
    onOpenTemplate: (Long) -> Unit,
    onEditTemplate: (Long) -> Unit,
    onDeleteTemplate: (CuttingTemplate) -> Unit,
    starredOnly: Boolean = false,
    onStarredOnlyChange: (Boolean) -> Unit = {},
    boxTypeFilter: String? = null,
    onBoxTypeFilterChange: (String?) -> Unit = {},
    onToggleStarred: (CuttingTemplate) -> Unit = {},
    onClearActionError: () -> Unit = {},
    listState: LazyListState? = null,
) {
    // برگشت با جستجوی فعال اول جستجو را پاک می‌کند؛ خروج از برنامه
    // فقط از تب اصلی بدون جستجو است.
    BackHandler(enabled = isActiveTab && searchQuery.isNotBlank()) {
        onSearchQueryChange("")
    }
    // شناسه قالبِ در انتظار حذف ماندگار است تا مرگ پروسه گفت‌وگوی
    // تأیید را بی‌صدا نبندد؛ خود قالب از فهرست زنده خوانده می‌شود.
    var templateIdToDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    val templateToDelete = uiState.templates.firstOrNull {
        it.id == templateIdToDelete
    }
    // گزینه‌های کشویی نوع جعبه از کل قالب‌ها می‌آیند؛ اگر حالت
    // مستقیم بدون آن‌ها ساخته شده باشد از قالب‌های نمایشی خوانده
    // می‌شوند تا کشویی هیچ‌وقت بی‌گزینه نماند.
    val boxTypeOptions = uiState.availableBoxTypes.ifEmpty {
        availableBoxTypes(uiState.templates)
    }

    WorkshopListScaffold(
        title = "قالب‌های برش",
        subtitle = "میز برش و قالب‌های کارگاه",
        actionLabel = "قالب تازه",
        actionIcon = Icons.Filled.Add,
        onAction = onAddTemplate,
        actionTestTag = TemplateListTestTags.ADD_BUTTON,
        searchValue = searchQuery,
        onSearchValueChange = onSearchQueryChange,
        searchPlaceholder = "جستجو با کد، نام یا ابعاد",
        onOpenProfile = onOpenProfile,
        searchTestTag = TemplateListTestTags.SEARCH_FIELD,
        isActiveTab = isActiveTab,
        // در جستجو یا فیلتر بی‌نتیجه فقط دکمه افزودن حالت خالی
        // دیده می‌شود، نه هم‌زمان دکمه + شناور.
        hasData = !uiState.isLoading && uiState.hasAnyData &&
            uiState.templates.isNotEmpty(),
        extra = {
            // کادر بالای فهرست طبق نمونه: کلید دوحالته همه/ستاره‌دار
            // و زیرش کشویی نوع جعبه با شمار قالب. هر دو در حالت خالی
            // فیلتر هم دیده می‌شوند تا انتخاب قابل برگشت باشد و هیچ
            // نوار ثابت یا قاب دور بخش ندارند؛ با اسکرول مثل بقیه
            // کادر بالا جمع می‌شوند و صفحه‌کلید جستجو رویشان نمی‌افتد
            // چون بالای صفحه‌اند و کشویی هنگام بازشدن فوکوس را
            // کنار می‌زند.
            Column {
                TemplateSegmentedFilter(
                    starredOnly = starredOnly,
                    onStarredOnlyChange = onStarredOnlyChange,
                )
                Spacer(
                    modifier = Modifier.height(
                        WorkshopSizes.CompactChromeGap,
                    ),
                )
                TemplateBoxTypeFilterRow(
                    selectedBoxType = boxTypeFilter,
                    boxTypeOptions = boxTypeOptions,
                    shownCount = uiState.templates.size,
                    starredOnly = starredOnly,
                    onBoxTypeChange = onBoxTypeFilterChange,
                )
            }
        },
    ) {
        when {
            uiState.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }

            uiState.templates.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = WorkshopSizes.ScreenPadding)
                    .testTag(TemplateListTestTags.EMPTY),
            ) {
                EmptyState(
                    icon = Icons.Filled.Build,
                    title = when {
                        searchQuery.isNotBlank() -> "چیزی پیدا نشد"
                        starredOnly -> "قالب ستاره‌داری نیست"
                        boxTypeFilter != null ->
                            "قالبی با این نوع جعبه نیست"
                        else -> "هنوز قالبی ثبت نشده"
                    },
                    message = when {
                        searchQuery.isNotBlank() ->
                            "کد، نام یا مشتری دیگری را امتحان کن."
                        starredOnly ->
                            "با ستاره روی کارت قالب، قالب‌های پرکاربرد را " +
                                "اینجا جمع کن."
                        boxTypeFilter != null ->
                            "از کشویی بالا «همه نوع‌های جعبه» را انتخاب کن " +
                                "یا نوع دیگری را امتحان کن."
                        else ->
                            "با دکمه «قالب تازه» اولین قالب برش را ثبت کن."
                    },
                    actionLabel = "قالب تازه",
                    onAction = onAddTemplate,
                    actionTestTag = TemplateListTestTags.ADD_BUTTON,
                )
            }

            else -> LazyColumn(
                state = listState ?: rememberLazyListState(),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(TemplateListTestTags.LIST),
                contentPadding = PaddingValues(
                    start = WorkshopSizes.ScreenPadding,
                    end = WorkshopSizes.ScreenPadding,
                    bottom = WorkshopSizes.ListBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(
                    WorkshopSpacing.CardGap,
                ),
            ) {
                items(uiState.templates, key = { it.id }) { template ->
                    TemplateCard(
                        template = template,
                        onOpen = { onOpenTemplate(template.id) },
                        onEdit = { onEditTemplate(template.id) },
                        onDelete = { templateIdToDelete = template.id },
                        onToggleStarred = { onToggleStarred(template) },
                    )
                }
            }
        }
    }

    templateToDelete?.let { template ->
        ConfirmDialog(
            title = "حذف «${template.name}»؟",
            message = "قالب با کد ${template.code} حذف می‌شود. " +
                "این کار برگشت ندارد.",
            confirmText = "حذف کن",
            onConfirm = {
                onDeleteTemplate(template)
                templateIdToDelete = null
            },
            onDismiss = { templateIdToDelete = null },
        )
    }
    uiState.actionError?.let { message ->
        ConfirmDialog(
            title = "انجام نشد",
            message = message,
            confirmText = "باشه",
            onConfirm = onClearActionError,
            onDismiss = onClearActionError,
            dismissText = "بستن",
            confirmIsDanger = false,
        )
    }
}
