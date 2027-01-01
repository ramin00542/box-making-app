package ir.ramin00542.boxmaking.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.ThemeMode
import ir.ramin00542.boxmaking.core.common.checkMoneyInput
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing

/**
 * بخش حساب کاربری پروفایل، فعلاً فقط طرح است: سرور و حساب واقعی هنوز
 * نیست، پس دکمه‌ها غیرفعال‌اند، رمز گرفته یا ذخیره یا ارسال نمی‌شود و
 * روشن نوشته شده همگام‌سازی ابری هنوز فعال نیست و داده روی همین گوشی
 * است. با آمدن سرویس ابری، ورود با گوگل یا ایمیل همین‌جا فعال می‌شود
 * تا اطلاعات روی گوشی دیگر هم بیاید.
 */
@Composable
internal fun AccountCard() {
    WorkshopCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(WorkshopColors.KraftSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "ک",
                    style = MaterialTheme.typography.titleLarge,
                    color = WorkshopColors.KraftDeep,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "حساب کاربری",
                    style = MaterialTheme.typography.titleMedium,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                SettingsStatusDot(
                    text = "همگام‌سازی ابری به‌زودی",
                    color = WorkshopColors.Warn,
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "همگام‌سازی چندکاربره در نسخه بعدی با سرویس ابری " +
                "فعال می‌شود: هر نفر با حساب خودش وارد می‌شود، نقش و " +
                "دسترسی دارد و معلوم است هر رکورد را چه کسی و کی " +
                "ویرایش کرده تا چند نفر هم‌زمان اطلاعات ثبت کنند. " +
                "فعلاً داده‌ها فقط روی همین گوشی ذخیره می‌شوند و رمز " +
                "واقعی اینجا گرفته نمی‌شود.",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
        )
        Spacer(modifier = Modifier.height(16.dp))
        GhostPillButton(
            text = "ورود با گوگل · به‌زودی",
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        GhostPillButton(
            text = "ورود با ایمیل و رمز · به‌زودی",
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * هشدار پشتیبان ابری عکس‌ها: عکس قالب و رسید عمداً از پشتیبان ابری
 * خودکار اندروید بیرون‌اند تا حجمشان پشتیبان داده‌ها را بی‌صدا
 * متوقف نکند؛ با بازیابی پشتیبان ابری روی گوشی تازه برنمی‌گردند.
 */
@Composable
internal fun PhotoBackupWarningCard() {
    WorkshopCard {
        SettingsStatusDot(
            text = "عکس‌ها در پشتیبان ابری نیستند",
            color = WorkshopColors.Warn,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "عکس‌های قالب و رسید در پشتیبان ابری خودکار " +
                "اندروید نمی‌آیند تا حجم زیادشان پشتیبان داده‌های " +
                "کارگاه را بی‌صدا متوقف نکند. داده‌ها پشتیبان ابری " +
                "دارند، ولی عکس‌ها با تعویض گوشی و بازیابی پشتیبان " +
                "ابری برنمی‌گردند؛ برای نگه‌داشتن عکس‌ها از آن‌ها " +
                "جای دیگری هم نسخه داشته باش.",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
        )
    }
}

/** کارت داخلی گرد تنظیمات، هم‌زبان کارت‌های KPI نمونه. */
@Composable
internal fun SettingsKpiPanel(
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WorkshopColors.Surface2)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

/** ردیف شاخص/مقدار تنظیمات: برچسب کوچک و مقدار درشت روبه‌رویش. */
@Composable
internal fun SettingsKpiRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

/** وضعیت جاری با نقطه و برچسب، بدون قاب چیپ. */
@Composable
internal fun SettingsStatusDot(text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
