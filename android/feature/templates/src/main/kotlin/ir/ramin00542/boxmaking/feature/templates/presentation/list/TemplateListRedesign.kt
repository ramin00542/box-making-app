package ir.ramin00542.boxmaking.feature.templates.presentation.list

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.loadWorkshopPhotoBitmap
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiRow

/**
 * کارت فشرده قالب طبق نمونه تأییدشده؛ فیلترهای بالای فهرست در
 * TemplateListFilters.kt هستند. هیچ مشخصه یا دکمه‌ای از کارت قبلی
 * حذف نشده و متن‌ها در عرض ۳۶۰ و فونت بزرگ می‌شکنند؛ هدف لمسی
 * هیچ دکمه‌ای زیر ۴۴dp نیست.
 */

/**
 * کارت فشرده قالب: بندانگشتی عکس یا نقشه قالب، نام، کد و وضعیت،
 * مشتری و نوع جعبه و ستاره در سربرگ کارت؛ ابعاد و تیغه در باکس
 * داخلی؛ بقیه مشخصات فعلی در «جزئیات بیشتر» جمع‌شونده؛ ویرایش و
 * حذف دو دکمه هم‌ردیف پایین کارت. زدن خود کارت جزئیات را باز
 * می‌کند و ستاره و جزئیات بیشتر و ویرایش و حذف کلیک خودشان را
 * دارند و کارت را باز نمی‌کنند.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TemplateCard(
    template: CuttingTemplate,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleStarred: () -> Unit,
) {
    val customer = template.customerLabel ?: template.customerName
        ?: "بدون مشتری"
    val boxType = template.boxType.ifBlank { "ثبت نشده" }
    var detailsExpanded by rememberSaveable(template.id) {
        mutableStateOf(false)
    }
    val chevronRotation by animateFloatAsState(
        targetValue = if (detailsExpanded) 180f else 0f,
        animationSpec = WorkshopMotion.sectionSpec(),
        label = "templateDetailsChevron",
    )

    WorkshopCard(onClick = onOpen) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            TemplateThumbnail(template = template)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = WorkshopColors.Ink,
                    fontWeight = FontWeight.ExtraBold,
                    // نام مهم بریده نمی‌شود؛ در عرض کم و فونت بزرگ
                    // می‌شکند و کارت بلندتر می‌شود.
                )
                Spacer(modifier = Modifier.height(2.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = template.code,
                        style = MaterialTheme.typography.labelLarge,
                        color = WorkshopColors.KraftDeep,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelLarge,
                        color = WorkshopColors.Muted,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    TemplateStatusDot(status = template.status)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$customer · $boxType",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WorkshopColors.Muted,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StarButton(
                isStarred = template.isStarred,
                onClick = onToggleStarred,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(WorkshopColors.Surface2)
                .border(1.dp, WorkshopColors.Line, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InnerSpec(
                label = "ابعاد",
                value = template.dimensionsText?.let { "$it میلی‌متر" }
                    ?: "ثبت نشده",
                modifier = Modifier.weight(1f),
            )
            InnerSpec(
                label = "تیغه",
                value = template.bladeType?.label ?: "ثبت نشده",
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = WorkshopSizes.HeaderActionHeight)
                .clip(RoundedCornerShape(50))
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription =
                        "جزئیات بیشتر قالب ${template.name}"
                    stateDescription =
                        if (detailsExpanded) "باز" else "بسته"
                }
                .clickable { detailsExpanded = !detailsExpanded }
                .testTag(TemplateListTestTags.MORE_DETAILS)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "جزئیات بیشتر",
                style = MaterialTheme.typography.labelLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = WorkshopColors.Muted,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(chevronRotation),
            )
        }
        AnimatedVisibility(
            visible = detailsExpanded,
            enter = expandVertically(WorkshopMotion.sectionSpec()) +
                fadeIn(WorkshopMotion.sectionSpec()),
            exit = shrinkVertically(WorkshopMotion.sectionSpec()) +
                fadeOut(WorkshopMotion.sectionSpec()),
        ) {
            // ردیف‌های برچسب/مقدار با لبه چپ ثابت مقدارها؛ مبلغی
            // روی کارت فهرست نیست و ردیف‌ها همان KpiRow مشترک با
            // جای مبلغ به حروف‌اند.
            Column(
                modifier = Modifier.padding(bottom = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KpiRow(label = "مشتری", value = customer)
                KpiRow(label = "نوع جعبه", value = boxType)
                KpiRow(
                    label = "محل نگهداری",
                    value = template.storageLocation ?: "ثبت نشده",
                )
                KpiRow(
                    label = "استفاده",
                    value = "${template.usageCount.toPersianText()} بار",
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CardActionButton(
                text = "ویرایش",
                icon = Icons.Filled.Edit,
                color = WorkshopColors.Ink,
                description = "ویرایش قالب",
                modifier = Modifier.weight(1f),
                onClick = onEdit,
            )
            CardActionButton(
                text = "حذف",
                icon = Icons.Filled.Delete,
                color = WorkshopColors.Danger,
                description = "حذف قالب",
                modifier = Modifier.weight(1f),
                onClick = onDelete,
            )
        }
    }
}

/** بندانگشتی کارت: عکس قالب اگر هست، وگرنه نقشه خط برش قالب. */
@Composable
private fun TemplateThumbnail(template: CuttingTemplate) {
    val bitmapState = produceState<Bitmap?>(
        initialValue = null,
        template.photoPath,
    ) {
        value = loadWorkshopPhotoBitmap(
            template.photoPath,
            maxDimensionPx = 256,
        )
    }
    val bitmap = bitmapState.value
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(WorkshopColors.Surface2)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            DieSketch(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
            )
        }
    }
}

/** یک خانه باکس داخلی کارت: برچسب کوچک بالای مقدار خوانا. */
@Composable
private fun InnerSpec(label: String, value: String, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            // مقدار مهم بریده نمی‌شود؛ در فونت بزرگ می‌شکند.
        )
    }
}

/** دکمه ستاره دایره‌ای کارت با هدف لمسی ۴۸dp. */
@Composable
private fun StarButton(isStarred: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(WorkshopSizes.HeaderActionHeight)
            .clip(CircleShape)
            .background(WorkshopColors.Surface2)
            .border(
                width = 1.dp,
                color = if (isStarred) {
                    WorkshopColors.Kraft
                } else {
                    WorkshopColors.Line
                },
                shape = CircleShape,
            )
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = if (isStarred) {
                    "برداشتن ستاره قالب"
                } else {
                    "ستاره‌دار کردن قالب"
                }
            }
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = if (isStarred) {
                WorkshopColors.KraftDeep
            } else {
                WorkshopColors.Muted
            },
            modifier = Modifier.size(22.dp),
        )
    }
}

/** دکمه کپسولی ویرایش یا حذف پایین کارت؛ هر دو هم‌ردیف و هم‌قد. */
@Composable
private fun CardActionButton(
    text: String,
    icon: ImageVector,
    color: Color,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = WorkshopSizes.HeaderActionHeight)
            .clip(RoundedCornerShape(50))
            .background(WorkshopColors.Surface)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(50))
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = description
            }
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
    }
}
