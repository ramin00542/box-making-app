package ir.ramin00542.boxmaking.feature.invoices.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.MoneyInputCheck
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.feature.invoices.domain.model.PaymentType

/**
 * مبلغ اضافه‌پرداخت همین پرداخت به تومان: پرداخت منهای مانده،
 * حداقل صفر. همین مبلغ بستانکاری مشتری می‌شود و هنگام تایپ و
 * اسلایدر زنده کنار مانده و درصد دیده می‌شود.
 */
fun overpaymentExcessToman(paymentToman: Long, remainingToman: Long): Long =
    maxOf(0L, paymentToman - maxOf(0L, remainingToman))

/**
 * نزدیک‌ترین مبلغ‌های ریالی درست (مضرب ۱۰) دو طرف [rialValue]؛
 * پایین و بالا. برای مبلغ کمتر از ۱۰، پایین صفر است و پیشنهاد
 * معتبر فقط بالاست. سرریز بالا اشباع می‌شود.
 */
fun nearestValidRialAmounts(rialValue: Long): Pair<Long, Long> {
    val remainder = ((rialValue % 10L) + 10L) % 10L
    val lower = rialValue - remainder
    val upper = if (remainder == 0L) {
        rialValue
    } else if (lower > Long.MAX_VALUE - 10L) {
        Long.MAX_VALUE
    } else {
        lower + 10L
    }
    return lower to upper
}

/**
 * پیام روشن مبلغ ریالی غیرمضرب ۱۰ با نزدیک‌ترین مبلغ‌های درست،
 * مثل «نزدیک‌ترین مبلغ درست ۱۴٬۳۱۰٬۰۰۰٬۰۰۰ یا ۱۴٬۳۱۰٬۰۰۰٬۰۱۰
 * ریال است». برای واحد تومان، مبلغ خالی/نامعتبر عددی، صفر و منفی
 * و مبلغ درست null است تا پیام خود بررسی مبلغ بیاید. ذخیره همچنان
 * تومان صحیح است و مبلغ کاربر بی‌صدا گرد نمی‌شود.
 */
fun rialMultipleOfTenError(raw: String, unit: CurrencyUnit): String? {
    if (unit != CurrencyUnit.RIAL) return null
    val normalized = normalizeNumberText(raw)
    val value = normalized.toLongOrNull() ?: return null
    if (value <= 0L || value % 10L == 0L) return null
    // رقم معنادار بیش از ظرفیت بررسی مبلغ یعنی خطای «خیلی بزرگ» خودش.
    if (normalized.trimStart('0').length > 18) return null
    val (lower, upper) = nearestValidRialAmounts(value)
    val suggestion = if (lower > 0L) {
        "نزدیک‌ترین مبلغ درست ${lower.toPersianText()} یا " +
            "${upper.toPersianText()} ریال است"
    } else {
        "نزدیک‌ترین مبلغ درست ${upper.toPersianText()} ریال است"
    }
    return "مبلغ ریالی باید مضرب ۱۰ باشد تا تومان صحیح بماند؛ " +
        "$suggestion. مبلغ را اصلاح کن تا دکمه ثبت فعال شود."
}

/** وضعیت دکمه ثبت پرداخت: فعال است یا دلیل روشن بسته‌بودنش چیست. */
data class PaymentButtonState(
    val enabled: Boolean,
    /** دلیل بسته‌بودن کنار دکمه؛ وقتی فعال است null. */
    val disabledReason: String?,
    /** مبلغ معتبر از مانده بیشتر است و اضافه‌اش بستانکاری می‌شود. */
    val isOverpayment: Boolean,
)

/**
 * تصمیم فعال‌بودن دکمه ثبت پرداخت، جدا از رابط تا تست شود.
 * اضافه‌پرداخت (مبلغ معتبر بیشتر از مانده) هرگز دکمه را نمی‌بندد؛
 * فقط مبلغ خالی/نامعتبر، چک ناقص یا مشغول‌بودن صفحه می‌بندد و
 * برای هر کدام دلیل فارسی روشن کنار دکمه می‌آید.
 */
fun paymentButtonState(
    check: MoneyInputCheck,
    remainingToman: Long,
    isBusy: Boolean,
    paymentType: PaymentType,
    checkNumber: String,
    checkDueAtMillis: Long?,
    amountError: String? = check.error,
): PaymentButtonState {
    val amount = check.amountToman
    val overpayment = amount != null && amount > remainingToman
    val reason = when {
        isBusy -> "در حال انجام کار قبلی است؛ چند لحظه صبر کن."
        amountError != null -> amountError
        amount == null ->
            "مبلغ پرداخت را وارد کن تا دکمه ثبت فعال شود."
        paymentType == PaymentType.CHECK && checkNumber.isBlank() ->
            "شماره چک را وارد کن تا دکمه ثبت فعال شود."
        paymentType == PaymentType.CHECK && checkDueAtMillis == null ->
            "سررسید چک را از تقویم شمسی انتخاب کن تا دکمه ثبت فعال شود."
        else -> null
    }
    return PaymentButtonState(
        enabled = reason == null,
        disabledReason = reason,
        isOverpayment = overpayment,
    )
}

/**
 * دکمه ثبت پرداخت با رنگ صریح در هر دو حالت: فعال لیمویی با متن
 * مشکی و بسته سطح روشنِ کارت با متن خوانا و حاشیه؛ هیچ‌وقت با
 * شفافیت خاکستری و نامرئی نمی‌شود و دلیل بسته‌بودنش زیر خودش
 * نوشته می‌شود.
 */
@Composable
fun PaymentRecordButton(
    state: PaymentButtonState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(WorkshopSizes.PrimaryButtonHeight)
                .clip(RoundedCornerShape(50))
                .background(
                    if (state.enabled) {
                        WorkshopColors.Kraft
                    } else {
                        WorkshopColors.Surface2
                    },
                )
                .border(
                    1.dp,
                    if (state.enabled) {
                        WorkshopColors.Kraft
                    } else {
                        WorkshopColors.Line
                    },
                    RoundedCornerShape(50),
                )
                .semantics {
                    role = Role.Button
                    contentDescription = if (state.enabled) {
                        "ثبت پرداخت"
                    } else {
                        "ثبت پرداخت، غیرفعال: ${state.disabledReason}"
                    }
                }
                .clickable(enabled = state.enabled) { onClick() }
                .padding(horizontal = 22.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = if (state.enabled) {
                        WorkshopColors.OnKraft
                    } else {
                        WorkshopColors.Muted
                    },
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ثبت پرداخت",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (state.enabled) {
                        WorkshopColors.OnKraft
                    } else {
                        WorkshopColors.Ink
                    },
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
        }
        state.disabledReason?.let { reason ->
            Text(
                text = reason,
                color = WorkshopColors.Danger,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}
