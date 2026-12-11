package vn.edu.kma.newsfeed.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

// Bộ biểu tượng nét mảnh tự vẽ (Material 3 bản mới không còn kèm material-icons).
// Nét 1.6 dp, đầu nét tròn, hợp với chữ có chân của tiêu đề.

private fun strokeIcon(name: String, block: androidx.compose.ui.graphics.vector.PathBuilder.() -> Unit) =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
        path(
            stroke = SolidColor(Color.Black), strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()

private fun heartPath(b: androidx.compose.ui.graphics.vector.PathBuilder) = with(b) {
    moveTo(12f, 20.2f)
    curveTo(12f, 20.2f, 3.6f, 15.1f, 3.6f, 9.1f)
    curveTo(3.6f, 6.4f, 5.6f, 4.4f, 8.1f, 4.4f)
    curveTo(9.7f, 4.4f, 11.1f, 5.3f, 12f, 6.6f)
    curveTo(12.9f, 5.3f, 14.3f, 4.4f, 15.9f, 4.4f)
    curveTo(18.4f, 4.4f, 20.4f, 6.4f, 20.4f, 9.1f)
    curveTo(20.4f, 15.1f, 12f, 20.2f, 12f, 20.2f)
    close()
}

object NewsIcons {
    val Heart: ImageVector = strokeIcon("heart") { heartPath(this) }

    val HeartFilled: ImageVector = ImageVector.Builder("heartFilled", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) { heartPath(this) }
    }.build()

    val Search: ImageVector = strokeIcon("search") {
        moveTo(10.5f, 17f)
        curveTo(14.1f, 17f, 17f, 14.1f, 17f, 10.5f)
        curveTo(17f, 6.9f, 14.1f, 4f, 10.5f, 4f)
        curveTo(6.9f, 4f, 4f, 6.9f, 4f, 10.5f)
        curveTo(4f, 14.1f, 6.9f, 17f, 10.5f, 17f)
        close()
        moveTo(15.3f, 15.3f)
        lineTo(20f, 20f)
    }

    val ArrowUp: ImageVector = strokeIcon("arrowUp") {
        moveTo(12f, 19f); lineTo(12f, 5f)
        moveTo(6f, 11f); lineTo(12f, 5f); lineTo(18f, 11f)
    }

    val ArrowBack: ImageVector = strokeIcon("arrowBack") {
        moveTo(19f, 12f); lineTo(5f, 12f)
        moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
    }

    val Close: ImageVector = strokeIcon("close") {
        moveTo(6f, 6f); lineTo(18f, 18f)
        moveTo(18f, 6f); lineTo(6f, 18f)
    }
}
