package ir.ramin00542.boxmaking.core.designsystem

import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkshopSizesTest {

    @Test
    fun `اندازه سربرگ و جستجو و ناوبری در همه بخش‌ها ثابت است`() {
        assertEquals(88.dp, WorkshopSizes.HeaderHeight)
        assertTrue(WorkshopSizes.SearchHeight > 0.dp)
        assertEquals(68.dp, WorkshopSizes.BottomNavHeight)
        assertEquals(56.dp, WorkshopSizes.SearchHeight)
    }
}
