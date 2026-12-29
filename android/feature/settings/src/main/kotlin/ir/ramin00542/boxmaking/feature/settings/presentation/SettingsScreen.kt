package ir.ramin00542.boxmaking.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.ThemeMode
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    SettingsScreen(
        settings = settings,
        onWorkshopNameChange = viewModel::setWorkshopName,
        onThemeModeChange = viewModel::setThemeMode,
        onCurrencyUnitChange = viewModel::setCurrencyUnit,
        onDefaultBladeTypeChange = viewModel::setDefaultBladeType,
    )
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onWorkshopNameChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onCurrencyUnitChange: (CurrencyUnit) -> Unit,
    onDefaultBladeTypeChange: (BladeType?) -> Unit,
) {
    // بدون کلید: اگر با هر حرف از تنظیمات بازسازی شود نشانگر می‌پرد.
    var workshopName by remember { mutableStateOf(settings.workshopName) }
    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = "تنظیمات",
            subtitle = "ظاهر، پول و پیش‌فرض‌های کارگاه",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FormSection(title = "کارگاه") {
                WorkshopTextField(
                    label = "نام کارگاه",
                    value = workshopName,
                    placeholder = "مثل کارگاه جعبه‌سازی…",
                    helper = "روی سربرگ فاکتور و جاهای لازم برنامه نشان داده می‌شود",
                    onValueChange = { value ->
                        workshopName = value
                        onWorkshopNameChange(value)
                    },
                )
                val bladeOptions = listOf("ثبت نشده") + BladeType.entries.map { it.label }
                WorkshopDropdown(
                    label = "نوع تیغه پیش‌فرض قالب تازه",
                    selectedText = settings.defaultBladeType?.label ?: "ثبت نشده",
                    selectedIndex = if (settings.defaultBladeType == null) {
                        0
                    } else {
                        BladeType.entries.indexOf(settings.defaultBladeType) + 1
                    },
                    options = bladeOptions,
                    helper = "در فرم قالب تازه از اول انتخاب شده است",
                    onSelectIndex = { index ->
                        onDefaultBladeTypeChange(
                            if (index == 0) null else BladeType.entries[index - 1],
                        )
                    },
                )
            }
            FormSection(title = "ظاهر و پول") {
                WorkshopDropdown(
                    label = "تم برنامه",
                    selectedText = settings.themeMode.label,
                    selectedIndex = ThemeMode.entries.indexOf(settings.themeMode),
                    options = ThemeMode.entries.map { it.label },
                    helper = "تم تیره با همان رنگ‌های کرافت و گرافیت کارگاه است",
                    onSelectIndex = { index ->
                        onThemeModeChange(ThemeMode.entries[index])
                    },
                )
                WorkshopDropdown(
                    label = "واحد پول",
                    selectedText = settings.currencyUnit.label,
                    selectedIndex = CurrencyUnit.entries.indexOf(settings.currencyUnit),
                    options = CurrencyUnit.entries.map { it.label },
                    helper = "مبلغ‌های فاکتور و مانده‌ها با این واحد نشان داده و وارد می‌شوند",
                    onSelectIndex = { index ->
                        onCurrencyUnitChange(CurrencyUnit.entries[index])
                    },
                )
            }
            Text(
                text = "برنامه مدیریت کارگاه جعبه‌سازی · نسخه ۰٫۴٫۰",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
