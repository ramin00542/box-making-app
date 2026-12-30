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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.CodePill
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DangerPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.MeasurePill
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

@Composable
fun TemplateDetailRoute(
    onBack: () -> Unit,
    onEditTemplate: (Long) -> Unit,
    viewModel: TemplateDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBack()
    }
    TemplateDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onEdit = { onEditTemplate(viewModel.templateId) },
        onDelete = viewModel::onDelete,
        onPhotoPathChange = viewModel::onPhotoPathChange,
        onToggleStarred = viewModel::onToggleStarred,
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
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val template = uiState.template
    BackHandler(enabled = uiState.isBusy) { }

    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = template?.name ?: "قالب برش",
            subtitle = template?.let { "کد ${it.code} · ${it.boxType}" }
                ?: "مشخصات قالب برش",
            onBack = { if (!uiState.isBusy) onBack() },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CodePill(text = template.code)
                TemplateStatusChip(status = template.status)
                MeasurePill(
                    text = template.dimensionsText?.let { "$it میلی‌متر" }
                        ?: "ابعاد ثبت نشده",
                )
                template.bladeType?.let { blade ->
                    MeasurePill(text = "تیغه ${blade.label}")
                }
                StarredTogglePill(
                    isStarred = template.isStarred,
                    enabled = !uiState.isBusy,
                    onToggle = onToggleStarred,
                )
            }

            uiState.actionError?.let { message ->
                Text(
                    text = message,
                    color = WorkshopColors.Danger,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }

            FormSection(title = "مشخصات قالب") {
                DetailRow(label = "کد قالب", value = template.code)
                DetailRow(label = "نام قالب", value = template.name)
                DetailRow(
                    label = "مشتری",
                    value = template.customerName ?: template.customerLabel
                        ?: "بدون مشتری",
                )
                DetailRow(label = "نوع جعبه", value = template.boxType)
                DetailRow(label = "وضعیت", value = template.status.label)
            }

            FormSection(title = "تیغ به تیغ قالب") {
                DetailRow(
                    label = "طول",
                    value = template.lengthMm.mmText(),
                )
                DetailRow(
                    label = "عرض",
                    value = template.widthMm.mmText(),
                )
                DetailRow(
                    label = "ارتفاع",
                    value = template.heightMm.mmText(),
                )
                DetailRow(
                    label = "نوع تیغه",
                    value = template.bladeType?.label ?: "ثبت نشده",
                )
            }

            FormSection(title = "اندازه ورق") {
                DetailRow(
                    label = "عرض ورق",
                    value = template.sheetWidthMm.mmText(),
                )
                DetailRow(
                    label = "طول ورق",
                    value = template.sheetHeightMm.mmText(),
                )
                DetailRow(
                    label = "تعداد در هر ورق",
                    value = template.perSheet?.toPersianText() ?: "ثبت نشده",
                )
            }

            if (!template.material.isNullOrBlank() ||
                template.thicknessMm != null ||
                !template.printCoating.isNullOrBlank()
            ) {
                FormSection(title = "جنس و چاپ") {
                    if (!template.material.isNullOrBlank()) {
                        DetailRow(label = "جنس مقوا یا کارتن", value = template.material)
                    }
                    if (template.thicknessMm != null) {
                        DetailRow(
                            label = "ضخامت",
                            value = template.thicknessMm.mmText(),
                        )
                    }
                    if (!template.printCoating.isNullOrBlank()) {
                        DetailRow(label = "چاپ و روکش", value = template.printCoating)
                    }
                }
            }

            FormSection(title = "نگهداری و ساخت") {
                DetailRow(
                    label = "محل نگهداری",
                    value = template.storageLocation ?: "ثبت نشده",
                )
                DetailRow(
                    label = "تاریخ ساخت",
                    value = template.madeAt?.let { formatPersianDate(it) }
                        ?: "ثبت نشده",
                )
                DetailRow(
                    label = "سازنده قالب",
                    value = template.maker ?: "ثبت نشده",
                )
                if (template.madeCost != null) {
                    DetailRow(label = "هزینه ساخت") {
                        RollingMoneyText(
                            amountToman = template.madeCost,
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                } else {
                    DetailRow(label = "هزینه ساخت", value = "ثبت نشده")
                }
                DetailRow(
                    label = "تعداد دفعات استفاده",
                    value = template.usageCount.toPersianText(),
                )
                if (template.lastUsedAt != null) {
                    DetailRow(
                        label = "آخرین استفاده",
                        value = formatPersianDate(template.lastUsedAt),
                    )
                }
                if (!template.tags.isNullOrBlank()) {
                    DetailRow(label = "برچسب‌ها", value = template.tags)
                }
                DetailRow(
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

            FormSection(title = "عکس یا نقشه قالب") {
                WorkshopPhotoField(
                    label = "عکس یا نقشه قالب",
                    photoPath = template.photoPath,
                    directoryName = "template-photos",
                    helper = "عکس قالب یا نقشه‌اش از گالری یا فایل انتخاب " +
                        "می‌شود و داخل برنامه نگه داشته می‌شود؛ حداکثر ۱۰ مگابایت.",
                    enabled = !uiState.isBusy,
                    // فایل قبلی بعد از ذخیره موفق مسیر تازه پاک می‌شود.
                    deleteFileOnRemove = false,
                    onPhotoPathChange = onPhotoPathChange,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryPillButton(
                    text = "ویرایش قالب",
                    onClick = onEdit,
                    enabled = !uiState.isBusy,
                    icon = Icons.Filled.Edit,
                    modifier = Modifier.weight(1f),
                )
                DangerPillButton(
                    text = "حذف",
                    onClick = { showDeleteConfirm = true },
                    enabled = !uiState.isBusy,
                    icon = Icons.Filled.Delete,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "حذف قالب",
            message = "قالب «${template?.name}» با کد ${template?.code} حذف شود؟ " +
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

@Composable
private fun TemplateStatusChip(status: TemplateStatus) {
    val (container, content) = when (status) {
        TemplateStatus.ACTIVE -> WorkshopColors.OkSoft to WorkshopColors.Ok
        TemplateStatus.REPAIR -> WorkshopColors.WarnSoft to WorkshopColors.Warn
        TemplateStatus.ARCHIVED -> WorkshopColors.NeutralSoft to WorkshopColors.Muted
        TemplateStatus.LOST -> WorkshopColors.DangerSoft to WorkshopColors.Danger
    }
    StatusChip(text = status.label, containerColor = container, contentColor = content)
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
            imageVector = if (isStarred) Icons.Filled.Star else Icons.Filled.StarBorder,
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
