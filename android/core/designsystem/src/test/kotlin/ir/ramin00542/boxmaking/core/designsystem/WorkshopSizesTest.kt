package ir.ramin00542.boxmaking.core.designsystem

import androidx.compose.ui.unit.dp
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSpacing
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
        // بازطراحی نمونه مرجع: ناوبری شناور پایین‌تر می‌نشیند و
        // پدینگ پایین فهرست برای دکمه + بیشتر شد.
        assertEquals(88.dp, WorkshopSizes.ListBottomPadding)
        assertEquals(48.dp, WorkshopSizes.HeaderActionHeight)
    }

    @Test
    fun `توکن‌های بازطراحی نمونه کارت گرد و دکمه بزرگ و فاصله سخاوتمند است`() {
        assertEquals(20.dp, WorkshopSizes.ScreenPadding)
        assertEquals(28.dp, WorkshopSizes.CardRadius)
        assertEquals(22.dp, WorkshopSizes.CardPadding)
        assertEquals(58.dp, WorkshopSizes.PrimaryButtonHeight)
        assertTrue(WorkshopSizes.PrimaryButtonHeight > WorkshopSizes.HeaderActionHeight)
        assertTrue(WorkshopSizes.CardGap >= 14.dp)
        assertTrue(WorkshopSizes.SectionGap >= 12.dp)
    }

    @Test
    fun `سیستم فاصله ثابت یک حاشیه و یک فاصله کارت دارد`() {
        assertEquals(20.dp, WorkshopSpacing.ScreenHorizontal)
        assertEquals(16.dp, WorkshopSpacing.CardGap)
        assertEquals(22.dp, WorkshopSpacing.CardPadding)
        // توکن‌های قدیمی اندازه از همان سیستم فاصله می‌خوانند.
        assertEquals(WorkshopSpacing.ScreenHorizontal, WorkshopSizes.ScreenPadding)
        assertEquals(WorkshopSpacing.CardGap, WorkshopSizes.CardGap)
        assertEquals(WorkshopSpacing.CardPadding, WorkshopSizes.CardPadding)
        assertTrue(WorkshopSpacing.ContentGap > WorkshopSpacing.SmallGap)
    }
}
