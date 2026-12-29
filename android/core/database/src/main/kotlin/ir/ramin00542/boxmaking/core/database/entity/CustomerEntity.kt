package ir.ramin00542.boxmaking.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** ردیف مشتری در Room؛ همان فیلدهای مدل نسخه وب. */
@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String? = null,
    val mobile: String? = null,
    val phone: String? = null,
    val address: String? = null,
    val notes: String? = null,
    val isSample: Boolean = false,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
)
