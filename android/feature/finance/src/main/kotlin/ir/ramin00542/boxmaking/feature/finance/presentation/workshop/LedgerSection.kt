package ir.ramin00542.boxmaking.feature.finance.presentation.workshop

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.JalaliCalendar
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerEntry
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerEntryKind
import ir.ramin00542.boxmaking.feature.finance.domain.model.LedgerPersonType
import ir.ramin00542.boxmaking.feature.finance.domain.model.PersonLedger
import java.util.Calendar
import kotlin.math.abs
import ir.ramin00542.boxmaking.core.common.toPersianDigits

private fun LedgerEntryKind.label(): String = when (this) {
    LedgerEntryKind.INVOICE -> "فاکتور فروش"
    LedgerEntryKind.PURCHASE -> "فاکتور خرید"
    LedgerEntryKind.RECEIPT -> "دریافتی"
    LedgerEntryKind.PAYMENT -> "پرداختی"
    LedgerEntryKind.SETTLEMENT -> "تسویه"
    LedgerEntryKind.RETURN -> "برگشت از فروش"
}

/**
 * دفتر حساب شخص‌محور مشتری و تأمین‌کننده با برچسب روشن طلب ما و
 * بدهی ما، سند خودکار فاکتور فروش و خرید، دریافتی و پرداختی دستی،
 * تسویه با سند معکوس و صورت‌حساب قابل اشتراک هر شخص.
 */
