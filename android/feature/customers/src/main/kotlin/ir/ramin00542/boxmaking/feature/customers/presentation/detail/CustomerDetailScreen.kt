package ir.ramin00542.boxmaking.feature.customers.presentation.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.CodePill
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.CustomerAvatar
import ir.ramin00542.boxmaking.core.designsystem.component.DangerPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.MeasurePill
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SectionTitle
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SummaryChip
import ir.ramin00542.boxmaking.core.designsystem.component.SummaryMoneyChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoiceSummary
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerTemplateSummary

@Composable
fun CustomerDetailRoute(
    onBack: () -> Unit,
    onEditCustomer: (Long) -> Unit,
    onOpenTemplate: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
    onNewInvoice: (Long) -> Unit,
    viewModel: CustomerDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onBack()
    }
    CustomerDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onEdit = { onEditCustomer(viewModel.customerId) },
        onDelete = viewModel::onDelete,
        onOpenTemplate = onOpenTemplate,
        onOpenInvoice = onOpenInvoice,
        onNewInvoice = { onNewInvoice(viewModel.customerId) },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomerDetailScreen(
    uiState: CustomerDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenTemplate: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
    onNewInvoice: () -> Unit,
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val customer = uiState.customer
    BackHandler(enabled = uiState.isBusy) { }

    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = customer?.name ?: "مشتری",
            subtitle = customer?.brand ?: "مشخصات و حساب مشتری",
            onBack = { if (!uiState.isBusy) onBack() },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }
        if (customer == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "این مشتری پیدا نشد.", color = WorkshopColors.Muted)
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
                SummaryMoneyChip(
                    label = "مانده حساب",
                    amountToman = uiState.invoices.totalRemaining,
                    unit = LocalCurrencyUnit.current,
                    emphasized = true,
                )
                SummaryChip(
                    text = "${uiState.templates.size.toPersianText()} قالب · " +
                        "${uiState.invoices.invoices.size.toPersianText()} سند",
                )
            }

            FormSection(title = "مشخصات مشتری") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CustomerAvatar(name = customer.name)
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = customer.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "ثبت ${formatPersianDate(customer.createdAt)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = WorkshopColors.Muted,
                        )
                    }
                }
                DetailRow(
                    label = "موبایل",
                    value = customer.mobile?.toPersianDigits() ?: "ثبت نشده",
                )
                DetailRow(
                    label = "تلفن ثابت",
                    value = customer.phone?.toPersianDigits() ?: "ثبت نشده",
                )
                DetailRow(label = "نشانی", value = customer.address ?: "ثبت نشده")
                if (!customer.notes.isNullOrBlank()) {
                    DetailRow(label = "توضیحات", value = customer.notes)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryPillButton(
                    text = "ویرایش مشتری",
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

            SectionTitle(text = "قالب‌های این مشتری")
            if (uiState.templates.isEmpty()) {
                Text(
                    text = "هنوز قالبی به این مشتری وصل نشده است.",
                    color = WorkshopColors.Muted,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            } else {
                uiState.templates.forEach { template ->
                    CustomerTemplateCard(
                        template = template,
                        onClick = { onOpenTemplate(template.id) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionTitle(text = "فاکتورهای این مشتری", modifier = Modifier.weight(1f))
                GhostPillButton(
                    text = "فاکتور تازه",
                    onClick = onNewInvoice,
                    icon = Icons.Filled.Add,
                )
            }
            if (uiState.invoices.invoices.isEmpty()) {
                Text(
                    text = "هنوز فاکتوری برای این مشتری صادر نشده است.",
                    color = WorkshopColors.Muted,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            } else {
                uiState.invoices.invoices.forEach { invoice ->
                    CustomerInvoiceCard(
                        invoice = invoice,
                        onClick = { onOpenInvoice(invoice.id) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "حذف مشتری",
            message = "مشتری «${customer?.name}» حذف شود؟ قالب‌ها و فاکتورهایش " +
                "حذف نمی‌شوند و فقط اتصالشان جدا می‌شود.",
            confirmText = "حذف کن",
            onConfirm = {
                showDeleteConfirm = false
                onDelete()
            },
            onDismiss = { showDeleteConfirm = false },
        )
    }
}

@Composable
private fun CustomerTemplateCard(
    template: CustomerTemplateSummary,
    onClick: () -> Unit,
) {
    WorkshopCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CodePill(text = template.code)
            Spacer(modifier = Modifier.width(10.dp))
            val (label, container, content) = when (template.statusValue) {
                "repair" -> Triple("در تعمیر", WorkshopColors.WarnSoft, WorkshopColors.Warn)
                "archived" -> Triple("بایگانی", WorkshopColors.NeutralSoft, WorkshopColors.Muted)
                "lost" -> Triple("گم‌شده", WorkshopColors.DangerSoft, WorkshopColors.Danger)
                else -> Triple("فعال", WorkshopColors.OkSoft, WorkshopColors.Ok)
            }
            StatusChip(text = label, containerColor = container, contentColor = content)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = template.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            text = "${template.boxType} · محل نگهداری: " +
                (template.storageLocation ?: "ثبت نشده"),
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Muted,
        )
        Spacer(modifier = Modifier.height(10.dp))
        MeasurePill(
            text = template.dimensionsText?.let { "$it میلی‌متر" } ?: "ابعاد ثبت نشده",
        )
    }
}

@Composable
private fun CustomerInvoiceCard(
    invoice: CustomerInvoiceSummary,
    onClick: () -> Unit,
) {
    WorkshopCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CodePill(text = invoice.number.toPersianDigits())
            Spacer(modifier = Modifier.width(10.dp))
            val (label, container, content) = when (invoice.statusValue) {
                "issued" -> Triple("صادرشده", WorkshopColors.WarnSoft, WorkshopColors.Warn)
                "partial" -> Triple("مانده دارد", WorkshopColors.WarnSoft, WorkshopColors.Warn)
                "paid" -> Triple("پرداخت‌شده", WorkshopColors.OkSoft, WorkshopColors.Ok)
                "cancelled" -> Triple("لغوشده", WorkshopColors.DangerSoft, WorkshopColors.Danger)
                else -> Triple("پیش‌نویس", WorkshopColors.NeutralSoft, WorkshopColors.Muted)
            }
            StatusChip(text = label, containerColor = container, contentColor = content)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = (if (invoice.typeValue == "proforma") "پیش‌فاکتور" else "فاکتور") +
                " · ${formatPersianDate(invoice.issuedAt)} · " +
                "${invoice.itemCount.toPersianText()} ردیف",
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Muted,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "جمع کل ", fontWeight = FontWeight.Bold)
                RollingMoneyText(
                    amountToman = invoice.total,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (invoice.remaining > 0 &&
                invoice.statusValue != "cancelled" &&
                invoice.statusValue != "draft"
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "مانده ",
                        color = WorkshopColors.Warn,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    RollingMoneyText(
                        amountToman = invoice.remaining,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.bodyLarge,
                        color = WorkshopColors.Warn,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            } else if (invoice.statusValue == "paid") {
                Text(
                    text = "تسویه‌شده",
                    color = WorkshopColors.Ok,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
