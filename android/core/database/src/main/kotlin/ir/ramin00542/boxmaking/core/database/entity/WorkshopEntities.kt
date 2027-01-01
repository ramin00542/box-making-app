package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * تأمین‌کننده مواد کارگاه. مانده‌اش ذخیره نمی‌شود و از جمع فاکتورهای
 * خرید منهای پرداختی همان فاکتورها و پرداخت‌های جدا حساب می‌شود تا
 * همیشه با دفتر یکی بماند.
 */
@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(defaultValue = "''") val mobile: String = "",
    @ColumnInfo(defaultValue = "''") val businessName: String = "",
    @ColumnInfo(defaultValue = "''") val address: String = "",
    @ColumnInfo(defaultValue = "0") val createdAt: Long = 0,
)

/**
 * ماده انبار (مقوا، چسب و مانند آن). موجودی و آستانه هشدار عدد صحیح
 * واحد خود ماده‌اند و قیمت‌ها تومان صحیح؛ موجودی هیچ‌وقت منفی نمی‌شود.
 */
@Entity(tableName = "materials")
data class MaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    @ColumnInfo(defaultValue = "'عدد'") val unit: String = "عدد",
    @ColumnInfo(defaultValue = "0") val stockQuantity: Long = 0,
    @ColumnInfo(defaultValue = "0") val purchasePrice: Long = 0,
    @ColumnInfo(defaultValue = "0") val salePrice: Long = 0,
    @ColumnInfo(defaultValue = "0") val lowStockThreshold: Long = 0,
    @ColumnInfo(defaultValue = "0") val createdAt: Long = 0,
)

/**
 * فاکتور خرید از تأمین‌کننده. حذف تأمین‌کننده سند را حذف نمی‌کند و
 * فقط اتصالش جدا می‌شود (SET NULL) و نام snapshot می‌ماند. جمع از
 * ردیف‌ها حساب و ذخیره می‌شود؛ پرداختی اولیه همین سند جداست.
 */
@Entity(
    tableName = "purchase_invoices",
    indices = [Index(value = ["supplierId"])],
    foreignKeys = [
        ForeignKey(
            entity = SupplierEntity::class,
            parentColumns = ["id"],
            childColumns = ["supplierId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class PurchaseInvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierId: Long? = null,
    @ColumnInfo(defaultValue = "''") val supplierName: String = "",
    @ColumnInfo(defaultValue = "''") val number: String = "",
    @ColumnInfo(defaultValue = "0") val date: Long = 0,
    @ColumnInfo(defaultValue = "0") val total: Long = 0,
    @ColumnInfo(defaultValue = "0") val paidAmount: Long = 0,
    @ColumnInfo(defaultValue = "0") val createdAt: Long = 0,
)

/**
 * ردیف فاکتور خرید. حذف فاکتور ردیف‌هایش را می‌برد (CASCADE) و حذف
 * ماده فقط اتصال ردیف را جدا می‌کند (SET NULL) و شرح snapshot می‌ماند.
 */
@Entity(
    tableName = "purchase_items",
    indices = [
        Index(value = ["purchaseId"]),
        Index(value = ["materialId"]),
    ],
    foreignKeys = [
        ForeignKey(
            entity = PurchaseInvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["purchaseId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = MaterialEntity::class,
            parentColumns = ["id"],
            childColumns = ["materialId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class PurchaseItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val purchaseId: Long,
    val materialId: Long? = null,
    @ColumnInfo(defaultValue = "''") val description: String = "",
    @ColumnInfo(defaultValue = "0") val quantity: Long = 0,
    @ColumnInfo(defaultValue = "0") val unitPrice: Long = 0,
    @ColumnInfo(defaultValue = "0") val lineTotal: Long = 0,
)

/**
 * پرداخت جدا به تأمین‌کننده، بیرون از پرداختی اولیه فاکتور خرید؛
 * حذف تأمین‌کننده فقط اتصال پرداخت را جدا می‌کند (SET NULL).
 */
@Entity(
    tableName = "supplier_payments",
    indices = [Index(value = ["supplierId"])],
    foreignKeys = [
        ForeignKey(
            entity = SupplierEntity::class,
            parentColumns = ["id"],
            childColumns = ["supplierId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class SupplierPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val supplierId: Long? = null,
    @ColumnInfo(defaultValue = "0") val amount: Long = 0,
    @ColumnInfo(defaultValue = "0") val paidAt: Long = 0,
    @ColumnInfo(defaultValue = "''") val note: String = "",
)

/**
 * برگشت از فروش. حذف فاکتور یا ماده برگشت را حذف نمی‌کند و فقط
 * اتصالش جدا می‌شود (SET NULL) و شماره و نام snapshot می‌ماند.
 * برگشت به انبار با [restockQuantity] روی ماده [materialId] است.
 */
@Entity(
    tableName = "sales_returns",
    indices = [
        Index(value = ["invoiceId"]),
        Index(value = ["materialId"]),
    ],
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.SET_NULL,
        ),
        ForeignKey(
            entity = MaterialEntity::class,
            parentColumns = ["id"],
            childColumns = ["materialId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
)
data class SalesReturnEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long? = null,
    @ColumnInfo(defaultValue = "''") val invoiceNumber: String = "",
    @ColumnInfo(defaultValue = "''") val customerName: String = "",
    @ColumnInfo(defaultValue = "0") val amount: Long = 0,
    @ColumnInfo(defaultValue = "0") val returnedAt: Long = 0,
    @ColumnInfo(defaultValue = "''") val reason: String = "",
    val materialId: Long? = null,
    @ColumnInfo(defaultValue = "0") val restockQuantity: Long = 0,
)
