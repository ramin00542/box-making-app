package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing

/**
 * بازطراحی صفحه قالب‌ها طبق نمونه تأییدشده: کلید دوحالته همه/ستاره‌دار،
 * کشویی نوع جعبه با شمار قالب و کارت فشرده با بندانگشتی، باکس داخلی
 * ابعاد و تیغه، «جزئیات بیشتر» جمع‌شونده و ویرایش و حذف هم‌ردیف.
 * هیچ مشخصه یا دکمه‌ای از کارت قبلی حذف نشده؛ مشتری، نوع جعبه، محل
 * نگهداری و استفاده در جزئیات بیشتر با برچسب و مقدار چپ‌تراز می‌آیند.
 * همه اندازه‌ها از توکن‌های سیستم طراحی‌اند و متن‌ها در عرض ۳۶۰ و
 * فونت بزرگ می‌شکنند؛ هدف لمسی هیچ دکمه‌ای زیر ۴۴dp نیست.
 */

/** کلید دوحالته «همه قالب‌ها / فقط ستاره‌دارها» بالای فهرست. */
@Composable
internal fun TemplateSegmentedFilter(
    starredOnly: Boolean,
    onStarredOnlyChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SegmentButton(
            text = "همه قالب‌ها",
            selected = !starredOnly,
            testTag = TemplateListTestTags.ALL_FILTER,
            modifier = Modifier.weight(1f),
            onClick = { onStarredOnlyChange(false) },
        )
        SegmentButton(
            text = "فقط ستاره‌دارها",
            selected = starredOnly,
            testTag = TemplateListTestTags.STARRED_FILTER,
            modifier = Modifier.weight(1f),
            onClick = { onStarredOnlyChange(true) },
        )
    }
}

@Composable
private fun SegmentButton(
    text: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = WorkshopSizes.CompactChipHeight)
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) WorkshopColors.Kraft else Color.Transparent,
            )
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick,
            )
            .testTag(testTag)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) {
                WorkshopColors.OnKraft
            } else {
                WorkshopColors.Ink
            },
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            // متن دکمه بریده نمی‌شود؛ در فونت بزرگ دوخطی می‌شود و
            // هر دو نیمه کلید با ارتفاع ذاتی ردیف هم‌قد می‌مانند.
        )
    }
}

/**
 * ردیف کشویی نوع جعبه و شمار قالب‌های نمایش‌داده‌شده کنارش. کشویی
 * همان برگه انتخاب برنامه است و با بازشدن فوکوس جستجو و صفحه‌کلید
 * را کنار می‌زند؛ شمار در سمت چپ ردیف می‌نشیند و می‌شکند.
 */
@Composable
internal fun TemplateBoxTypeFilterRow(
    selectedBoxType: String?,
    boxTypeOptions: List<String>,
    shownCount: Int,
    starredOnly: Boolean,
    onBoxTypeChange: (String?) -> Unit,
) {
    // نوع انتخاب‌شده همیشه در گزینه‌هاست، حتی اگر آخرین قالبش حذف
    // شده باشد، تا کاربر انتخاب فعلی را ببیند و بتواند پاکش کند.
    val options = if (
        selectedBoxType != null && selectedBoxType !in boxTypeOptions
    ) {
        boxTypeOptions + selectedBoxType
    } else {
        boxTypeOptions
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            WorkshopSpacing.SmallGap,
        ),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .testTag(TemplateListTestTags.BOX_TYPE_FILTER),
        ) {
            WorkshopDropdown(
                label = "نوع جعبه",
                selectedText = selectedBoxType ?: "همه نوع‌های جعبه",
                options = listOf("همه نوع‌های جعبه") + options,
                selectedIndex = if (selectedBoxType == null) {
                    0
                } else {
                    options.indexOf(selectedBoxType) + 1
                },
                onSelectIndex = { index ->
                    onBoxTypeChange(
                        if (index == 0) null else options[index - 1],
                    )
                },
                compact = true,
            )
        }
        Text(
            text = if (starredOnly) {
                "${shownCount.toPersianText()} قالب ستاره‌دار"
            } else {
                "${shownCount.toPersianText()} قالب"
            },
            style = MaterialTheme.typography.labelMedium,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Left,
        )
    }
}

