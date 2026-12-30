package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * شمارنده ماندگار شماره سندها. مقدار هر کلید «آخرین شماره استفاده‌شده»
 * است؛ با حذف سند شمارنده عقب نمی‌رود تا شماره حذف‌شده دوباره استفاده
 * نشود. کلید شماره فاکتور `invoice_number` است.
 */
@Entity(tableName = "document_counters")
data class DocumentCounterEntity(
    @PrimaryKey val key: String,
    val value: Long,
)
