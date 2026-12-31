package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * گزینه سفارشی کاربر برای یک فهرست انتخابی، مثل نوع جعبه؛ [listKey]
 * کلید همان فهرست است (مثل `box_type`) و ترکیب فهرست و مقدار یکتاست
 * تا یک گزینه دوبار ذخیره نشود. هیچ گزینه آماده‌ای seed نمی‌شود:
 * فهرست نوع جعبه از اول خالی است و فقط انتخاب‌های خود کاربر می‌آید.
 * تاریخ ساخت میلی‌ثانیه epoch است.
 */
@Entity(
    tableName = "custom_options",
    indices = [
        Index(value = ["listKey", "value"], unique = true),
    ],
)
data class CustomOptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listKey: String,
    val value: String,
    @ColumnInfo(defaultValue = "0") val sortOrder: Int = 0,
    val createdAt: Long = 0,
)
