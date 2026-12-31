package ir.ramin00542.boxmaking.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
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

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel = hiltViewModel(),
    // اسکرول تنظیمات از بیرون پیجر نگه داشته می‌شود تا تعویض تب دور
    // جای آن را گم نکند.
    scrollState: ScrollState? = null,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    SettingsScreen(
        settings = settings,
        onWorkshopNameChange = viewModel::setWorkshopName,
        onThemeModeChange = viewModel::setThemeMode,
        onAccentColorChange = viewModel::setAccentColor,
        onCurrencyUnitChange = viewModel::setCurrencyUnit,
        onDefaultBladeTypeChange = viewModel::setDefaultBladeType,
        onDefaultInvoiceNotesChange = viewModel::setDefaultInvoiceNotes,
        onWorkshopPhoneChange = viewModel::setWorkshopPhone,
        onWorkshopAddressChange = viewModel::setWorkshopAddress,
        onShowWorkshopContactOnInvoiceChange =
            viewModel::setShowWorkshopContactOnInvoice,
        onMonthlyGoalChange = viewModel::setMonthlyGoal,
        scrollState = scrollState,
    )
}

/**
 * پروفایل طرح تازه: همان تنظیمات کامل زیر بخش حساب کاربری می‌آید و از
 * آیکون پروفایل سربرگ تب‌ها باز می‌شود؛ تب تنظیمات جدا دیگر نیست.
 */
