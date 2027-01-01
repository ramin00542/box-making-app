package ir.ramin00542.boxmaking.feature.invoices.presentation.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.parseOptionalLong
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.component.CurvedHeader
import ir.ramin00542.boxmaking.core.designsystem.component.DashedDivider
import ir.ramin00542.boxmaking.core.designsystem.component.DragHandleDots
import ir.ramin00542.boxmaking.core.designsystem.component.DragReorderColumn
import ir.ramin00542.boxmaking.core.designsystem.component.RollingAmountText
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.SaveButtonState
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDateField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WORKSHOP_RECEIPT_PHOTO_HELPER
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoField
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSegmentedSelector
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.normalizeNumberText
import ir.ramin00542.boxmaking.core.designsystem.component.PillSearchField
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.component.CollapsibleChrome
import ir.ramin00542.boxmaking.core.designsystem.component.ScrollChromeContainer
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveButton
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingSaveBottomPadding
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCardIconButton
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceTemplateOption
import ir.ramin00542.boxmaking.feature.invoices.domain.model.INVOICE_ITEM_UNITS
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.UnitDiscountMode
import ir.ramin00542.boxmaking.feature.invoices.presentation.preview.InvoicePreviewDialog
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiPanel
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.StatusDotLabel

@Composable
fun InvoiceEditRoute(
    onBack: () -> Unit,
    viewModel: InvoiceEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val customerOptions by viewModel.customerOptions.collectAsStateWithLifecycle()
    val customerExportInfo by viewModel.customerExportInfo
        .collectAsStateWithLifecycle()
    val templateOptions by viewModel.templateOptions.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    // برگشت فقط یک بار: اگر کاربر در مکث «ذخیره شد» خودش برگردد،
    // برگشت زمان‌دار دوم صفحه قبلی را هم نمی‌بندد.
    var navigatedBack by remember { mutableStateOf(false) }
    val navigateBackOnce: () -> Unit = {
        if (!navigatedBack) {
            navigatedBack = true
            onBack()
        }
    }
    LaunchedEffect(uiState.isSaved) {
        // مکث کوتاه تا حالت «ذخیره شد» دکمه دیده شود، بعد برگشت.
        if (uiState.isSaved) {
            kotlinx.coroutines.delay(650)
            navigateBackOnce()
        }
    }
    InvoiceEditScreen(
        uiState = uiState,
        customerOptions = customerOptions,
        templateOptions = templateOptions,
        onUpdate = viewModel::update,
        onAddRow = viewModel::addRow,
        onAddExtraCharge = viewModel::addExtraCharge,
        onRemoveExtraCharge = viewModel::removeExtraCharge,
        onUpdateExtraCharge = viewModel::updateExtraCharge,
        onRemoveRow = viewModel::removeRow,
        onMoveRow = viewModel::moveRow,
        onUpdateRow = viewModel::updateRow,
        onPickTemplate = viewModel::pickTemplate,
        onSave = viewModel::save,
        onDiscardForm = viewModel::onDiscardForm,
        onReceiptPhotoPathChange = viewModel::onReceiptPhotoPathChange,
        settings = settings,
        previewInvoice = viewModel::previewInvoice,
        onAddTemplateRows = viewModel::addTemplateRows,
        onPickGeneralCustomer = viewModel::pickGeneralCustomer,
        onAddQuickCustomer = viewModel::addQuickCustomerAndPick,
        onClearNewForm = viewModel::clearNewForm,
        onConfirmCreditReversal =
            viewModel::confirmCreditReversalAndSave,
        onDismissCreditReversal = viewModel::dismissCreditReversal,
        onShareTextWithFileChange =
            viewModel::onShareTextWithFileChange,
        customerInfo = customerExportInfo,
        onBack = navigateBackOnce,
    )
}
