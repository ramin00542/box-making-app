package ir.ramin00542.boxmaking.feature.invoices.presentation.list

import androidx.activity.compose.BackHandler
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceStages
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStageState
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.common.toPersianText
import ir.ramin00542.boxmaking.core.designsystem.component.EmptyState
import ir.ramin00542.boxmaking.core.designsystem.component.FormSection
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.StatusChip
import ir.ramin00542.boxmaking.core.designsystem.component.RollingMoneyText
import ir.ramin00542.boxmaking.core.designsystem.component.SegmentedProgressBar
import ir.ramin00542.boxmaking.core.designsystem.component.paidFraction
import ir.ramin00542.boxmaking.core.designsystem.component.SummaryChip
import ir.ramin00542.boxmaking.core.designsystem.component.SummaryMoneyChip
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopDropdown
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopListScaffold
import ir.ramin00542.boxmaking.core.designsystem.component.formatPersianDate
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
import ir.ramin00542.boxmaking.feature.invoices.domain.model.DeliveryStatus
import ir.ramin00542.boxmaking.feature.invoices.presentation.KpiRow
import ir.ramin00542.boxmaking.feature.invoices.presentation.MinimalSectionLabel
import ir.ramin00542.boxmaking.feature.invoices.presentation.StatusDotLabel
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceStatus
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceType
import ir.ramin00542.boxmaking.feature.invoices.domain.model.paidPercentInt

/** چیپ فیلتر سریع؛ انتخاب‌شده با سبز مشخص است. */
@Composable
internal fun QuickFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            // چیپ فشرده کادر بالا؛ هدف لمسی حداقل ۴۴dp می‌ماند.
            .heightIn(min = WorkshopSizes.CompactChipHeight)
            .clip(RoundedCornerShape(50))
            .then(
                if (selected) {
                    Modifier.background(WorkshopColors.KraftGradient)
                } else {
                    Modifier
                        .background(WorkshopColors.Surface)
                        .border(1.5.dp, WorkshopColors.Line, RoundedCornerShape(50))
                },
            )
            .semantics {
                role = Role.Button
                this.selected = selected
            }
            .clickable { onClick() }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) WorkshopColors.OnKraft else WorkshopColors.Ink,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
        )
    }
}

/** چیپ وضعیت ارسال سند؛ ارسال‌شده سبز و ارسال‌نشده خنثی است. */
@Composable
fun InvoiceDeliveryChip(status: DeliveryStatus) {
    val (container, content) = when (status) {
        DeliveryStatus.SENT -> WorkshopColors.OkSoft to WorkshopColors.Ok
        DeliveryStatus.NOT_SENT -> WorkshopColors.NeutralSoft to WorkshopColors.Muted
    }
    StatusChip(text = status.label, containerColor = container, contentColor = content)
}
