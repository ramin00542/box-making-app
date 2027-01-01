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
        assertEquals(52.dp, WorkshopSizes.HeaderHeight)
        assertTrue(WorkshopSizes.SearchHeight > 0.dp)
        assertEquals(56.dp, WorkshopSizes.BottomNavHeight)
        assertEquals(48.dp, WorkshopSizes.SearchHeight)
        // پدینگ پایین اسکرول فهرست تب‌ها منوی شناور و دکمه + بالای
        // آن و فاصله امن را پوشش می‌دهد تا آخرین کارت زیرشان نرود.
        assertEquals(
            WorkshopSizes.BottomNavHeight +
                WorkshopSizes.BottomNavBottomPadding + 78.dp,
            WorkshopSizes.ListBottomPadding,
        )
        assertEquals(144.dp, WorkshopSizes.ListBottomPadding)
        assertEquals(48.dp, WorkshopSizes.HeaderActionHeight)
        // کادر فشرده بالای تب‌ها: سربرگ یک‌ردیفه، چیپ لمسی حداقل
        // ۴۴dp و چیپ خلاصه غیرلمسی کوتاه‌تر از آن.
        assertEquals(48.dp, WorkshopSizes.CompactHeaderHeight)
        assertEquals(44.dp, WorkshopSizes.CompactChipHeight)
        assertEquals(34.dp, WorkshopSizes.CompactSummaryChipHeight)
        assertEquals(8.dp, WorkshopSizes.CompactChromeGap)
        assertTrue(
            WorkshopSizes.CompactSummaryChipHeight <
                WorkshopSizes.CompactChipHeight,
        )
    }

    @Test
    fun `توکن‌های بازطراحی نمونه کارت گرد و دکمه بزرگ و فاصله سخاوتمند است`() {
        assertEquals(16.dp, WorkshopSizes.ScreenPadding)
        assertEquals(20.dp, WorkshopSizes.CardRadius)
        assertEquals(16.dp, WorkshopSizes.CardPadding)
        assertEquals(52.dp, WorkshopSizes.PrimaryButtonHeight)
        assertTrue(WorkshopSizes.PrimaryButtonHeight > WorkshopSizes.HeaderActionHeight)
        assertTrue(WorkshopSizes.CardGap >= 10.dp)
        assertTrue(WorkshopSizes.SectionGap >= 8.dp)
    }

    @Test
    fun `سیستم فاصله ثابت یک حاشیه و یک فاصله کارت دارد`() {
        assertEquals(16.dp, WorkshopSpacing.ScreenHorizontal)
        assertEquals(12.dp, WorkshopSpacing.CardGap)
        assertEquals(16.dp, WorkshopSpacing.CardPadding)
        // توکن‌های قدیمی اندازه از همان سیستم فاصله می‌خوانند.
        assertEquals(WorkshopSpacing.ScreenHorizontal, WorkshopSizes.ScreenPadding)
        assertEquals(WorkshopSpacing.CardGap, WorkshopSizes.CardGap)
        assertEquals(WorkshopSpacing.CardPadding, WorkshopSizes.CardPadding)
        assertTrue(WorkshopSpacing.ContentGap > WorkshopSpacing.SmallGap)
        assertEquals(6.dp, WorkshopSpacing.FieldLabelStart)
    }
}
