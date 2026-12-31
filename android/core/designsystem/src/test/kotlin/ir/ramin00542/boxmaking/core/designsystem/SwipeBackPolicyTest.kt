package ir.ramin00542.boxmaking.core.designsystem

import ir.ramin00542.boxmaking.core.designsystem.component.swipeBackShouldTrigger
import ir.ramin00542.boxmaking.core.designsystem.component.swipeBackThresholdDp
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SwipeBackPolicyTest {

    @Test
    fun `edge swipe needs a shorter drag than middle swipe`() {
        assertTrue(swipeBackThresholdDp(startXDp = 8f) < swipeBackThresholdDp(180f))
        assertTrue(swipeBackShouldTrigger(offsetDp = 80f, startXDp = 8f))
        assertFalse(swipeBackShouldTrigger(offsetDp = 80f, startXDp = 180f))
    }

    @Test
    fun `long middle swipe still goes back`() {
        assertTrue(swipeBackShouldTrigger(offsetDp = 180f, startXDp = 180f))
        assertFalse(swipeBackShouldTrigger(offsetDp = 0f, startXDp = 8f))
    }
}
