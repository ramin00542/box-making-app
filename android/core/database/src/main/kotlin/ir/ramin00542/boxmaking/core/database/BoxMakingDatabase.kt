package ir.ramin00542.boxmaking.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import ir.ramin00542.boxmaking.core.database.dao.CuttingTemplateDao
import ir.ramin00542.boxmaking.core.database.entity.CuttingTemplateEntity

/**
 * دیتابیس محلی برنامه. هر ماژول تازه (مشتری، فاکتور و…) موجودیت خودش را
 * اینجا اضافه می‌کند و نسخه دیتابیس با مهاجرت مشخص بالا می‌رود؛ داده کاربر
 * روی گوشی است و حذف مخرب (fallbackToDestructiveMigration) ممنوع است.
 */
@Database(
    entities = [CuttingTemplateEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class BoxMakingDatabase : RoomDatabase() {
    abstract fun cuttingTemplateDao(): CuttingTemplateDao

    companion object {
        const val NAME = "box-making.db"
    }
}
