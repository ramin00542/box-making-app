package ir.ramin00542.boxmaking.core.designsystem.component

import android.icu.text.DateFormat
import android.icu.util.ULocale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import java.util.Date

/** نمایش تاریخ شمسی از میلی‌ثانیه epoch، مثل `faDate` نسخه وب. */
fun formatPersianDate(millis: Long?): String {
    if (millis == null) return "—"
    val format = DateFormat.getDateInstance(
        DateFormat.MEDIUM,
        ULocale("fa_IR@calendar=persian"),
    )
    return format.format(Date(millis))
}

/** زمینه کرافت گرم با هاله‌های کهربایی ملایم، مثل پس‌زمینه نسخه وب. */
@Composable
fun WorkshopBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WorkshopColors.Bg),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFFC98F3F).copy(alpha = 0.16f),
                radius = size.width * 0.55f,
                center = Offset(size.width * 1.02f, -size.height * 0.06f),
            )
            drawCircle(
                color = Color(0xFFB57E35).copy(alpha = 0.10f),
                radius = size.width * 0.45f,
                center = Offset(-size.width * 0.18f, size.height * 0.38f),
            )
            drawCircle(
                color = Color(0xFF7D531F).copy(alpha = 0.08f),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.55f, size.height * 1.08f),
            )
        }
        content()
    }
}

/**
 * سربرگ منحنی گرافیت تیره هر صفحه با هاله کهربایی و قوس خط‌چین برش؛
 * عنوان، زیرعنوان و اقدام اصلی داخل آن‌اند، مثل `.page-head` نسخه وب.
 */
@Composable
fun CurvedHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    action: @Composable (() -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(32.dp), clip = false)
            .clip(RoundedCornerShape(32.dp))
            .background(WorkshopColors.DarkGradient),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color(0xFFC98F3F).copy(alpha = 0.38f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.08f, -size.height * 0.55f),
            )
            drawCircle(
                color = Color(0xFFF6E8CF).copy(alpha = 0.30f),
                radius = size.width * 0.55f,
                center = Offset(size.width * 1.12f, size.height * 1.55f),
                style = Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f)),
                ),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF6E8CF).copy(alpha = 0.16f))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "برگرد",
                        tint = WorkshopColors.HeaderText,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = WorkshopColors.HeaderText,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WorkshopColors.HeaderSub,
                    )
                }
            }
            if (action != null) {
                Spacer(modifier = Modifier.width(12.dp))
                action()
            }
        }
    }
}

/** دکمه قرصی اصلی با گرادیان کرافت؛ روی سربرگ تیره نسخه روشن آن می‌آید. */
@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDarkHeader: Boolean = false,
    icon: ImageVector? = null,
    testTag: String? = null,
) {
    val brush = if (onDarkHeader) {
        WorkshopColors.HeaderButtonGradient
    } else {
        WorkshopColors.KraftGradient
    }
    val contentColor = if (onDarkHeader) WorkshopColors.HeaderButtonText else Color.White
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = 52.dp)
            .shadow(10.dp, RoundedCornerShape(50), clip = false)
            .clip(RoundedCornerShape(50))
            .background(brush)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = contentColor)
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

/** دکمه قرصی فرعی روشن با حاشیه کرافت. */
@Composable
fun GhostPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface)
            .border(1.5.dp, WorkshopColors.Line, RoundedCornerShape(50))
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = WorkshopColors.KraftDeep,
                )
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

/** دکمه قرصی خطر با گرادیان قرمز گرم. */
@Composable
fun DangerPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.DangerGradient)
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

/**
 * کارت منحنی سایه‌دار با خط برش خط‌چین بالا؛ شبیه برچسب روی قفسه در نسخه وب.
 */
@Composable
fun WorkshopCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(28.dp), clip = false)
            .clip(RoundedCornerShape(28.dp))
            .background(WorkshopColors.CardGradient)
            .border(1.dp, WorkshopColors.Line.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .padding(horizontal = 22.dp),
        ) {
            drawLine(
                color = WorkshopColors.Kraft.copy(alpha = 0.5f),
                start = Offset(0f, 4f),
                end = Offset(size.width, 4f),
                strokeWidth = 5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f)),
            )
        }
        Column(
            modifier = Modifier.padding(18.dp),
            content = content,
        )
    }
}

/** نوار جستجوی قرصی شیشه‌ای نسخه وب. */
@Composable
fun PillSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(30.dp), clip = false)
            .clip(RoundedCornerShape(30.dp))
            .background(WorkshopColors.Surface.copy(alpha = 0.88f))
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(30.dp))
            .padding(8.dp),
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
            placeholder = { Text(text = placeholder, color = WorkshopColors.Muted) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "جستجو",
                    tint = WorkshopColors.KraftDeep,
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = WorkshopColors.Kraft,
                unfocusedBorderColor = WorkshopColors.Line,
            ),
        )
    }
}

/** کد تیره قرصی روی کارت، مثل کد قالب و شماره فاکتور در نسخه وب. */
@Composable
fun CodePill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Ink)
            .padding(horizontal = 14.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFFF3E5CD),
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

/** چیپ وضعیت با نقطه رنگی، مثل نشان وضعیت نسخه وب. */
@Composable
fun StatusChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 13.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(contentColor),
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

/** برچسب اندازه‌گیری خط‌چین ابعاد و شمارها روی کارت. */
@Composable
fun MeasurePill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.KraftSoft)
            .border(
                1.5.dp,
                WorkshopColors.Kraft.copy(alpha = 0.55f),
                RoundedCornerShape(50),
            )
            .padding(horizontal = 15.dp, vertical = 5.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF5F421A),
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

