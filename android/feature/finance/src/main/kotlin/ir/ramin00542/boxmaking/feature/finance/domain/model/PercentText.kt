package ir.ramin00542.boxmaking.feature.finance.domain.model

/**
 * درصد گرد‌شده به یک رقم اعشار برای نمایش، بدون اینکه ۹۹٫۹۶ درصد
 * «۱۰۰٪» دیده شود: زیر صدِ واقعی سقف نمایش ۹۹٫۹ است و بالای صد
 * واقعی (مثل پیشرفت هدف) همان‌طور می‌ماند.
 */
fun cappedPercentForDisplay(percent: Double): Double {
    val rounded = kotlin.math.round(percent * 10.0) / 10.0
    return when {
        percent in 0.0..<100.0 && rounded >= 100.0 -> 99.9
        percent in -100.0..<0.0 && rounded <= -100.0 -> -99.9
        else -> rounded
    }
}

/** دهم‌درصد گرد‌شده از یک‌صدم درصد، با همان سقف زیر صد. */
fun cappedPercentTenths(absBasisPoints: Long): Long =
    minOf(
        (absBasisPoints + 5) / 10,
        if (absBasisPoints < 10_000) 999 else Long.MAX_VALUE,
    )
