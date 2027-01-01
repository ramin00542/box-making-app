package ir.ramin00542.boxmaking.feature.templates.presentation.edit

import androidx.lifecycle.SavedStateHandle
import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.common.CurrencyUnit
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.feature.templates.domain.model.BOX_TYPES
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

/** پیش‌نویس فرم قالب در SavedStateHandle؛ برای برگشت فرم بعد از مرگ پروسه. */
internal class TemplateEditDraftStore(
    private val savedStateHandle: SavedStateHandle,
    private val templateId: Long,
    private val settingsRepository: SettingsRepository,
) {

    /** نوشتن پیش‌نویس فرم در SavedStateHandle برای مرگ پروسه. */
    fun persistDraft(state: TemplateEditUiState) {
        savedStateHandle[KEY_DRAFT_PRESENT] = true
        savedStateHandle[KEY_DRAFT_TEMPLATE_ID] = state.templateId
        savedStateHandle[KEY_DRAFT_CODE] = state.code
        savedStateHandle[KEY_DRAFT_NAME] = state.name
        savedStateHandle[KEY_DRAFT_CUSTOMER_NAME] = state.customerName
        if (state.customerId == null) {
            savedStateHandle.remove<Long>(KEY_DRAFT_CUSTOMER_ID)
        } else {
            savedStateHandle[KEY_DRAFT_CUSTOMER_ID] = state.customerId
        }
        savedStateHandle[KEY_DRAFT_BOX_TYPE] = state.boxType
        savedStateHandle[KEY_DRAFT_CUSTOM_BOX_TYPE] = state.customBoxType
        if (state.bladeType == null) {
            savedStateHandle.remove<String>(KEY_DRAFT_BLADE_TYPE)
        } else {
            savedStateHandle[KEY_DRAFT_BLADE_TYPE] = state.bladeType.name
        }
        savedStateHandle[KEY_DRAFT_CURRENCY] = state.currencyUnit.name
        savedStateHandle[KEY_DRAFT_STATUS] = state.status.name
        savedStateHandle[KEY_DRAFT_LENGTH] = state.lengthMm
        savedStateHandle[KEY_DRAFT_WIDTH] = state.widthMm
        savedStateHandle[KEY_DRAFT_HEIGHT] = state.heightMm
        savedStateHandle[KEY_DRAFT_SHEET_WIDTH] = state.sheetWidthMm
        savedStateHandle[KEY_DRAFT_SHEET_HEIGHT] = state.sheetHeightMm
        savedStateHandle[KEY_DRAFT_PER_SHEET] = state.perSheet
        savedStateHandle[KEY_DRAFT_MATERIAL] = state.material
        savedStateHandle[KEY_DRAFT_PRINT_TYPE] = state.printType
        savedStateHandle[KEY_DRAFT_GLOSS_LENGTH] = state.glossLengthMm
        savedStateHandle[KEY_DRAFT_GLOSS_WIDTH] = state.glossWidthMm
        savedStateHandle[KEY_DRAFT_PER_GLOSS] = state.perGloss
        if (state.hasCellophane == null) {
            savedStateHandle.remove<Boolean>(KEY_DRAFT_HAS_CELLOPHANE)
        } else {
            savedStateHandle[KEY_DRAFT_HAS_CELLOPHANE] = state.hasCellophane
        }
        savedStateHandle[KEY_DRAFT_CELLOPHANE_LENGTH] =
            state.cellophaneLengthMm
        savedStateHandle[KEY_DRAFT_CELLOPHANE_WIDTH] =
            state.cellophaneWidthMm
        savedStateHandle[KEY_DRAFT_STORAGE] = state.storageLocation
        savedStateHandle[KEY_DRAFT_MAKER] = state.maker
        if (state.madeAt == null) {
            savedStateHandle.remove<Long>(KEY_DRAFT_MADE_AT)
        } else {
            savedStateHandle[KEY_DRAFT_MADE_AT] = state.madeAt
        }
        savedStateHandle[KEY_DRAFT_MADE_COST] = state.madeCost
        savedStateHandle[KEY_DRAFT_USAGE_COUNT] = state.usageCount
        if (state.lastUsedAt == null) {
            savedStateHandle.remove<Long>(KEY_DRAFT_LAST_USED_AT)
        } else {
            savedStateHandle[KEY_DRAFT_LAST_USED_AT] = state.lastUsedAt
        }
        savedStateHandle[KEY_DRAFT_NOTES] = state.notes
        savedStateHandle[KEY_DRAFT_TAGS] = state.tags
        if (state.photoPath == null) {
            savedStateHandle.remove<String>(KEY_DRAFT_PHOTO_PATH)
        } else {
            savedStateHandle[KEY_DRAFT_PHOTO_PATH] = state.photoPath
        }
    }

    /** خواندن پیش‌نویس همین قالب؛ پیش‌نویس قالب دیگر خوانده نمی‌شود. */
    fun readDraft(): TemplateEditUiState? {
        val present = savedStateHandle.get<Boolean>(KEY_DRAFT_PRESENT) ?: false
        val draftTemplateId =
            savedStateHandle.get<Long>(KEY_DRAFT_TEMPLATE_ID) ?: return null
        if (!present || draftTemplateId != templateId) return null
        fun text(key: String): String =
            savedStateHandle.get<String>(key).orEmpty()
        return TemplateEditUiState(
            templateId = templateId,
            code = text(KEY_DRAFT_CODE),
            name = text(KEY_DRAFT_NAME),
            customerName = text(KEY_DRAFT_CUSTOMER_NAME),
            customerId = savedStateHandle.get<Long>(KEY_DRAFT_CUSTOMER_ID),
            boxType = text(KEY_DRAFT_BOX_TYPE).ifBlank { BOX_TYPES.first() },
            customBoxType = text(KEY_DRAFT_CUSTOM_BOX_TYPE),
            bladeType = savedStateHandle.get<String>(KEY_DRAFT_BLADE_TYPE)
                ?.let { name ->
                    BladeType.entries.firstOrNull { it.name == name }
                },
            currencyUnit = savedStateHandle.get<String>(KEY_DRAFT_CURRENCY)
                ?.let { name ->
                    CurrencyUnit.entries.firstOrNull { it.name == name }
                } ?: settingsRepository.settings.value.currencyUnit,
            status = savedStateHandle.get<String>(KEY_DRAFT_STATUS)
                ?.let { name ->
                    TemplateStatus.entries.firstOrNull { it.name == name }
                } ?: TemplateStatus.ACTIVE,
            lengthMm = text(KEY_DRAFT_LENGTH),
            widthMm = text(KEY_DRAFT_WIDTH),
            heightMm = text(KEY_DRAFT_HEIGHT),
            sheetWidthMm = text(KEY_DRAFT_SHEET_WIDTH),
            sheetHeightMm = text(KEY_DRAFT_SHEET_HEIGHT),
            perSheet = text(KEY_DRAFT_PER_SHEET),
            material = text(KEY_DRAFT_MATERIAL),
            printType = text(KEY_DRAFT_PRINT_TYPE),
            glossLengthMm = text(KEY_DRAFT_GLOSS_LENGTH),
            glossWidthMm = text(KEY_DRAFT_GLOSS_WIDTH),
            perGloss = text(KEY_DRAFT_PER_GLOSS),
            hasCellophane =
                savedStateHandle.get<Boolean>(KEY_DRAFT_HAS_CELLOPHANE),
            cellophaneLengthMm = text(KEY_DRAFT_CELLOPHANE_LENGTH),
            cellophaneWidthMm = text(KEY_DRAFT_CELLOPHANE_WIDTH),
            storageLocation = text(KEY_DRAFT_STORAGE),
            maker = text(KEY_DRAFT_MAKER),
            madeAt = savedStateHandle.get<Long>(KEY_DRAFT_MADE_AT),
            madeCost = text(KEY_DRAFT_MADE_COST),
            usageCount = text(KEY_DRAFT_USAGE_COUNT).ifBlank { "0" },
            lastUsedAt = savedStateHandle.get<Long>(KEY_DRAFT_LAST_USED_AT),
            notes = text(KEY_DRAFT_NOTES),
            tags = text(KEY_DRAFT_TAGS),
            photoPath = savedStateHandle.get<String>(KEY_DRAFT_PHOTO_PATH),
        )
    }

    fun clearDraft() {
        DRAFT_KEYS.forEach { key -> savedStateHandle.remove<Any>(key) }
    }

    companion object {
        private const val KEY_DRAFT_PRESENT = "templateEdit.draft.present"
        private const val KEY_DRAFT_TEMPLATE_ID = "templateEdit.draft.templateId"
        private const val KEY_DRAFT_CODE = "templateEdit.draft.code"
        private const val KEY_DRAFT_NAME = "templateEdit.draft.name"
        private const val KEY_DRAFT_CUSTOMER_NAME =
            "templateEdit.draft.customerName"
        private const val KEY_DRAFT_CUSTOMER_ID =
            "templateEdit.draft.customerId"
        private const val KEY_DRAFT_BOX_TYPE = "templateEdit.draft.boxType"
        private const val KEY_DRAFT_CUSTOM_BOX_TYPE =
            "templateEdit.draft.customBoxType"
        private const val KEY_DRAFT_BLADE_TYPE = "templateEdit.draft.bladeType"
        private const val KEY_DRAFT_CURRENCY = "templateEdit.draft.currency"
        private const val KEY_DRAFT_STATUS = "templateEdit.draft.status"
        private const val KEY_DRAFT_LENGTH = "templateEdit.draft.lengthMm"
        private const val KEY_DRAFT_WIDTH = "templateEdit.draft.widthMm"
        private const val KEY_DRAFT_HEIGHT = "templateEdit.draft.heightMm"
        private const val KEY_DRAFT_SHEET_WIDTH =
            "templateEdit.draft.sheetWidthMm"
        private const val KEY_DRAFT_SHEET_HEIGHT =
            "templateEdit.draft.sheetHeightMm"
        private const val KEY_DRAFT_PER_SHEET = "templateEdit.draft.perSheet"
        private const val KEY_DRAFT_MATERIAL = "templateEdit.draft.material"
        private const val KEY_DRAFT_PRINT_TYPE =
            "templateEdit.draft.printType"
        private const val KEY_DRAFT_GLOSS_LENGTH =
            "templateEdit.draft.glossLengthMm"
        private const val KEY_DRAFT_GLOSS_WIDTH =
            "templateEdit.draft.glossWidthMm"
        private const val KEY_DRAFT_PER_GLOSS = "templateEdit.draft.perGloss"
        private const val KEY_DRAFT_HAS_CELLOPHANE =
            "templateEdit.draft.hasCellophane"
        private const val KEY_DRAFT_CELLOPHANE_LENGTH =
            "templateEdit.draft.cellophaneLengthMm"
        private const val KEY_DRAFT_CELLOPHANE_WIDTH =
            "templateEdit.draft.cellophaneWidthMm"
        private const val KEY_DRAFT_STORAGE =
            "templateEdit.draft.storageLocation"
        private const val KEY_DRAFT_MAKER = "templateEdit.draft.maker"
        private const val KEY_DRAFT_MADE_AT = "templateEdit.draft.madeAt"
        private const val KEY_DRAFT_MADE_COST = "templateEdit.draft.madeCost"
        private const val KEY_DRAFT_USAGE_COUNT =
            "templateEdit.draft.usageCount"
        private const val KEY_DRAFT_LAST_USED_AT =
            "templateEdit.draft.lastUsedAt"
        private const val KEY_DRAFT_NOTES = "templateEdit.draft.notes"
        private const val KEY_DRAFT_TAGS = "templateEdit.draft.tags"
        private const val KEY_DRAFT_PHOTO_PATH = "templateEdit.draft.photoPath"
        private val DRAFT_KEYS = listOf(
            KEY_DRAFT_PRESENT,
            KEY_DRAFT_TEMPLATE_ID,
            KEY_DRAFT_CODE,
            KEY_DRAFT_NAME,
            KEY_DRAFT_CUSTOMER_NAME,
            KEY_DRAFT_CUSTOMER_ID,
            KEY_DRAFT_BOX_TYPE,
            KEY_DRAFT_CUSTOM_BOX_TYPE,
            KEY_DRAFT_BLADE_TYPE,
            KEY_DRAFT_CURRENCY,
            KEY_DRAFT_STATUS,
            KEY_DRAFT_LENGTH,
            KEY_DRAFT_WIDTH,
            KEY_DRAFT_HEIGHT,
            KEY_DRAFT_SHEET_WIDTH,
            KEY_DRAFT_SHEET_HEIGHT,
            KEY_DRAFT_PER_SHEET,
            KEY_DRAFT_MATERIAL,
            KEY_DRAFT_PRINT_TYPE,
            KEY_DRAFT_GLOSS_LENGTH,
            KEY_DRAFT_GLOSS_WIDTH,
            KEY_DRAFT_PER_GLOSS,
            KEY_DRAFT_HAS_CELLOPHANE,
            KEY_DRAFT_CELLOPHANE_LENGTH,
            KEY_DRAFT_CELLOPHANE_WIDTH,
            KEY_DRAFT_STORAGE,
            KEY_DRAFT_MAKER,
            KEY_DRAFT_MADE_AT,
            KEY_DRAFT_MADE_COST,
            KEY_DRAFT_USAGE_COUNT,
            KEY_DRAFT_LAST_USED_AT,
            KEY_DRAFT_NOTES,
            KEY_DRAFT_TAGS,
            KEY_DRAFT_PHOTO_PATH,
        )
    }
}
