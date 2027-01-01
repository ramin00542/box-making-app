package ir.ramin00542.boxmaking.feature.home.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleSearchField
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.rememberScrollChromeState
import ir.ramin00542.boxmaking.core.designsystem.component.scrollChrome
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.home.domain.model.HomeRecentInvoice
import ir.ramin00542.boxmaking.feature.home.domain.model.HomeSummary

@Composable
fun HomeRoute(
    isActiveTab: Boolean = true,
    onOpenProfile: () -> Unit,
    onNewInvoice: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenInvoices: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenInvoice: (Long) -> Unit,
    onNewCustomer: (() -> Unit)? = null,
    onRecordReceipt: (() -> Unit)? = null,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    HomeScreen(
        isActiveTab = isActiveTab,
        summary = summary,
        onOpenProfile = onOpenProfile,
        onNewInvoice = onNewInvoice,
        onOpenTemplates = onOpenTemplates,
        onOpenInvoices = onOpenInvoices,
        onOpenCustomers = onOpenCustomers,
        onOpenFinance = onOpenFinance,
        onOpenInvoice = onOpenInvoice,
        onNewCustomer = onNewCustomer,
        onRecordReceipt = onRecordReceipt,
    )
}

/**
 * خانه به طرح فایل کاربر: پروفایل سمت راست سربرگ، عنوان وسط، جستجو
 * سمت چپ؛ خلاصه ماه و نوار تسویه در یک کارت، فاکتورهای اخیر و سه
 * دکمه سریع و شروع سفارش. عدد ساختگی و موجودی مواد جعلی ندارد.
 */
