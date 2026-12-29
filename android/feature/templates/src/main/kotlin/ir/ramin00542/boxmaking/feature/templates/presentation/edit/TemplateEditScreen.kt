package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.templates.domain.model.BOX_TYPES
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

@Composable
fun TemplateEditRoute(
    onBack: () -> Unit,
    viewModel: TemplateEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val customerOptions by viewModel.customerOptions.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onBack()
    }

    TemplateEditScreen(
        uiState = uiState,
        customerOptions = customerOptions,
        onUpdate = viewModel::update,
        onSave = viewModel::save,
        onBack = onBack,
    )
}

@Composable
fun TemplateEditScreen(
    uiState: TemplateEditUiState,
    customerOptions: List<CustomerOption>,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = if (uiState.isNew) "قالب برش تازه" else "ویرایش قالب",
            subtitle = "مشخصات، ابعاد و محل نگهداری قالب",
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FormSection(title = "مشخصات اصلی") {
                WorkshopTextField(
                    label = "کد قالب *",
                    value = uiState.code,
                    error = uiState.fieldErrors["code"],
                    helper = "مثل D-1024؛ یکتا باشد",
                    onValueChange = { value -> onUpdate { it.copy(code = value) } },
                )
                WorkshopTextField(
                    label = "نام قالب یا جعبه *",
                    value = uiState.name,
                    error = uiState.fieldErrors["name"],
                    placeholder = "مثل جعبه درب‌دار شیرینی…",
                    onValueChange = { value -> onUpdate { it.copy(name = value) } },
                )
                val selectedCustomer = customerOptions.firstOrNull { it.id == uiState.customerId }
                WorkshopDropdown(
                    label = "مشتری ثبت‌شده",
                    selectedText = selectedCustomer?.label ?: "بدون مشتری ثبت‌شده",
                    options = listOf("بدون مشتری ثبت‌شده") +
                        customerOptions.map { it.label },
                    helper = "اگر مشتری در فهرست نیست، اول از بخش مشتری‌ها ثبتش کن",
                    onSelectIndex = { index ->
                        val id = if (index == 0) null else customerOptions[index - 1].id
                        onUpdate { it.copy(customerId = id) }
                    },
                )
                WorkshopTextField(
                    label = "مشتری یا برند (متن آزاد)",
                    value = uiState.customerName,
                    helper = "فقط وقتی مشتری ثبت‌شده انتخاب نشده",
                    onValueChange = { value -> onUpdate { it.copy(customerName = value) } },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopDropdown(
                            label = "نوع جعبه",
                            selectedText = uiState.boxType,
                            options = BOX_TYPES,
                            error = uiState.fieldErrors["boxType"],
                            onSelectIndex = { index ->
                                onUpdate { it.copy(boxType = BOX_TYPES[index]) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopDropdown(
                            label = "وضعیت",
                            selectedText = uiState.status.label,
                            options = TemplateStatus.entries.map { it.label },
                            onSelectIndex = { index ->
                                onUpdate {
                                    it.copy(status = TemplateStatus.entries[index])
                                }
                            },
                        )
                    }
                }
            }

            FormSection(title = "ابعاد و برش (میلی‌متر)") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "طول",
                            value = uiState.lengthMm,
                            error = uiState.fieldErrors["lengthMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(lengthMm = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "عرض",
                            value = uiState.widthMm,
                            error = uiState.fieldErrors["widthMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(widthMm = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "ارتفاع",
                            value = uiState.heightMm,
                            error = uiState.fieldErrors["heightMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(heightMm = value) }
                            },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "عرض ورق",
                            value = uiState.sheetWidthMm,
                            error = uiState.fieldErrors["sheetWidthMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(sheetWidthMm = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "طول ورق",
                            value = uiState.sheetHeightMm,
                            error = uiState.fieldErrors["sheetHeightMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(sheetHeightMm = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "تعداد در هر ورق",
                            value = uiState.perSheet,
                            error = uiState.fieldErrors["perSheet"],
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(perSheet = value) }
                            },
                        )
                    }
                }
                WorkshopTextField(
                    label = "جنس مقوا یا کارتن",
                    value = uiState.material,
                    onValueChange = { value -> onUpdate { it.copy(material = value) } },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "ضخامت (میلی‌متر)",
                            value = uiState.thicknessMm,
                            error = uiState.fieldErrors["thicknessMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value ->
                                onUpdate { it.copy(thicknessMm = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "چاپ و روکش",
                            value = uiState.printCoating,
                            helper = "سلفون، یووی، طلاکوب…",
                            onValueChange = { value ->
                                onUpdate { it.copy(printCoating = value) }
                            },
                        )
                    }
                }
            }

            FormSection(title = "نگهداری در کارگاه") {
                WorkshopTextField(
                    label = "محل قالب",
                    value = uiState.storageLocation,
                    helper = "مثل قفسه ۲، ردیف ۳، جا ۵",
                    onValueChange = { value ->
                        onUpdate { it.copy(storageLocation = value) }
                    },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "سازنده قالب",
                            value = uiState.maker,
                            onValueChange = { value ->
                                onUpdate { it.copy(maker = value) }
                            },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        WorkshopTextField(
                            label = "هزینه ساخت (تومان)",
                            value = uiState.madeCost,
                            error = uiState.fieldErrors["madeCost"],
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value ->
                                onUpdate { it.copy(madeCost = value) }
                            },
                        )
                    }
                }
                WorkshopTextField(
                    label = "تعداد دفعات استفاده",
                    value = uiState.usageCount,
                    error = uiState.fieldErrors["usageCount"],
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value -> onUpdate { it.copy(usageCount = value) } },
                )
            }

            FormSection(title = "توضیحات") {
                WorkshopTextField(
                    label = "برچسب‌ها",
                    value = uiState.tags,
                    helper = "با ویرگول جدا کن",
                    onValueChange = { value -> onUpdate { it.copy(tags = value) } },
                )
                WorkshopTextField(
                    label = "توضیحات",
                    value = uiState.notes,
                    singleLine = false,
                    minLines = 3,
                    onValueChange = { value -> onUpdate { it.copy(notes = value) } },
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        PrimaryPillButton(
            text = if (uiState.isSaving) "در حال ذخیره…" else "ذخیره قالب",
            onClick = onSave,
            enabled = !uiState.isSaving,
            icon = Icons.Filled.Check,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }
}
