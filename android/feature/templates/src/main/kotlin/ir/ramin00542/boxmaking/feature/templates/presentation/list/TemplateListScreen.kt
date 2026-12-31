package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.presentation.MinimalSectionLabel
import ir.ramin00542.boxmaking.feature.templates.presentation.StatusDotLabel
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

/** برچسب‌های تست رابط کاربری صفحه فهرست. */
object TemplateListTestTags {
    const val SEARCH_FIELD = "template_search_field"
    const val LIST = "template_list"
    const val EMPTY = "template_empty"
    const val ADD_BUTTON = "template_add_button"
    const val STARRED_FILTER = "template_starred_filter"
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
            // فیلتر ستاره‌دارها کنار جستجو؛ روی نتیجه جستجو اعمال می‌شود.
            StarredFilterChip(
                selected = starredOnly,
                onSelectedChange = onStarredOnlyChange,
            )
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
                        else -> "هنوز قالبی ثبت نشده"
                    },
                    message = when {
                        searchQuery.isNotBlank() ->
                            "کد، نام یا مشتری دیگری را امتحان کن."
                        starredOnly ->
                            "با ستاره روی کارت قالب، قالب‌های پرکاربرد را " +
                                "اینجا جمع کن."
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
                verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
            ) {
                item { MinimalSectionLabel(text = "همه قالب‌ها") }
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

/**
 * کارت فشرده قالب: نقشه ترسیم خیلی کوچک کنار شاخص‌هاست و کارت کوتاه
 * شده، ولی هیچ اطلاعاتی حذف نشده؛ کد، نام، وضعیت، ابعاد، تیغه،
 * مشتری، محل نگهداری، نوع جعبه و استفاده همه می‌مانند و ستاره و
 * ویرایش و حذف با هدف لمسی ۴۸ سر جایشان‌اند. زدن خود کارت جزئیات
 * را باز می‌کند.
 */
@Composable
private fun TemplateCard(
    template: CuttingTemplate,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleStarred: () -> Unit,
) {
    val customer = template.customerLabel ?: template.customerName ?: "بدون مشتری"
    WorkshopCard(onClick = onOpen) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = template.code,
                        style = MaterialTheme.typography.labelLarge,
                        color = WorkshopColors.KraftDeep,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    TemplateStatusDot(status = template.status)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SmallIconButton(
                icon = Icons.Filled.Star,
                description = if (template.isStarred) {
                    "برداشتن ستاره قالب"
                } else {
                    "ستاره‌دار کردن قالب"
                },
                tint = if (template.isStarred) {
                    WorkshopColors.KraftDeep
                } else {
                    WorkshopColors.Muted
                },
                onClick = onToggleStarred,
            )
            SmallIconButton(
                icon = Icons.Filled.Edit,
                description = "ویرایش قالب",
                tint = WorkshopColors.Muted,
                onClick = onEdit,
            )
            SmallIconButton(
                icon = Icons.Filled.Delete,
                description = "حذف قالب",
                tint = WorkshopColors.Danger,
                onClick = onDelete,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            // نقشه قالب کوچک و کنار اطلاعات است، نه قاب بزرگ بالای کارت.
            DieSketch(
                modifier = Modifier
                    .size(width = 92.dp, height = 64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(WorkshopColors.Surface2)
                    .border(1.dp, WorkshopColors.Line, RoundedCornerShape(16.dp)),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                CompactInfoPair(
                    firstLabel = "ابعاد",
                    firstValue = template.dimensionsText?.let { "$it میلی‌متر" }
                        ?: "ثبت نشده",
                    secondLabel = "تیغه",
                    secondValue = template.bladeType?.label ?: "ثبت نشده",
                )
                CompactInfoPair(
                    firstLabel = "مشتری",
                    firstValue = customer,
                    secondLabel = "محل نگهداری",
                    secondValue = template.storageLocation ?: "ثبت نشده",
                )
                CompactInfoPair(
                    firstLabel = "نوع جعبه",
                    firstValue = template.boxType,
                    secondLabel = "استفاده",
                    secondValue = "${template.usageCount.toPersianText()} بار",
                )
            }
        }
    }
}

/** دو شاخص فشرده کنار هم در کارت قالب؛ برچسب کوچک و مقدار خوانا. */
@Composable
private fun CompactInfoPair(
    firstLabel: String,
    firstValue: String,
    secondLabel: String,
    secondValue: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CompactInfoItem(firstLabel, firstValue, Modifier.weight(1f))
        CompactInfoItem(secondLabel, secondValue, Modifier.weight(1f))
    }
}

