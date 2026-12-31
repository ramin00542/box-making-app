package ir.ramin00542.boxmaking.feature.templates.data.repository

import android.database.sqlite.SQLiteConstraintException
import ir.ramin00542.boxmaking.core.database.dao.CustomOptionDao
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.entity.CustomOptionEntity
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** کلید لیست «نوع جعبه» در جدول گزینه‌های سفارشی کاربر. */
const val BOX_TYPE_LIST_KEY = "box_type"

/** کلید لیست «نوع چاپ» در جدول گزینه‌های سفارشی کاربر. */
const val PRINT_TYPE_LIST_KEY = "print_type"

/** یک گزینه ساخته‌شده توسط کاربر در لیست سفارشی (مثل نوع جعبه). */
data class CustomOptionItem(
    val id: Long,
    val value: String,
    val sortOrder: Int,
)

/** نتیجه افزودن گزینه به لیست سفارشی. */
sealed interface AddCustomOptionResult {
    /** گزینه تازه ساخته و ماندگار شد. */
    data class Added(val item: CustomOptionItem) : AddCustomOptionResult

    /** همان گزینه از قبل در لیست بود؛ دوباره ساخته نشد. */
    data class AlreadyExists(val item: CustomOptionItem) : AddCustomOptionResult

    /** متن خالی بود و چیزی اضافه نشد. */
    data object Blank : AddCustomOptionResult

    /** ذخیره انجام نشد؛ پیام فارسی آماده نمایش به کاربر است. */
    data class Failure(val message: String) : AddCustomOptionResult
}

/** نتیجه ویرایش نام یک گزینه لیست سفارشی. */
sealed interface RenameCustomOptionResult {
    data object Renamed : RenameCustomOptionResult

    /** نام تازه با گزینه دیگری در همان لیست یکی است. */
    data object Duplicate : RenameCustomOptionResult

    data object Blank : RenameCustomOptionResult

    /** ویرایش انجام نشد؛ پیام فارسی آماده نمایش به کاربر است. */
    data class Failure(val message: String) : RenameCustomOptionResult
}

/**
 * نرمال‌سازی متن گزینه کاربر پیش از ذخیره: فاصله‌های اضافه اول و آخر و
 * وسط جمع می‌شوند و «ي/ك» عربی به «ی/ک» فارسی برمی‌گردد تا یک گزینه با
 * دو شکل نوشتن، دو ردیف جدا نشود.
 */
fun normalizeCustomOptionValue(raw: String): String =
    raw.trim()
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .replace(Regex("\\s+"), " ")

/**
 * لایه دسترسی لیست‌های سفارشی کاربر (نسخه ۰.۱۲.۰) روی جدول
 * `custom_options` لایه داده؛ فعلاً لیست «نوع جعبه» قالب‌ها با کلید
 * [BOX_TYPE_LIST_KEY] و «نوع چاپ» با کلید [PRINT_TYPE_LIST_KEY]. لیست از اول خالی است و هیچ گزینه آماده‌ای
 * ندارد: کاربر هر گزینه را یک بار اضافه می‌کند و برای همیشه در
 * دیتابیس می‌ماند. حذف یا ویرایش گزینه، متن ذخیره‌شده قالب‌های قبلی
 * را دست نمی‌زند؛ قالب‌ها همان متن خودشان را نگه می‌دارند.
 *
 * از CustomOptionDao لایه داده همین‌ها استفاده می‌شود:
 * observeByListKey و getByListKey و insertIgnore و update و
 * deleteByValue. شمارش قالب‌های استفاده‌کننده از یک گزینه برای تأیید
 * حذف از CuttingTemplateDao.observeOptions خوانده می‌شود. چون
 * سازنده‌اش ‎@Inject‎ دارد و هر دو DAO در DatabaseModule فراهم‌اند،
 * به @Binds تازه‌ای در TemplatesModule نیاز نیست.
 */
