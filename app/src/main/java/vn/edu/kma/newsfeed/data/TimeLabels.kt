package vn.edu.kma.newsfeed.data

import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

private val VI = Locale.forLanguageTag("vi-VN")

/** Bộ định dạng dùng chung, an toàn đa luồng (dùng ở T7). */
private val SHARED_DATE: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/yyyy", VI).withZone(ZoneId.systemDefault())

/** T7: tính sẵn trong ViewModel, trên luồng nền, với bộ định dạng dùng chung. */
fun relativeTimeLabel(publishedAt: Long, now: Long): String {
    val minutes = (now - publishedAt) / 60_000
    return when {
        minutes < 1 -> "Vừa xong"
        minutes < 60 -> "$minutes phút trước"
        minutes < 24 * 60 -> "${minutes / 60} giờ trước"
        minutes < 7 * 24 * 60 -> "${minutes / (24 * 60)} ngày trước"
        else -> SHARED_DATE.format(Instant.ofEpochMilli(publishedAt))
    }
}

/**
 * L7 – phiên bản B0: gọi ngay trong hàm Composable của từng phần tử, mỗi lần tạo một
 * SimpleDateFormat mới. Kết quả hiển thị giống hệt [relativeTimeLabel].
 */
fun legacyTimeLabel(publishedAt: Long): String = traced("NF_FormatTime") {
    val now = System.currentTimeMillis()
    val minutes = (now - publishedAt) / 60_000
    when {
        minutes < 1 -> "Vừa xong"
        minutes < 60 -> "$minutes phút trước"
        minutes < 24 * 60 -> "${minutes / 60} giờ trước"
        minutes < 7 * 24 * 60 -> "${minutes / (24 * 60)} ngày trước"
        else -> SimpleDateFormat("dd/MM/yyyy", VI).format(Date(publishedAt))
    }
}
