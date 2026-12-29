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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.feature.templates.domain.model.BOX_TYPES
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

@Composable
fun TemplateEditRoute(
    onBack: () -> Unit,
    viewModel: TemplateEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onBack()
    }

    TemplateEditScreen(
        uiState = uiState,
        onUpdate = viewModel::update,
        onSave = viewModel::save,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateEditScreen(
    uiState: TemplateEditUiState,
    onUpdate: ((TemplateEditUiState) -> TemplateEditUiState) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (uiState.isNew) "قالب برش تازه" else "ویرایش قالب",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "برگرد",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Button(
                    onClick = onSave,
                    enabled = !uiState.isSaving && !uiState.isLoading,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) {
                    Icon(imageVector = Icons.Filled.Check, contentDescription = null)
                    Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                    Text(
                        text = if (uiState.isSaving) "در حال ذخیره…" else "ذخیره قالب",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FormSection(title = "مشخصات اصلی") {
                FormTextField(
                    label = "کد قالب",
                    value = uiState.code,
                    error = uiState.fieldErrors["code"],
                    helper = "مثل D-1024؛ یکتا باشد",
                    onValueChange = { value -> onUpdate { it.copy(code = value) } },
                )
                FormTextField(
                    label = "نام قالب یا جعبه",
                    value = uiState.name,
                    error = uiState.fieldErrors["name"],
                    onValueChange = { value -> onUpdate { it.copy(name = value) } },
                )
                FormTextField(
                    label = "مشتری یا برند",
                    value = uiState.customerName,
                    onValueChange = { value -> onUpdate { it.copy(customerName = value) } },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        FormDropdown(
                            label = "نوع جعبه",
                            selected = uiState.boxType,
                            options = BOX_TYPES,
                            error = uiState.fieldErrors["boxType"],
                            onSelect = { value -> onUpdate { it.copy(boxType = value) } },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        FormDropdown(
                            label = "وضعیت",
                            selected = uiState.status.label,
                            options = TemplateStatus.entries.map { it.label },
                            onSelect = { label ->
                                val status = TemplateStatus.entries.first { it.label == label }
                                onUpdate { it.copy(status = status) }
                            },
                        )
                    }
                }
            }

            FormSection(title = "ابعاد و برش (میلی‌متر)") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        FormTextField(
                            label = "طول",
                            value = uiState.lengthMm,
                            error = uiState.fieldErrors["lengthMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value -> onUpdate { it.copy(lengthMm = value) } },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        FormTextField(
                            label = "عرض",
                            value = uiState.widthMm,
                            error = uiState.fieldErrors["widthMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value -> onUpdate { it.copy(widthMm = value) } },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        FormTextField(
                            label = "ارتفاع",
                            value = uiState.heightMm,
                            error = uiState.fieldErrors["heightMm"],
                            keyboardType = KeyboardType.Decimal,
                            onValueChange = { value -> onUpdate { it.copy(heightMm = value) } },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        FormTextField(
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
                        FormTextField(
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
                        FormTextField(
                            label = "تعداد در هر ورق",
                            value = uiState.perSheet,
                            error = uiState.fieldErrors["perSheet"],
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value -> onUpdate { it.copy(perSheet = value) } },
                        )
                    }
                }
                FormTextField(
                    label = "جنس مقوا یا کارتن",
                    value = uiState.material,
                    onValueChange = { value -> onUpdate { it.copy(material = value) } },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        FormTextField(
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
                        FormTextField(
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
                FormTextField(
                    label = "محل قالب",
                    value = uiState.storageLocation,
                    helper = "مثل قفسه ۲، ردیف ۳، جا ۵",
                    onValueChange = { value -> onUpdate { it.copy(storageLocation = value) } },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        FormTextField(
                            label = "سازنده قالب",
                            value = uiState.maker,
                            onValueChange = { value -> onUpdate { it.copy(maker = value) } },
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        FormTextField(
                            label = "هزینه ساخت (تومان)",
                            value = uiState.madeCost,
                            error = uiState.fieldErrors["madeCost"],
                            keyboardType = KeyboardType.Number,
                            onValueChange = { value -> onUpdate { it.copy(madeCost = value) } },
                        )
                    }
                }
                FormTextField(
                    label = "تعداد دفعات استفاده",
                    value = uiState.usageCount,
                    error = uiState.fieldErrors["usageCount"],
                    keyboardType = KeyboardType.Number,
                    onValueChange = { value -> onUpdate { it.copy(usageCount = value) } },
                )
            }

            FormSection(title = "توضیحات") {
                FormTextField(
                    label = "برچسب‌ها",
                    value = uiState.tags,
                    helper = "با ویرگول جدا کن",
                    onValueChange = { value -> onUpdate { it.copy(tags = value) } },
                )
                FormTextField(
                    label = "توضیحات",
                    value = uiState.notes,
                    singleLine = false,
                    minLines = 3,
                    onValueChange = { value -> onUpdate { it.copy(notes = value) } },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FormSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
private fun FormTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    helper: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = label) },
        isError = error != null,
        supportingText = {
            when {
                error != null -> Text(text = error, color = MaterialTheme.colorScheme.error)
                helper != null -> Text(text = helper)
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = singleLine,
        minLines = minLines,
        shape = RoundedCornerShape(18.dp),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    error: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            label = { Text(text = label) },
            isError = error != null,
            supportingText = {
                if (error != null) {
                    Text(text = error, color = MaterialTheme.colorScheme.error)
                }
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            shape = RoundedCornerShape(18.dp),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                )
            }
        }
    }
}
