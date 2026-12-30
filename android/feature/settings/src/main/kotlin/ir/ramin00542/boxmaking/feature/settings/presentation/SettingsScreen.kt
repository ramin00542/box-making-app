package ir.ramin00542.boxmaking.feature.settings.presentation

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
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
        onDefaultInvoiceNotesChange = viewModel::setDefaultInvoiceNotes,
        onWorkshopPhoneChange = viewModel::setWorkshopPhone,
        onWorkshopAddressChange = viewModel::setWorkshopAddress,
        onShowWorkshopContactOnInvoiceChange =
            viewModel::setShowWorkshopContactOnInvoice,
    )
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onWorkshopNameChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onCurrencyUnitChange: (CurrencyUnit) -> Unit,
    onDefaultBladeTypeChange: (BladeType?) -> Unit,
    onDefaultInvoiceNotesChange: (String) -> Unit = {},
    onWorkshopPhoneChange: (String) -> Unit = {},
    onWorkshopAddressChange: (String) -> Unit = {},
    onShowWorkshopContactOnInvoiceChange: (Boolean) -> Unit = {},
) {
    // بدون کلید: اگر با هر حرف از تنظیمات بازسازی شود نشانگر می‌پرد.
    var workshopName by remember { mutableStateOf(settings.workshopName) }
    var defaultInvoiceNotes by remember {
        mutableStateOf(settings.defaultInvoiceNotes)
    }
    var workshopPhone by remember { mutableStateOf(settings.workshopPhone) }
    var workshopAddress by remember { mutableStateOf(settings.workshopAddress) }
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
                WorkshopTextField(
                    label = "تلفن کارگاه",
                    value = workshopPhone,
                    placeholder = "مثل ۰۲۱… یا ۰۹۱۲…",
                    helper = "در پیش‌نمایش و چاپ فاکتور کنار نام کارگاه می‌آید",
                    keyboardType = KeyboardType.Phone,
                    onValueChange = { value ->
                        workshopPhone = value
                        onWorkshopPhoneChange(value)
                    },
                )
                WorkshopTextField(
                    label = "نشانی کارگاه",
                    value = workshopAddress,
                    placeholder = "مثل شهر، خیابان، پلاک…",
                    helper = "در پیش‌نمایش و چاپ فاکتور کنار نام کارگاه می‌آید",
                    singleLine = false,
                    minLines = 2,
                    onValueChange = { value ->
                        workshopAddress = value
                        onWorkshopAddressChange(value)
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
            FormSection(title = "فاکتور") {
                WorkshopTextField(
                    label = "توضیحات پیش‌فرض فاکتور",
                    value = defaultInvoiceNotes,
                    placeholder = "مثل شرایط پرداخت و تحویل…",
                    helper = "در سند تازه از اول نوشته شده است و همان‌جا قابل تغییر است",
                    singleLine = false,
                    minLines = 3,
                    onValueChange = { value ->
                        defaultInvoiceNotes = value
                        onDefaultInvoiceNotesChange(value)
                    },
                )
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "نمایش نشانی و تلفن در پیش‌نمایش/چاپ",
                            style = MaterialTheme.typography.labelLarge,
                            color = WorkshopColors.Ink,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp),
                        )
                        Switch(
                            checked = settings.showWorkshopContactOnInvoice,
                            onCheckedChange = onShowWorkshopContactOnInvoiceChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = WorkshopColors.OnKraft,
                                checkedTrackColor = WorkshopColors.Kraft,
                                checkedBorderColor = WorkshopColors.Kraft,
                                uncheckedThumbColor = WorkshopColors.Muted,
                                uncheckedTrackColor = WorkshopColors.Surface2,
                                uncheckedBorderColor = WorkshopColors.Line,
                            ),
                        )
                    }
                    Text(
                        text = "اگر خاموش باشد فقط نام کارگاه روی سند می‌آید",
                        style = MaterialTheme.typography.bodySmall,
                        color = WorkshopColors.Muted,
                        modifier = Modifier.padding(start = 8.dp, top = 4.dp),
                    )
                }
            }
            FormSection(title = "ظاهر و پول") {
                WorkshopSegmentedSelector(
                    label = "تم برنامه",
                    selectedIndex = ThemeMode.entries.indexOf(settings.themeMode),
                    options = listOf("سیستم", "روشن", "تیره"),
                    helper = "تم تیره با همان رنگ‌های سیاه و طلایی کارگاه است",
                    onSelectIndex = { index ->
                        onThemeModeChange(ThemeMode.entries[index])
                    },
                )
                WorkshopSegmentedSelector(
                    label = "واحد پول",
                    selectedIndex = CurrencyUnit.entries.indexOf(settings.currencyUnit),
                    options = CurrencyUnit.entries.map { it.label },
                    helper = "مبلغ‌های فاکتور و مانده‌ها با این واحد نشان داده و وارد می‌شوند",
                    onSelectIndex = { index ->
                        onCurrencyUnitChange(CurrencyUnit.entries[index])
                    },
                )
            }
            Text(
                text = "برنامه مدیریت کارگاه جعبه‌سازی · نسخه ۰٫۸٫۱",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
