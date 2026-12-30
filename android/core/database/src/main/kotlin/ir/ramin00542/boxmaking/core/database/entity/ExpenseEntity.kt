package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * دسته خرج کارگاه. دسته‌های آماده در مهاجرت و نصب تازه ساخته می‌شوند و
 * دسته تازه کاربر هم همین‌جا ماندگار می‌شود. نام روی خود خرج هم snapshot
 * می‌ماند تا گزارش قدیمی با تغییر دسته‌ها از بین نرود.
 */
@Entity(
    tableName = "expense_categories",
    indices = [Index(value = ["name"], unique = true)],
)
data class ExpenseCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(defaultValue = "0") val isCustom: Boolean = false,
    @ColumnInfo(defaultValue = "0") val sortOrder: Int = 0,
    val createdAt: Long = 0,
)

/**
 * یک خرج ثبت‌شده کارگاه؛ مبلغ تومان صحیح و تاریخ‌ها میلی‌ثانیه epoch.
 *
 * اتصال به مشتری، قالب و فاکتور اختیاری است و حذف هرکدام خرج را حذف
 * نمی‌کند، فقط اتصال جدا می‌شود (SET NULL) و نام snapshot می‌ماند.
 * خرج تکرارشونده ماهانه با [isRecurring] و [recurringDay] مشخص است؛
 * نمونه ساخته‌شده برای یک ماه [recurringSourceId] و [recurringMonthKey]
 * (مثل 1405-10) دارد و ایندکس یکتای آن دو ستون جلوی ساخت تکراری همان
 * ماه را می‌گیرد. خود تعریف تکرارشونده خرج ماه ثبتش هم هست.
 */
@Entity(
    tableName = "expenses",
    indices = [
        Index(value = ["expenseAt"]),
        Index(value = ["categoryName"]),
        Index(value = ["customerId"]),
        Index(value = ["templateId"]),
        Index(value = ["invoiceId"]),
        Index(
            value = ["recurringSourceId", "recurringMonthKey"],
            unique = true,
        ),
    ],
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = CuttingTemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["templateId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Long,
    val categoryName: String,
    /**
     * جزئیات تیک‌خورده دسته «تیغ و قالب و زینک» مثل «تیغ، زینک» یا
     * «قالب، سایر: برش لیزری»؛ برای بقیه دسته‌ها null است. نام دسته
     * جدا می‌ماند تا فیلتر و سهم دسته‌ها گروهی درست بماند.
     */
    val categoryDetail: String? = null,
    val expenseAt: Long,
    /** روش پرداخت: cash، transfer یا check. */
    val paymentType: String = "cash",
    val checkNumber: String? = null,
    val checkDueAt: Long? = null,
    val customerId: Long? = null,
    val customerName: String? = null,
    val templateId: Long? = null,
    val templateName: String? = null,
    val invoiceId: Long? = null,
    val invoiceNumber: String? = null,
    val receiptPhotoPath: String? = null,
    val notes: String? = null,
    @ColumnInfo(defaultValue = "0") val isRecurring: Boolean = false,
    /** روز سررسید ماه شمسی برای خرج تکرارشونده؛ ۱ تا ۳۱. */
    val recurringDay: Int? = null,
    val recurringSourceId: Long? = null,
    val recurringMonthKey: String? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
)

/** دسته‌های آماده خرج کارگاه جعبه‌سازی، به ترتیب نمایش. */
val DEFAULT_EXPENSE_CATEGORIES: List<String> = listOf(
    "مقوا و ورق",
    "چاپ",
    "تیغ و قالب و زینک",
    "چسب و ملزومات",
    "دستمزد",
    "اجاره",
    "برق و گاز",
    "حمل‌ونقل",
    "تعمیر دستگاه",
    "خرید ابزار",
    "سایر",
)
