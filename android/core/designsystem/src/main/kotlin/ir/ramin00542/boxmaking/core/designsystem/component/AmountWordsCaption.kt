package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import ir.ramin00542.boxmaking.core.common.amountInWords
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalAmountWordsUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalShowAmountInWords
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors

/**
 * مبلغ به حروف زیر مبلغ اصلی نمایش‌داده‌شده؛ همان تنظیم روشن/خاموش و
 * واحد تومان/ریال تنظیمات را می‌خواند. کوچک و فرعی و چپ‌چین با همان
 * لبه چپ ثابت مقدار بالای خودش است تا تراز ردیف به هم نریزد.
 */
@Composable
fun AmountWordsCaption(
    amountToman: Long?,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Left,
) {
    if (amountToman == null || !LocalShowAmountInWords.current) return
    Text(
        text = amountInWords(amountToman, LocalAmountWordsUnit.current),
        style = MaterialTheme.typography.labelSmall,
        color = WorkshopColors.Muted,
        textAlign = textAlign,
        modifier = modifier.fillMaxWidth(),
    )
}
