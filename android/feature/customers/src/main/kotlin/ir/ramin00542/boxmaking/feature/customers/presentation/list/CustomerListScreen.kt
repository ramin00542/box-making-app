package ir.ramin00542.boxmaking.feature.customers.presentation.list

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCardIconButton
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.customers.presentation.customerDeleteMessage
import ir.ramin00542.boxmaking.feature.customers.presentation.customerNeedsSecondDeleteConfirm
import ir.ramin00542.boxmaking.feature.customers.presentation.MinimalSectionLabel
import ir.ramin00542.boxmaking.feature.customers.presentation.StatusDotLabel

object CustomerListTestTags {
    const val SEARCH_FIELD = "customer_search_field"
    const val LIST = "customer_list"
    const val EMPTY = "customer_empty"
    const val ADD_BUTTON = "customer_add_button"
}

@Composable
fun CustomerListRoute(
    isActiveTab: Boolean = true,
    onOpenProfile: () -> Unit = {},
    onAddCustomer: () -> Unit,
    onOpenCustomer: (Long) -> Unit,
    onEditCustomer: (Long) -> Unit = {},
    viewModel: CustomerListViewModel = hiltViewModel(),
    // وضعیت اسکرول از بیرون پیجر نگه داشته می‌شود تا جای فهرست
    // بعد از جزئیات یا تعویض تب دور گم نشود.
    listState: LazyListState? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    CustomerListScreen(
        isActiveTab = isActiveTab,
        onOpenProfile = onOpenProfile,
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onAddCustomer = onAddCustomer,
        onOpenCustomer = onOpenCustomer,
        onEditCustomer = onEditCustomer,
        onDeleteCustomer = viewModel::onDeleteCustomer,
        onClearActionError = viewModel::clearActionError,
        listState = listState,
    )
}

