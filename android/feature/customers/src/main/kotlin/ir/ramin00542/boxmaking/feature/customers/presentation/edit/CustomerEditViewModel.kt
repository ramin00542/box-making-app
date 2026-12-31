package ir.ramin00542.boxmaking.feature.customers.presentation.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.ramin00542.boxmaking.feature.customers.domain.model.Customer
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.GetCustomerUseCase
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.SaveCustomerResult
import ir.ramin00542.boxmaking.feature.customers.domain.usecase.SaveCustomerUseCase
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CustomerEditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val customerId: Long = 0,
    val name: String = "",
    val brand: String = "",
    val mobile: String = "",
    val phone: String = "",
    val address: String = "",
    val notes: String = "",
    val fieldErrors: Map<String, String> = emptyMap(),
    val notFound: Boolean = false,
    val isDirty: Boolean = false,
    /** پیش‌نویس ذخیره‌نشده بعد از مرگ پروسه برگردانده شده است. */
    val restoredDraft: Boolean = false,
    /** مشتری‌های مشابه موجود؛ خالی یعنی هشدار تکراری در کار نیست. */
    val duplicateCustomers: List<Customer> = emptyList(),
) {
    val isNew: Boolean get() = customerId == 0L
}

@HiltViewModel
class CustomerEditViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getCustomer: GetCustomerUseCase,
    private val saveCustomer: SaveCustomerUseCase,
) : ViewModel() {

    private val customerId: Long = savedStateHandle.get<Long>(ARG_CUSTOMER_ID) ?: 0L
    private var existing: Customer? = null

    private val restoredSaved: Boolean =
        savedStateHandle.get<Boolean>(KEY_SAVED) ?: false

    private val _uiState = MutableStateFlow(
        CustomerEditUiState(
            customerId = customerId,
            isLoading = customerId != 0L && !restoredSaved,
            isSaved = restoredSaved,
        ),
    )
    private var initialState: CustomerEditUiState? =
        if (customerId == 0L) _uiState.value else null
    val uiState: StateFlow<CustomerEditUiState> = _uiState.asStateFlow()

    init {
        if (restoredSaved) {
            clearDraft()
        } else if (customerId == 0L) {
            val draft = readDraft()
            if (draft != null) {
                _uiState.value = draft.copy(
                    isLoading = false,
                    restoredDraft = true,
                    isDirty = draft.normalized() !=
                        initialState?.normalized(),
                )
            }
        } else {
            viewModelScope.launch {
                val customer = try {
                    getCustomer(customerId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            fieldErrors = mapOf(
                                "form" to
                                    "خواندن مشتری انجام نشد؛ دوباره تلاش کن.",
                            ),
                        )
                    }
                    return@launch
                }
                existing = customer
                val loaded = if (customer == null) {
                    _uiState.value.copy(isLoading = false, notFound = true)
                } else {
                    _uiState.value.copy(
                        isLoading = false,
                        name = customer.name,
                        brand = customer.brand.orEmpty(),
                        mobile = customer.mobile.orEmpty(),
                        phone = customer.phone.orEmpty(),
                        address = customer.address.orEmpty(),
                        notes = customer.notes.orEmpty(),
                    )
                }
                initialState = loaded
                val draft = if (customer == null) null else readDraft()
                _uiState.value = if (draft == null) {
                    loaded
                } else {
                    draft.copy(
                        isLoading = false,
                        restoredDraft = true,
                        isDirty = draft.normalized() != loaded.normalized(),
                    )
                }
            }
        }
    }

    fun update(transform: (CustomerEditUiState) -> CustomerEditUiState) {
        _uiState.update { state ->
            // هر ویرایش هشدار تکراری قبلی را بی‌اعتبار می‌کند؛ ذخیره
            // بعدی دوباره بررسی می‌کند.
            val next = transform(state).copy(
                fieldErrors = emptyMap(),
                duplicateCustomers = emptyList(),
            )
            val initial = initialState
            next.copy(
                isDirty = initial != null &&
                    next.normalized() != initial.normalized(),
            )
        }
        // پیش‌نویس همان لحظه ماندگار می‌شود تا مرگ پروسه فرم
        // نیمه‌کاره را بی‌صدا از بین نبرد.
        if (!_uiState.value.isSaved) persistDraft(_uiState.value)
    }

    /** بستن هشدار تکراری بدون ذخیره؛ کاربر فرم را اصلاح می‌کند. */
    fun dismissDuplicateWarning() {
        _uiState.update { it.copy(duplicateCustomers = emptyList()) }
    }

    /** انصراف از فرم؛ پیش‌نویس ماندگار هم پاک می‌شود. */
    fun onDiscardForm() {
        clearDraft()
    }

    private fun CustomerEditUiState.normalized(): CustomerEditUiState = copy(
        isLoading = false,
        isSaving = false,
        isSaved = false,
        fieldErrors = emptyMap(),
        notFound = false,
        isDirty = false,
        restoredDraft = false,
        duplicateCustomers = emptyList(),
    )

    /**
     * ذخیره مشتری. اگر مشتری مشابهی هست، اول هشدار داده می‌شود و
     * فقط با [allowDuplicate] (تأیید صریح کاربر در گفت‌وگو) ذخیره
     * ادامه پیدا می‌کند؛ داده موجود ادغام یا عوض نمی‌شود.
     */
    fun save(allowDuplicate: Boolean = false) {
        val state = _uiState.value
        if (state.isSaving || state.notFound || state.isLoading) return
        _uiState.update {
            it.copy(
                isSaving = true,
                fieldErrors = emptyMap(),
                duplicateCustomers = emptyList(),
            )
        }
        viewModelScope.launch {
            val customer = Customer(
                id = state.customerId,
                name = state.name,
                brand = state.brand.ifBlank { null },
                mobile = state.mobile.ifBlank { null },
                phone = state.phone.ifBlank { null },
                address = state.address.ifBlank { null },
                notes = state.notes.ifBlank { null },
                isSample = existing?.isSample ?: false,
                createdAt = existing?.createdAt ?: 0,
                updatedAt = existing?.updatedAt ?: 0,
            )
            val result = try {
                saveCustomer(customer, allowDuplicate = allowDuplicate)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SaveCustomerResult.Failure(
                    "ذخیره مشتری انجام نشد؛ دوباره تلاش کن.",
                )
            }
            when (result) {
                is SaveCustomerResult.Success -> {
                    clearDraft()
                    savedStateHandle[KEY_SAVED] = true
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isSaved = true,
                            isDirty = false,
                            restoredDraft = false,
                        )
                    }
                }
                is SaveCustomerResult.Invalid ->
                    _uiState.update {
                        it.copy(isSaving = false, fieldErrors = result.fieldErrors)
                    }
                is SaveCustomerResult.Duplicate ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            duplicateCustomers = result.existing,
                        )
                    }
                is SaveCustomerResult.Failure ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            fieldErrors = mapOf("form" to result.message),
                        )
                    }
            }
        }
    }

    private fun persistDraft(state: CustomerEditUiState) {
        savedStateHandle[KEY_DRAFT_PRESENT] = true
        savedStateHandle[KEY_DRAFT_CUSTOMER_ID] = state.customerId
        savedStateHandle[KEY_DRAFT_NAME] = state.name
        savedStateHandle[KEY_DRAFT_BRAND] = state.brand
        savedStateHandle[KEY_DRAFT_MOBILE] = state.mobile
        savedStateHandle[KEY_DRAFT_PHONE] = state.phone
        savedStateHandle[KEY_DRAFT_ADDRESS] = state.address
        savedStateHandle[KEY_DRAFT_NOTES] = state.notes
    }

    private fun readDraft(): CustomerEditUiState? {
        val present = savedStateHandle.get<Boolean>(KEY_DRAFT_PRESENT) ?: false
        val draftCustomerId =
            savedStateHandle.get<Long>(KEY_DRAFT_CUSTOMER_ID) ?: return null
        if (!present || draftCustomerId != customerId) return null
        fun text(key: String): String =
            savedStateHandle.get<String>(key).orEmpty()
        return CustomerEditUiState(
            customerId = customerId,
            name = text(KEY_DRAFT_NAME),
            brand = text(KEY_DRAFT_BRAND),
            mobile = text(KEY_DRAFT_MOBILE),
            phone = text(KEY_DRAFT_PHONE),
            address = text(KEY_DRAFT_ADDRESS),
            notes = text(KEY_DRAFT_NOTES),
        )
    }

    private fun clearDraft() {
        DRAFT_KEYS.forEach { key -> savedStateHandle.remove<Any>(key) }
    }

    companion object {
        const val ARG_CUSTOMER_ID = "customerId"
        private const val KEY_SAVED = "customerEdit.saved"
        private const val KEY_DRAFT_PRESENT = "customerEdit.draft.present"
        private const val KEY_DRAFT_CUSTOMER_ID =
            "customerEdit.draft.customerId"
        private const val KEY_DRAFT_NAME = "customerEdit.draft.name"
        private const val KEY_DRAFT_BRAND = "customerEdit.draft.brand"
        private const val KEY_DRAFT_MOBILE = "customerEdit.draft.mobile"
        private const val KEY_DRAFT_PHONE = "customerEdit.draft.phone"
        private const val KEY_DRAFT_ADDRESS = "customerEdit.draft.address"
        private const val KEY_DRAFT_NOTES = "customerEdit.draft.notes"
        private val DRAFT_KEYS = listOf(
            KEY_DRAFT_PRESENT,
            KEY_DRAFT_CUSTOMER_ID,
            KEY_DRAFT_NAME,
            KEY_DRAFT_BRAND,
            KEY_DRAFT_MOBILE,
            KEY_DRAFT_PHONE,
            KEY_DRAFT_ADDRESS,
            KEY_DRAFT_NOTES,
        )
    }
}
