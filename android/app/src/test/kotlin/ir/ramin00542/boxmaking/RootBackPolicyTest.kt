package ir.ramin00542.boxmaking

import org.junit.Assert.assertEquals
import org.junit.Test

class RootBackPolicyTest {

    @Test
    fun `back from another tab returns to home tab`() {
        assertEquals(
            RootBackAction.GO_TO_HOME_TAB,
            rootBackAction(currentPage = 3, lastRootBackAt = 1_000, now = 1_500),
        )
    }

    @Test
    fun `first back on home tab warns and second quick back exits`() {
        assertEquals(
            RootBackAction.WARN_EXIT,
            rootBackAction(currentPage = HOME_TAB_INDEX, lastRootBackAt = 0, now = 10_000),
        )
        assertEquals(
            RootBackAction.EXIT,
            rootBackAction(currentPage = HOME_TAB_INDEX, lastRootBackAt = 10_000, now = 11_500),
        )
    }

    @Test
    fun `expired warning does not exit`() {
        assertEquals(
            RootBackAction.WARN_EXIT,
            rootBackAction(currentPage = HOME_TAB_INDEX, lastRootBackAt = 10_000, now = 12_500),
        )
    }
}
