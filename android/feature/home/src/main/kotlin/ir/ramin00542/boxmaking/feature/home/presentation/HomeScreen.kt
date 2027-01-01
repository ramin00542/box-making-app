package ir.ramin00542.boxmaking.feature.home.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleSearchField
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.rememberScrollChromeState
import ir.ramin00542.boxmaking.core.designsystem.component.scrollChrome
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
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
 * خانه به طرح نمونه مرجع: پروفایل سمت راست سربرگ، عنوان وسط، جستجو
 * سمت چپ؛ کارت خلاصه ماه و کارت تسویه جدا با باکس‌های داخلی،
 * فاکتورهای اخیر فشرده و داک شناور سه دکمه سریع و شروع سفارش بالای
 * منوی پایین. عدد ساختگی و موجودی مواد جعلی ندارد و همه دکمه‌ها و
 * متن‌های قبلی سر جایشان‌اند.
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
    val recent = summary?.recentInvoices.orEmpty().filter { invoice ->
        searchQuery.isBlank() ||
            invoice.number.contains(searchQuery.trim()) ||
            invoice.customerName.contains(searchQuery.trim())
    }
    // ارتفاع واقعی داک اندازه گرفته می‌شود تا پدینگ پایین محتوا در
    // هر اندازه فونتی دقیقاً به اندازه داک و منوی پایین باشد و
    // آخرین کارت هیچ‌وقت زیر داک نرود. مقدار آغازین ارتفاع اسمی
    // داک نمونه است: پدینگ ۱۶ + دکمه سریع ۴۸ + فاصله ۶ + شروع ۵۲.
    val density = LocalDensity.current
    var dockHeight by remember { mutableStateOf(122.dp) }
    val dockBottomOffset = WorkshopSizes.BottomNavHeight +
        WorkshopSizes.BottomNavBottomPadding + 8.dp

    // محتوا تمام‌قد پشت داک و منوی شناور تب‌ها می‌رود؛ پس‌زمینه
    // یکدست است و نوار خالی یا سیاه جدا نیست. با بازشدن صفحه‌کلید
    // (adjustResize) داک بالای صفحه‌کلید می‌ماند و محتوا با همان
    // پدینگ پایین اسکرول می‌شود تا کارت‌ها زیرش گیر نکنند.
    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().scrollChrome(chromeState)) {
            CollapsibleChrome(
                state = chromeState,
                forceVisible = searchExpanded ||
                    searchQuery.isNotBlank(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        // سربرگ فشرده یک‌ردیفه مثل بقیه تب‌ها.
                        .heightIn(min = WorkshopSizes.CompactHeaderHeight)
                        .padding(horizontal = WorkshopSizes.ScreenPadding),
                ) {
                    if (!searchExpanded || searchProgress < 0.99f) {
                        CurvedHeader(
                            title = "خانه",
                            subtitle = "جعبه‌سازی حرفه‌ای",
                            compact = true,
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
                                .clickable(enabled = !searchExpanded) {
                                    onOpenProfile()
                                },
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
                    verticalArrangement = Arrangement.spacedBy(
                        WorkshopSpacing.CardGap,
                    ),
                ) {
                    item(key = "month") {
                        Column {
                            Spacer(modifier = Modifier.height(2.dp))
                            MonthSummaryCard(summary = summary)
                        }
                    }
                    item(key = "settlement") {
                        SettlementCard(summary = summary)
                    }
                    item(key = "recent-title") {
                        Text(
                            text = "فاکتورهای اخیر",
                            style = MaterialTheme.typography.titleLarge,
                            color = WorkshopColors.Ink,
                        )
                    }
                    if (recent.isEmpty()) {
                        item(key = "recent-empty") {
                            HomeCard {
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
                                    text = "با دکمه شروع سفارش اولین فاکتور " +
                                        "را بساز؛ خلاصه خانه از همان داده " +
                                        "واقعی پر می‌شود.",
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
                        // پدینگ پایین اسکرول از ارتفاع اندازه‌گرفته‌شده
                        // داک و منوی شناور و ۱۲ فاصله امن؛ آخرین کارت
                        // کامل بالای هر دو دیده می‌شود.
                        Spacer(
                            modifier = Modifier.height(
                                dockBottomOffset + dockHeight + 12.dp,
                            ),
                        )
                    }
                }
            }
        }
        // داک شناور خانه بالای منوی تب‌ها ثابت است و داخل اسکرول
        // نیست؛ حاشیه کناری‌اش مثل نمونه از کارت‌ها کمتر است.
        HomeDock(
            onNewInvoice = onNewInvoice,
            onRecordReceipt = onRecordReceipt ?: onOpenInvoices,
            onNewCustomer = onNewCustomer ?: onOpenCustomers,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    bottom = dockBottomOffset,
                )
                .onSizeChanged { size ->
                    dockHeight = with(density) { size.height.toDp() }
                },
        )
    }
}
