package vn.edu.kma.newsfeed.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Chữ có chân (Noto Serif hệ thống, hỗ trợ đầy đủ tiếng Việt) cho tiêu đề, chữ không chân
// cho nội dung. Dùng font hệ thống thay vì font tải về để khung hình đầu tiên không phụ thuộc
// vào việc tải font, tránh làm nhiễu số đo thời gian khởi động.
private val Display = FontFamily.Serif
private val Text = FontFamily.SansSerif

val NewsTypography = Typography(
    // Tên báo trên masthead
    displayMedium = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Black,
        fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-1).sp,
    ),
    // Tiêu đề trang chi tiết
    displaySmall = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Bold,
        fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.4).sp,
    ),
    // Tiêu đề tin lớn
    headlineSmall = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Bold,
        fontSize = 23.sp, lineHeight = 29.sp, letterSpacing = (-0.2).sp,
    ),
    // Tiêu đề tin ngắn
    titleLarge = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp, lineHeight = 24.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = Text, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = Display, fontWeight = FontWeight.Normal,
        fontSize = 17.sp, lineHeight = 28.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = Text, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 22.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = Text, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 18.sp,
    ),
    // Nhãn chuyên mục, dòng ngày tháng: chữ hoa, giãn chữ như báo in
    labelLarge = TextStyle(
        fontFamily = Text, fontWeight = FontWeight.Bold,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 1.4.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = Text, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.3.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = Text, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.6.sp,
    ),
)

/** Số đếm (lượt thích, số thứ tự): chữ số cùng độ rộng để không nhảy khi thay đổi. */
val CountStyle = TextStyle(
    fontFamily = Text, fontWeight = FontWeight.SemiBold,
    fontSize = 13.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum",
)

val NumeralStyle = TextStyle(
    fontFamily = Display, fontWeight = FontWeight.Black,
    fontSize = 44.sp, lineHeight = 44.sp, fontFeatureSettings = "tnum", letterSpacing = (-1.5).sp,
)
