package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * یک پرداخت ثبت‌شده برای فاکتور؛ دفتر پرداخت کامل سند. حذف فاکتور
 * پرداخت‌هایش را می‌برد (CASCADE). مبلغ تومان صحیح و تاریخ‌ها میلی‌ثانیه
 * epoch هستند. `type` مقدار PaymentType است (cash، transfer یا check) و
 * برای چک شماره و سررسید هم ثبت می‌شود.
 */
@Entity(
    tableName = "invoice_payments",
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
data class InvoicePaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val amount: Long,
    val type: String,
    val checkNumber: String? = null,
    val checkDueAt: Long? = null,
    val paidAt: Long,
    val createdAt: Long = 0,
)
