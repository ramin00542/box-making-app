package ir.ramin00542.boxmaking.core.designsystem.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * آیکون‌های خطی یکدست خود برنامه برای ناوبری و میانبرهای خانه، با
 * رسم برداری داخلی تا وابستگی آیکون تازه لازم نباشد. خط‌ها گرد و
 * هم‌ضخامت‌اند و رنگ نهایی را مصرف‌کننده از وضعیت می‌دهد.
 */
object WorkshopIcons {

    private fun lineIcon(
        name: String,
        builder: PathBuilder.() -> Unit,
    ): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = builder,
            )
        }.build()

    /** قیچی قالب‌های برش. */
    val Scissors: ImageVector = lineIcon("WorkshopScissors") {
        moveTo(6.2f, 6.2f)
        arcTo(2.7f, 2.7f, 0f, false, true, 11.6f, 6.2f)
        arcTo(2.7f, 2.7f, 0f, false, true, 6.2f, 6.2f)
        moveTo(6.2f, 17.8f)
        arcTo(2.7f, 2.7f, 0f, false, true, 11.6f, 17.8f)
        arcTo(2.7f, 2.7f, 0f, false, true, 6.2f, 17.8f)
        moveTo(10.4f, 7.6f)
        lineTo(20f, 19f)
        moveTo(10.4f, 16.4f)
        lineTo(20f, 5f)
    }

    /** سند فاکتور. */
    val Document: ImageVector = lineIcon("WorkshopDocument") {
        moveTo(6f, 3.5f)
        lineTo(14.5f, 3.5f)
        lineTo(18.5f, 7.5f)
        lineTo(18.5f, 20.5f)
        lineTo(6f, 20.5f)
        close()
        moveTo(14.5f, 3.5f)
        lineTo(14.5f, 7.5f)
        lineTo(18.5f, 7.5f)
        moveTo(9f, 12f)
        lineTo(15.5f, 12f)
        moveTo(9f, 15.5f)
        lineTo(13.5f, 15.5f)
    }

    /** دو نفر، مشتریان. */
    val People: ImageVector = lineIcon("WorkshopPeople") {
        moveTo(5.8f, 8f)
        arcTo(3.2f, 3.2f, 0f, false, true, 12.2f, 8f)
        arcTo(3.2f, 3.2f, 0f, false, true, 5.8f, 8f)
        moveTo(3f, 19.5f)
        curveTo(3.8f, 15.8f, 6.2f, 14.2f, 9f, 14.2f)
        curveTo(11.8f, 14.2f, 14.2f, 15.8f, 15f, 19.5f)
        moveTo(15.5f, 5.2f)
        curveTo(17.4f, 5.6f, 18.7f, 7.1f, 18.7f, 8.9f)
        curveTo(18.7f, 10.7f, 17.6f, 12.1f, 15.9f, 12.6f)
        moveTo(16.8f, 14.6f)
        curveTo(19f, 15.2f, 20.5f, 16.9f, 21f, 19.5f)
    }

    /** نمودار ستونی گزارش‌ها. */
    val Chart: ImageVector = lineIcon("WorkshopChart") {
        moveTo(5f, 20f)
        lineTo(5f, 13f)
        moveTo(9.7f, 20f)
        lineTo(9.7f, 9f)
        moveTo(14.3f, 20f)
        lineTo(14.3f, 15f)
        moveTo(19f, 20f)
        lineTo(19f, 5.5f)
        moveTo(3.5f, 20.5f)
        lineTo(20.5f, 20.5f)
    }

    /** خانه تب وسط ناوبری. */
    val Home: ImageVector = lineIcon("WorkshopHome") {
        moveTo(4f, 11f)
        lineTo(12f, 4f)
        lineTo(20f, 11f)
        moveTo(6.5f, 9.5f)
        lineTo(6.5f, 20f)
        lineTo(17.5f, 20f)
        lineTo(17.5f, 9.5f)
        moveTo(10f, 20f)
        lineTo(10f, 14.5f)
        lineTo(14f, 14.5f)
        lineTo(14f, 20f)
    }

    /** جعبه قالب‌ها در ناوبری. */
    val Box: ImageVector = lineIcon("WorkshopBox") {
        moveTo(12f, 3.5f)
        lineTo(20f, 7.5f)
        lineTo(20f, 16.5f)
        lineTo(12f, 20.5f)
        lineTo(4f, 16.5f)
        lineTo(4f, 7.5f)
        close()
        moveTo(4f, 7.5f)
        lineTo(12f, 11.5f)
        lineTo(20f, 7.5f)
        moveTo(12f, 11.5f)
        lineTo(12f, 20.5f)
    }

    /** پوشه فاکتورها. */
    val Folder: ImageVector = lineIcon("WorkshopFolder") {
        moveTo(3.5f, 6.5f)
        lineTo(9f, 6.5f)
        lineTo(11f, 9f)
        lineTo(20.5f, 9f)
        lineTo(20.5f, 18.5f)
        lineTo(3.5f, 18.5f)
        close()
    }

    /** پوشه تازه با نشان افزودن. */
    val FolderPlus: ImageVector = lineIcon("WorkshopFolderPlus") {
        moveTo(3.5f, 6.5f)
        lineTo(9f, 6.5f)
        lineTo(11f, 9f)
        lineTo(20.5f, 9f)
        lineTo(20.5f, 18.5f)
        lineTo(3.5f, 18.5f)
        close()
        moveTo(12f, 12f)
        lineTo(12f, 16.5f)
        moveTo(9.75f, 14.25f)
        lineTo(14.25f, 14.25f)
    }

    /** فیلترها؛ سه خط با طول کاهنده. */
    val Filter: ImageVector = lineIcon("WorkshopFilter") {
        moveTo(4f, 6f)
        lineTo(20f, 6f)
        moveTo(7f, 12f)
        lineTo(17f, 12f)
        moveTo(10f, 18f)
        lineTo(14f, 18f)
    }
}
