package ir.ramin00542.boxmaking.core.designsystem

import androidx.compose.animation.core.TweenSpec
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkshopMotionTest {

    @Test
    fun `گذار بازشدن و برگشت فرم سریع و نرم است`() {
        val enter = WorkshopMotion.pageSpec<Int>() as TweenSpec<Int>
        val exit = WorkshopMotion.pageExitSpec<Int>() as TweenSpec<Int>
        assertEquals(240, enter.durationMillis)
        assertEquals(220, exit.durationMillis)
        assertTrue(enter.durationMillis in 220..280)
        assertTrue(exit.durationMillis in 220..280)
    }
}