/** آواتار مشتری با حرف اول نام و گرادیان کرافت روشن نسخه وب. */
@Composable
fun CustomerAvatar(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(58.dp)
            .shadow(8.dp, RoundedCornerShape(20.dp), clip = false)
            .clip(RoundedCornerShape(20.dp))
            .background(WorkshopColors.AvatarGradient),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = name.trim().firstOrNull()?.toString() ?: "؟",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = WorkshopColors.HeaderButtonText,
        )
    }
}

/** حالت خالی با حاشیه خط‌چین کرافت، مثل نسخه وب. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(WorkshopColors.CardGradient)
            .border(
                2.dp,
                WorkshopColors.Kraft.copy(alpha = 0.45f),
                RoundedCornerShape(32.dp),
            )
            .padding(horizontal = 24.dp, vertical = 42.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = WorkshopColors.Kraft,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** بخش فرم با عنوان قرصی گرادیانی، مثل fieldset و legend نسخه وب. */
@Composable
fun FormSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(7.dp, RoundedCornerShape(28.dp), clip = false)
            .clip(RoundedCornerShape(28.dp))
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line.copy(alpha = 0.85f), RoundedCornerShape(28.dp)),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(WorkshopColors.KraftGradient)
                    .padding(horizontal = 16.dp, vertical = 5.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content,
            )
        }
    }
}

/** ورودی فرم با برچسب و خطای فارسی کنار همان فیلد. */
@Composable
fun WorkshopTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    helper: String? = null,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 8.dp, bottom = 5.dp),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp),
            placeholder = placeholder?.let { { Text(text = it, color = WorkshopColors.Muted) } },
            isError = error != null,
            supportingText = {
                when {
                    error != null -> Text(text = error, color = WorkshopColors.Danger)
                    helper != null -> Text(text = helper, color = WorkshopColors.Muted)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = singleLine,
            minLines = minLines,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                errorContainerColor = Color.White,
                focusedBorderColor = WorkshopColors.Kraft,
                unfocusedBorderColor = WorkshopColors.Line,
                errorBorderColor = WorkshopColors.Danger,
            ),
        )
    }
}

/** انتخاب از فهرست با همان ظاهر ورودی‌های فرم. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopDropdown(
    label: String,
    selectedText: String,
    options: List<String>,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    helper: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(start = 8.dp, bottom = 5.dp),
        )
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            OutlinedTextField(
                value = selectedText,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                isError = error != null,
                supportingText = {
                    when {
                        error != null -> Text(text = error, color = WorkshopColors.Danger)
                        helper != null -> Text(text = helper, color = WorkshopColors.Muted)
                    }
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = WorkshopColors.KraftDeep,
                    )
                },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedBorderColor = WorkshopColors.Kraft,
                    unfocusedBorderColor = WorkshopColors.Line,
                    errorBorderColor = WorkshopColors.Danger,
                ),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(text = option) },
                        onClick = {
                            onSelectIndex(index)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

/** ردیف جزئیات با خط جداکننده خط‌چین، مثل پنل جزئیات نسخه وب. */
@Composable
fun DetailRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End,
            )
        }
        DashedDivider()
    }
}

/** خط جداکننده خط‌چین کرافت. */
@Composable
fun DashedDivider(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp),
    ) {
        drawLine(
            color = WorkshopColors.Line,
            start = Offset(0f, 1f),
            end = Offset(size.width, 1f),
            strokeWidth = 3f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f)),
        )
    }
}

/** چیپ خلاصه بالای فهرست فاکتورها؛ نسخه تیره برای مانده کل است. */
@Composable
fun SummaryChip(
    text: String,
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
) {
    Box(
        modifier = modifier
            .shadow(5.dp, RoundedCornerShape(50), clip = false)
            .clip(RoundedCornerShape(50))
            .background(
                if (emphasized) WorkshopColors.DarkGradient else WorkshopColors.CardGradient,
            )
            .border(
                1.dp,
                if (emphasized) Color.Transparent else WorkshopColors.Line,
                RoundedCornerShape(50),
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (emphasized) Color(0xFFF3DFBA) else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

/** عنوان بخش داخل صفحه، مثل «قالب‌های این مشتری». */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.ExtraBold,
        modifier = modifier.padding(horizontal = 6.dp),
    )
}

/** گفت‌وگوی تأیید حذف با گوشه‌های منحنی. */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = WorkshopColors.Surface,
        title = { Text(text = title, fontWeight = FontWeight.ExtraBold) },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = confirmText, color = WorkshopColors.Danger)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "نه، نگه دار", color = WorkshopColors.KraftDeep)
            }
        },
    )
}

/** یک گزینه ناوبری پایین شناور. */
data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
)

/**
 * ناوبری پایین شناور و قرصی گوشی با نشان فعال گرادیانی؛ همان ناوبری نسخه وب.
 * در راست‌چین، اولین گزینه سمت راست می‌نشیند.
 */
@Composable
fun FloatingBottomNav(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(30.dp), clip = false),
        shape = RoundedCornerShape(30.dp),
        color = WorkshopColors.Ink.copy(alpha = 0.94f),
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items.forEachIndexed { index, item ->
                val selected = index == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (selected) {
                                WorkshopColors.KraftGradient
                            } else {
                                androidx.compose.ui.graphics.SolidColor(Color.Transparent)
                            },
                        )
                        .clickable { onSelect(index) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) Color.White else Color(0xFFD9CBAE),
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal,
                        color = if (selected) Color.White else Color(0xFFD9CBAE),
                    )
                }
            }
        }
    }
}