class CustomOptionsRepository @Inject constructor(
    private val dao: CustomOptionDao,
    private val templateDao: CuttingTemplateDao,
) {

    /** گزینه‌های «نوع جعبه» به ترتیب ساخته‌شدن؛ اول خالی است. */
    fun observeBoxTypes(): Flow<List<CustomOptionItem>> =
        observeOptions(BOX_TYPE_LIST_KEY)

    /** گزینه‌های «نوع چاپ» به ترتیب ساخته‌شدن؛ اول خالی است. */
    fun observePrintTypes(): Flow<List<CustomOptionItem>> =
        observeOptions(PRINT_TYPE_LIST_KEY)

    private fun observeOptions(
        listKey: String,
    ): Flow<List<CustomOptionItem>> =
        dao.observeByListKey(listKey).map { rows ->
            rows.map { row -> row.toItem() }
        }

    /**
     * افزودن گزینه نوع جعبه؛ اگر همان متن از قبل باشد، همان گزینه قبلی
     * برگردانده می‌شود و ردیف تکراری ساخته نمی‌شود.
     */
    suspend fun addBoxType(rawValue: String): AddCustomOptionResult =
        addOption(BOX_TYPE_LIST_KEY, rawValue)

    suspend fun addPrintType(rawValue: String): AddCustomOptionResult =
        addOption(PRINT_TYPE_LIST_KEY, rawValue)

    private suspend fun addOption(
        listKey: String,
        rawValue: String,
    ): AddCustomOptionResult {
        val value = normalizeCustomOptionValue(rawValue)
        if (value.isEmpty()) return AddCustomOptionResult.Blank
        return try {
            val existingRows = dao.getByListKey(listKey)
            existingRows.firstOrNull { it.value == value }?.let { existing ->
                return AddCustomOptionResult.AlreadyExists(existing.toItem())
            }
            val sortOrder = (existingRows.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val id = dao.insertIgnore(
                CustomOptionEntity(
                    listKey = listKey,
                    value = value,
                    sortOrder = sortOrder,
                    createdAt = System.currentTimeMillis(),
                ),
            )
            if (id <= 0L) {
                // بین بررسی و درج، همان گزینه ساخته شده است؛ همان برگردد.
                val existing = dao.getByListKey(listKey)
                    .firstOrNull { it.value == value }
                if (existing != null) {
                    AddCustomOptionResult.AlreadyExists(existing.toItem())
                } else {
                    AddCustomOptionResult.Failure(
                        "افزودن گزینه انجام نشد؛ دوباره تلاش کن.",
                    )
                }
            } else {
                AddCustomOptionResult.Added(
                    CustomOptionItem(id = id, value = value, sortOrder = sortOrder),
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AddCustomOptionResult.Failure(
                "افزودن گزینه انجام نشد؛ حافظه گوشی را بررسی کن و دوباره تلاش کن.",
            )
        }
    }

    /**
     * ویرایش نام گزینه؛ متن ذخیره‌شده قالب‌هایی که نام قبلی را دارند
     * تغییر نمی‌کند و همان‌طور می‌ماند.
     */
    suspend fun renameBoxType(
        id: Long,
        rawValue: String,
    ): RenameCustomOptionResult =
        renameOption(BOX_TYPE_LIST_KEY, id, rawValue)

    suspend fun renamePrintType(
        id: Long,
        rawValue: String,
    ): RenameCustomOptionResult =
        renameOption(PRINT_TYPE_LIST_KEY, id, rawValue)

    private suspend fun renameOption(
        listKey: String,
        id: Long,
        rawValue: String,
    ): RenameCustomOptionResult {
        val value = normalizeCustomOptionValue(rawValue)
        if (value.isEmpty()) return RenameCustomOptionResult.Blank
        return try {
            val rows = dao.getByListKey(listKey)
            val target = rows.firstOrNull { it.id == id }
                ?: return RenameCustomOptionResult.Failure(
                    "این گزینه دیگر در لیست نیست؛ لیست را دوباره باز کن.",
                )
            if (rows.any { it.id != id && it.value == value }) {
                return RenameCustomOptionResult.Duplicate
            }
            if (dao.update(target.copy(value = value)) == 0) {
                RenameCustomOptionResult.Failure(
                    "این گزینه دیگر در لیست نیست؛ لیست را دوباره باز کن.",
                )
            } else {
                RenameCustomOptionResult.Renamed
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SQLiteConstraintException) {
            RenameCustomOptionResult.Duplicate
        } catch (e: Exception) {
            RenameCustomOptionResult.Failure(
                "ویرایش گزینه انجام نشد؛ دوباره تلاش کن.",
            )
        }
    }

    /** حذف گزینه از لیست؛ قالب‌های قبلی متن خودشان را نگه می‌دارند. */
    suspend fun deleteBoxType(id: Long): Boolean =
        deleteOption(BOX_TYPE_LIST_KEY, id)

    suspend fun deletePrintType(id: Long): Boolean =
        deleteOption(PRINT_TYPE_LIST_KEY, id)

    private suspend fun deleteOption(
        listKey: String,
        id: Long,
    ): Boolean = try {
        val target = dao.getByListKey(listKey)
            .firstOrNull { it.id == id }
        target != null &&
            dao.deleteByValue(listKey, target.value) > 0
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }

    /** چند قالب ذخیره‌شده همین متن نوع جعبه را دارند؛ برای تأیید حذف. */
    suspend fun countTemplatesUsingBoxType(value: String): Int =
        countTemplatesUsing(value) { template -> template.boxType }

    suspend fun countTemplatesUsingPrintType(value: String): Int =
        countTemplatesUsing(value) { template -> template.printType }

    private suspend fun countTemplatesUsing(
        value: String,
        fieldOf: (ir.ramin00542.boxmaking.core.database.entity
            .CuttingTemplateEntity) -> String?,
    ): Int = try {
        templateDao.observeOptions().first()
            .count { template -> fieldOf(template) == value }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        0
    }

    private fun CustomOptionEntity.toItem(): CustomOptionItem =
        CustomOptionItem(id = id, value = value, sortOrder = sortOrder)
}