@Composable
private fun CompactInfoItem(label: String, value: String, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SmallIconButton(
    icon: ImageVector,
    description: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = description
            }
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** نقشه خط برش منحنی روی کارت، مثل اسکچ نسخه وب. */
@Composable
private fun DieSketch(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 4.5f)
        val dashed = Stroke(
            width = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
        )
        val left = size.width * 0.24f
        val right = size.width * 0.76f
        val top = size.height * 0.20f
        val bottom = size.height * 0.74f
        drawRoundRect(
            color = WorkshopColors.Kraft,
            topLeft = Offset(left, top),
            size = Size(right - left, bottom - top),
            cornerRadius = CornerRadius(18f, 18f),
            style = stroke,
        )
        val curve = Path().apply {
            moveTo(left, top + (bottom - top) * 0.28f)
            quadraticTo(
                size.width / 2f,
                top + (bottom - top) * 0.05f,
                right,
                top + (bottom - top) * 0.28f,
            )
        }
        drawPath(curve, color = WorkshopColors.Kraft, style = dashed)
        listOf(0.38f, 0.62f).forEach { fraction ->
            val x = size.width * fraction
            drawLine(
                color = WorkshopColors.Kraft,
                start = Offset(x, top),
                end = Offset(x, bottom),
                strokeWidth = 3f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
            )
        }
        drawCircle(
            color = WorkshopColors.Kraft,
            radius = 5f,
            center = Offset(size.width / 2f, (top + bottom) / 2f),
            style = stroke,
        )
        val rulerY = size.height * 0.90f
        drawLine(
            color = WorkshopColors.Kraft.copy(alpha = 0.6f),
            start = Offset(size.width * 0.14f, rulerY),
            end = Offset(size.width * 0.86f, rulerY),
            strokeWidth = 3f,
        )
    }
}

/** وضعیت قالب با نقطه و برچسب، به زبان نمونه. */
@Composable
private fun TemplateStatusDot(status: TemplateStatus) {
    val color = when (status) {
        TemplateStatus.ACTIVE -> WorkshopColors.Ok
        TemplateStatus.REPAIR -> WorkshopColors.Warn
        TemplateStatus.ARCHIVED -> WorkshopColors.Muted
        TemplateStatus.LOST -> WorkshopColors.Danger
    }
    StatusDotLabel(text = status.label, color = color)
}

/** چیپ «فقط ستاره‌دارها» زیر جستجو؛ روشن‌شده‌اش سبز کارگاه است. */
@Composable
private fun StarredFilterChip(
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) WorkshopColors.KraftSoft else WorkshopColors.Surface,
            )
            .border(
                width = 1.5.dp,
                color = if (selected) WorkshopColors.Kraft else WorkshopColors.Line,
                shape = RoundedCornerShape(50),
            )
            // هدف لمسی چیپ حداقل ۴۸dp است.
            .heightIn(min = 48.dp)
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = onSelectedChange,
            )
            .testTag(TemplateListTestTags.STARRED_FILTER)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = if (selected) WorkshopColors.KraftDeep else WorkshopColors.Muted,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "فقط ستاره‌دارها",
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) WorkshopColors.KraftDeep else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}
