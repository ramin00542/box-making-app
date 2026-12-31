package ir.ramin00542.boxmaking.feature.templates

import ir.ramin00542.boxmaking.core.database.dao.TemplateWithCustomer
import ir.ramin00542.boxmaking.core.database.entity.CustomerEntity
import ir.ramin00542.boxmaking.core.database.entity.CuttingTemplateEntity
import ir.ramin00542.boxmaking.feature.templates.data.mapper.toDomain
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.normalizeTemplateSearchText
import ir.ramin00542.boxmaking.feature.templates.domain.model.templateMatchesSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateSearchTest {

    private val template = CuttingTemplate(
        id = 1,
        code = "D-1024",
        name = "جعبه درب‌دار یکتا",
        customerName = "فروشگاه نمونه",
        customerLabel = "علی نمونه · برند یکتا",
        boxType = "درب‌دار",
        lengthMm = 200.0,
        widthMm = 12.5,
        heightMm = 80.0,
        storageLocation = "قفسه ۲",
        tags = "شیرینی، کیک",
    )

    @Test
    fun `arabic yeh and kaf match persian text`() {
        // «ي» و «ك» عربی در جستجو باید «ی» و «ک» فارسی را پیدا کنند.
        assertTrue(templateMatchesSearch(template, "يکتا"))
        assertTrue(templateMatchesSearch(template, "جعبه درب دار"))
        assertEquals(
            normalizeTemplateSearchText("یک"),
            normalizeTemplateSearchText("يك"),
        )
    }

    @Test
    fun `persian digits match latin code`() {
        assertTrue(templateMatchesSearch(template, "D-۱۰۲۴"))
        assertTrue(templateMatchesSearch(template, "۱۰۲۴"))
        assertTrue(templateMatchesSearch(template, "d-1024"))
    }

    @Test
    fun `decimal dimension matches persian decimal text`() {
        assertTrue(templateMatchesSearch(template, "۱۲٫۵"))
        assertTrue(templateMatchesSearch(template, "12.50"))
        assertTrue(templateMatchesSearch(template, "۲۰۰×۱۲٫۵"))
        assertTrue(templateMatchesSearch(template, "200x12.5"))
    }

    @Test
    fun `customer mobile and brand are searchable`() {
        assertTrue(
            templateMatchesSearch(
                template,
                "۰۹۱۲",
                customerMobile = "09123456789",
            ),
        )
        assertTrue(templateMatchesSearch(template, "برند یکتا"))
        assertFalse(templateMatchesSearch(template, "قالب دیگری"))
    }

    @Test
    fun `customer label keeps name and brand together`() {
        val row = TemplateWithCustomer(
            template = CuttingTemplateEntity(
                id = 1,
                code = "D-1",
                name = "جعبه نمونه",
                customerId = 2,
                boxType = "درب‌دار",
            ),
            customer = CustomerEntity(
                id = 2,
                name = "علی نمونه",
                brand = "برند یکتا",
            ),
        )
        assertEquals("علی نمونه · برند یکتا", row.toDomain().customerLabel)
    }
}
