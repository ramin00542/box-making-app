package ir.ramin00542.boxmaking.core.designsystem.component

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * مؤلفه مشترک عکس برنامه؛ فاکتور برای عکس رسید و قالب برای عکس/نقشه از
 * همین استفاده می‌کنند تا انتخاب، کپی به فضای خصوصی، بررسی و پیش‌نمایش
 * یک‌جا بماند و کتابخانه تازه‌ای لازم نباشد.
 *
 * فایل انتخابی (گالری یا فایل) با نام یکتا زیر `filesDir/<directoryName>`
 * کپی می‌شود و فقط مسیر فایل خصوصی برگردانده می‌شود؛ مسیر موقت گالری
 * نگه داشته نمی‌شود تا با پاک‌شدن کش یا جابه‌جایی عکس اصلی، سند بی‌عکس
 * نشود. سقف حجم [WORKSHOP_PHOTO_MAX_BYTES] است و نوع فایل هم از MIME و
 * هم از خواندن واقعی ابعاد عکس بررسی می‌شود تا فایل غیرعکس با پسوند عکس
 * رد شود.
 */

/**
 * فیلد عکس مشترک: پیش‌نمایش، انتخاب از گالری و فایل، جایگزینی و حذف با
 * تأیید. مسیر تازه از [onPhotoPathChange] برمی‌گردد و ذخیره‌اش با صدا
 * زننده است.
 *
 * با [deleteFileOnRemove] (پیش‌فرض) حذف و جایگزینی فایل خصوصی قبلی را هم
 * پاک می‌کند؛ برای فرمی که تغییرش تا ذخیره قطعی نیست این را false کن و
 * فایل قبلی را بعد از ذخیره موفق با [deleteWorkshopPhotoFile] پاک کن تا
 * انصراف از فرم عکس ذخیره‌شده را از بین نبرد.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkshopPhotoField(
    label: String,
    photoPath: String?,
    directoryName: String,
    onPhotoPathChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    helper: String? = null,
    enabled: Boolean = true,
    deleteFileOnRemove: Boolean = true,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCopying by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showFullPhoto by remember { mutableStateOf(false) }

    val bitmapState = produceState<Bitmap?>(initialValue = null, photoPath) {
        value = loadWorkshopPhotoBitmap(photoPath)
    }
    val bitmap = bitmapState.value
    val hasPhoto = !photoPath.isNullOrBlank()

    fun handlePicked(uri: Uri?) {
        if (uri == null || isCopying) return
        isCopying = true
        errorText = null
        val previousPath = photoPath
        scope.launch {
            try {
                val copiedPath = copyWorkshopPhotoToPrivateStorage(
                    context = context,
                    uri = uri,
                    directoryName = directoryName,
                )
                onPhotoPathChange(copiedPath)
                if (deleteFileOnRemove && previousPath != copiedPath) {
                    withContext(Dispatchers.IO) {
                        deleteWorkshopPhotoFile(context, previousPath)
                    }
                }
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

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = WorkshopColors.Ink,
            modifier = Modifier.padding(start = 8.dp),
        )
        when {
            bitmap != null -> Box(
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
                        contentDescription = "$label؛ برای بزرگ‌دیدن بزن"
                    }
                    .clickable(enabled = enabled) { showFullPhoto = true },
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = label,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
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
                    text = "عکس قبلی پیدا نشد یا خوانده نمی‌شود؛ عکس تازه‌ای انتخاب کن یا حذفش کن.",
                    color = WorkshopColors.Muted,
                )
            }
            else -> Text(
                text = helper
                    ?: "عکس از گالری یا فایل انتخاب می‌شود و داخل برنامه نگه داشته می‌شود؛ " +
                    "حداکثر $WORKSHOP_PHOTO_MAX_SIZE_TEXT.",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        if (hasPhoto && bitmap != null) {
            Text(
                text = "برای بزرگ‌دیدن عکس بزن.",
                style = MaterialTheme.typography.bodySmall,
                color = WorkshopColors.Muted,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        if (isCopying) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = WorkshopColors.KraftDeep)
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PrimaryPillButton(
                text = if (hasPhoto) "جایگزینی از گالری" else "انتخاب از گالری",
                onClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly,
                        ),
                    )
                },
                enabled = enabled && !isCopying,
                icon = if (hasPhoto) Icons.Filled.Refresh else Icons.Filled.Add,
            )
            GhostPillButton(
                text = if (hasPhoto) "جایگزینی از فایل" else "انتخاب از فایل",
                onClick = { fileLauncher.launch(arrayOf("image/*")) },
                enabled = enabled && !isCopying,
                icon = Icons.Filled.Add,
            )
            if (hasPhoto) {
                DangerPillButton(
                    text = "حذف عکس",
                    onClick = { showDeleteConfirm = true },
                    enabled = enabled && !isCopying,
                    icon = Icons.Filled.Delete,
                )
            }
        }
        errorText?.let { message ->
            Text(
                text = message,
                color = WorkshopColors.Danger,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = "حذف «$label»؟",
            message = "عکس از برنامه حذف می‌شود. این کار برگشت ندارد.",
            confirmText = "حذف کن",
            onConfirm = {
                showDeleteConfirm = false
                errorText = null
                val previousPath = photoPath
                onPhotoPathChange(null)
                if (deleteFileOnRemove) {
                    scope.launch(Dispatchers.IO) {
                        deleteWorkshopPhotoFile(context, previousPath)
                    }
                }
            },
            onDismiss = { showDeleteConfirm = false },
        )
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
                    contentDescription = label,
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
