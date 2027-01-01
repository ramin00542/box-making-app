package ir.ramin00542.boxmaking.feature.customers.presentation.detail

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.CustomerAvatar
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableActionFab
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableFabAction
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableFabBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerInvoiceSummary
import ir.ramin00542.boxmaking.feature.customers.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.customers.presentation.customerDeleteMessage
import ir.ramin00542.boxmaking.feature.customers.presentation.customerNeedsSecondDeleteConfirm
import ir.ramin00542.boxmaking.feature.customers.presentation.MinimalSectionLabel
import ir.ramin00542.boxmaking.feature.customers.presentation.StatusDotLabel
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
    CustomerDetailScreen(
        uiState = uiState,
        onBack = backOnce,
        onEdit = { onEditCustomer(viewModel.customerId) },
        onDelete = viewModel::onDelete,
        onOpenTemplate = onOpenTemplate,
        onOpenInvoice = onOpenInvoice,
        onNewInvoice = { onNewInvoice(viewModel.customerId) },
        onClearActionError = viewModel::clearActionError,
    )
}

@Composable
fun CustomerDetailScreen(
    uiState: CustomerDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenTemplate: (Long) -> Unit,
    onOpenInvoice: (Long) -> Unit,
    onNewInvoice: () -> Unit,
    onClearActionError: () -> Unit = {},
) {
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    var deleteSecondConfirm by rememberSaveable { mutableStateOf(false) }
    val customer = uiState.customer
    val context = LocalContext.current
    // بستانکاری قابل اعمال از دامنه می‌آید: اضافه‌پرداخت فاکتورهای
    // صادرشده منهای بستانکاری اعمال‌شده روی سندهای دیگر، پس بعد از
    // اعمال بستانکاری دوباره شمرده نمی‌شود.
    val customerCredit = uiState.invoices.availableCredit
    val customerBalance = uiState.invoices.balance
    BackHandler(enabled = uiState.isBusy) { }

    ScrollChromeContainer {
    // سربرگ جزو محتوای اسکرول‌شونده است؛ نوار ثابت بالای صفحه نیست
    // و محتوا زیر آن بریده نمی‌شود.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        CurvedHeader(
            title = customer?.name ?: "مشتری",
            subtitle = customer?.brand ?: "مشخصات و حساب مشتری",
            onBack = { if (!uiState.isBusy) onBack() },
            pill = true,
            modifier = Modifier.padding(
                horizontal = WorkshopSizes.ScreenPadding,
                vertical = WorkshopSizes.HeaderVerticalPadding,
            ),
        )

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(420.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }
        if (customer == null) {
            Box(modifier = Modifier.fillMaxWidth().height(420.dp), contentAlignment = Alignment.Center) {
                Text(text = "این مشتری پیدا نشد.", color = WorkshopColors.Muted)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = WorkshopSpacing.ScreenHorizontal,
                    vertical = WorkshopSizes.SectionGap,
                ),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            // کارت قهرمان مشتری: نام بزرگ، وضعیت مانده نقطه‌ای و
            // شاخص‌های حساب مثل KPI نمونه با رقم غلتان.
            WorkshopCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CustomerAvatar(name = customer.name)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = customer.displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = WorkshopColors.Ink,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusDotLabel(
                            text = when {
                                customerBalance < 0 -> "بستانکار است"
                                customerBalance > 0 -> "مانده دارد"
                                else -> "بدون مانده"
                            },
                            color = if (customerBalance > 0) {
                                WorkshopColors.Warn
                            } else {
                                WorkshopColors.Ok
                            },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiRow(
                        label = if (customerBalance < 0) {
                            "بستانکاری حساب"
                        } else {
                            "مانده حساب"
                        },
                        amountToman = if (customerBalance < 0) {
                                -customerBalance
                            } else {
                                customerBalance
                            },
                    ) {
                        RollingMoneyText(
                            amountToman = if (customerBalance < 0) {
                                -customerBalance
                            } else {
                                customerBalance
                            },
                            unit = LocalCurrencyUnit.current,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (customerBalance > 0) {
                                WorkshopColors.Warn
                            } else {
                                WorkshopColors.Ok
                            },
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                    if (customerCredit > 0) {
                        KpiRow(label = "بستانکاری قابل اعمال",
                            amountToman = customerCredit,
                        ) {
                            RollingMoneyText(
                                amountToman = customerCredit,
                                unit = LocalCurrencyUnit.current,
                                style = MaterialTheme.typography.titleMedium,
                                color = WorkshopColors.Ok,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                    KpiRow(
                        label = "قالب‌ها",
                        value = "${uiState.templates.size.toPersianText()} قالب",
                    )
                    KpiRow(
                        label = "سندها",
                        value = "${uiState.invoices.invoices.size.toPersianText()} سند",
                    )
                    KpiRow(
                        label = "ثبت در برنامه",
                        value = formatPersianDate(customer.createdAt),
                    )
                }
            }

            FormSection(title = "مشخصات مشتری") {
                KpiRow(
                    label = "موبایل",
                    value = customer.mobile?.toPersianDigits() ?: "ثبت نشده",
                )
                KpiRow(
                    label = "تلفن ثابت",
                    value = customer.phone?.toPersianDigits() ?: "ثبت نشده",
                )
                KpiRow(label = "نشانی", value = customer.address ?: "ثبت نشده")
                if (!customer.notes.isNullOrBlank()) {
                    KpiRow(label = "توضیحات", value = customer.notes)
                }
            }

            MinimalSectionLabel(text = "قالب‌های این مشتری")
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

            MinimalSectionLabel(text = "فاکتورهای این مشتری")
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
            Spacer(modifier = Modifier.height(ExpandableFabBottomPadding))
        }
    }
    if (customer != null && !uiState.isLoading) {
        val phone = customer.mobile?.takeIf { it.isNotBlank() }
            ?: customer.phone?.takeIf { it.isNotBlank() }
        // همه اقدام‌های مشتری در دکمه شناور بازشونده سمت چپ پایین؛
        // هیچ اقدامی از صفحه حذف نشده است.
        ExpandableActionFab(
            contentDescription = "اقدام‌های مشتری",
            enabled = !uiState.isBusy,
            actions = listOf(
                ExpandableFabAction(
                    label = "فاکتور تازه",
                    icon = Icons.Filled.Add,
                    onClick = onNewInvoice,
                    enabled = !uiState.isBusy,
                    isPrimary = true,
                ),
                ExpandableFabAction(
                    label = "ویرایش مشتری",
                    icon = Icons.Filled.Edit,
                    onClick = onEdit,
                    enabled = !uiState.isBusy,
                ),
                ExpandableFabAction(
                    label = if (phone == null) {
                        "تماس (شماره ثبت نشده)"
                    } else {
                        "تماس با مشتری"
                    },
                    icon = Icons.Filled.Call,
                    onClick = {
                        if (phone != null) {
                            context.startActivity(
                                Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.parse("tel:$phone"),
                                ),
                            )
                        }
                    },
                    enabled = phone != null && !uiState.isBusy,
                ),
                ExpandableFabAction(
                    label = "حذف مشتری",
                    icon = Icons.Filled.Delete,
                    onClick = { showDeleteConfirm = true; deleteSecondConfirm = false },
                    enabled = !uiState.isBusy,
                    isDanger = true,
                ),
            ),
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
            title = "حذف «${customer?.name}»؟",
            message = customerDeleteMessage(customerBalance, customerCredit, LocalCurrencyUnit.current, deleteSecondConfirm),
            confirmText = if (deleteSecondConfirm) "با وجود مانده حذف کن" else "حذف کن",
            onConfirm = {
                if (customerNeedsSecondDeleteConfirm(customerBalance, customerCredit) && !deleteSecondConfirm) {
                    deleteSecondConfirm = true
                } else {
                    showDeleteConfirm = false
                    deleteSecondConfirm = false
                    onDelete()
                }
            },
            onDismiss = { showDeleteConfirm = false; deleteSecondConfirm = false },
        )
    }
}

@Composable
private fun CustomerTemplateCard(
    template: CustomerTemplateSummary,
    onClick: () -> Unit,
) {
    WorkshopCard(onClick = onClick) {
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
            style = MaterialTheme.typography.titleLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(8.dp))
        val (label, color) = when (template.statusValue) {
            "repair" -> "در تعمیر" to WorkshopColors.Warn
            "archived" -> "بایگانی" to WorkshopColors.Muted
            "lost" -> "گم‌شده" to WorkshopColors.Danger
            else -> "فعال" to WorkshopColors.Ok
        }
        StatusDotLabel(text = label, color = color)
        Spacer(modifier = Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiRow(
                label = "ابعاد",
                value = template.dimensionsText?.let { "$it میلی‌متر" }
                    ?: "ثبت نشده",
            )
            KpiRow(label = "نوع جعبه", value = template.boxType)
            KpiRow(
                label = "محل نگهداری",
                value = template.storageLocation ?: "ثبت نشده",
            )
        }
    }
}

@Composable
private fun CustomerInvoiceCard(
    invoice: CustomerInvoiceSummary,
    onClick: () -> Unit,
) {
    WorkshopCard(onClick = onClick) {
        Text(
            text = (if (invoice.typeValue == "proforma") {
                "پیش‌فاکتور"
            } else {
                "فاکتور"
            }) + " ${invoice.number.toPersianDigits()}",
            style = MaterialTheme.typography.titleLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(8.dp))
        val (label, color) = when (invoice.statusValue) {
            "issued" -> "صادرشده" to WorkshopColors.Warn
            "partial" -> "مانده دارد" to WorkshopColors.Warn
            "paid" -> "پرداخت‌شده" to WorkshopColors.Ok
            "cancelled" -> "لغوشده" to WorkshopColors.Danger
            else -> "پیش‌نویس" to WorkshopColors.Muted
        }
        StatusDotLabel(text = label, color = color)
        Spacer(modifier = Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KpiRow(
                label = "تاریخ صدور",
                value = formatPersianDate(invoice.issuedAt),
            )
            KpiRow(
                label = "ردیف‌ها",
                value = "${invoice.itemCount.toPersianText()} ردیف",
            )
            KpiRow(label = "جمع کل",
                amountToman = invoice.total,
            ) {
                RollingMoneyText(
                    amountToman = invoice.total,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            KpiRow(label = "مانده",
                amountToman = invoice.remaining,
            ) {
                if (invoice.statusValue == "paid") {
                    Text(
                        text = "تسویه‌شده",
                        style = MaterialTheme.typography.titleMedium,
                        color = WorkshopColors.Ok,
                        fontWeight = FontWeight.ExtraBold,
                    )
                } else {
                    RollingMoneyText(
                        amountToman = invoice.remaining,
                        unit = LocalCurrencyUnit.current,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (invoice.remaining > 0) {
                            WorkshopColors.Warn
                        } else {
                            WorkshopColors.Ok
                        },
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }
    }
}
