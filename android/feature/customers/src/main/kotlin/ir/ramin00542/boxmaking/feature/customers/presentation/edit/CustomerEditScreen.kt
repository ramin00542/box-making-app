package ir.ramin00542.boxmaking.feature.customers.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors

@Composable
fun CustomerEditRoute(
    onBack: () -> Unit,
    viewModel: CustomerEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onBack()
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
    Column(modifier = Modifier.fillMaxSize()) {
        CurvedHeader(
            title = if (uiState.isNew) "مشتری تازه" else "ویرایش مشتری",
            subtitle = "نام، برند و راه‌های تماس",
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
        PrimaryPillButton(
            text = if (uiState.isSaving) "در حال ذخیره…" else "ذخیره مشتری",
            onClick = onSave,
            enabled = !uiState.isSaving,
            icon = Icons.Filled.Check,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        )
    }
}
