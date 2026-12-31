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

/** سقف حجم عکس انتخابی: ۱۰ مگابایت. */
const val WORKSHOP_PHOTO_MAX_BYTES: Long = 10L * 1024L * 1024L

/** متن فارسی سقف حجم برای نمایش در رابط و پیام خطا. */
const val WORKSHOP_PHOTO_MAX_SIZE_TEXT: String = "۱۰ مگابایت"

/** راهنمای یکدست عکس رسید در همه فرم و جزئیات‌ها، با سقف حجم. */
const val WORKSHOP_RECEIPT_PHOTO_HELPER: String =
    "عکس رسید از گالری یا فایل انتخاب می‌شود و داخل برنامه نگه داشته " +
        "می‌شود؛ حداکثر ۱۰ مگابایت."

/** خطای فارسی انتخاب/کپی عکس؛ پیامش مستقیم در رابط نشان داده می‌شود. */
class WorkshopPhotoException(message: String) : Exception(message)

/**
 * حذف فایل خصوصی عکس؛ مسیر خالی یا ناموجود خطا نیست. فقط فایلی زیر فضای
 * خصوصی برنامه پاک می‌شود تا مسیر اشتباه فایل دیگری را حذف نکند.
 */
fun deleteWorkshopPhotoFile(context: Context, path: String?): Boolean {
    if (path.isNullOrBlank()) return false
    return try {
        val file = File(path).canonicalFile
        val privateRoot = context.filesDir.canonicalFile
        if (!file.path.startsWith(privateRoot.path + File.separator)) {
            false
        } else {
            !file.exists() || file.delete()
        }
    } catch (e: IOException) {
        false
    } catch (e: SecurityException) {
        false
    }
}

/**
 * کپی عکس انتخابی به فضای خصوصی برنامه با نام یکتا؛ مسیر فایل تازه
 * برگردانده می‌شود. نوع غیرعکس، عکس خراب و حجم بیشتر از سقف با
 * [WorkshopPhotoException] و پیام فارسی رد می‌شود و فایل نیمه‌کاره‌ای
 * باقی نمی‌ماند.
 */
suspend fun copyWorkshopPhotoToPrivateStorage(
    context: Context,
    uri: Uri,
    directoryName: String,
): String = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val mimeType = resolver.getType(uri)?.lowercase()
    if (mimeType != null && !mimeType.startsWith("image/")) {
        throw WorkshopPhotoException(
            "این فایل عکس نیست؛ یک فایل تصویری انتخاب کن.",
        )
    }
    val declaredSize = queryDeclaredSize(context, uri)
    if (declaredSize != null && declaredSize > WORKSHOP_PHOTO_MAX_BYTES) {
        throw WorkshopPhotoException(
            "حجم عکس بیشتر از $WORKSHOP_PHOTO_MAX_SIZE_TEXT است؛ عکس کوچک‌تری انتخاب کن.",
        )
    }
    val safeDirectory = directoryName.filter { it.isLetterOrDigit() || it == '-' || it == '_' }
        .ifBlank { "photos" }
    val directory = File(context.filesDir, safeDirectory)
    if (!directory.exists() && !directory.mkdirs()) {
        throw WorkshopPhotoException("ذخیره عکس در برنامه انجام نشد؛ دوباره تلاش کن.")
    }
    // جریان عکس فقط یک بار باز و همان‌جا کپی می‌شود؛ بعضی گالری‌ها و
    // مدیر فایل‌ها اجازه بازکردن دوم همان URI را نمی‌دهند و خواندن
    // ابعاد قبل از کپی باعث خطای «خواندن عکس انجام نشد» می‌شد.
    // بررسی ابعاد بعد از کپی روی فایل خصوصی انجام می‌شود.
    val extension = photoExtension(mimeType)
    val target = File(
        directory,
        "photo_${System.currentTimeMillis()}_${UUID.randomUUID()}.$extension",
    )
    try {
        val input = try {
            resolver.openInputStream(uri)
        } catch (e: SecurityException) {
            throw WorkshopPhotoException(
                "دسترسی خواندن این عکس داده نشد؛ عکس را از گالری دوباره انتخاب کن.",
            )
        } catch (e: java.io.FileNotFoundException) {
            throw WorkshopPhotoException(
                "فایل عکس پیدا نشد؛ ممکن است جابه‌جا یا حذف شده باشد، دوباره انتخاب کن.",
            )
        } ?: throw WorkshopPhotoException(
            "خواندن عکس انجام نشد؛ عکس دیگری انتخاب کن یا از «انتخاب از فایل» استفاده کن.",
        )
        input.use { stream ->
            target.outputStream().use { output ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var copied = 0L
                while (true) {
                    val read = stream.read(buffer)
                    if (read < 0) break
                    copied += read
                    if (copied > WORKSHOP_PHOTO_MAX_BYTES) {
                        throw WorkshopPhotoException(
                            "حجم عکس بیشتر از $WORKSHOP_PHOTO_MAX_SIZE_TEXT است؛ " +
                                "عکس کوچک‌تری انتخاب کن.",
                        )
                    }
                    output.write(buffer, 0, read)
                }
                if (copied == 0L) {
                    throw WorkshopPhotoException(
                        "این فایل خالی است؛ یک عکس سالم انتخاب کن.",
                    )
                }
            }
        }
    } catch (e: WorkshopPhotoException) {
        target.delete()
        throw e
    } catch (e: IOException) {
        target.delete()
        throw WorkshopPhotoException(
            "کپی عکس به برنامه انجام نشد؛ فضای خالی گوشی را بررسی و دوباره تلاش کن.",
        )
    } catch (e: SecurityException) {
        target.delete()
        throw WorkshopPhotoException(
            "دسترسی خواندن این عکس داده نشد؛ عکس را از گالری دوباره انتخاب کن.",
        )
    }
    // ابعاد واقعی فایل کپی‌شده خوانده می‌شود تا فایل غیرعکس یا خراب
    // همین‌جا رد شود، نه بعداً در پیش‌نمایش. اگر قالب عکس روی این گوشی
    // قابل رمزگشایی نیست ولی نوعش تصویری است، فایل نگه داشته می‌شود و
    // پیش‌نمایش پیام خودش را نشان می‌دهد.
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(target.absolutePath, bounds)
    if ((bounds.outWidth <= 0 || bounds.outHeight <= 0) && mimeType == null) {
        target.delete()
        throw WorkshopPhotoException(
            "این فایل عکس قابل نمایش نیست؛ یک عکس سالم انتخاب کن.",
        )
    }
    target.absolutePath
}

