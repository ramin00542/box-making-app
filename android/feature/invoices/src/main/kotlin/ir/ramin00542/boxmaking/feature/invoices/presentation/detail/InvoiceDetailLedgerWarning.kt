package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.usecase.INVOICE_LEDGER_DELETE_WARNING

/**
 * هشدار سند دفتر حساب در بدنه جزئیات فاکتور، پیش از حذف؛ بدون قاب
 * دور بخش و با رنگ هشدار ثابت سیستم طراحی. حذف همچنان با تأیید
 * کاربر در برگه تأیید ممکن است و این هشدار راهش را نمی‌بندد.
 */
@Composable
internal fun InvoiceDetailLedgerWarning() {
    Text(
        text = INVOICE_LEDGER_DELETE_WARNING,
        color = WorkshopColors.Warn,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(horizontal = 6.dp),
    )
}
