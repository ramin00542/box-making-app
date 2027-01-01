package ir.ramin00542.boxmaking.core.common

import java.time.Instant
import java.time.ZoneId

/**
 * مقایسه روزانه دو لحظه epoch با منطقه زمانی گوشی: ساعت و دقیقه در
 * آن اثر ندارد. سررسید امروز (آغاز روز) از صدور امروز (وسط روز)
 * قبل‌تر حساب نمی‌شود و سند در روز سررسیدش «گذشته» نیست.
 */
fun isMillisDayBefore(
    firstMillis: Long,
    secondMillis: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): Boolean {
    val firstDay = Instant.ofEpochMilli(firstMillis).atZone(zone).toLocalDate()
    val secondDay = Instant.ofEpochMilli(secondMillis).atZone(zone).toLocalDate()
    return firstDay.isBefore(secondDay)
}
