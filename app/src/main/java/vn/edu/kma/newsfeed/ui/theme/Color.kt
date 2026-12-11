package vn.edu.kma.newsfeed.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Hướng thiết kế: tờ báo in. Giấy ngà, mực gần đen, một màu son đỏ dùng rất tiết kiệm
// (nhãn chuyên mục, trạng thái đã thích, gạch chân chuyên mục đang chọn).

private val Paper = Color(0xFFF4EFE4)
private val PaperRaised = Color(0xFFFBF8F1)
private val PaperShade = Color(0xFFEAE3D3)
private val PaperShadeHigh = Color(0xFFE0D7C3)
private val Ink = Color(0xFF1A1813)
private val InkMuted = Color(0xFF6A6355)
private val Hairline = Color(0xFFD2C8B4)
private val Vermilion = Color(0xFFB3301B)

private val NightPaper = Color(0xFF15130F)
private val NightRaised = Color(0xFF1D1A15)
private val NightShade = Color(0xFF27231C)
private val NightShadeHigh = Color(0xFF322D24)
private val NightInk = Color(0xFFEDE6D8)
private val NightInkMuted = Color(0xFFA39A88)
private val NightHairline = Color(0xFF3B352B)
private val NightVermilion = Color(0xFFF0806A)

val LightColors = lightColorScheme(
    primary = Vermilion,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF6D9CF),
    onPrimaryContainer = Color(0xFF4A1105),
    secondary = Color(0xFF2E4B47),
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = PaperRaised,
    onSurface = Ink,
    surfaceVariant = PaperShade,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = PaperRaised,
    surfaceContainerLow = Paper,
    surfaceContainer = PaperShade,
    surfaceContainerHigh = PaperShadeHigh,
    surfaceContainerHighest = Color(0xFFD5CBB4),
    outline = Hairline,
    outlineVariant = Color(0xFFE2D9C6),
    inverseSurface = Ink,
    inverseOnSurface = Paper,
)

val DarkColors = darkColorScheme(
    primary = NightVermilion,
    onPrimary = Color(0xFF3B0D04),
    primaryContainer = Color(0xFF5C1D10),
    onPrimaryContainer = Color(0xFFFFDAD1),
    secondary = Color(0xFF9CC2BC),
    onSecondary = Color(0xFF0E2A27),
    background = NightPaper,
    onBackground = NightInk,
    surface = NightRaised,
    onSurface = NightInk,
    surfaceVariant = NightShade,
    onSurfaceVariant = NightInkMuted,
    surfaceContainerLowest = NightPaper,
    surfaceContainerLow = NightRaised,
    surfaceContainer = NightShade,
    surfaceContainerHigh = NightShadeHigh,
    surfaceContainerHighest = Color(0xFF3D372D),
    outline = NightHairline,
    outlineVariant = Color(0xFF2E2922),
    inverseSurface = NightInk,
    inverseOnSurface = NightPaper,
)

/** Màu bổ sung ngoài các vai trò của Material 3. */
@Immutable
data class NewsColors(
    /** Màu đường kẻ đậm của tiêu đề báo (masthead). */
    val rule: Color,
    /** Nền ô quảng cáo: tách biệt rõ với nội dung biên tập. */
    val sponsored: Color,
    val onSponsored: Color,
    /** Màu chữ số thứ tự lớn của tin ngắn. */
    val numeral: Color,
)

val LightNewsColors = NewsColors(
    rule = Ink,
    sponsored = Color(0xFFDDE6E2),
    onSponsored = Color(0xFF223B37),
    numeral = Color(0xFFCFC3AA),
)

val DarkNewsColors = NewsColors(
    rule = NightInk,
    sponsored = Color(0xFF1F2B29),
    onSponsored = Color(0xFFB8D3CE),
    numeral = Color(0xFF4A4234),
)

val LocalNewsColors = staticCompositionLocalOf { LightNewsColors }