@Composable
fun HomeScreen(
    isActiveTab: Boolean = true,
    summary: HomeSummary?,
    onOpenProfile: () -> Unit,
    onNewInvoice: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenInvoices: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenInvoice: (Long) -> Unit,
    onNewCustomer: (() -> Unit)? = null,
    onRecordReceipt: (() -> Unit)? = null,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isActiveTab) {
        if (!isActiveTab && searchQuery.isBlank()) searchExpanded = false
    }
    BackHandler(enabled = isActiveTab && searchExpanded && searchQuery.isBlank()) {
        searchExpanded = false
    }
    val searchProgress by animateFloatAsState(
        targetValue = if (searchExpanded) 1f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "homeSearchProgress",
    )
    val chromeState = rememberScrollChromeState()
    val unit = LocalCurrencyUnit.current
    val recent = summary?.recentInvoices.orEmpty().filter { invoice ->
        searchQuery.isBlank() ||
            invoice.number.contains(searchQuery.trim()) ||
            invoice.customerName.contains(searchQuery.trim())
    }

    // محتوا تمام‌قد پشت دکمه‌های پایین خانه و منوی شناور تب‌ها
    // می‌رود؛ پس‌زمینه یکدست است و نوار خالی جدا نیست. آخرین کارت
    // با پدینگ پایین اسکرول بالای هر دو دیده می‌شود.
    Box(modifier = Modifier.fillMaxSize()) {
    Column(modifier = Modifier.fillMaxSize().scrollChrome(chromeState)) {
        CollapsibleChrome(
            visible = chromeState.visible || searchExpanded ||
                searchQuery.isNotBlank(),
        ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(
                    min = WorkshopSizes.HeaderHeight +
                        WorkshopSizes.HeaderVerticalPadding * 2,
                )
                .padding(
                    horizontal = WorkshopSizes.ScreenPadding,
                    vertical = WorkshopSizes.HeaderVerticalPadding,
                )
                .padding(horizontal = 0.dp),
        ) {
            if (!searchExpanded || searchProgress < 0.99f) {
                CurvedHeader(
                    title = "خانه",
                    subtitle = "جعبه‌سازی حرفه‌ای",
                    modifier = Modifier.graphicsLayer {
                        translationX = -searchProgress * 600f
                        alpha = 1f - searchProgress
                    },
                )
            }
            if (searchProgress < 0.99f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(48.dp)
                        .graphicsLayer { alpha = 1f - searchProgress }
                        .clip(CircleShape)
                        .semantics {
                            role = Role.Button
                            contentDescription = "پروفایل و تنظیمات"
                        }
                        .clickable(enabled = !searchExpanded) { onOpenProfile() },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(WorkshopColors.Surface2),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = null,
                            tint = WorkshopColors.KraftDeep,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            CollapsibleSearchField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "جستجو در فاکتورهای اخیر",
                expanded = searchExpanded,
                onExpandedChange = { expanded ->
                    searchExpanded = expanded
                    if (!expanded) searchQuery = ""
                },
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }

        }
        if (summary == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
        } else {

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = WorkshopSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            item(key = "month") {
                Spacer(modifier = Modifier.height(2.dp))
                WorkshopCard {
                    Text(
                        text = "خلاصه این ماه",
                        style = MaterialTheme.typography.titleMedium,
                        color = WorkshopColors.Ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HomeKpiRow(
                        label = "فروش",
                        value = summary.monthSalesToman.toCompactMoneyText(unit),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HomeKpiRow(
                        label = "سود خالص",
                        value = summary.monthNetProfitToman.toCompactMoneyText(unit),
                        valueColor = if (summary.monthNetProfitToman < 0) {
                            WorkshopColors.Danger
                        } else {
                            WorkshopColors.Ok
                        },
                    )
                    if (summary.monthSalesToman > 0 &&
                        summary.monthNetProfitToman == summary.monthSalesToman
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "هزینه‌ای ثبت نشده؛ سود هنوز دقیق نیست.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkshopColors.Warn,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(WorkshopColors.Line),
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "تسویه فاکتورهای صادرشده: " +
                            summary.settlementPercentLabel,
                        style = MaterialTheme.typography.bodyLarge,
                        color = WorkshopColors.Ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(WorkshopColors.Surface2),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(
                                    summary.settlementFraction.coerceIn(0f, 1f),
                                )
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(WorkshopColors.Kraft),
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    HomeKpiRow(
                        label = "تسویه‌شده",
                        value = summary.issuedPaidToman.toCompactMoneyText(unit),
                        valueColor = WorkshopColors.Ok,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HomeKpiRow(
                        label = "مانده طلب",
                        value = summary.receivableToman.toCompactMoneyText(unit),
                        valueColor = if (summary.receivableToman > 0) {
                            WorkshopColors.Warn
                        } else {
                            WorkshopColors.Ink
                        },
                    )
                }
            }
            item(key = "recent-title") {
                Text(
                    text = "فاکتورهای اخیر",
                    style = MaterialTheme.typography.titleMedium,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            if (recent.isEmpty()) {
                item(key = "recent-empty") {
                    WorkshopCard {
                        Text(
                            text = if (searchQuery.isBlank()) {
                                "هنوز فاکتوری ثبت نشده است"
                            } else {
                                "فاکتوری با این جستجو پیدا نشد"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = WorkshopColors.Ink,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "با دکمه شروع سفارش اولین فاکتور را بساز؛ " +
                                "خلاصه خانه از همان داده واقعی پر می‌شود.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WorkshopColors.Muted,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        PrimaryPillButton(
                            text = "فاکتور تازه",
                            onClick = onNewInvoice,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                items(recent, key = { it.id }) { invoice ->
                    RecentInvoiceCard(
                        invoice = invoice,
                        onClick = { onOpenInvoice(invoice.id) },
                    )
                }
            }
            item(key = "bottom") {
                // پدینگ پایین اسکرول: منوی شناور و دکمه‌های پایین
                // خانه و فاصله امن؛ آخرین کارت بالای هر دو می‌ایستد.
                Spacer(
                    modifier = Modifier.height(
                        WorkshopSizes.BottomNavHeight +
                            WorkshopSizes.BottomNavBottomPadding + 138.dp,
                    ),
                )
            }
        }
        }
    }
        // سه دکمه سریع و شروع سفارش شناور پایین خانه و بالای منوی
        // تب‌ها‌اند؛ داخل اسکرول نیستند تا زیر محتوا گم نشوند و قاب
        // یا نوار سیاه پشتشان نیست، فقط خود دکمه‌ها روی محتوا دیده
        // می‌شوند.
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = WorkshopSpacing.ScreenHorizontal,
                    end = WorkshopSpacing.ScreenHorizontal,
                    bottom = WorkshopSizes.BottomNavHeight +
                        WorkshopSizes.BottomNavBottomPadding + 10.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickActionButton("فاکتور جدید", Modifier.weight(1f), onNewInvoice)
                QuickActionButton(
                    "ثبت دریافتی",
                    Modifier.weight(1f),
                    onRecordReceipt ?: onOpenInvoices,
                )
                QuickActionButton(
                    "مشتری جدید",
                    Modifier.weight(1f),
                    onNewCustomer ?: onOpenCustomers,
                )
            }
            PrimaryPillButton(
                text = "شروع سفارش",
                onClick = onNewInvoice,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(20.dp))
            .semantics { role = Role.Button }
            .clickable { onClick() }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HomeKpiRow(
    label: String,
    value: String,
    valueColor: Color = WorkshopColors.Ink,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = valueColor,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RecentInvoiceCard(
    invoice: HomeRecentInvoice,
    onClick: () -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    WorkshopCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "فاکتور ${invoice.number.toPersianDigits()}",
                    style = MaterialTheme.typography.titleSmall,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${invoice.customerName} · " +
                        formatPersianDate(invoice.issuedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            // ستون مبلغ و وضعیت سقف عرض دارد تا نام مشتری فشرده نشود.
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.widthIn(max = 150.dp),
            ) {
                Text(
                    text = invoice.totalToman.toCompactMoneyText(unit),
                    style = MaterialTheme.typography.bodyLarge,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (invoice.remainingToman > 0 && !invoice.isDraft) {
                        "${invoice.statusLabel} · مانده " +
                            invoice.remainingToman.toCompactMoneyText(unit)
                    } else {
                        invoice.statusLabel
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        invoice.isDraft -> WorkshopColors.Muted
                        invoice.remainingToman > 0 -> WorkshopColors.Warn
                        else -> WorkshopColors.Ok
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                )
            }
        }
    }
}
