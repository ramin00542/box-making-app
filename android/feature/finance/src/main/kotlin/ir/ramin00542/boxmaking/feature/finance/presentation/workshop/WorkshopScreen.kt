package ir.ramin00542.boxmaking.feature.finance.presentation.workshop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes

/**
 * تأمین‌کننده و خرید و موجودی مواد و برگشت از فروش؛ از حساب کارگاه
 * باز می‌شود. خرید موجودی را زیاد می‌کند، مصرف دستی و فروش از
 * موجودی کم می‌شود و برگشت با تیک برگشت به انبار موجودی را برمی‌گرداند.
 */
@Composable
fun WorkshopRoute(
    onBack: () -> Unit,
    viewModel: WorkshopViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    WorkshopScreen(
        uiState = uiState,
        onBack = onBack,
        viewModel = viewModel,
    )
}

@Composable
internal fun WorkshopScreen(
    uiState: WorkshopUiState,
    onBack: () -> Unit,
    viewModel: WorkshopViewModel,
) {
    val unit = LocalCurrencyUnit.current
    var tab by remember { mutableIntStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = WorkshopSizes.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "برگشت",
                    tint = WorkshopColors.Ink,
                )
            }
            Text(
                text = "تأمین‌کننده و موجودی مواد",
                style = MaterialTheme.typography.titleLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
        }
        WorkshopCard {
            val stockValue = uiState.materials.sumOf { it.stockValueToman }
            val supplierDebt = uiState.suppliers.sumOf {
                it.balanceToman.coerceAtLeast(0)
            }
            val lowCount = uiState.materials.count { it.isLowStock }
            DetailRow(
                label = "ارزش خرید انبار",
                value = stockValue.toMoneyText(unit),
                amountToman = stockValue,
                showDivider = false,
            )
            DetailRow(
                label = "بدهی به تأمین‌کننده‌ها",
                value = supplierDebt.toMoneyText(unit),
                amountToman = supplierDebt,
            )
            DetailRow(
                label = "هشدار کمبود موجودی",
                value = if (lowCount == 0) {
                    "ندارد"
                } else {
                    "${lowCount.toString().toPersianDigits()} ماده کم است"
                },
            )
        }
        WorkshopSegmentedSelector(
            label = "بخش",
            options = listOf(
                "تأمین‌کننده",
                "فاکتور خرید",
                "موجودی مواد",
                "برگشت از فروش",
                "دفتر حساب",
            ),
            selectedIndex = tab,
            onSelectIndex = { tab = it },
        )
        when (tab) {
            0 -> SuppliersSection(uiState, viewModel)
            1 -> PurchasesSection(uiState, viewModel)
            2 -> MaterialsSection(uiState, viewModel)
            3 -> ReturnsSection(uiState, viewModel)
            else -> LedgerSection()
        }
        Spacer(modifier = Modifier.height(90.dp))
    }
}

@Composable
internal fun SupplierCard(
    name: String,
    subtitle: String,
    balanceToman: Long,
    onPay: () -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    WorkshopCard {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
            )
        }
        DetailRow(
            label = "مانده بدهی به تأمین‌کننده",
            value = balanceToman.toMoneyText(unit),
            amountToman = balanceToman,
            showDivider = false,
        )
        GhostPillButton(
            text = "ثبت پرداختی به تأمین‌کننده",
            onClick = onPay,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun EmptyWorkshopText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = WorkshopColors.Muted,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

@Composable
internal fun WorkshopFormSection(
    title: String,
    content: @Composable () -> Unit,
) {
    FormSection(title = title) { content() }
}