@Composable
fun CustomerListScreen(
    isActiveTab: Boolean = true,
    onOpenProfile: () -> Unit = {},
    uiState: CustomerListUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddCustomer: () -> Unit,
    onOpenCustomer: (Long) -> Unit,
    onEditCustomer: (Long) -> Unit = {},
    onDeleteCustomer: (Customer) -> Unit = {},
    onClearActionError: () -> Unit = {},
    listState: LazyListState? = null,
) {
    // برگشت با جستجوی فعال اول جستجو را پاک می‌کند؛ خروج از برنامه
    // فقط از تب اصلی بدون جستجو است.
    BackHandler(enabled = isActiveTab && searchQuery.isNotBlank()) {
        onSearchQueryChange("")
    }
    var customerIdToDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleteSecondConfirm by rememberSaveable { mutableStateOf(false) }
    val customerItemToDelete = uiState.customers.firstOrNull {
        it.customer.id == customerIdToDelete
    }
    val customerToDelete = customerItemToDelete?.customer
    WorkshopListScaffold(
        title = "مشتری‌ها",
        subtitle = "برند و قالب‌های هر مشتری",
        actionLabel = "مشتری تازه",
        actionIcon = Icons.Filled.Add,
        onAction = onAddCustomer,
        actionTestTag = CustomerListTestTags.ADD_BUTTON,
        searchValue = searchQuery,
        onSearchValueChange = onSearchQueryChange,
        searchPlaceholder = "جستجو با نام، برند یا موبایل",
        onOpenProfile = onOpenProfile,
        searchTestTag = CustomerListTestTags.SEARCH_FIELD,
        isActiveTab = isActiveTab,
        // در جستجوی بی‌نتیجه فقط دکمه افزودن حالت خالی دیده
        // می‌شود، نه هم‌زمان دکمه + شناور.
        hasData = !uiState.isLoading && uiState.hasAnyData &&
            uiState.customers.isNotEmpty(),
        extra = {
            // متن وضعیت کوچک در کادر بالاست و با اسکرول جمع می‌شود؛
            // ردیف جدا بالای کارت اول نمی‌گیرد.
            Text(
                text = "همه مشتری‌ها",
                style = MaterialTheme.typography.labelMedium,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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

            uiState.customers.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = WorkshopSizes.ScreenPadding)
                    .testTag(CustomerListTestTags.EMPTY),
            ) {
                EmptyState(
                    icon = Icons.Filled.Person,
                    title = if (searchQuery.isNotBlank()) {
                        "چیزی پیدا نشد"
                    } else {
                        "هنوز مشتری‌ای ثبت نشده"
                    },
                    message = if (searchQuery.isNotBlank()) {
                        "نام، برند یا شماره دیگری را امتحان کن."
                    } else {
                        "با دکمه «مشتری تازه» اولین مشتری را ثبت کن."
                    },
                    actionLabel = "مشتری تازه",
                    onAction = onAddCustomer,
                    actionTestTag = CustomerListTestTags.ADD_BUTTON,
                )
            }

            else -> LazyColumn(
                state = listState ?: rememberLazyListState(),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(CustomerListTestTags.LIST),
                contentPadding = PaddingValues(
                    start = WorkshopSizes.ScreenPadding,
                    end = WorkshopSizes.ScreenPadding,
                    bottom = WorkshopSizes.ListBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
            ) {
                items(uiState.customers, key = { it.customer.id }) { item ->
                    CustomerCard(
                        item = item,
                        onClick = { onOpenCustomer(item.customer.id) },
                        onEdit = { onEditCustomer(item.customer.id) },
                        onDelete = { customerIdToDelete = item.customer.id; deleteSecondConfirm = false },
                    )
                }
            }
        }
    }
    uiState.actionError?.let { message ->
        // خطای خواندن یا حذف پیام دارد و کرش نمی‌دهد.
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
    customerToDelete?.let { customer ->
        // برگه تأیید حذف همان طرح کاربر است؛ قالب و فاکتور مشتری
        // حذف نمی‌شود و فقط اتصالشان جدا می‌شود.
        val balance = customerItemToDelete?.balance ?: 0L
        val credit = customerItemToDelete?.availableCredit ?: 0L
        ConfirmDialog(
            title = "حذف «${customer.name}»؟",
            message = customerDeleteMessage(balance, credit, LocalCurrencyUnit.current, deleteSecondConfirm),
            amountToman = kotlin.math.abs(balance).takeIf { it > 0L }
                ?: credit.takeIf { it > 0L },
            confirmText = if (deleteSecondConfirm) "با وجود مانده حذف کن" else "حذف کن",
            onConfirm = {
                if (customerNeedsSecondDeleteConfirm(balance, credit) && !deleteSecondConfirm) {
                    deleteSecondConfirm = true
                } else {
                    customerIdToDelete = null
                    deleteSecondConfirm = false
                    onDeleteCustomer(customer)
                }
            },
            onDismiss = { customerIdToDelete = null; deleteSecondConfirm = false },
        )
    }
}

/**
 * کارت فشرده مشتری طرح کاربر: بدون آواتار بزرگ؛ نام راست و وضعیت مانده
 * چپ با نقطه، و ردیف‌های برند/موبایل/قالب‌ها/مانده حساب با برچسب راست
 * و مقدار چپ. مانده در فهرست کوتاه میلیارد/میلیون است و در جزئیات دقیق.
 */
@Composable
private fun CustomerCard(
    item: CustomerListItem,
    onClick: () -> Unit,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
) {
    val customer = item.customer
    val hasBalance = item.balance > 0
    val isCreditor = item.balance < 0
    WorkshopCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customer.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusDotLabel(
                    text = when {
                        isCreditor -> "بستانکار است"
                        hasBalance -> "مانده دارد"
                        else -> "بدون مانده"
                    },
                    color = if (hasBalance) {
                        WorkshopColors.Warn
                    } else {
                        WorkshopColors.Ok
                    },
                )
            }
            WorkshopCardIconButton(
                icon = Icons.Filled.Edit,
                description = "ویرایش مشتری",
                onClick = onEdit,
            )
            WorkshopCardIconButton(
                icon = Icons.Filled.Delete,
                description = "حذف مشتری",
                tint = WorkshopColors.Danger,
                onClick = onDelete,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            KpiRow(label = "برند", value = customer.brand ?: "بدون برند")
            KpiRow(
                label = "موبایل",
                value = (customer.mobile ?: customer.phone)?.toPersianDigits()
                    ?: "ثبت نشده",
            )
            KpiRow(
                label = "قالب‌ها",
                value = "${item.templateCount.toPersianText()} قالب",
            )
            KpiRow(
                label = if (isCreditor) "بستانکاری حساب" else "مانده حساب",
                value = (if (isCreditor) -item.balance else item.balance)
                    .toCompactMoneyText(LocalCurrencyUnit.current),
                valueColor = if (hasBalance) WorkshopColors.Warn else WorkshopColors.Ok,
                amountToman = if (isCreditor) -item.balance else item.balance,
            )
            if (item.availableCredit > 0) {
                KpiRow(
                    label = "بستانکاری قابل اعمال",
                    value = item.availableCredit
                        .toCompactMoneyText(LocalCurrencyUnit.current),
                    valueColor = WorkshopColors.Ok,
                    amountToman = item.availableCredit,
                )
            }
        }
    }
}