@Composable
internal fun LedgerSection(
    viewModel: LedgerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val unit = LocalCurrencyUnit.current
    val context = LocalContext.current
    var filter by remember { mutableIntStateOf(0) }
    var kindFilter by remember { mutableIntStateOf(0) }
    var sort by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("") }
    var selectedKey by remember { mutableStateOf<String?>(null) }
    var settleNote by remember { mutableStateOf("") }
    var manualTitle by remember { mutableStateOf("") }
    var manualAmount by remember { mutableStateOf("") }
    var manualNote by remember { mutableStateOf("") }
    var manualKind by remember { mutableIntStateOf(0) }
    var editingId by remember { mutableStateOf<Long?>(null) }

    WorkshopCard {
        DetailRow(
            label = "جمع طلب‌ها",
            value = uiState.totals.totalReceivableToman.toMoneyText(unit),
            amountToman = uiState.totals.totalReceivableToman,
            showDivider = false,
        )
        DetailRow(
            label = "جمع بدهی‌ها",
            value = uiState.totals.totalPayableToman.toMoneyText(unit),
            amountToman = uiState.totals.totalPayableToman,
        )
        DetailRow(
            label = "مانده خالص دفتر",
            value = uiState.totals.netToman.toMoneyText(unit),
            amountToman = uiState.totals.netToman,
        )
    }
    WorkshopTextField(
        label = "جستجوی شخص در دفتر حساب",
        value = query,
        onValueChange = { query = it },
        placeholder = "نام مشتری یا تأمین‌کننده",
    )
    WorkshopSegmentedSelector(
        label = "فیلتر وضعیت",
        options = listOf("همه", "بستانکاری", "بدهکاری", "تسویه"),
        selectedIndex = filter,
        onSelectIndex = { filter = it },
    )
    WorkshopSegmentedSelector(
        label = "مرتب‌سازی",
        options = listOf("بیشترین مانده", "نام شخص", "تازه‌ترین سند"),
        selectedIndex = sort,
        onSelectIndex = { sort = it },
    )
    val kinds = listOf<LedgerEntryKind?>(null) + LedgerEntryKind.entries
    GhostPillButton(
        text = "نوع سند: " +
            (kinds[kindFilter]?.label() ?: "همه سندها") +
            " (برای تغییر بزن)",
        onClick = { kindFilter = (kindFilter + 1) % kinds.size },
        modifier = Modifier.fillMaxWidth(),
    )
    val shown = uiState.ledgers.filter { ledger ->
        val statusOk = when (filter) {
            1 -> ledger.balanceLabel == "طلب ما"
            2 -> ledger.balanceLabel == "بدهی ما"
            3 -> ledger.balanceToman == 0L
            else -> true
        }
        val queryOk = query.isBlank() ||
            ledger.personName.contains(query.trim())
        val kindOk = kinds[kindFilter] == null ||
            ledger.entries.any { it.kind == kinds[kindFilter] }
        statusOk && queryOk && kindOk
    }.let { list ->
        when (sort) {
            1 -> list.sortedBy { it.personName }
            2 -> list.sortedByDescending {
                it.entries.maxOfOrNull { entry -> entry.date } ?: 0
            }
            else -> list.sortedByDescending { abs(it.balanceToman) }
        }
    }
    if (shown.isEmpty()) {
        EmptyWorkshopText("در دفتر حساب شخصی با این فیلتر نیست.")
    }
    shown.forEach { ledger ->
        val key = "${ledger.personType}-${ledger.personId}-${ledger.personName}"
        PersonLedgerCard(
            ledger = ledger,
            expanded = selectedKey == key,
            kindFilter = kinds[kindFilter],
            onToggle = {
                selectedKey = if (selectedKey == key) null else key
            },
            onShare = {
                val text = statementText(ledger, unit)
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        "صورت‌حساب ${ledger.personName}",
                    )
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(
                    Intent.createChooser(intent, "اشتراک صورت‌حساب"),
                )
            },
            onEditManual = { entry ->
                editingId = entry.manualId
                manualTitle = entry.title
                manualAmount = abs(entry.amountToman).toString()
                manualNote = entry.note
            },
            onDeleteManual = { entry ->
                entry.manualId?.let(viewModel::deleteManualEntry)
            },
        )
        if (selectedKey == key) {
            WorkshopFormSection("دریافتی و پرداختی دستی ${ledger.personName}") {
                WorkshopSegmentedSelector(
                    label = "نوع سند دستی",
                    options = listOf("دریافتی", "پرداختی"),
                    selectedIndex = manualKind,
                    onSelectIndex = { manualKind = it },
                )
                WorkshopTextField("عنوان", manualTitle, { manualTitle = it })
                WorkshopTextField(
                    "مبلغ",
                    manualAmount,
                    { manualAmount = it },
                    keyboardType = KeyboardType.Number,
                    isMoney = true,
                )
                WorkshopTextField("توضیحات", manualNote, { manualNote = it })
                PrimaryPillButton(
                    text = if (editingId == null) {
                        "ثبت سند دستی"
                    } else {
                        "ذخیره ویرایش سند دستی"
                    },
                    onClick = {
                        val amount = parseMoneyInput(manualAmount, unit) ?: 0
                        if (amount > 0 && manualTitle.isNotBlank()) {
                            val editId = editingId
                            if (editId == null) {
                                viewModel.addManualEntry(
                                    personType = ledger.personType,
                                    personId = ledger.personId,
                                    personName = ledger.personName,
                                    kind = if (manualKind == 0) {
                                        LedgerEntryKind.RECEIPT
                                    } else {
                                        LedgerEntryKind.PAYMENT
                                    },
                                    title = manualTitle,
                                    amountToman = amount,
                                    note = manualNote,
                                )
                            } else {
                                viewModel.updateManualEntry(
                                    editId,
                                    manualTitle,
                                    amount,
                                    manualNote,
                                )
                            }
                            editingId = null
                            manualTitle = ""; manualAmount = ""
                            manualNote = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                WorkshopTextField(
                    "توضیح تسویه",
                    settleNote,
                    { settleNote = it },
                )
                PrimaryPillButton(
                    text = "تسویه مانده ${ledger.personName}",
                    onClick = {
                        viewModel.settle(ledger, settleNote)
                        settleNote = ""
                    },
                    enabled = ledger.balanceToman != 0L,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (ledger.balanceToman == 0L) {
                    Text(
                        text = "مانده صفر است و حساب تسویه شده؛ دکمه " +
                            "تسویه غیرفعال است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = WorkshopColors.Muted,
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonLedgerCard(
    ledger: PersonLedger,
    expanded: Boolean,
    kindFilter: LedgerEntryKind?,
    onToggle: () -> Unit,
    onShare: () -> Unit,
    onEditManual: (LedgerEntry) -> Unit,
    onDeleteManual: (LedgerEntry) -> Unit,
) {
    val unit = LocalCurrencyUnit.current
    WorkshopCard {
        Text(
            text = ledger.personName + " • " + if (
                ledger.personType == LedgerPersonType.CUSTOMER
            ) {
                "مشتری"
            } else {
                "تأمین‌کننده"
            } + if (ledger.balanceToman == 0L) " • تسویه" else "",
            style = MaterialTheme.typography.titleMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
        )
        DetailRow(
            label = ledger.balanceLabel,
            value = abs(ledger.balanceToman).toMoneyText(unit),
            amountToman = abs(ledger.balanceToman),
            showDivider = false,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            GhostPillButton(
                text = if (expanded) "بستن خط زمانی" else "خط زمانی حساب",
                onClick = onToggle,
                modifier = Modifier.weight(1f),
            )
            GhostPillButton(
                text = "صورت‌حساب قابل اشتراک",
                onClick = onShare,
                modifier = Modifier.weight(1f),
            )
        }
        if (expanded) {
            val entries = ledger.entries.filter {
                kindFilter == null || it.kind == kindFilter
            }
            if (entries.isEmpty()) {
                EmptyWorkshopText("سندی با این نوع نیست.")
            }
            entries.forEach { entry ->
                DetailRow(
                    label = entry.kind.label() + " • " + entry.title +
                        " • " + ledgerDateText(entry.date) +
                        if (entry.isSettled) " • تسویه" else "",
                    value = entry.amountToman.toMoneyText(unit),
                    amountToman = abs(entry.amountToman),
                )
                if (entry.note.isNotBlank()) {
                    Text(
                        text = entry.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = WorkshopColors.Muted,
                    )
                }
                if (entry.manualId != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        GhostPillButton(
                            text = "ویرایش سند دستی",
                            onClick = { onEditManual(entry) },
                            modifier = Modifier.weight(1f),
                        )
                        GhostPillButton(
                            text = "حذف سند دستی",
                            onClick = { onDeleteManual(entry) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

private fun statementText(
    ledger: PersonLedger,
    unit: ir.ramin00542.boxmaking.core.common.CurrencyUnit,
): String = buildString {
    appendLine("صورت‌حساب ${ledger.personName}")
    appendLine(
        "${ledger.balanceLabel}: " +
            abs(ledger.balanceToman).toMoneyText(unit),
    )
    ledger.entries.forEach { entry ->
        appendLine(
            "${ledgerDateText(entry.date)} • " +
                "${entry.kind.label()} • ${entry.title} • " +
                entry.amountToman.toMoneyText(unit) +
                if (entry.note.isBlank()) "" else " • ${entry.note}",
        )
    }
}

private fun ledgerDateText(millis: Long): String {
    if (millis <= 0) return "بدون تاریخ"
    val calendar = Calendar.getInstance().apply { timeInMillis = millis }
    val jalali = JalaliCalendar.fromGregorian(
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH),
    )
    return "${jalali.year}/${jalali.month}/${jalali.day}".toPersianDigits()
}
