package ir.ramin00542.boxmaking.feature.home.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleSearchField
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SettlementRingCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.component.workshopGlass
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
    )
}

/**
 * خانه طرح تازه: پروفایل سمت راست سربرگ، عنوان وسط، جستجو سمت چپ؛
 * کارت قهرمان جعبه‌سازی، چهار میانبر، خلاصه واقعی ماه و حلقه تسویه و
 * فاکتورهای اخیر از داده موجود. عدد ساختگی و موجودی مواد جعلی ندارد.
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
    val unit = LocalCurrencyUnit.current
    val recent = summary?.recentInvoices.orEmpty().filter { invoice ->
        searchQuery.isBlank() ||
            invoice.number.contains(searchQuery.trim()) ||
            invoice.customerName.contains(searchQuery.trim())
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(
                    WorkshopSizes.HeaderHeight +
                        WorkshopSizes.HeaderVerticalPadding * 2,
                )
                .padding(
                    horizontal = WorkshopSizes.ScreenPadding,
                    vertical = WorkshopSizes.HeaderVerticalPadding,
                )
                .workshopGlass(RoundedCornerShape(28.dp))
                .padding(horizontal = 4.dp),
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
                            .size(40.dp)
                            .workshopGlass(CircleShape),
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

        if (summary == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = WorkshopSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            item(key = "hero") {
                Spacer(modifier = Modifier.height(2.dp))
                HeroCard(onNewInvoice = onNewInvoice)
            }
            item(key = "shortcuts") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ShortcutCard("قالب‌های برش", Modifier.weight(1f), onOpenTemplates)
                    ShortcutCard("فاکتور", Modifier.weight(1f), onOpenInvoices)
                    ShortcutCard("مشتریان", Modifier.weight(1f), onOpenCustomers)
                    ShortcutCard("گزارش‌ها", Modifier.weight(1f), onOpenFinance)
                }
            }
            item(key = "month") {
                WorkshopCard {
                    Text(
                        text = "خلاصه این ماه",
                        style = MaterialTheme.typography.titleMedium,
                        color = WorkshopColors.Ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    HomeKpiRow(
                        label = "فروش این ماه",
                        value = summary.monthSalesToman.toMoneyText(unit),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HomeKpiRow(
                        label = "سود خالص این ماه",
                        value = summary.monthNetProfitToman.toMoneyText(unit),
                        valueColor = if (summary.monthNetProfitToman < 0) {
                            WorkshopColors.Danger
                        } else {
                            WorkshopColors.Ok
                        },
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HomeKpiRow(
                        label = "مانده طلب",
                        value = summary.receivableToman.toMoneyText(unit),
                        valueColor = if (summary.receivableToman > 0) {
                            WorkshopColors.Warn
                        } else {
                            WorkshopColors.Ink
                        },
                    )
                }
            }
            item(key = "settlement") {
                SettlementRingCard(
                    fraction = summary.settlementFraction,
                    percentLabel = summary.settlementPercentLabel,
                    paidToman = summary.issuedPaidToman,
                    receivableToman = summary.receivableToman,
                    hasBasis = summary.hasSettlementBasis,
                )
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
                Spacer(modifier = Modifier.height(WorkshopSizes.ListBottomPadding))
            }
        }
    }
}

@Composable
private fun HeroCard(onNewInvoice: () -> Unit) {
    val lime = WorkshopColors.Kraft
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(WorkshopSizes.CardRadius))
            .background(WorkshopColors.Surface)
            .border(
                1.dp,
                WorkshopColors.Line.copy(alpha = 0.4f),
                RoundedCornerShape(WorkshopSizes.CardRadius),
            )
            .padding(WorkshopSpacing.CardPadding),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "جعبه‌سازی حرفه‌ای",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.KraftDeep,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "با دقت بیشتر\nبا کیفیت بالاتر",
                    style = MaterialTheme.typography.headlineSmall,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(16.dp))
                PrimaryPillButton(
                    text = "شروع سفارش",
                    onClick = onNewInvoice,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            // نقش خطی جعبه مقوایی با همان سبز لیمویی طرح، بدون دارایی کپی‌شده.
            Canvas(modifier = Modifier.size(112.dp)) {
                val stroke = 3.dp.toPx()
                fun line(from: Offset, to: Offset) = drawLine(
                    color = lime,
                    start = Offset(from.x * size.width, from.y * size.height),
                    end = Offset(to.x * size.width, to.y * size.height),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
                line(Offset(0.5f, 0.08f), Offset(0.92f, 0.28f))
                line(Offset(0.92f, 0.28f), Offset(0.92f, 0.72f))
                line(Offset(0.92f, 0.72f), Offset(0.5f, 0.92f))
                line(Offset(0.5f, 0.92f), Offset(0.08f, 0.72f))
                line(Offset(0.08f, 0.72f), Offset(0.08f, 0.28f))
                line(Offset(0.08f, 0.28f), Offset(0.5f, 0.08f))
                line(Offset(0.08f, 0.28f), Offset(0.5f, 0.48f))
                line(Offset(0.92f, 0.28f), Offset(0.5f, 0.48f))
                line(Offset(0.5f, 0.48f), Offset(0.5f, 0.92f))
                line(Offset(0.29f, 0.18f), Offset(0.71f, 0.38f))
            }
        }
    }
}

@Composable
private fun ShortcutCard(
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(WorkshopColors.Surface)
            .border(
                1.dp,
                WorkshopColors.Line.copy(alpha = 0.4f),
                RoundedCornerShape(24.dp),
            )
            .semantics { role = Role.Button }
            .clickable { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(WorkshopColors.KraftSoft),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    drawCircle(
                        color = WorkshopColors.KraftDeep,
                        radius = size.minDimension / 3f,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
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
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = invoice.totalToman.toMoneyText(unit),
                    style = MaterialTheme.typography.bodyLarge,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (invoice.remainingToman > 0) {
                        "${invoice.statusLabel} · مانده " +
                            invoice.remainingToman.toMoneyText(unit)
                    } else {
                        invoice.statusLabel
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (invoice.remainingToman > 0) {
                        WorkshopColors.Warn
                    } else {
                        WorkshopColors.Ok
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
