package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * سند دستی دفتر حساب شخص‌محور: دریافتی و پرداختی دستی و سند تسویه.
 * سندهای خودکار (فاکتور فروش و خرید، پرداخت فاکتور، برگشت) اینجا
 * ذخیره نمی‌شوند و از جدول‌های خودشان مشتق می‌شوند تا دفتر با
 * مانده فاکتورها قاطی نشود.
 *
 * [personType] مقدار `customer` یا `supplier` و [kind] مقدار
 * `receipt` یا `payment` یا `settlement` است. [personId] خالی یعنی
 * شخص فقط با نام snapshot شناخته می‌شود (مشتری یا تأمین‌کننده
 * حذف‌شده یا شخص بیرون از فهرست). [amount] تومان صحیح و جهت‌دار
 * است: تغییر مانده شخص با همان قرارداد مانده دفتر؛ برای مشتری
 * مثبت یعنی طلب ما بیشتر شده و برای تأمین‌کننده مثبت یعنی بدهی ما
 * بیشتر شده، پس جمع اسناد هر شخص دقیقاً مانده اوست. [date]
 * میلی‌ثانیه epoch است.
 */
@Entity(
    tableName = "ledger_entries",
    indices = [
        Index(value = ["personType", "personId"]),
        Index(value = ["personType", "personName"]),
        Index(value = ["date"]),
    ],
)
data class LedgerEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(defaultValue = "''") val personType: String = "",
    val personId: Long? = null,
    @ColumnInfo(defaultValue = "''") val personName: String = "",
    @ColumnInfo(defaultValue = "''") val kind: String = "",
    @ColumnInfo(defaultValue = "''") val title: String = "",
    @ColumnInfo(defaultValue = "0") val amount: Long = 0,
    @ColumnInfo(defaultValue = "0") val date: Long = 0,
    @ColumnInfo(defaultValue = "''") val note: String = "",
)
