package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveButton
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.templates.data.repository.AddCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.data.repository.CustomOptionItem
import ir.ramin00542.boxmaking.feature.templates.data.repository.RenameCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiGrid
import ir.ramin00542.boxmaking.feature.templates.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.templates.presentation.StatusDotLabel

@Composable
fun TemplateEditRoute(
    onBack: () -> Unit,
    viewModel: TemplateEditViewModel = hiltViewModel(),
    boxTypeOptionsViewModel: BoxTypeOptionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val customerOptions by viewModel.customerOptions.collectAsStateWithLifecycle()
    // گزینه‌های «نوع جعبه» ساخته کاربر؛ لیست از خالی شروع می‌شود.
    val boxTypeOptions by boxTypeOptionsViewModel.boxTypeOptions
        .collectAsStateWithLifecycle()
    // گزینه‌های «نوع چاپ» ساخته کاربر؛ لیست از خالی شروع می‌شود.
    val printTypeOptions by boxTypeOptionsViewModel.printTypeOptions
        .collectAsStateWithLifecycle()

    // برگشت فقط یک بار: اگر کاربر در مکث «ذخیره شد» خودش برگردد،
    // برگشت خودکار صفحه زیرین را هم بیرون نمی‌اندازد.
    var backHandled by remember { mutableStateOf(false) }
    val backOnce: () -> Unit = {
        if (!backHandled) {
            backHandled = true
            onBack()
        }
    }
    LaunchedEffect(uiState.isSaved) {
        // مکث کوتاه تا حالت «ذخیره شد» دکمه دیده شود، بعد برگشت.
        if (uiState.isSaved) {
            kotlinx.coroutines.delay(650)
            backOnce()
        }
    }

    TemplateEditScreen(
        uiState = uiState,
        customerOptions = customerOptions,
        boxTypeOptions = boxTypeOptions,
        printTypeOptions = printTypeOptions,
        onUpdate = viewModel::update,
        onSave = viewModel::save,
        onBack = backOnce,
        onPhotoPathChange = viewModel::onPhotoPathChange,
        onDiscardForm = viewModel::onDiscardForm,
        onAddBoxType = boxTypeOptionsViewModel::addBoxType,
        onRenameBoxType = boxTypeOptionsViewModel::renameBoxType,
        onCountBoxTypeUsage = boxTypeOptionsViewModel::countTemplatesUsingBoxType,
        onDeleteBoxType = boxTypeOptionsViewModel::deleteBoxType,
        onAddPrintType = boxTypeOptionsViewModel::addPrintType,
        onRenamePrintType = boxTypeOptionsViewModel::renamePrintType,
        onCountPrintTypeUsage =
            boxTypeOptionsViewModel::countTemplatesUsingPrintType,
        onDeletePrintType = boxTypeOptionsViewModel::deletePrintType,
    )
}
