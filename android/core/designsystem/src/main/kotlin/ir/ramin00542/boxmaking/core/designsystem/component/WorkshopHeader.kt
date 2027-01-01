package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes

/**
 * سربرگ مینیمال نمونه مرجع: عنوان کوچک وسط صفحه، زیرعنوان کم‌رنگ
 * کوچک زیر آن و اقدام‌ها به صورت آیکون خطی در دایره ذغالی دو طرف.
 * بدون کادر و بدون عنوان درشت؛ در فهرست‌ها دایره جستجو جای اقدام
 * سمت چپ می‌نشیند و با بازشدن، عنوان با همان انیمیشن قبلی از پشت
 * کادر مات جستجو خارج می‌شود.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurvedHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    action: @Composable (() -> Unit)? = null,
    /**
     * قرص شیشه‌ای هم‌شکل سربرگ فهرست‌ها؛ فرم و جزئیات و تنظیمات با
     * همین قرص و همان حاشیه فهرست شروع می‌شوند تا جای محتوا نپرد.
     */
    pill: Boolean = false,
    /**
     * سربرگ فشرده تب‌های اصلی: عنوان کوچک و زیرعنوان کم‌رنگ کنار هم
     * در یک ردیف ۴۸dp؛ زیرعنوان بلند (حساب کارگاه) به‌جای بریده‌شدن
     * زیر عنوان می‌رود و باز داخل همان ارتفاع جا می‌شود. هیچ متنی
     * حذف نمی‌شود.
     */
    compact: Boolean = false,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(
                min = if (compact) {
                    WorkshopSizes.CompactHeaderHeight
                } else {
                    WorkshopSizes.HeaderHeight
                },
            )
            // سربرگ تخت روی پس‌زمینه است؛ قرص براق کروم حذف شد تا
            // مثل عکس مرجع فقط عنوان و دو دایره کوچک دیده شود.
            .then(if (pill) Modifier.padding(horizontal = 4.dp) else Modifier),
    ) {
        if (compact) {
            // یک ردیف وسط‌چین: عنوان پررنگ و زیرعنوان کم‌رنگ کنارش؛
            // جای دایره‌های دو طرف خالی می‌ماند تا زیرشان نرود.
            FlowRow(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 56.dp),
                horizontalArrangement = Arrangement.spacedBy(
                    6.dp,
                    Alignment.CenterHorizontally,
                ),
                verticalArrangement = Arrangement.Center,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 16.sp,
                        lineHeight = 20.sp,
                    ),
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                        ),
                        color = WorkshopColors.Muted,
                        // زیرعنوان بلند خط دوم می‌شود، بریده نمی‌شود.
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    // جای آیکون‌های دو طرف خالی می‌ماند تا عنوان دقیقاً
                    // وسط بماند و زیر دکمه برگشت یا اقدام نرود.
                    .padding(horizontal = 64.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                    ),
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                        ),
                        color = WorkshopColors.Muted,
                        // زیرعنوان بلند تا دو خط می‌آید و در ارتفاع ثابت
                        // سربرگ جا می‌شود؛ بریده و ناقص دیده نمی‌شود.
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(48.dp)
                    .clip(CircleShape)
                    .semantics { role = Role.Button }
                    .clickable { onBack() },
                contentAlignment = Alignment.Center,
            ) {
                // دایره شیشه‌ای کوچک‌تر از هدف لمسی ۴۸ است؛ آیکون خطی
                // مینیمال نمونه روی سطح تقریباً مات با مرز روشن.
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(WorkshopColors.Surface2),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "برگرد",
                        tint = WorkshopColors.Ink,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }
        if (action != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                action()
            }
        }
    }
}