@Composable
fun ProfileRoute(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
    scrollState: ScrollState? = null,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    SettingsScreen(
        settings = settings,
        onWorkshopNameChange = viewModel::setWorkshopName,
        onThemeModeChange = viewModel::setThemeMode,
        onAccentColorChange = viewModel::setAccentColor,
        onCurrencyUnitChange = viewModel::setCurrencyUnit,
        onDefaultBladeTypeChange = viewModel::setDefaultBladeType,
        onDefaultInvoiceNotesChange = viewModel::setDefaultInvoiceNotes,
        onWorkshopPhoneChange = viewModel::setWorkshopPhone,
        onWorkshopAddressChange = viewModel::setWorkshopAddress,
        onShowWorkshopContactOnInvoiceChange =
            viewModel::setShowWorkshopContactOnInvoice,
        onMonthlyGoalChange = viewModel::setMonthlyGoal,
        profileMode = true,
        onBack = onBack,
        scrollState = scrollState,
    )
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onWorkshopNameChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentColorChange: (Long) -> Unit = {},
    onCurrencyUnitChange: (CurrencyUnit) -> Unit,
    onDefaultBladeTypeChange: (BladeType?) -> Unit,
    onDefaultInvoiceNotesChange: (String) -> Unit = {},
    onWorkshopPhoneChange: (String) -> Unit = {},
    onWorkshopAddressChange: (String) -> Unit = {},
    onShowWorkshopContactOnInvoiceChange: (Boolean) -> Unit = {},
    onMonthlyGoalChange: (Long) -> Unit = {},
    profileMode: Boolean = false,
    onBack: (() -> Unit)? = null,
    scrollState: ScrollState? = null,
) {
    // بدون کلید: اگر با هر حرف از تنظیمات بازسازی شود نشانگر می‌پرد.
    // ماندگارند تا مرگ پروسه متن نیمه‌کاره را، حتی پیش از نوشته‌شدن
    // روی دیسک، برگرداند؛ مقدار اولیه از تنظیمات ذخیره‌شده می‌آید.
    var workshopName by rememberSaveable {
        mutableStateOf(settings.workshopName)
    }
    var defaultInvoiceNotes by rememberSaveable {
        mutableStateOf(settings.defaultInvoiceNotes)
    }
    var workshopPhone by rememberSaveable {
        mutableStateOf(settings.workshopPhone)
    }
    var workshopAddress by rememberSaveable {
        mutableStateOf(settings.workshopAddress)
    }
    var monthlyGoalText by rememberSaveable {
        mutableStateOf(
            if (settings.monthlyGoalToman > 0) {
                settings.monthlyGoalToman.toMoneyInputText(settings.currencyUnit)
            } else {
                ""
            },
        )
    }
    var monthlyGoalError by rememberSaveable { mutableStateOf<String?>(null) }
    ScrollChromeContainer {
    Column(modifier = Modifier.fillMaxSize()) {
        CollapsibleChrome {
        CurvedHeader(
            title = if (profileMode) "پروفایل" else "تنظیمات",
            subtitle = if (profileMode) {
                "حساب کاربری و تنظیمات کارگاه"
            } else {
                "ظاهر، پول و پیش‌فرض‌های کارگاه"
            },
            onBack = onBack,
            pill = true,
            modifier = Modifier.padding(
                horizontal = WorkshopSizes.ScreenPadding,
                vertical = WorkshopSizes.HeaderVerticalPadding,
            ),
        )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState ?: rememberScrollState())
                .padding(
                    horizontal = WorkshopSpacing.ScreenHorizontal,
                    vertical = WorkshopSizes.SectionGap,
                ),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            // خلاصه زنده تنظیمات مثل KPI نمونه؛ با هر تغییر همان لحظه
            // مقدار تازه را نشان می‌دهد.
            WorkshopCard {
                Text(
                    text = settings.workshopName.ifBlank { "کارگاه جعبه‌سازی" },
                    style = MaterialTheme.typography.headlineSmall,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(8.dp))
                SettingsStatusDot(
                    text = when (settings.themeMode) {
                        ThemeMode.SYSTEM -> "تم سیستم"
                        ThemeMode.LIGHT -> "تم روشن"
                        ThemeMode.DARK -> "تم تیره"
                    },
                    color = WorkshopColors.Ok,
                )
                Spacer(modifier = Modifier.height(18.dp))
                SettingsKpiPanel {
                    SettingsKpiRow(
                        label = "واحد پول",
                        value = settings.currencyUnit.label,
                    )
                    SettingsKpiRow(
                        label = "تیغه پیش‌فرض",
                        value = settings.defaultBladeType?.label ?: "ثبت نشده",
                    )
                    SettingsKpiRow(
                        label = "تماس روی فاکتور",
                        value = if (settings.showWorkshopContactOnInvoice) {
                            "نمایش داده می‌شود"
                        } else {
                            "نمایش داده نمی‌شود"
                        },
                    )
                }
            }
            if (profileMode) {
                AccountCard()
            }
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(WorkshopColors.Surface2)
                        .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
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
                    helper = "رنگ تأکید هر دو تم از پالت زیر انتخاب می‌شود",
                    onSelectIndex = { index ->
                        onThemeModeChange(ThemeMode.entries[index])
                    },
                )
                AccentColorPicker(
                    selectedArgb = settings.accentColorArgb,
                    onAccentColorChange = onAccentColorChange,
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
            FormSection(title = "هدف ماهانه") {
                WorkshopTextField(
                    label = "هدف سود خالص ماه جاری (${settings.currencyUnit.label})",
                    value = monthlyGoalText,
                    placeholder = "خالی یعنی هدف تنظیم نشده است",
                    helper = "در حساب کارگاه و خانه برای پیشرفت هدف همین ماه دیده می‌شود",
                    error = monthlyGoalError,
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value ->
                        monthlyGoalText = value
                        if (normalizeNumberText(value).isEmpty()) {
                            monthlyGoalError = null
                            onMonthlyGoalChange(0L)
                        } else {
                            val check = checkMoneyInput(
                                raw = value,
                                unit = settings.currencyUnit,
                            )
                            monthlyGoalError = check.error
                            if (check.isValid) {
                                onMonthlyGoalChange(check.amountToman ?: 0L)
                            }
                        }
                    },
                )
            }
            Text(
                text = "برنامه مدیریت کارگاه جعبه‌سازی · نسخه ۰٫۱۱٫۰",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
    }
}

/**
 * بخش حساب کاربری پروفایل، فعلاً فقط طرح است: سرور و حساب واقعی هنوز
 * نیست، پس دکمه‌ها غیرفعال‌اند، رمز گرفته یا ذخیره یا ارسال نمی‌شود و
 * روشن نوشته شده همگام‌سازی ابری هنوز فعال نیست و داده روی همین گوشی
 * است. با آمدن سرویس ابری، ورود با گوگل یا ایمیل همین‌جا فعال می‌شود
 * تا اطلاعات روی گوشی دیگر هم بیاید.
 */
@Composable
private fun AccountCard() {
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
        PrimaryPillButton(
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

/** کارت داخلی گرد تنظیمات، هم‌زبان کارت‌های KPI نمونه. */
@Composable
private fun SettingsKpiPanel(
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(WorkshopColors.Surface2)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content,
    )
}

/** ردیف شاخص/مقدار تنظیمات: برچسب کوچک و مقدار درشت روبه‌رویش. */
@Composable
private fun SettingsKpiRow(label: String, value: String) {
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
private fun SettingsStatusDot(text: String, color: Color) {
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
