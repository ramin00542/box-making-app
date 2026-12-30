package ir.ramin00542.boxmaking.feature.customers.presentation.edit

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CustomerAvatar
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.SavePillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.customers.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.customers.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.customers.presentation.StatusDotLabel

@Composable
fun CustomerEditRoute(
    onBack: () -> Unit,
    viewModel: CustomerEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSaved) {
        // مکث کوتاه تا حالت «ذخیره شد» دکمه دیده شود، بعد برگشت.
        if (uiState.isSaved) {
            kotlinx.coroutines.delay(650)
            onBack()
        }
    }
    CustomerEditScreen(
        uiState = uiState,
        onUpdate = viewModel::update,
        onSave = viewModel::save,
        onBack = onBack,
    )
}

@Composable
fun CustomerEditScreen(
    uiState: CustomerEditUiState,
    onUpdate: ((CustomerEditUiState) -> CustomerEditUiState) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    var showDiscardConfirm by remember { mutableStateOf(false) }
    // حین ذخیره برگشت عملیات را لغو نمی‌کند و تغییر ذخیره‌نشده بی‌هشدار گم نمی‌شود.
    val requestBack: () -> Unit = {
        when {
            uiState.isSaving -> Unit
            uiState.isDirty && !uiState.isSaved -> showDiscardConfirm = true
            else -> onBack()
        }
    }
    BackHandler(
        enabled = uiState.isSaving || (uiState.isDirty && !uiState.isSaved),
    ) { requestBack() }
    if (showDiscardConfirm) {
        ConfirmDialog(
            title = "تغییرات ذخیره نشده",
            message = "اگر خارج شوی، تغییرهای این فرم از بین می‌رود.",
            confirmText = "خارج شو",
            onConfirm = {
                showDiscardConfirm = false
                onBack()
            },
            onDismiss = { showDiscardConfirm = false },
        )
    }
    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = if (uiState.isNew) "مشتری تازه" else "ویرایش مشتری",
            subtitle = "نام، برند و راه‌های تماس",
            onBack = requestBack,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
            return@Column
        }
        if (uiState.notFound) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "این مشتری پیدا نشد؛ شاید حذف شده باشد.",
                    color = WorkshopColors.Muted,
                )
                Spacer(modifier = Modifier.height(16.dp))
                GhostPillButton(text = "برگشت", onClick = onBack)
            }
            return@Column
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = WorkshopSpacing.ScreenHorizontal),
            verticalArrangement = Arrangement.spacedBy(WorkshopSpacing.CardGap),
        ) {
            uiState.fieldErrors["form"]?.let { formError ->
                Text(text = formError, color = WorkshopColors.Danger)
            }
            // خلاصه زنده فرم مثل کارت مشتری نمونه.
            WorkshopCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CustomerAvatar(
                        name = uiState.name.ifBlank { "مشتری" },
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.name.ifBlank { "نام مشتری" },
                            style = MaterialTheme.typography.headlineSmall,
                            color = WorkshopColors.Ink,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusDotLabel(
                            text = if (uiState.isNew) {
                                "مشتری تازه"
                            } else {
                                "ویرایش مشتری"
                            },
                            color = WorkshopColors.Ok,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                KpiPanel {
                    KpiRow(
                        label = "برند",
                        value = uiState.brand.ifBlank { "بدون برند" },
                    )
                    KpiRow(
                        label = "موبایل",
                        value = uiState.mobile.ifBlank { "ثبت نشده" }
                            .toPersianDigits(),
                    )
                    KpiRow(
                        label = "تلفن ثابت",
                        value = uiState.phone.ifBlank { "ثبت نشده" }
                            .toPersianDigits(),
                    )
                }
            }
            FormSection(title = "مشخصات مشتری") {
                WorkshopTextField(
                    label = "نام مشتری *",
                    value = uiState.name,
                    error = uiState.fieldErrors["name"],
                    placeholder = "نام شخص یا مجموعه…",
                    onValueChange = { value -> onUpdate { it.copy(name = value) } },
                )
                WorkshopTextField(
                    label = "نام برند",
                    value = uiState.brand,
                    placeholder = "برندی که روی جعبه چاپ می‌شود…",
                    onValueChange = { value -> onUpdate { it.copy(brand = value) } },
                )
                WorkshopTextField(
                    label = "موبایل",
                    value = uiState.mobile,
                    error = uiState.fieldErrors["mobile"],
                    helper = "رقم فارسی هم قبول است",
                    placeholder = "0912…",
                    keyboardType = KeyboardType.Phone,
                    onValueChange = { value -> onUpdate { it.copy(mobile = value) } },
                )
                WorkshopTextField(
                    label = "تلفن ثابت",
                    value = uiState.phone,
                    error = uiState.fieldErrors["phone"],
                    placeholder = "021…",
                    keyboardType = KeyboardType.Phone,
                    onValueChange = { value -> onUpdate { it.copy(phone = value) } },
                )
                WorkshopTextField(
                    label = "نشانی",
                    value = uiState.address,
                    placeholder = "شهر، خیابان، پلاک…",
                    singleLine = false,
                    minLines = 2,
                    onValueChange = { value -> onUpdate { it.copy(address = value) } },
                )
                WorkshopTextField(
                    label = "توضیحات",
                    value = uiState.notes,
                    placeholder = "هر نکته‌ای درباره این مشتری…",
                    singleLine = false,
                    minLines = 3,
                    onValueChange = { value -> onUpdate { it.copy(notes = value) } },
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        // خطا کنار دکمه ذخیره هم دیده می‌شود تا کاربر پایین فرم متوجه شود.
        uiState.fieldErrors.values.firstOrNull()?.let { firstError ->
            Text(
                text = firstError,
                color = WorkshopColors.Danger,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        SavePillButton(
            text = "ذخیره مشتری",
            state = when {
                uiState.isSaved -> SaveButtonState.SUCCESS
                uiState.isSaving -> SaveButtonState.SAVING
                else -> SaveButtonState.IDLE
            },
            onClick = onSave,
            enabled = !uiState.notFound,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
        )
    }
}
