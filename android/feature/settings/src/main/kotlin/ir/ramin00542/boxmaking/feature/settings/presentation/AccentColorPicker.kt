package ir.ramin00542.boxmaking.feature.settings.presentation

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.AccentColorPresets
import ir.ramin00542.boxmaking.core.common.accentArgbFromHsl
import ir.ramin00542.boxmaking.core.common.accentHsl
import ir.ramin00542.boxmaking.core.common.formatAccentHex
import ir.ramin00542.boxmaking.core.common.normalizeAccentArgb
import ir.ramin00542.boxmaking.core.common.parseAccentHex
import ir.ramin00542.boxmaking.core.common.readableOnAccentArgb
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors

/**
 * پالت رنگ تأکید در تنظیمات: رنگ‌های آماده خوانا، اسلایدر رنگ
 * دلخواه و ورودی کد هگز با پیش‌نمایش زنده. هر انتخاب همان لحظه
 * اعمال و ماندگار ذخیره می‌شود و دکمه اصلی و تب فعال و چیپ
 * انتخاب‌شده و نمودار و نوار پیشرفت را در همه صفحه‌ها عوض می‌کند؛
 * متن روی رنگ بر اساس روشنایی‌اش مشکی یا سفید می‌شود و اگر رنگ روی
 * کارت تم خوانا نباشد نسخه روشن‌تر یا تیره‌تر همان رنگ به کار
 * می‌رود. رنگ‌های وضعیت موفق و مانده و خطر ثابت می‌مانند.
 */
@Composable
fun AccentColorPicker(
    selectedArgb: Long,
    onAccentColorChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedColor = normalizeAccentArgb(selectedArgb)
    // اسلایدرها و کد هگز از رنگ ذخیره‌شده شروع می‌کنند و هر تغییر
    // این‌جا هم وضعیت محلی و هم تنظیم ماندگار را با هم جلو می‌برد.
    val initialHsl = remember { accentHsl(selectedColor) }
    var hue by rememberSaveable { mutableFloatStateOf(initialHsl.hue) }
    var saturation by rememberSaveable {
        mutableFloatStateOf(initialHsl.saturation)
    }
    var lightness by rememberSaveable {
        mutableFloatStateOf(initialHsl.lightness)
    }
    var hexText by rememberSaveable { mutableStateOf(formatAccentHex(selectedColor)) }
    var hexError by rememberSaveable { mutableStateOf<String?>(null) }

    fun applyColor(argb: Long) {
        val hsl = accentHsl(argb)
        hue = hsl.hue
        saturation = hsl.saturation
        lightness = hsl.lightness
        hexText = formatAccentHex(argb)
        hexError = null
        onAccentColorChange(normalizeAccentArgb(argb))
    }

    fun applySliders() {
        val argb = accentArgbFromHsl(hue, saturation, lightness)
        hexText = formatAccentHex(argb)
        hexError = null
        onAccentColorChange(argb)
    }

    Column(modifier = modifier) {
        Text(
            text = "رنگ تأکید برنامه",
            style = MaterialTheme.typography.labelMedium,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 6.dp, bottom = 7.dp),
        )
        AccentColorPresets.chunked(4).forEach { rowPresets ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowPresets.forEach { preset ->
                    val isSelected = preset.argb == selectedColor
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(preset.argb))
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) {
                                        WorkshopColors.Ink
                                    } else {
                                        WorkshopColors.Line
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                )
                                .clickable(role = Role.RadioButton) {
                                    applyColor(preset.argb)
                                }
                                .semantics {
                                    contentDescription =
                                        "رنگ تأکید ${preset.label}"
                                    selected = isSelected
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Color(
                                                readableOnAccentArgb(
                                                    preset.argb,
                                                ),
                                            ),
                                        ),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) {
                                WorkshopColors.Ink
                            } else {
                                WorkshopColors.Muted
                            },
                            fontWeight = if (isSelected) {
                                FontWeight.ExtraBold
                            } else {
                                FontWeight.Normal
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
        // پیش‌نمایش زنده با همان رنگ انتخابی و متن خوانای رویش؛
        // خود صفحه تنظیمات هم همان لحظه رنگ تازه را نشان می‌دهد.
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(selectedColor))
                    .padding(horizontal = 18.dp, vertical = 11.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "پیش‌نمایش دکمه اصلی",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(readableOnAccentArgb(selectedColor)),
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = AccentColorPresets
                    .firstOrNull { it.argb == selectedColor }
                    ?.label
                    ?: "رنگ دلخواه",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        AccentSliderRow(
            label = "درجه رنگ",
            value = hue,
            valueRange = 0f..360f,
            onValueChange = {
                hue = it
                applySliders()
            },
        )
        AccentSliderRow(
            label = "اشباع",
            value = saturation,
            valueRange = 0f..1f,
            onValueChange = {
                saturation = it
                applySliders()
            },
        )
        AccentSliderRow(
            label = "روشنایی",
            value = lightness,
            valueRange = 0.05f..0.95f,
            onValueChange = {
                lightness = it
                applySliders()
            },
        )
        // کد هگز چپ‌به‌راست خوانده می‌شود تا # سر جایش بماند.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            WorkshopTextField(
                label = "کد رنگ دلخواه",
                value = hexText,
                placeholder = "#C8F542",
                helper = "شش رقم هگز، مثل C8F542#؛ همان لحظه اعمال می‌شود",
                error = hexError,
                keyboardType = KeyboardType.Ascii,
                onValueChange = { value ->
                    hexText = value
                    val parsed = parseAccentHex(value)
                    if (parsed != null) {
                        val hsl = accentHsl(parsed)
                        hue = hsl.hue
                        saturation = hsl.saturation
                        lightness = hsl.lightness
                        hexError = null
                        onAccentColorChange(parsed)
                    } else {
                        val cleaned = value.trim().removePrefix("#")
                        val hasInvalidChar = cleaned.any { char ->
                            char !in '0'..'9' &&
                                char !in 'a'..'f' &&
                                char !in 'A'..'F' &&
                                char !in "۰۱۲۳۴۵۶۷۸۹٠١٢٣٤٥٦٧٨٩"
                        }
                        hexError = if (
                            cleaned.isNotEmpty() &&
                            (cleaned.length > 6 || hasInvalidChar)
                        ) {
                            "کد رنگ باید شش رقم هگز باشد، مثل C8F542#"
                        } else {
                            null
                        }
                    }
                },
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "اگر رنگ انتخابی روی کارت تم خوانا نباشد، نسخه " +
                "روشن‌تر یا تیره‌تر همان رنگ به کار می‌رود تا متن " +
                "همیشه خوانا بماند. رنگ‌های وضعیت موفق و مانده و " +
                "خطر ثابت‌اند و با این انتخاب عوض نمی‌شوند.",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            modifier = Modifier.padding(horizontal = 6.dp),
        )
    }
}

/** یک ردیف اسلایدر رنگ دلخواه؛ رنگ اسلایدر نسخه خوانای تم جاری است. */
@Composable
private fun AccentSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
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
            modifier = Modifier.padding(start = 6.dp),
        )
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = WorkshopColors.KraftDeep,
                activeTrackColor = WorkshopColors.Kraft,
                inactiveTrackColor = WorkshopColors.Line,
            ),
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = label },
        )
    }
}
