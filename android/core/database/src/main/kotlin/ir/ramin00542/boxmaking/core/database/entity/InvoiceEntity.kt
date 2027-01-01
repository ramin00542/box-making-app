package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * ردیف فاکتور یا پیش‌فاکتور. حذف مشتری سند را حذف نمی‌کند و فقط اتصالش
 * جدا می‌شود (SET NULL)؛ همان رفتار نسخه وب. مبلغ‌ها تومان صحیح‌اند.
 */
@Entity(
    tableName = "invoices",
    indices = [
        Index(value = ["number"], unique = true),
        Index(value = ["customerId"]),
        Index(value = ["folderId"]),
    ],
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        // حذف پوشه فاکتور را حذف نمی‌کند؛ فقط از پوشه بیرون می‌آید.
        ForeignKey(
            entity = InvoiceFolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: String,
    val type: String = "invoice",
    val status: String = "draft",
    val issuedAt: Long = 0,
    val dueAt: Long? = null,
    val customerId: Long? = null,
    val customerName: String? = null,
    val discount: Long = 0,
    val subtotal: Long = 0,
    val total: Long = 0,
    val paidAmount: Long = 0,
    val notes: String? = null,
    val isSample: Boolean = false,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
    /** درصد اضافه بر حسب واحد یک‌صدم درصد؛ ۷٫۵ درصد یعنی 750. */
    @ColumnInfo(defaultValue = "0") val surchargeBasisPoints: Int = 0,
    /** مبلغ درصد اضافه به تومان صحیح؛ از جمع ردیف‌ها حساب و ذخیره می‌شود. */
    @ColumnInfo(defaultValue = "0") val surchargeAmount: Long = 0,
    /** وضعیت ارسال: not_sent یا sent. */
    @ColumnInfo(defaultValue = "'not_sent'") val deliveryStatus: String = "not_sent",
    /** مسیر عکس رسید در حافظه داخلی برنامه؛ null یعنی عکس ندارد. */
    val receiptPhotoPath: String? = null,
    /** زمان تأیید صدور فاکتور؛ برای پیش‌فاکتور null است. */
    val issuedConfirmedAt: Long? = null,
    /** آخرین پرداخت سند برای نمایش سریع؛ دفتر کامل در invoice_payments است. */
    val lastPaymentType: String? = null,
    val lastPaymentAmount: Long? = null,
    val lastPaymentAt: Long? = null,
    val lastPaymentCheckNumber: String? = null,
    val lastPaymentCheckDueAt: Long? = null,
    /** هزینه اضافی جدا (بسته‌بندی/ارسال) به تومان صحیح. */
    @ColumnInfo(defaultValue = "0") val extraFee: Long = 0,
    /** عنوان هزینه اضافی؛ null یعنی همان «هزینه اضافی». */
    val extraFeeLabel: String? = null,
    /** مالیات بر ارزش افزوده روشن است؟ پیش‌فرض خاموش. */
    @ColumnInfo(defaultValue = "0") val vatEnabled: Boolean = false,
    /** درصد مالیات بر حسب یک‌صدم درصد؛ ۱۰ درصد یعنی 1000. */
    @ColumnInfo(defaultValue = "1000") val vatBasisPoints: Int = 1000,
    /** مبلغ مالیات به تومان صحیح. */
    @ColumnInfo(defaultValue = "0") val vatAmount: Long = 0,
    /** توضیحات چاپی؛ ستون notes یادداشت داخلی است و چاپ نمی‌شود. */
    val printNotes: String? = null,
    /** پوشه فاکتور؛ null یعنی بدون پوشه. */
    val folderId: Long? = null,
    /** وضعیت تحویل سفارش: not_sent یا sent؛ جدا از وضعیت ارسال سند. */
    @ColumnInfo(defaultValue = "'not_sent'") val handoverStatus: String = "not_sent",
)

/**
 * ردیف کالا یا خدمت فاکتور. حذف فاکتور ردیف‌هایش را می‌برد (CASCADE) و
 * حذف قالب فقط اتصال ردیف را جدا می‌کند (SET NULL).
 */
@Entity(
    tableName = "invoice_items",
    indices = [
        Index(value = ["invoiceId"]),
        Index(value = ["templateId"]),
    ],
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = CuttingTemplateEntity::class,
            parentColumns = ["id"],
            childColumns = ["templateId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class InvoiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val templateId: Long? = null,
    val description: String,
    val quantity: Int,
    val unitPrice: Long,
    val lineTotal: Long,
    val sortOrder: Int = 0,
    /** واحد اندازه‌گیری ردیف؛ پیش‌فرض «عدد» و متن سفارشی مجاز است. */
    @ColumnInfo(defaultValue = "'عدد'") val unit: String = "عدد",
    /** حالت تخفیف واحد: amount یا percent. */
    @ColumnInfo(defaultValue = "'amount'") val unitDiscountMode: String = "amount",
    /** مقدار تخفیف واحد: تومان در حالت مبلغ، یک‌صدم درصد در حالت درصد. */
    @ColumnInfo(defaultValue = "0") val unitDiscountValue: Long = 0,
    /**
     * قیمت خرید هر واحد به تومان برای سود داخلی؛ null یعنی ثبت نشده.
     * در خروجی مشتری نمی‌آید.
     */
    val purchaseUnitPrice: Long? = null,
)

/**
 * یک هزینه اضافی فاکتور (بسته‌بندی، ارسال و مانند آن)؛ چند ردیف روی
 * یک سند مجاز است. حذف فاکتور ردیف‌هایش را می‌برد (CASCADE). ستون‌های
 * قدیمی `extraFee` و `extraFeeLabel` روی خود فاکتور برای سازگاری
 * می‌مانند و جمع این جدول در `extraFee` هم نگه داشته می‌شود.
 */
@Entity(
    tableName = "invoice_extra_charges",
    indices = [Index(value = ["invoiceId"])],
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class InvoiceExtraChargeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val title: String,
    val amount: Long,
    @ColumnInfo(defaultValue = "0") val sortOrder: Int = 0,
)
