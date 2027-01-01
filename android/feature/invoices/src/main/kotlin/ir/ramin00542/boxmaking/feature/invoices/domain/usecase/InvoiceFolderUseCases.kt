package ir.ramin00542.boxmaking.feature.invoices.domain.usecase

import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.repository.InvoiceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** همه پوشه‌های فاکتور با شمار فاکتور هر پوشه. */
class ObserveInvoiceFoldersUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    operator fun invoke(): Flow<List<InvoiceFolder>> =
        repository.observeInvoiceFolders()
}

/**
 * ساخت پوشه با نام دلخواه؛ null یعنی ساخته شد و متن یعنی خطای
 * روشن فارسی (نام خالی یا تکراری).
 */
class CreateInvoiceFolderUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(name: String): String? =
        repository.createInvoiceFolder(name)
}

/** تغییر نام پوشه؛ قرارداد خطا مثل ساخت پوشه است. */
class RenameInvoiceFolderUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(id: Long, name: String): String? =
        repository.renameInvoiceFolder(id, name)
}

/** حذف پوشه؛ فاکتورهای داخلش می‌مانند و بدون پوشه می‌شوند. */
class DeleteInvoiceFolderUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(id: Long): Boolean =
        repository.deleteInvoiceFolder(id)
}

/**
 * انتقال فاکتور به پوشه یا بیرون آوردن از پوشه با شناسه خالی.
 * false یعنی فاکتور یا پوشه پیدا نشد.
 */
class MoveInvoiceToFolderUseCase @Inject constructor(
    private val repository: InvoiceRepository,
) {
    suspend operator fun invoke(invoiceId: Long, folderId: Long?): Boolean =
        repository.moveInvoiceToFolder(invoiceId, folderId)
}
