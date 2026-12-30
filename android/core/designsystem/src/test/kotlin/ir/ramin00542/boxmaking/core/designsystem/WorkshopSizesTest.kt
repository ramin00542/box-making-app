package ir.ramin00542.boxmaking.core.designsystem

import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkshopSizesTest {

    @Test
    fun `اندازه سربرگ و جستجو و ناوبری در همه بخش‌ها ثابت است`() {
        assertEquals(56.dp, WorkshopSizes.HeaderHeight)
        assertTrue(WorkshopSizes.SearchHeight > 0.dp)
        assertEquals(58.dp, WorkshopSizes.BottomNavHeight)
        assertEquals(50.dp, WorkshopSizes.SearchHeight)
        assertEquals(76.dp, WorkshopSizes.ListBottomPadding)
        assertEquals(48.dp, WorkshopSizes.HeaderActionHeight)
    }
}
