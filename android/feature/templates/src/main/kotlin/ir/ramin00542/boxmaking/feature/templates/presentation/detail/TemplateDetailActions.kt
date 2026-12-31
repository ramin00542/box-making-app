package ir.ramin00542.boxmaking.feature.templates.presentation.detail

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.ramin00542.boxmaking.core.designsystem.component.ConfirmDialog
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableActionFab
import ir.ramin00542.boxmaking.core.designsystem.component.ExpandableFabAction
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopPhotoException
import ir.ramin00542.boxmaking.core.designsystem.component.copyWorkshopPhotoToPrivateStorage
import ir.ramin00542.boxmaking.core.designsystem.component.loadWorkshopPhotoBitmap
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * نمایش عکس یا نقشه قالب داخل مشخصات جزئیات؛ فقط نمایش است و
 * انتخاب/جایگزینی/حذف عکس از دکمه شناور اقدام‌ها انجام می‌شود.
 * زدن عکس آن را بزرگ نشان می‌دهد.
 */
@Composable
fun TemplatePhotoDisplay(photoPath: String?) {
    var showFullPhoto by remember { mutableStateOf(false) }
    val bitmapState = produceState<Bitmap?>(initialValue = null, photoPath) {
        value = loadWorkshopPhotoBitmap(photoPath)
    }
    val bitmap = bitmapState.value
    val hasPhoto = !photoPath.isNullOrBlank()
    Column {
        when {
            bitmap != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(WorkshopColors.Surface2)
                        .border(
                            1.dp,
                            WorkshopColors.Line.copy(alpha = 0.4f),
                            RoundedCornerShape(24.dp),
                        )
                        .semantics {
                            role = Role.Button
                            contentDescription =
                                "عکس یا نقشه قالب؛ برای بزرگ‌دیدن بزن"
                        }
                        .clickable { showFullPhoto = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "عکس یا نقشه قالب",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Text(
                    text = "برای بزرگ‌دیدن عکس بزن.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WorkshopColors.Muted,
                    modifier = Modifier.padding(start = 8.dp, top = 8.dp),
                )
            }
            hasPhoto -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(WorkshopColors.Surface2)
                    .border(
                        1.dp,
                        WorkshopColors.Line.copy(alpha = 0.4f),
                        RoundedCornerShape(24.dp),
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp),
            ) {
                Text(
                    text = "عکس قبلی پیدا نشد یا خوانده نمی‌شود؛ از دکمه " +
                        "اقدام‌ها عکس تازه‌ای انتخاب کن یا حذفش کن.",
                    color = WorkshopColors.Muted,
                )
            }
            else -> Text(
                text = "هنوز عکس یا نقشه‌ای برای این قالب ثبت نشده است؛ " +
                    "از دکمه اقدام‌ها از گالری یا فایل انتخابش کن. " +
                    "داخل برنامه نگه داشته می‌شود؛ حداکثر ۱۰ مگابایت.",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
    if (showFullPhoto && bitmap != null) {
        Dialog(
            onDismissRequest = { showFullPhoto = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WorkshopColors.Bg)
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "عکس یا نقشه قالب",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
                GhostPillButton(
                    text = "بستن",
                    onClick = { showFullPhoto = false },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp),
                )
            }
        }
    }
}

/**
 * دکمه شناور بازشونده سمت چپ جزئیات قالب، مثل جزئیات مشتری و
 * فاکتور: ویرایش قالب و همه اقدام‌های عکس یا نقشه (انتخاب از گالری،
 * انتخاب از فایل، جایگزینی و حذف اگر عکس هست) و حذف قالب اینجاست و
 * هیچ اقدامی از صفحه گم نشده است. فایل انتخابی مثل قبل با
 * [copyWorkshopPhotoToPrivateStorage] به فضای خصوصی برنامه کپی
 * می‌شود و ذخیره مسیر و پاک‌کردن فایل قبلی با ViewModel است.
 */
@Composable
fun TemplateDetailFab(
    photoPath: String?,
    enabled: Boolean,
    onEdit: () -> Unit,
    onDeleteTemplateRequest: () -> Unit,
    onPhotoPathChange: (String?) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCopying by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDeletePhotoConfirm by remember { mutableStateOf(false) }
    val hasPhoto = !photoPath.isNullOrBlank()
    val actionsEnabled = enabled && !isCopying

    fun handlePicked(uri: Uri?) {
        if (uri == null || isCopying) return
        isCopying = true
        errorText = null
        scope.launch {
            try {
                val copiedPath = copyWorkshopPhotoToPrivateStorage(
                    context = context,
                    uri = uri,
                    directoryName = "template-photos",
                )
                onPhotoPathChange(copiedPath)
            } catch (e: WorkshopPhotoException) {
                errorText = e.message
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorText = "خواندن عکس انجام نشد؛ دوباره انتخاب کن."
            } finally {
                isCopying = false
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri -> handlePicked(uri) }
    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri -> handlePicked(uri) }

    ExpandableActionFab(
        contentDescription = "اقدام‌های قالب",
        enabled = actionsEnabled,
        actions = buildList {
            add(
                ExpandableFabAction(
                    label = "ویرایش قالب",
                    icon = Icons.Filled.Edit,
                    onClick = onEdit,
                    enabled = actionsEnabled,
                    isPrimary = true,
                ),
            )
            add(
                ExpandableFabAction(
                    label = if (hasPhoto) {
                        "جایگزینی عکس یا نقشه از گالری"
                    } else {
                        "انتخاب عکس یا نقشه از گالری"
                    },
                    icon = if (hasPhoto) {
                        Icons.Filled.Refresh
                    } else {
                        Icons.Filled.Add
                    },
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia
                                    .ImageOnly,
                            ),
                        )
                    },
                    enabled = actionsEnabled,
                ),
            )
            add(
                ExpandableFabAction(
                    label = if (hasPhoto) {
                        "جایگزینی عکس یا نقشه از فایل"
                    } else {
                        "انتخاب عکس یا نقشه از فایل"
                    },
                    icon = Icons.Filled.Add,
                    onClick = { fileLauncher.launch(arrayOf("image/*")) },
                    enabled = actionsEnabled,
                ),
            )
            if (hasPhoto) {
                add(
                    ExpandableFabAction(
                        label = "حذف عکس یا نقشه",
                        icon = Icons.Filled.Delete,
                        onClick = { showDeletePhotoConfirm = true },
                        enabled = actionsEnabled,
                        isDanger = true,
                    ),
                )
            }
            add(
                ExpandableFabAction(
                    label = "حذف قالب",
                    icon = Icons.Filled.Delete,
                    onClick = onDeleteTemplateRequest,
                    enabled = actionsEnabled,
                    isDanger = true,
                ),
            )
        },
    )

    if (showDeletePhotoConfirm) {
        ConfirmDialog(
            title = "حذف «عکس یا نقشه قالب»؟",
            message = "عکس از برنامه حذف می‌شود. این کار برگشت ندارد.",
            confirmText = "حذف کن",
            onConfirm = {
                showDeletePhotoConfirm = false
                errorText = null
                onPhotoPathChange(null)
            },
            onDismiss = { showDeletePhotoConfirm = false },
        )
    }
    errorText?.let { message ->
        ConfirmDialog(
            title = "انجام نشد",
            message = message,
            confirmText = "باشه",
            onConfirm = { errorText = null },
            onDismiss = { errorText = null },
            dismissText = "بستن",
            confirmIsDanger = false,
        )
    }
}