private fun queryDeclaredSize(context: Context, uri: Uri): Long? = try {
    context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.SIZE),
        null,
        null,
        null,
    )?.use { cursor ->
        val index = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (index >= 0 && cursor.moveToFirst() && !cursor.isNull(index)) {
            cursor.getLong(index).takeIf { it >= 0 }
        } else {
            null
        }
    }
} catch (e: SecurityException) {
    null
} catch (e: IllegalArgumentException) {
    null
}

internal fun photoExtension(mimeType: String?): String = when (mimeType?.lowercase()) {
    "image/jpeg", "image/jpg" -> "jpg"
    "image/png" -> "png"
    "image/webp" -> "webp"
    "image/gif" -> "gif"
    "image/heic" -> "heic"
    "image/heif" -> "heif"
    "image/avif" -> "avif"
    "image/bmp", "image/x-ms-bmp" -> "bmp"
    else -> "img"
}

/**
 * خواندن پیش‌نمایش عکس خصوصی با نمونه‌برداری کاهشی تا عکس بزرگ گوشی
 * حافظه را پر نکند؛ چرخش EXIF هم اعمال می‌شود. فایل ناموجود یا خراب
 * null است.
 */
suspend fun loadWorkshopPhotoBitmap(
    path: String?,
    maxDimensionPx: Int = 1280,
): Bitmap? = withContext(Dispatchers.IO) {
    if (path.isNullOrBlank()) return@withContext null
    val file = File(path)
    if (!file.isFile) return@withContext null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
    var sampleSize = 1
    while (bounds.outWidth / (sampleSize * 2) >= maxDimensionPx ||
        bounds.outHeight / (sampleSize * 2) >= maxDimensionPx
    ) {
        sampleSize *= 2
    }
    val bitmap = BitmapFactory.decodeFile(
        path,
        BitmapFactory.Options().apply { inSampleSize = sampleSize },
    ) ?: return@withContext null
    applyExifRotation(path, bitmap)
}

private fun applyExifRotation(path: String, bitmap: Bitmap): Bitmap {
    val orientation = try {
        ExifInterface(path).getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL,
        )
    } catch (e: IOException) {
        return bitmap
    } catch (e: IllegalArgumentException) {
        return bitmap
    }
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        else -> return bitmap
    }
    return try {
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) bitmap.recycle()
        rotated
    } catch (e: OutOfMemoryError) {
        bitmap
    }
}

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
