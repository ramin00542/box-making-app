package ir.ramin00542.boxmaking.feature.finance.presentation.workshop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.common.parseMoneyInput
import ir.ramin00542.boxmaking.core.common.toMoneyText
import ir.ramin00542.boxmaking.core.common.toPersianDigits
import ir.ramin00542.boxmaking.core.designsystem.component.DetailRow
import ir.ramin00542.boxmaking.core.designsystem.component.GhostPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.PrimaryPillButton
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopCard
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopTextField
import ir.ramin00542.boxmaking.core.designsystem.theme.LocalCurrencyUnit
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopColors
import ir.ramin00542.boxmaking.feature.finance.domain.model.PurchaseItem

private fun String.toLongOrZero(): Long =
    filter { it.isDigit() }.toLongOrNull() ?: 0

@Composable
internal fun SuppliersSection(
    uiState: WorkshopUiState,
    viewModel: WorkshopViewModel,
) {
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var business by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var paySupplierId by remember { mutableStateOf<Long?>(null) }
    var payAmount by remember { mutableStateOf("") }
    val unit = LocalCurrencyUnit.current
    if (uiState.suppliers.isEmpty()) {
        EmptyWorkshopText("هنوز تأمین‌کننده‌ای ثبت نشده است.")
    }
    uiState.suppliers.forEach { supplier ->
        SupplierCard(
            name = supplier.name,
            subtitle = listOf(
                supplier.businessName,
                supplier.mobile,
                supplier.address,
            ).filter { it.isNotBlank() }.joinToString(" • "),
            balanceToman = supplier.balanceToman,
            onPay = { paySupplierId = supplier.id },
        )
        if (paySupplierId == supplier.id) {
            WorkshopTextField(
                label = "مبلغ پرداختی به ${supplier.name}",
                value = payAmount,
                onValueChange = { payAmount = it },
                keyboardType = KeyboardType.Number,
                isMoney = true,
            )
            PrimaryPillButton(
                text = "ثبت پرداختی",
                onClick = {
                    val amount = parseMoneyInput(payAmount, unit) ?: 0
                    if (amount > 0) {
                        viewModel.recordSupplierPayment(supplier.id, amount)
                        payAmount = ""
                        paySupplierId = null
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
    WorkshopFormSection("تأمین‌کننده تازه") {
        WorkshopTextField("نام تأمین‌کننده", name, { name = it })
        WorkshopTextField(
            "موبایل",
            mobile,
            { mobile = it },
            keyboardType = KeyboardType.Phone,
        )
        WorkshopTextField("نام کسب‌وکار", business, { business = it })
        WorkshopTextField("نشانی", address, { address = it })
        PrimaryPillButton(
            text = "ثبت تأمین‌کننده",
            onClick = {
                if (name.isNotBlank()) {
                    viewModel.addSupplier(name, mobile, business, address)
                    name = ""; mobile = ""; business = ""; address = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun MaterialsSection(
    uiState: WorkshopUiState,
    viewModel: WorkshopViewModel,
) {
    var query by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var unitName by remember { mutableStateOf("ورق") }
    var stock by remember { mutableStateOf("") }
    var purchasePrice by remember { mutableStateOf("") }
    var salePrice by remember { mutableStateOf("") }
    var threshold by remember { mutableStateOf("") }
    val unit = LocalCurrencyUnit.current
    WorkshopTextField(
        label = "استعلام سریع قیمت و موجودی",
        value = query,
        onValueChange = { query = it },
        placeholder = "نام ماده، مثل مقوا یا سلفون",
    )
    val shown = uiState.materials.filter {
        query.isBlank() || it.name.contains(query.trim())
    }
    if (shown.isEmpty()) {
        EmptyWorkshopText("ماده‌ای با این نام در موجودی نیست.")
    }
    shown.forEach { material ->
        WorkshopCard {
            Text(
                text = material.name +
                    if (material.isLowStock) " • هشدار کمبود" else "",
                style = MaterialTheme.typography.titleMedium,
                color = if (material.isLowStock) {
                    WorkshopColors.Danger
                } else {
                    WorkshopColors.Ink
                },
                fontWeight = FontWeight.ExtraBold,
            )
            DetailRow(
                label = "موجودی",
                value = "${material.stockQuantity.toString().toPersianDigits()} " +
                    material.unit,
                showDivider = false,
            )
            DetailRow(
                label = "قیمت خرید",
                value = material.purchasePriceToman.toMoneyText(unit),
                amountToman = material.purchasePriceToman,
            )
            DetailRow(
                label = "قیمت فروش",
                value = material.salePriceToman.toMoneyText(unit),
                amountToman = material.salePriceToman,
            )
            DetailRow(
                label = "ارزش خرید این ماده",
                value = material.stockValueToman.toMoneyText(unit),
                amountToman = material.stockValueToman,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                GhostPillButton(
                    text = "مصرف یک واحد",
                    onClick = { viewModel.adjustStock(material.id, -1) },
                    modifier = Modifier.weight(1f),
                )
                GhostPillButton(
                    text = "افزودن یک واحد",
                    onClick = { viewModel.adjustStock(material.id, 1) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
    WorkshopFormSection("ماده تازه") {
        WorkshopTextField("نام کالا یا ماده", name, { name = it })
        WorkshopTextField("واحد", unitName, { unitName = it })
        WorkshopTextField(
            "موجودی اول",
            stock,
            { stock = it },
            keyboardType = KeyboardType.Number,
        )
        WorkshopTextField(
            "قیمت خرید",
            purchasePrice,
            { purchasePrice = it },
            keyboardType = KeyboardType.Number,
            isMoney = true,
        )
        WorkshopTextField(
            "قیمت فروش",
            salePrice,
            { salePrice = it },
            keyboardType = KeyboardType.Number,
            isMoney = true,
        )
        WorkshopTextField(
            "هشدار کمبود زیر این موجودی",
            threshold,
            { threshold = it },
            keyboardType = KeyboardType.Number,
        )
        PrimaryPillButton(
            text = "ثبت ماده",
            onClick = {
                if (name.isNotBlank()) {
                    viewModel.addMaterial(
                        name = name,
                        unit = unitName.ifBlank { "عدد" },
                        stockQuantity = stock.toLongOrZero(),
                        purchasePriceToman =
                            parseMoneyInput(purchasePrice, unit) ?: 0,
                        salePriceToman =
                            parseMoneyInput(salePrice, unit) ?: 0,
                        lowStockThreshold = threshold.toLongOrZero(),
                    )
                    name = ""; stock = ""; purchasePrice = ""
                    salePrice = ""; threshold = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun PurchasesSection(
    uiState: WorkshopUiState,
    viewModel: WorkshopViewModel,
) {
    val unit = LocalCurrencyUnit.current
    var supplierIndex by remember { mutableStateOf(0) }
    var materialIndex by remember { mutableStateOf(-1) }
    var number by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var unitPrice by remember { mutableStateOf("") }
    var paid by remember { mutableStateOf("") }
    if (uiState.purchases.isEmpty()) {
        EmptyWorkshopText("هنوز فاکتور خریدی ثبت نشده است.")
    }
    uiState.purchases.forEach { purchase ->
        WorkshopCard {
            Text(
                text = "خرید ${purchase.number} از ${purchase.supplierName}",
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
            purchase.items.forEach { item ->
                DetailRow(
                    label = item.description,
                    value = "${item.quantity.toString().toPersianDigits()} × " +
                        item.unitPriceToman.toMoneyText(unit) +
                        " = " + item.lineTotalToman.toMoneyText(unit),
                    amountToman = item.lineTotalToman,
                    showDivider = false,
                )
            }
            DetailRow(
                label = "جمع فاکتور خرید",
                value = purchase.totalToman.toMoneyText(unit),
                amountToman = purchase.totalToman,
            )
            DetailRow(
                label = "مانده بدهی این خرید",
                value = purchase.remainingToman.toMoneyText(unit),
                amountToman = purchase.remainingToman,
            )
        }
    }
    WorkshopFormSection("فاکتور خرید تازه") {
        if (uiState.suppliers.isEmpty()) {
            EmptyWorkshopText("اول در بخش تأمین‌کننده، تأمین‌کننده ثبت کن.")
        } else {
            GhostPillButton(
                text = "تأمین‌کننده: " +
                    uiState.suppliers[supplierIndex.coerceIn(
                        0,
                        uiState.suppliers.lastIndex,
                    )].name + " (برای تغییر بزن)",
                onClick = {
                    supplierIndex =
                        (supplierIndex + 1) % uiState.suppliers.size
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (uiState.materials.isNotEmpty()) {
            GhostPillButton(
                text = "ماده انبار: " + if (materialIndex < 0) {
                    "بدون اتصال به موجودی"
                } else {
                    uiState.materials[materialIndex].name
                } + " (برای تغییر بزن)",
                onClick = {
                    materialIndex =
                        if (materialIndex + 1 >= uiState.materials.size) {
                            -1
                        } else {
                            materialIndex + 1
                        }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        WorkshopTextField("شماره فاکتور خرید", number, { number = it })
        WorkshopTextField("شرح ردیف", description, { description = it })
        WorkshopTextField(
            "تعداد",
            quantity,
            { quantity = it },
            keyboardType = KeyboardType.Number,
        )
        WorkshopTextField(
            "قیمت واحد خرید",
            unitPrice,
            { unitPrice = it },
            keyboardType = KeyboardType.Number,
            isMoney = true,
        )
        WorkshopTextField(
            "پرداخت‌شده هنگام خرید",
            paid,
            { paid = it },
            keyboardType = KeyboardType.Number,
            isMoney = true,
        )
        PrimaryPillButton(
            text = "ثبت فاکتور خرید و افزودن به موجودی",
            onClick = {
                val qty = quantity.toLongOrZero()
                val price = parseMoneyInput(unitPrice, unit) ?: 0
                if (qty > 0 && price > 0 && uiState.suppliers.isNotEmpty()) {
                    val material = uiState.materials.getOrNull(materialIndex)
                    viewModel.addPurchase(
                        supplierId = uiState.suppliers[
                            supplierIndex.coerceIn(
                                0,
                                uiState.suppliers.lastIndex,
                            ),
                        ].id,
                        number = number,
                        date = System.currentTimeMillis(),
                        paidAmountToman = parseMoneyInput(paid, unit) ?: 0,
                        items = listOf(
                            PurchaseItem(
                                materialId = material?.id,
                                description = description.ifBlank {
                                    material?.name ?: "خرید"
                                },
                                quantity = qty,
                                unitPriceToman = price,
                            ),
                        ),
                    )
                    number = ""; description = ""; quantity = ""
                    unitPrice = ""; paid = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun ReturnsSection(
    uiState: WorkshopUiState,
    viewModel: WorkshopViewModel,
) {
    val unit = LocalCurrencyUnit.current
    var invoiceNumber by remember { mutableStateOf("") }
    var customer by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var materialIndex by remember { mutableStateOf(-1) }
    var restock by remember { mutableStateOf("") }
    if (uiState.returns.isEmpty()) {
        EmptyWorkshopText("هنوز برگشت از فروشی ثبت نشده است.")
    }
    uiState.returns.forEach { salesReturn ->
        WorkshopCard {
            Text(
                text = "برگشت از فاکتور ${salesReturn.invoiceNumber}",
                style = MaterialTheme.typography.titleMedium,
                color = WorkshopColors.Ink,
                fontWeight = FontWeight.ExtraBold,
            )
            DetailRow(
                label = "مشتری",
                value = salesReturn.customerName.ifBlank { "ثبت نشده" },
                showDivider = false,
            )
            DetailRow(
                label = "مبلغ برگشت",
                value = salesReturn.amountToman.toMoneyText(unit),
                amountToman = salesReturn.amountToman,
            )
            if (salesReturn.reason.isNotBlank()) {
                DetailRow(label = "دلیل", value = salesReturn.reason)
            }
        }
    }
    WorkshopFormSection("برگشت از فروش تازه") {
        WorkshopTextField(
            "شماره فاکتور صادرشده",
            invoiceNumber,
            { invoiceNumber = it },
        )
        WorkshopTextField("نام مشتری", customer, { customer = it })
        WorkshopTextField(
            "مبلغ برگشت",
            amount,
            { amount = it },
            keyboardType = KeyboardType.Number,
            isMoney = true,
        )
        WorkshopTextField("دلیل برگشت", reason, { reason = it })
        if (uiState.materials.isNotEmpty()) {
            GhostPillButton(
                text = "برگشت به انبار: " + if (materialIndex < 0) {
                    "بدون برگشت به موجودی"
                } else {
                    uiState.materials[materialIndex].name
                } + " (برای تغییر بزن)",
                onClick = {
                    materialIndex =
                        if (materialIndex + 1 >= uiState.materials.size) {
                            -1
                        } else {
                            materialIndex + 1
                        }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            if (materialIndex >= 0) {
                WorkshopTextField(
                    "تعداد برگشتی به موجودی",
                    restock,
                    { restock = it },
                    keyboardType = KeyboardType.Number,
                )
            }
        }
        PrimaryPillButton(
            text = "ثبت برگشت از فروش",
            onClick = {
                val value = parseMoneyInput(amount, unit) ?: 0
                if (value > 0 && invoiceNumber.isNotBlank()) {
                    viewModel.addSalesReturn(
                        invoiceId = null,
                        invoiceNumber = invoiceNumber,
                        customerName = customer,
                        amountToman = value,
                        reason = reason,
                        materialId =
                            uiState.materials.getOrNull(materialIndex)?.id,
                        restockQuantity = restock.toLongOrZero(),
                    )
                    invoiceNumber = ""; customer = ""; amount = ""
                    reason = ""; restock = ""
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = "مبلغ برگشت از فروش و سود دوره در حساب کارگاه کم " +
                "می‌شود و اگر ماده انتخاب شود موجودی برمی‌گردد.",
            style = MaterialTheme.typography.bodySmall,
            color = WorkshopColors.Muted,
        )
    }
}
