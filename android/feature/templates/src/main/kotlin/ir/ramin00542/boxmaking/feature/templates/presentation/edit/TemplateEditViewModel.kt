package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.core.common.parseOptionalMeasureDouble
import ir.ramin00542.boxmaking.core.common.parseOptionalInt
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.toMoneyInputText
import ir.ramin00542.boxmaking.core.designsystem.component.deleteWorkshopPhotoFile
import ir.ramin00542.boxmaking.feature.templates.domain.model.BOX_TYPES
import ir.ramin00542.boxmaking.feature.templates.domain.model.CustomerOption
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.GetTemplateUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.ObserveCustomerOptionsUseCase
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SaveTemplateResult
import ir.ramin00542.boxmaking.feature.templates.domain.usecase.SaveTemplateUseCase
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** وضعیت فرم قالب؛ همه ورودی‌ها متن‌اند تا رقم فارسی و خالی‌ماندن فیلدها ساده باشد. */
data class TemplateEditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val templateId: Long = 0,
    val code: String = "",
    val name: String = "",
    val customerName: String = "",
    val customerId: Long? = null,
    val boxType: String = BOX_TYPES.first(),
    /** متن نوع سفارشی وقتی گزینه «سایر» انتخاب شده است. */
    val customBoxType: String = "",
    val bladeType: BladeType? = null,
    val currencyUnit: CurrencyUnit = CurrencyUnit.TOMAN,
    val status: TemplateStatus = TemplateStatus.ACTIVE,
    val lengthMm: String = "",
    val widthMm: String = "",
    val heightMm: String = "",
    val sheetWidthMm: String = "",
    val sheetHeightMm: String = "",
    val perSheet: String = "",
    val material: String = "",
    /** نوع چاپ از لیست سفارشی کاربر؛ خالی یعنی ثبت نشده. */
    val printType: String = "",
    val glossLengthMm: String = "",
    val glossWidthMm: String = "",
    val perGloss: String = "",
    /** سلفون دارد یا نه؛ null یعنی هنوز انتخاب نشده. */
    val hasCellophane: Boolean? = null,
    val cellophaneLengthMm: String = "",
    val cellophaneWidthMm: String = "",
    val storageLocation: String = "",
    val maker: String = "",
    /** تاریخ ساخت قالب (میلی‌ثانیه epoch)؛ در فرم قابل تنظیم است. */
    val madeAt: Long? = null,
    val madeCost: String = "",
    val usageCount: String = "0",
    /** آخرین استفاده از قالب؛ در فرم قابل تنظیم است. */
    val lastUsedAt: Long? = null,
    val notes: String = "",
    val tags: String = "",
    /** مسیر عکس یا نقشه قالب؛ null یعنی عکس ندارد. */
    val photoPath: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
    /** پیش‌نویس ذخیره‌نشده بعد از مرگ پروسه برگردانده شده است. */
    val restoredDraft: Boolean = false,
) {
    val isNew: Boolean get() = templateId == 0L
}
