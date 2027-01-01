package ir.ramin00542.boxmaking.feature.customers.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.toCompactMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.customers.domain.model.CustomerListItem
import ir.ramin00542.boxmaking.feature.customers.presentation.StatusDotLabel

/**
 * کارت فشرده مشتری طبق نمونه مرجع: نام راست و وضعیت مانده با نقطه
 * رنگی روبه‌رویش، یک خط برند و موبایل و شمار قالب، باکس داخلی مانده
 * حساب (و بستانکاری قابل اعمال وقتی هست) و دکمه‌های قرصی ویرایش و
 * حذف هم‌ردیف پایین کارت. لمس خود کارت جزئیات را باز می‌کند و
 * دکمه‌ها کلیک خودشان را می‌گیرند.
 *
 * در عرض ۳۶۰ و فونت بزرگ هیچ متنی بریده نمی‌شود: نام دوخطی، خط
 * مشخصات و مبلغ و حروف چندخطی و دکمه‌ها با ارتفاع کمینه رشد می‌کنند؛
 * مقدارها و حروف زیرشان تراز چپ ثابت دارند.
 */
@Composable
internal fun CustomerCard(
    item: CustomerListItem,
    onClick: () -> Unit,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
) {
    val customer = item.customer
    val hasBalance = item.balance > 0
    val isCreditor = item.balance < 0
    WorkshopCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = customer.name,
                style = MaterialTheme.typography.titleLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(WorkshopSpacing.SmallGap))
            StatusDotLabel(
                text = when {
                    isCreditor -> "بستانکار است"
                    hasBalance -> "مانده دارد"
                    else -> "بدون مانده"
                },
                color = if (hasBalance) {
                    WorkshopColors.Warn
                } else {
                    WorkshopColors.Ok
                },
            )
        }
        Spacer(modifier = Modifier.height(WorkshopSpacing.SmallGap))
        // برند و موبایل و شمار قالب یک خط فشرده است و در فونت بزرگ یا
        // برند بلند به خط بعد می‌رود، نه اینکه بریده شود.
        Text(
            text = "برند: ${customer.brand ?: "بدون برند"} · " +
                "موبایل: ${(customer.mobile ?: customer.phone)
                    ?.toPersianDigits() ?: "ثبت نشده"} · " +
                "${item.templateCount.toPersianText()} قالب",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(WorkshopSpacing.ContentGap))
        CustomerAmountBox(
            label = if (isCreditor) "بستانکاری حساب" else "مانده حساب",
            amountToman = if (isCreditor) -item.balance else item.balance,
            amountColor = if (hasBalance) {
                WorkshopColors.Warn
            } else {
                WorkshopColors.Ok
            },
        )
        if (item.availableCredit > 0) {
            Spacer(modifier = Modifier.height(WorkshopSpacing.SmallGap))
            CustomerAmountBox(
                label = "بستانکاری قابل اعمال",
                amountToman = item.availableCredit,
                amountColor = WorkshopColors.Ok,
            )
        }
        Spacer(modifier = Modifier.height(WorkshopSpacing.ContentGap))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                WorkshopSpacing.SmallGap,
            ),
        ) {
            CustomerCardActionButton(
                icon = Icons.Filled.Edit,
                label = "ویرایش",
                description = "ویرایش مشتری",
                color = WorkshopColors.Ink,
                onClick = onEdit,
                modifier = Modifier.weight(1f),
            )
            CustomerCardActionButton(
                icon = Icons.Filled.Delete,
                label = "حذف",
                description = "حذف مشتری",
                color = WorkshopColors.Danger,
                onClick = onDelete,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * باکس داخلی مبلغ کارت: برچسب راست، مبلغ کوتاه فهرست و مبلغ به حروف
 * زیرش با همان لبه چپ ثابت همه مقدارهای برنامه. مبلغ در جزئیات دقیق
 * است و اینجا همان نمایش کوتاه قبلی فهرست می‌ماند.
 */
@Composable
private fun CustomerAmountBox(
    label: String,
    amountToman: Long,
    amountColor: Color,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(WorkshopColors.Surface2)
            .padding(WorkshopSpacing.CardGap),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(WorkshopSpacing.SmallGap))
        Text(
            text = amountToman.toCompactMoneyText(LocalCurrencyUnit.current),
            style = MaterialTheme.typography.titleLarge,
            color = amountColor,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Left,
            modifier = Modifier.fillMaxWidth(),
        )
        AmountWordsCaption(amountToman)
    }
}

/**
 * دکمه قرصی اقدام کارت؛ هدف لمسی دست‌کم ارتفاع دکمه فرعی است و با
 * فونت بزرگ بلندتر می‌شود تا نوشته‌اش بریده نشود. توضیح دسترس‌پذیری
 * همان نام کامل قبلی اقدام است.
 */
@Composable
private fun CustomerCardActionButton(
    icon: ImageVector,
    label: String,
    description: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .heightIn(min = WorkshopSizes.HeaderActionHeight)
            .clip(CircleShape)
            .border(1.dp, WorkshopColors.Line, CircleShape)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = description
            }
            .clickable(onClick = onClick)
            .padding(
                horizontal = WorkshopSpacing.CardGap,
                vertical = WorkshopSpacing.SmallGap,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(WorkshopSpacing.SmallGap))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
        )
    }
}
