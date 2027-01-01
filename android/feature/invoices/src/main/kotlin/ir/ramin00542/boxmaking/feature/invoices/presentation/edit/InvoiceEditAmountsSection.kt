package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCardIconButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors

@Composable
internal fun InvoiceEditAmountsSection(
    uiState: InvoiceEditUiState,
    onUpdate: ((InvoiceEditUiState) -> InvoiceEditUiState) -> Unit,
    onAddExtraCharge: () -> Unit,
    onRemoveExtraCharge: (Int) -> Unit,
    onUpdateExtraCharge: (
        Int,
        (InvoiceExtraChargeRowState) -> InvoiceExtraChargeRowState,
    ) -> Unit,
) {
    FormSection(title = "مبلغ‌ها (${uiState.currencyUnit.label})") {
        Text(
            text = "ترتیب محاسبه: جمع ردیف‌ها + درصد اضافه − تخفیف کل + هزینه اضافی + مالیات = جمع کل",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "درصد اضافه (٪)",
                    value = uiState.surchargePercentText,
                    error = uiState.fieldErrors["surcharge"],
                    helper = "روی جمع ردیف‌ها حساب می‌شود؛ اعشاری هم می‌شود، مثل ۷٫۵",
                    placeholder = "۰",
                    keyboardType = KeyboardType.Decimal,
                    onValueChange = { value ->
                        onUpdate { it.copy(surchargePercentText = value) }
                    },
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "تخفیف",
                    isMoney = true,
                    value = uiState.discount,
                    error = uiState.fieldErrors["discount"],
                    helper = "رقم فارسی و جداکننده هم قبول است",
                    placeholder = "۰",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value ->
                        onUpdate { it.copy(discount = value) }
                    },
                )
            }
        }
        // هزینه‌های اضافی چندگانه: هر ردیف عنوان و مبلغ خودش
        // را دارد و جمعشان در محاسبه و خروجی می‌آید. سند قدیمی
        // تک‌هزینه‌ای همان یک ردیف را اینجا می‌بیند.
        Text(
            text = "هزینه‌های اضافی",
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
        )
        if (uiState.extraCharges.isEmpty()) {
            Text(
                text = "هزینه اضافی ثبت نشده؛ مثل بسته‌بندی یا ارسال را با دکمه زیر اضافه کن.",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
            )
        }
        uiState.extraCharges.forEachIndexed { index, charge ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "عنوان هزینه ${index + 1}",
                            value = charge.title,
                            placeholder = "بسته‌بندی…",
                            onValueChange = { value ->
                                onUpdateExtraCharge(index) {
                                    it.copy(title = value)
                                }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "مبلغ (${uiState.currencyUnit.label})",
                            isMoney = true,
                            value = charge.amount,
                            placeholder = "۰",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdateExtraCharge(index) {
                                    it.copy(amount = value)
                                }
                            },
                        )
                    }
                    WorkshopCardIconButton(
                        icon = Icons.Filled.Delete,
                        description = "حذف هزینه اضافی ${index + 1}",
                        tint = WorkshopColors.Danger,
                        onClick = { onRemoveExtraCharge(index) },
                    )
                }
                uiState.fieldErrors["extraCharge-$index"]?.let { error ->
                    Text(text = error, color = WorkshopColors.Danger)
                }
            }
        }
        GhostPillButton(
            text = "افزودن هزینه اضافی",
            onClick = onAddExtraCharge,
            icon = Icons.Filled.Add,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = uiState.vatEnabled,
                    role = Role.Switch,
                ) { checked ->
                    onUpdate { it.copy(vatEnabled = checked) }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "مالیات بر ارزش افزوده",
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.Ink,
                )
                Text(
                    text = "روی جمع پس از تخفیف و هزینه اضافی حساب می‌شود",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                )
            }
            Switch(
                checked = uiState.vatEnabled,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = WorkshopColors.OnKraft,
                    checkedTrackColor = WorkshopColors.Kraft,
                ),
            )
        }
        if (uiState.vatEnabled) {
            WorkshopTextField(
                label = "درصد مالیات (٪)",
                value = uiState.vatPercentText,
                error = uiState.fieldErrors["vat"],
                helper = "پیش‌فرض ۱۰ درصد؛ اعشاری هم می‌شود",
                placeholder = "۱۰",
                keyboardType = KeyboardType.Decimal,
                onValueChange = { value ->
                    onUpdate { it.copy(vatPercentText = value) }
                },
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                WorkshopTextField(
                    label = "پرداخت‌شده تا حالا",
                    isMoney = true,
                    value = uiState.paidAmount,
                    error = uiState.fieldErrors["paidAmount"],
                    helper = "بیشتر از جمع کل هم می‌شود؛ اضافه‌اش " +
                        "بستانکاری مشتری است. با ذخیره، اختلافش " +
                        "با دفتر پرداخت ردیف دفتر می‌گیرد؛ " +
                        "پرداخت‌های بعدی را از جزئیات سند ثبت کن.",
                    placeholder = "۰",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value ->
                        onUpdate { it.copy(paidAmount = value) }
                    },
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }
        InvoiceEditTotalsBreakdown(uiState = uiState)
        WorkshopTextField(
            label = "توضیحات چاپی",
            value = uiState.printNotes,
            helper = "در پیش‌نمایش و چاپ فاکتور دیده می‌شود",
            placeholder = "شرایط پرداخت، تحویل و هر نکته‌ای…",
            singleLine = false,
            minLines = 2,
            onValueChange = { value ->
                onUpdate { it.copy(printNotes = value) }
            },
        )
        WorkshopTextField(
            label = "یادداشت داخلی",
            value = uiState.notes,
            helper = "در چاپ دیده نمی‌شود؛ فقط برای خودت است",
            placeholder = "یادداشت داخلی…",
            singleLine = false,
            minLines = 2,
            onValueChange = { value -> onUpdate { it.copy(notes = value) } },
        )
    }
}
