package ir.ramin00542.boxmaking.feature.settings.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors

/**
 * پانویس نسخه برنامه از نسخه واقعی نصب‌شده (PackageManager) می‌آید،
 * نه عدد ثابت در کد که با هر انتشار کهنه می‌شود.
 */
@Composable
internal fun AppVersionFooter() {
    val context = LocalContext.current
    val versionName = remember(context) {
        runCatching {
            context.packageManager
                .getPackageInfo(context.packageName, 0)
                .versionName
        }.getOrNull()
    }
    val versionText = versionName
        ?.takeIf { it.isNotBlank() }
        ?.toPersianDigits()
        ?.replace('.', '٫')
    Text(
        text = if (versionText == null) {
            "برنامه مدیریت کارگاه جعبه‌سازی"
        } else {
            "برنامه مدیریت کارگاه جعبه‌سازی · نسخه $versionText"
        },
        style = MaterialTheme.typography.bodyMedium,
        color = WorkshopColors.Muted,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 6.dp),
    )
}
