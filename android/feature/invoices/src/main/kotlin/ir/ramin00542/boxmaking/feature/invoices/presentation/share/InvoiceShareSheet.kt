package ir.ramin00542.boxmaking.feature.invoices.presentation.share

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import ir.ramin00542.boxmaking.core.common.AppSettings
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopSheetDragHandle
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceCustomerExportInfo
import ir.ramin00542.boxmaking.feature.invoices.presentation.preview.invoiceShareText
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * برگه انتخاب مدل ارسال سند: متن، عکس PNG، PDF و فایل اکسل CSV.
 * هر چهار از همین برگه واقعاً ساخته و با اشتراک سیستم ارسال می‌شوند؛
 * فایل‌ها در کش خصوصی برنامه ساخته و با FileProvider و مجوز موقت داده
 * می‌شوند و مجوز تازه‌ای نمی‌خواهند. خطای ساخت فایل پیام فارسی روشن
 * می‌دهد و برگه باز می‌ماند تا دوباره تلاش شود.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceShareSheet(
    invoice: Invoice,
    settings: AppSettings,
    currencyUnit: CurrencyUnit,
    onDismiss: () -> Unit,
    onShareTextWithFileChange: (Boolean) -> Unit = {},
    customerInfo: InvoiceCustomerExportInfo = InvoiceCustomerExportInfo(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busyFormat by remember { mutableStateOf<InvoiceShareFormat?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }
    // کلید ارسال متن همراه فایل؛ انتخاب کاربر ماندگار ذخیره می‌شود و
    // خاموش یعنی عکس و PDF و فایل اکسل تنها ارسال می‌شوند.
    var shareTextWithFile by remember(settings.shareInvoiceTextWithFile) {
        mutableStateOf(settings.shareInvoiceTextWithFile)
    }

    fun share(format: InvoiceShareFormat) {
        if (busyFormat != null) return
        errorText = null
        if (format == InvoiceShareFormat.TEXT) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = format.mimeType
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "${invoiceDocumentTitle(invoice)} ${invoice.number}",
                )
                putExtra(
                    Intent.EXTRA_TEXT,
                    invoiceShareText(invoice, settings, currencyUnit, customerInfo),
                )
            }
            context.startActivity(
                Intent.createChooser(
                    intent,
                    "اشتراک‌گذاری ${invoice.type.label}",
                ),
            )
            onDismiss()
            return
        }
        busyFormat = format
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = when (format) {
                        InvoiceShareFormat.IMAGE -> InvoiceDocumentRenderer.renderPng(
                            context = context,
                            invoice = invoice,
                            settings = settings,
                            currencyUnit = currencyUnit,
                            customerInfo = customerInfo,
                        )
                        InvoiceShareFormat.PDF -> InvoiceDocumentRenderer.renderPdf(
                            context = context,
                            invoice = invoice,
                            settings = settings,
                            currencyUnit = currencyUnit,
                            customerInfo = customerInfo,
                        )
                        InvoiceShareFormat.CSV ->
                            invoiceCsvText(invoice, settings, currencyUnit, customerInfo)
                                .toByteArray(Charsets.UTF_8)
                        InvoiceShareFormat.TEXT -> error("مدل متنی فایل ندارد")
                    }
                    writeShareFile(context, invoice, format, bytes)
                }
            }
            busyFormat = null
            result.onSuccess { file ->
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file,
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = format.mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        "${invoiceDocumentTitle(invoice)} ${invoice.number}",
                    )
                    if (invoiceShareIncludesText(
                            format,
                            shareTextWithFile,
                        )
                    ) {
                        putExtra(
                            Intent.EXTRA_TEXT,
                            invoiceShareText(
                                invoice,
                                settings,
                                currencyUnit,
                                customerInfo,
                            ),
                        )
                    }
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(
                    Intent.createChooser(
                        intent,
                        "اشتراک‌گذاری ${invoice.type.label}",
                    ),
                )
                onDismiss()
            }.onFailure {
                errorText = "ساخت فایل ${format.label} انجام نشد؛ " +
                    "فضای گوشی را بررسی کن و دوباره تلاش کن."
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (busyFormat == null) onDismiss() },
        sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = WorkshopColors.SheetSurface,
        scrimColor = Color.Black.copy(alpha = 0.62f),
        dragHandle = { WorkshopSheetDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "مدل ارسال ${invoice.type.label}",
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = "سند چطور ارسال شود؟",
                style = MaterialTheme.typography.bodyMedium,
                color = WorkshopColors.Muted,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(WorkshopColors.Surface2)
                    .border(1.dp, WorkshopColors.Line, RoundedCornerShape(20.dp))
                    .toggleable(
                        value = shareTextWithFile,
                        enabled = busyFormat == null,
                        role = Role.Switch,
                    ) { checked ->
                        shareTextWithFile = checked
                        onShareTextWithFileChange(checked)
                    }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ارسال متن همراه فایل",
                        style = MaterialTheme.typography.bodyLarge,
                        color = WorkshopColors.Ink,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = if (shareTextWithFile) {
                            "متن سند همراه عکس و PDF و فایل اکسل " +
                                "ارسال می‌شود."
                        } else {
                            "عکس و PDF و فایل اکسل بدون متن " +
                                "ارسال می‌شود؛ مدل متن همیشه متن است."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = WorkshopColors.Muted,
                    )
                }
                Switch(
                    checked = shareTextWithFile,
                    onCheckedChange = null,
                    enabled = busyFormat == null,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = WorkshopColors.OnKraft,
                        checkedTrackColor = WorkshopColors.Kraft,
                    ),
                )
            }
            InvoiceShareFormat.entries.forEach { format ->
                ShareFormatRow(
                    format = format,
                    busy = busyFormat == format,
                    enabled = busyFormat == null,
                    onClick = { share(format) },
                )
            }
            if (busyFormat != null) {
                Text(
                    text = "در حال ساخت فایل…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WorkshopColors.Muted,
                )
            }
            errorText?.let { error ->
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                    color = WorkshopColors.Danger,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun ShareFormatRow(
    format: InvoiceShareFormat,
    busy: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(WorkshopColors.Surface2)
            .border(1.dp, WorkshopColors.Line, RoundedCornerShape(20.dp))
            .semantics { role = Role.Button }
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 40.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(WorkshopColors.Kraft),
            contentAlignment = Alignment.Center,
        ) {
            if (busy) {
                CircularProgressIndicator(
                    color = WorkshopColors.OnKraft,
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                )
            } else {
                Text(
                    text = format.badge,
                    style = MaterialTheme.typography.labelLarge,
                    color = WorkshopColors.OnKraft,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = format.label,
                style = MaterialTheme.typography.bodyLarge,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = format.description,
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
            )
        }
    }
}

/** نوشتن فایل خروجی در کش خصوصی برنامه؛ نام فایل فارسی و شماره سند دارد. */
private fun writeShareFile(
    context: Context,
    invoice: Invoice,
    format: InvoiceShareFormat,
    bytes: ByteArray,
): File {
    val directory = File(context.cacheDir, "shared").apply { mkdirs() }
    val file = File(directory, invoiceShareFileName(invoice, format))
    file.writeBytes(bytes)
    return file
}
