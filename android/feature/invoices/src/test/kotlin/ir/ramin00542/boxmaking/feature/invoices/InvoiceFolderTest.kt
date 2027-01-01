package ir.ramin00542.boxmaking.feature.invoices

import ir.ramin00542.boxmaking.feature.invoices.domain.model.Invoice
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceFolderSelection
import ir.ramin00542.boxmaking.feature.invoices.domain.model.InvoiceListItem
import ir.ramin00542.boxmaking.feature.invoices.domain.model.countWithoutFolder
import ir.ramin00542.boxmaking.feature.invoices.domain.model.filterByFolderSelection
import ir.ramin00542.boxmaking.feature.invoices.domain.model.invoiceFolderNameError
import ir.ramin00542.boxmaking.feature.invoices.domain.model.normalizeInvoiceFolderName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** منطق خالص پوشه‌بندی فاکتورها: نام، انتخاب نما و شمار بدون پوشه. */
class InvoiceFolderTest {

    private val folders = listOf(
        InvoiceFolder(id = 1, name = "مشتری ۱", invoiceCount = 2),
        InvoiceFolder(id = 2, name = "مشتری ۲", invoiceCount = 1),
    )

    private fun item(id: Long, folderId: Long?) = InvoiceListItem(
        invoice = Invoice(id = id, number = "100$id", folderId = folderId),
        itemCount = 1,
    )

    @Test
    fun folderName_blankIsRejected() {
        assertNotNull(invoiceFolderNameError("", folders))
        assertNotNull(invoiceFolderNameError("   ", folders))
    }

    @Test
    fun folderName_duplicateIsRejectedDespiteSpacesAndCase() {
        assertNotNull(invoiceFolderNameError("مشتری ۱", folders))
        assertNotNull(invoiceFolderNameError("  مشتری   ۱ ", folders))
        val latin = listOf(InvoiceFolder(id = 3, name = "Customer A"))
        assertNotNull(invoiceFolderNameError("customer a", latin))
    }

    @Test
    fun folderName_newNameAndOwnNameOnRenameAreAccepted() {
        assertNull(invoiceFolderNameError("مشتری ۳", folders))
        // تغییر نام به همان نام خودش تکراری نیست.
        assertNull(
            invoiceFolderNameError("مشتری ۱", folders, excludeFolderId = 1),
        )
        // ولی نام پوشه دیگر در تغییر نام هم تکراری است.
        assertNotNull(
            invoiceFolderNameError("مشتری ۲", folders, excludeFolderId = 1),
        )
    }

    @Test
    fun folderName_normalizeCollapsesSpaces() {
        assertEquals("مشتری ۱", normalizeInvoiceFolderName("  مشتری   ۱ "))
    }

    @Test
    fun folderSelection_filtersAllNoFolderAndOneFolder() {
        val items = listOf(
            item(1, folderId = 1),
            item(2, folderId = 1),
            item(3, folderId = 2),
            item(4, folderId = null),
        )
        assertEquals(
            listOf(1L, 2L, 3L, 4L),
            items.filterByFolderSelection(InvoiceFolderSelection.All)
                .map { it.invoice.id },
        )
        assertEquals(
            listOf(1L, 2L),
            items.filterByFolderSelection(
                InvoiceFolderSelection.Folder(1),
            ).map { it.invoice.id },
        )
        assertEquals(
            listOf(4L),
            items.filterByFolderSelection(InvoiceFolderSelection.NoFolder)
                .map { it.invoice.id },
        )
        assertTrue(
            items.filterByFolderSelection(
                InvoiceFolderSelection.Folder(99),
            ).isEmpty(),
        )
    }

    @Test
    fun countWithoutFolder_countsOnlyUnfiledInvoices() {
        val items = listOf(
            item(1, folderId = 1),
            item(2, folderId = null),
            item(3, folderId = null),
        )
        assertEquals(2, items.countWithoutFolder())
        assertEquals(0, emptyList<InvoiceListItem>().countWithoutFolder())
    }
}
