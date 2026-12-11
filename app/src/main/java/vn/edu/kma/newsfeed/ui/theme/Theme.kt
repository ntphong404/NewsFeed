package vn.edu.kma.newsfeed.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp

// Ngôn ngữ hình khối: nội dung biên tập gần như vuông vức như trang báo (2 dp),
// chỉ phần quảng cáo dùng góc tròn lớn để người đọc phân biệt ngay đâu là tin, đâu là tài trợ.
val NewsShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(2.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NewsFeedTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // Không dùng màu động (Material You): bản sắc tờ báo giữ cố định, không đổi theo hình nền.
    CompositionLocalProvider(LocalNewsColors provides if (darkTheme) DarkNewsColors else LightNewsColors) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = NewsTypography,
            shapes = NewsShapes,
            content = content,
        )
    }
}

object NewsTheme {
    val colors: NewsColors
        @Composable get() = LocalNewsColors.current
}
