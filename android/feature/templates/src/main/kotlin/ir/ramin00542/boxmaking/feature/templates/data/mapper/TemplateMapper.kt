package ir.ramin00542.boxmaking.feature.templates.data.mapper

import ir.ramin00542.boxmaking.core.common.BladeType
import ir.ramin00542.boxmaking.core.database.dao.TemplateWithCustomer
import ir.ramin00542.boxmaking.core.database.entity.CuttingTemplateEntity
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

/** تبدیل بین مدل دامنه و ردیف Room؛ لایه‌های دیگر موجودیت دیتابیس را نمی‌بینند. */
fun CuttingTemplateEntity.toDomain(): CuttingTemplate = CuttingTemplate(
    id = id,
    code = code,
    name = name,
    customerName = customerName,
    customerId = customerId,
    boxType = boxType,
    bladeType = BladeType.fromValue(bladeType),
    status = TemplateStatus.fromValue(status),
    lengthMm = lengthMm,
    widthMm = widthMm,
    heightMm = heightMm,
    sheetWidthMm = sheetWidthMm,
    sheetHeightMm = sheetHeightMm,
    perSheet = perSheet,
    material = material,
    thicknessMm = thicknessMm,
    printCoating = printCoating,
    glossLengthMm = glossLengthMm,
    glossWidthMm = glossWidthMm,
    perGloss = perGloss,
    hasCellophane = hasCellophane,
    cellophaneLengthMm = cellophaneLengthMm,
    cellophaneWidthMm = cellophaneWidthMm,
    printType = printType,
    storageLocation = storageLocation,
    madeAt = madeAt,
    maker = maker,
    madeCost = madeCost,
    usageCount = usageCount,
    lastUsedAt = lastUsedAt,
    notes = notes,
    tags = tags,
    photoPath = photoPath,
    isStarred = isStarred,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun CuttingTemplate.toEntity(): CuttingTemplateEntity = CuttingTemplateEntity(
    id = id,
    code = code,
    name = name,
    customerName = customerName,
    customerId = customerId,
    boxType = boxType,
    bladeType = bladeType?.value,
    status = status.value,
    lengthMm = lengthMm,
    widthMm = widthMm,
    heightMm = heightMm,
    sheetWidthMm = sheetWidthMm,
    sheetHeightMm = sheetHeightMm,
    perSheet = perSheet,
    material = material,
    thicknessMm = thicknessMm,
    printCoating = printCoating,
    glossLengthMm = glossLengthMm,
    glossWidthMm = glossWidthMm,
    perGloss = perGloss,
    hasCellophane = hasCellophane,
    cellophaneLengthMm = cellophaneLengthMm,
    cellophaneWidthMm = cellophaneWidthMm,
    printType = printType,
    storageLocation = storageLocation,
    madeAt = madeAt,
    maker = maker,
    madeCost = madeCost,
    usageCount = usageCount,
    lastUsedAt = lastUsedAt,
    notes = notes,
    tags = tags,
    createdAt = createdAt,
    updatedAt = updatedAt,
    photoPath = photoPath,
    isStarred = isStarred,
)

/**
 * قالب با برچسب مشتری ثبت‌شده برای کارت فهرست و جزئیات: نام و برند
 * با هم می‌آیند تا مشتری دارای برند فقط با برندش شناخته نشود.
 */
fun TemplateWithCustomer.toDomain(): CuttingTemplate =
    template.toDomain().copy(
        customerLabel = customer?.let {
            listOfNotNull(
                it.name.takeIf { name -> name.isNotBlank() },
                it.brand?.takeIf { brand -> brand.isNotBlank() },
            ).joinToString(" · ").ifBlank { null }
        },
    )
