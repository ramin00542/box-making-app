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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CustomerAvatar
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.customers.presentation.KpiRow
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
    listState: LazyListState? = null,
) {
    // برگشت با جستجوی فعال اول جستجو را پاک می‌کند؛ خروج از برنامه
    // فقط از تب اصلی بدون جستجو است.
    BackHandler(enabled = isActiveTab && searchQuery.isNotBlank()) {
        onSearchQueryChange("")
    }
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
                item { MinimalSectionLabel(text = "همه مشتری‌ها") }
                items(uiState.customers, key = { it.customer.id }) { item ->
                    CustomerCard(item = item, onClick = { onOpenCustomer(item.customer.id) })
                }
            }
        }
    }
    var errorDismissed by rememberSaveable(uiState.actionError) {
        mutableStateOf(false)
    }
    uiState.actionError?.takeIf { !errorDismissed }?.let { message ->
        // خطای خواندن دیتابیس پیام دارد و کرش نمی‌دهد.
        ConfirmDialog(
            title = "انجام نشد",
            message = message,
            confirmText = "باشه",
            onConfirm = { errorDismissed = true },
            onDismiss = { errorDismissed = true },
            dismissText = "بستن",
            confirmIsDanger = false,
        )
    }
}

/**
 * کارت مشتری به زبان نمونه: نام بزرگ کنار آواتار گرد و شاخص‌های
 * برند، موبایل، قالب‌ها و مانده حساب با رقم غلتان در کارت داخلی
 * گرد؛ وضعیت مانده با نقطه و برچسب مشخص است.
 */
@Composable
private fun CustomerCard(item: CustomerListItem, onClick: () -> Unit) {
    val customer = item.customer
    val hasBalance = item.openRemaining > 0
    WorkshopCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CustomerAvatar(name = customer.name)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customer.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                StatusDotLabel(
                    text = if (hasBalance) "مانده دارد" else "بدون مانده",
                    color = if (hasBalance) {
                        WorkshopColors.Warn
                    } else {
                        WorkshopColors.Ok
                    },
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        KpiPanel {
            KpiRow(label = "برند", value = customer.brand ?: "بدون برند")
            KpiRow(
                label = "موبایل",
                value = (customer.mobile ?: customer.phone)?.toPersianDigits()
                    ?: "ثبت نشده",
            )
            KpiRow(
                label = "قالب‌ها",
                value = "${item.templateCount.toPersianText()} قالب برش",
            )
            KpiRow(label = "مانده حساب") {
                RollingMoneyText(
                    amountToman = item.openRemaining,
                    unit = LocalCurrencyUnit.current,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (hasBalance) {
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
