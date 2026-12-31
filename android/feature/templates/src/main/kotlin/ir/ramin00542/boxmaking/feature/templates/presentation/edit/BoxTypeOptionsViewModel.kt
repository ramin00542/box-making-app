package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.templates.data.repository.AddCustomOptionResult
import ir.ramin00542.boxmaking.feature.templates.data.repository.CustomOptionItem
import ir.ramin00542.boxmaking.feature.templates.data.repository.CustomOptionsRepository
import ir.ramin00542.boxmaking.feature.templates.data.repository.RenameCustomOptionResult
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

/**
 * گزینه‌های «نوع جعبه» ساخته کاربر برای فرم قالب؛ جدا از
 * TemplateEditViewModel نگه داشته می‌شود تا مدیریت لیست (افزودن،
 * ویرایش، حذف) فرم و پیش‌نویس قالب را دست نزند. لیست از اول خالی است
 * و هر گزینه یک بار اضافه و برای همیشه ماندگار می‌شود.
 */
@HiltViewModel
class BoxTypeOptionsViewModel @Inject constructor(
    private val repository: CustomOptionsRepository,
) : ViewModel() {

    /** null یعنی هنوز خوانده نشده؛ فهرست خالی یعنی کاربر گزینه‌ای نساخته. */
    val boxTypeOptions: StateFlow<List<CustomOptionItem>?> =
        repository.observeBoxTypes()
            // خطای خواندن نباید فرم را بخواباند؛ لیست خالی نشان داده
            // می‌شود و افزودن گزینه تکراری هم در Repository مهار شده است.
            .catch { emit(emptyList()) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null,
            )

    suspend fun addBoxType(value: String): AddCustomOptionResult =
        repository.addBoxType(value)

    suspend fun renameBoxType(
        id: Long,
        value: String,
    ): RenameCustomOptionResult = repository.renameBoxType(id, value)

    suspend fun countTemplatesUsingBoxType(value: String): Int =
        repository.countTemplatesUsingBoxType(value)

    suspend fun deleteBoxType(id: Long): Boolean =
        repository.deleteBoxType(id)

    /** گزینه‌های «نوع چاپ» ساخته کاربر؛ null یعنی هنوز خوانده نشده. */
    val printTypeOptions: StateFlow<List<CustomOptionItem>?> =
        repository.observePrintTypes()
            .catch { emit(emptyList()) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null,
            )

    suspend fun addPrintType(value: String): AddCustomOptionResult =
        repository.addPrintType(value)

    suspend fun renamePrintType(
        id: Long,
        value: String,
    ): RenameCustomOptionResult = repository.renamePrintType(id, value)

    suspend fun countTemplatesUsingPrintType(value: String): Int =
        repository.countTemplatesUsingPrintType(value)

    suspend fun deletePrintType(id: Long): Boolean =
        repository.deletePrintType(id)
}
