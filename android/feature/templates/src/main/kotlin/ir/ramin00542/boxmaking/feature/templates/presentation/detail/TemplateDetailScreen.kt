package ir.ramin00542.boxmaking.feature.templates.presentation.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableFabBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiGrid
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.templates.presentation.StatusDotLabel

@Composable
fun TemplateDetailRoute(
    onBack: () -> Unit,
    onEditTemplate: (Long) -> Unit,
    viewModel: TemplateDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // برگشت خودکار بعد از حذف با برگشت دستی کاربر دوتا نمی‌شود.
    var backHandled by remember { mutableStateOf(false) }
    val backOnce: () -> Unit = {
        if (!backHandled) {
            backHandled = true
            onBack()
        }
    }
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) backOnce()
    }
    TemplateDetailScreen(
        uiState = uiState,
        onBack = backOnce,
        onEdit = { onEditTemplate(viewModel.templateId) },
        onDelete = viewModel::onDelete,
        onPhotoPathChange = viewModel::onPhotoPathChange,
        onToggleStarred = viewModel::onToggleStarred,
        onClearActionError = viewModel::clearActionError,
    )
}

/**
 * جزئیات نمایش قالب؛ زدن کارت قالب در فهرست همین صفحه را باز می‌کند و
 * ویرایش دکمه جدا دارد تا دیدن مشخصات قالب فرم ویرایش را باز نکند.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TemplateDetailScreen(
    uiState: TemplateDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPhotoPathChange: (String?) -> Unit,
    onToggleStarred: () -> Unit = {},
    onClearActionError: () -> Unit = {},
) {
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    val template = uiState.template
    BackHandler(enabled = uiState.isBusy) { }

    ScrollChromeContainer {
    Column(modifier = Modifier.fillMaxSize()) {
        CollapsibleChrome {
        CurvedHeader(
            title = template?.name ?: "قالب برش",
            subtitle = template?.let { "کد ${it.code} · ${it.boxType}" }
                ?: "مشخصات قالب برش",
            onBack = { if (!uiState.isBusy) onBack() },
            pill = true,
            modifier = Modifier.padding(
                horizontal = WorkshopSizes.ScreenPadding,
                vertical = WorkshopSizes.HeaderVerticalPadding,
            ),
        )
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }
        if (template == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "این قالب پیدا نشد.", color = WorkshopColors.Muted)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = WorkshopSpacing.ScreenHorizontal,
                    vertical = WorkshopSizes.SectionGap,
                ),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            // کارت قهرمان جزئیات: کد و نام بزرگ، وضعیت نقطه‌ای و
            // شاخص‌های اصلی مثل KPI نمونه.
            WorkshopCard {
                Text(
                    text = template.code,
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.KraftDeep,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TemplateStatusDot(status = template.status)
                    StarredTogglePill(
                        isStarred = template.isStarred,
                        enabled = !uiState.isBusy,
                        onToggle = onToggleStarred,
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                KpiPanel {
                    KpiGrid(
                        items = listOf(
                            "ابعاد" to (
                                template.dimensionsText?.let { "$it میلی‌متر" }
                                    ?: "ثبت نشده"
                                ),
                            "تیغه" to (template.bladeType?.label ?: "ثبت نشده"),
                            "مشتری" to (
                                template.customerLabel ?: template.customerName
                                    ?: "بدون مشتری"
                                ),
                            "محل نگهداری" to (
                                template.storageLocation ?: "ثبت نشده"
                                ),
                        ),
                    )
                }
            }

            FormSection(title = "مشخصات قالب") {
                KpiRow(label = "کد قالب", value = template.code)
                KpiRow(label = "نام قالب", value = template.name)
                KpiRow(
                    label = "مشتری",
                    value = template.customerName ?: template.customerLabel
                        ?: "بدون مشتری",
                )
                KpiRow(label = "نوع جعبه", value = template.boxType)
                KpiRow(label = "وضعیت", value = template.status.label)
            }

            FormSection(title = "تیغ به تیغ قالب") {
                KpiRow(
                    label = "طول",
                    value = template.lengthMm.mmText(),
                )
                KpiRow(
                    label = "عرض",
                    value = template.widthMm.mmText(),
                )
                KpiRow(
                    label = "ارتفاع",
                    value = template.heightMm.mmText(),
                )
                KpiRow(
                    label = "نوع تیغه",
                    value = template.bladeType?.label ?: "ثبت نشده",
                )
            }

            FormSection(title = "اندازه ورق") {
                KpiRow(
                    label = "عرض ورق",
                    value = template.sheetWidthMm.mmText(),
                )
                KpiRow(
                    label = "طول ورق",
                    value = template.sheetHeightMm.mmText(),
                )
                KpiRow(
                    label = "تعداد در هر ورق",
                    value = template.perSheet?.toPersianText() ?: "ثبت نشده",
                )
            }

            if (!template.material.isNullOrBlank() ||
                !template.printType.isNullOrBlank() ||
                template.thicknessMm != null ||
                !template.printCoating.isNullOrBlank()
            ) {
                FormSection(title = "جنس و چاپ (نوع چاپ)") {
                    if (!template.material.isNullOrBlank()) {
                        KpiRow(
                            label = "مقوا یا کارتن (چاپ)",
                            value = template.material,
                        )
                    }
                    if (!template.printType.isNullOrBlank()) {
                        KpiRow(label = "نوع چاپ", value = template.printType)
                    }
                    // ضخامت و چاپ و روکش از فرم حذف شده‌اند؛ مقدار قدیمی
                    // قالب‌های قبلی با برچسب روشن اینجا دیده می‌شود.
                    if (template.thicknessMm != null) {
                        KpiRow(
                            label = "ضخامت (قدیمی)",
                            value = template.thicknessMm.mmText(),
                        )
                    }
                    if (!template.printCoating.isNullOrBlank()) {
                        KpiRow(
                            label = "چاپ و روکش (قدیمی)",
                            value = template.printCoating,
                        )
                    }
                }
            }

            if (template.glossLengthMm != null ||
                template.glossWidthMm != null ||
                template.perGloss != null
            ) {
                FormSection(title = "اندازه گلاسه و مقوای خریداری‌شده") {
                    KpiRow(
                        label = "طول گلاسه",
                        value = template.glossLengthMm.mmText(),
                    )
                    KpiRow(
                        label = "عرض گلاسه",
                        value = template.glossWidthMm.mmText(),
                    )
                    KpiRow(
                        label = "از هر گلاسه چند عدد درمی‌آید",
                        value = template.perGloss?.toPersianText()
                            ?: "ثبت نشده",
                    )
                }
            }

            if (template.hasCellophane != null ||
                template.cellophaneLengthMm != null ||
                template.cellophaneWidthMm != null
            ) {
                FormSection(title = "سلفون") {
                    KpiRow(
                        label = "سلفون",
                        value = when (template.hasCellophane) {
                            true -> "دارد"
                            false -> "ندارد"
                            null -> "ثبت نشده"
                        },
                    )
                    if (template.hasCellophane == true) {
                        KpiRow(
                            label = "طول سلفون",
                            value = template.cellophaneLengthMm.mmText(),
                        )
                        KpiRow(
                            label = "عرض سلفون",
                            value = template.cellophaneWidthMm.mmText(),
                        )
                    }
                }
            }

            FormSection(title = "نگهداری و ساخت") {
                KpiRow(
                    label = "محل نگهداری",
                    value = template.storageLocation ?: "ثبت نشده",
                )
                KpiRow(
                    label = "تاریخ ساخت",
                    value = template.madeAt?.let { formatPersianDate(it) }
                        ?: "ثبت نشده",
                )
                KpiRow(
                    label = "سازنده قالب",
                    value = template.maker ?: "ثبت نشده",
                )
                if (template.madeCost != null) {
                    KpiRow(label = "هزینه ساخت") {
                        RollingMoneyText(
                            amountToman = template.madeCost,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    KpiRow(label = "هزینه ساخت", value = "ثبت نشده")
                }
                KpiRow(
                    label = "تعداد دفعات استفاده",
                    value = template.usageCount.toPersianText(),
                )
                if (template.lastUsedAt != null) {
                    KpiRow(
                        label = "آخرین استفاده",
                        value = formatPersianDate(template.lastUsedAt),
                    )
                }
                if (!template.tags.isNullOrBlank()) {
                    KpiRow(label = "برچسب‌ها", value = template.tags)
                }
                KpiRow(
                    label = "تاریخ ثبت در برنامه",
                    value = formatPersianDate(template.createdAt),
                )
            }

            if (!template.notes.isNullOrBlank()) {
                FormSection(title = "یادداشت") {
                    Text(
                        text = template.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WorkshopColors.Ink,
                    )
                }
            }

            // بخش عکس یا نقشه داخل مشخصات قالب می‌ماند و فقط نمایش
            // است؛ اقدام‌هایش در دکمه شناور اقدام‌هاست.
            FormSection(title = "عکس یا نقشه قالب") {
                TemplatePhotoDisplay(photoPath = template.photoPath)
            }

            Spacer(modifier = Modifier.height(ExpandableFabBottomPadding))
        }
    }
    if (template != null && !uiState.isLoading) {
        // ویرایش قالب، اقدام‌های عکس یا نقشه و حذف قالب در دکمه
        // شناور بازشونده سمت چپ پایین؛ هیچ اقدامی گم نشده است.
        TemplateDetailFab(
            photoPath = template.photoPath,
            enabled = !uiState.isBusy,
            onEdit = onEdit,
            onDeleteTemplateRequest = { showDeleteConfirm = true },
            onPhotoPathChange = onPhotoPathChange,
        )
    }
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
    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "حذف «${template?.name}»؟",
            message = "قالب با کد ${template?.code} حذف می‌شود. " +
                "عکس قالب هم از برنامه پاک می‌شود و این کار برگشت ندارد.",
            confirmText = "حذف کن",
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}

/** اندازه میلی‌متری با رقم فارسی، مثل «۲۰۰ میلی‌متر» یا «۰٫۵ میلی‌متر». */
private fun Double?.mmText(): String {
    if (this == null) return "ثبت نشده"
    val persian = "۰۱۲۳۴۵۶۷۸۹"
    val raw = if (this % 1.0 == 0.0) toLong().toString() else toString()
    val text = raw.map { ch ->
        when {
            ch.isDigit() -> persian[ch - '0']
            ch == '.' -> '٫'
            else -> ch
        }
    }.joinToString("")
    return "$text میلی‌متر"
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

/** قرص ستاره قالب در جزئیات؛ زدن آن ستاره را روشن یا خاموش می‌کند. */
@Composable
private fun StarredTogglePill(
    isStarred: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (isStarred) WorkshopColors.KraftSoft else WorkshopColors.Surface,
            )
            .border(
                width = 1.5.dp,
                color = if (isStarred) WorkshopColors.Kraft else WorkshopColors.Line,
                shape = RoundedCornerShape(50),
            )
            // هدف لمسی چیپ ستاره حداقل ۴۸dp است.
            .heightIn(min = 48.dp)
            .toggleable(
                value = isStarred,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onToggle() },
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (isStarred) Icons.Filled.Star else Icons.Filled.Star,
            contentDescription = null,
            tint = if (isStarred) WorkshopColors.KraftDeep else WorkshopColors.Muted,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (isStarred) "ستاره‌دار" else "ستاره‌دار کن",
            style = MaterialTheme.typography.labelLarge,
            color = if (isStarred) WorkshopColors.KraftDeep else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}
