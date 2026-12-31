package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * ردیف قالب برش در Room. فیلدها همان مدل داده پروژه‌اند (`docs/DATA-MODEL.md`)
 * و با نسخه وب یکی نگه داشته شده‌اند تا انتقال داده در آینده ساده بماند.
 * تاریخ‌ها میلی‌ثانیه epoch هستند و در رابط کاربری شمسی نمایش داده می‌شوند.
 */
@Entity(
    tableName = "cutting_templates",
    indices = [Index(value = ["code"], unique = true)],
)
data class CuttingTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val customerName: String? = null,
    /** اتصال به مشتری ثبت‌شده؛ ماژول مشتری در قدم بعدی می‌آید. */
    val customerId: Long? = null,
    val boxType: String,
    /** نوع تیغه بر اساس پوینت؛ مقدار BladeType یا null یعنی ثبت نشده. */
    val bladeType: String? = null,
    val status: String = "active",
    val lengthMm: Double? = null,
    val widthMm: Double? = null,
    val heightMm: Double? = null,
    val sheetWidthMm: Double? = null,
    val sheetHeightMm: Double? = null,
    val perSheet: Int? = null,
    val material: String? = null,
    val thicknessMm: Double? = null,
    val printCoating: String? = null,
    val storageLocation: String? = null,
    val madeAt: Long? = null,
    val maker: String? = null,
    val madeCost: Long? = null,
    val usageCount: Int = 0,
    val lastUsedAt: Long? = null,
    val notes: String? = null,
    val tags: String? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
    /** مسیر عکس قالب در حافظه داخلی برنامه؛ null یعنی عکس ندارد. */
    val photoPath: String? = null,
    /** قالب ستاره‌دار برای دسترسی سریع؛ پیش‌فرض خاموش. */
    @ColumnInfo(defaultValue = "0") val isStarred: Boolean = false,
    /** اندازه گلاسه و مقوای خریداری‌شده (میلی‌متر)؛ null یعنی ثبت نشده. */
    val glossLengthMm: Double? = null,
    val glossWidthMm: Double? = null,
    /** از هر گلاسه چند عدد درمی‌آید؛ null یعنی ثبت نشده. */
    val perGloss: Int? = null,
    /** سلفون دارد یا نه؛ null یعنی هنوز انتخاب نشده (قالب‌های قبلی). */
    val hasCellophane: Boolean? = null,
    /** اندازه سلفون (میلی‌متر)؛ فقط وقتی سلفون دارد معنا دارد. */
    val cellophaneLengthMm: Double? = null,
    val cellophaneWidthMm: Double? = null,
    /** نوع چاپ از لیست سفارشی کاربر؛ null یعنی ثبت نشده. */
    val printType: String? = null,
)
