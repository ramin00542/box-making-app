package ir.ramin00542.boxmaking.feature.finance.presentation.edit

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.designsystem.component.AmountChipsRow
import ir.ramin00542.boxmaking.core.designsystem.component.AmountWordsCaption
import ir.ramin00542.boxmaking.core.designsystem.component.ExpenseCategoryIcon
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.expenseAmountChips
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.BLADE_CATEGORY_NAME
import ir.ramin00542.boxmaking.feature.finance.domain.model.buildBladeCategoryDetail

@Composable
internal fun ExpenseQuickCard(
    uiState: ExpenseEditUiState,
    effectiveCategoryName: String,
    previewAmountToman: Long?,
    amountError: String?,
    frequentCategories: List<String>,
    onUpdate: ((ExpenseEditUiState) -> ExpenseEditUiState) -> Unit,
    onOpenBladeSheet: () -> Unit,
) {
    // کارت خرج سریع بالای فرم: عنوان و دسته و روش پرداخت، مبلغ
    // غلتان بزرگ، فیلد مبلغ و چیپ‌های آماده و دسته‌های پرتکرار
    // همان‌جا؛ عنوان خرج و بقیه مشخصات بعد از این کارت می‌آید.
    WorkshopCard(glass = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ExpenseCategoryIcon(
                categoryName = effectiveCategoryName,
                size = 48.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = uiState.title.ifBlank {
                        if (uiState.isNew) "خرج تازه" else "ویرایش خرج"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = WorkshopColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (effectiveCategoryName ==
                        BLADE_CATEGORY_NAME
                    ) {
                        val detail = buildBladeCategoryDetail(
                            selected = uiState.bladeSelected,
                            otherText = uiState.bladeOtherText,
                        )
                        if (detail == null) {
                            effectiveCategoryName
                        } else {
                            "$effectiveCategoryName · $detail"
                        }
                    } else {
                        effectiveCategoryName
                    },
                    color = WorkshopColors.Muted,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusChip(
                text = uiState.paymentType.label,
                containerColor = WorkshopColors.KraftSoft,
                contentColor = WorkshopColors.KraftDeep,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "مبلغ خرج",
            color = WorkshopColors.Muted,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        if (previewAmountToman != null && previewAmountToman > 0) {
            RollingMoneyText(
                amountToman = previewAmountToman,
                unit = uiState.currencyUnit,
                style = MaterialTheme.typography.headlineMedium,
                color = WorkshopColors.Danger,
                fontWeight = FontWeight.ExtraBold,
            )
            AmountWordsCaption(
                amountToman = previewAmountToman,
                textAlign = androidx.compose.ui.text.style.TextAlign.Right,
            )
        } else {
            Text(
                text = "مبلغ را وارد کن تا اینجا دیده شود.",
                color = WorkshopColors.Muted,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        WorkshopTextField(
            label = "مبلغ (${uiState.currencyUnit.label}) *",
            isMoney = true,
            value = uiState.amountText,
            error = amountError
                ?: uiState.fieldErrors["amount"],
            helper = "مبلغ را به ${uiState.currencyUnit.label} " +
                "وارد کن؛ ذخیره همیشه تومان صحیح است" +
                (if (uiState.currencyUnit == CurrencyUnit.RIAL) {
                    " و مبلغ ریالی باید مضرب ۱۰ باشد."
                } else {
                    "."
                }),
            placeholder = "۰",
            keyboardType = KeyboardType.Number,
            onValueChange = { value ->
                onUpdate { it.copy(amountText = value) }
            },
        )
        // چیپ مبلغ آماده: مبلغ‌های اخیر خرج‌ها و مبلغ‌های گرد؛
        // مبلغ تومان است و با واحد جاری در فیلد نوشته می‌شود.
        Spacer(modifier = Modifier.height(10.dp))
        AmountChipsRow(
            options = expenseAmountChips(
                uiState.data.expenses
                    .sortedByDescending { it.expenseAt }
                    .map { it.amount },
            ),
            unit = uiState.currencyUnit,
            onPick = { amountToman ->
                onUpdate {
                    it.copy(
                        amountText = amountToman.toMoneyInputText(
                            it.currencyUnit,
                        ),
                    )
                }
            },
        )
        if (frequentCategories.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "دسته‌های پرتکرار و اخیر",
                style = MaterialTheme.typography.labelMedium,
                color = WorkshopColors.Muted,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 6.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                frequentCategories.forEach { categoryName ->
                    FrequentCategoryChip(
                        categoryName = categoryName,
                        // وقتی دسته تازه تایپ شده، ذخیره همان
                        // را می‌گیرد و هیچ چیپی انتخاب‌شده نیست.
                        selected = uiState.newCategoryText.isBlank() &&
                            categoryName == uiState.categoryName,
                        onClick = {
                            onUpdate {
                                it.copy(
                                    categoryName = categoryName,
                                    newCategoryText = "",
                                )
                            }
                            if (categoryName ==
                                BLADE_CATEGORY_NAME
                            ) {
                                onOpenBladeSheet()
                            }
                        },
                    )
                }
            }
        }
    }
}
