package vn.edu.kma.newsfeed

import android.content.Intent
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Các cờ bật/tắt kỹ thuật tối ưu T1–T7 (Bảng 5.1 trong báo cáo).
 * Mọi cờ tắt = phiên bản gốc B0. Giao diện của mọi tổ hợp cờ trông giống hệt nhau,
 * chỉ khác cách cài đặt bên dưới.
 *
 * T1 tách làm hai phần để đo hai biến thể trung gian ở mục 5.1.3:
 *  - T1A: kiểu dữ liệu ổn định (@Immutable) cho thẻ bài viết.
 *  - T1B: ViewModel chỉ thay đúng bài viết thay đổi, giữ nguyên các đối tượng khác.
 * T8 (Baseline Profile) và T9 (release + R8) không phải cờ: chúng do chế độ biên dịch
 * của Macrobenchmark và loại bản build quyết định.
 */
@Immutable
data class OptFlags(
    val t1StableType: Boolean = false,
    val t1TargetedUpdate: Boolean = false,
    val t2DeferredReads: Boolean = false,
    val t3RememberDerived: Boolean = false,
    val t4LazyKeys: Boolean = false,
    val t5ImageSizing: Boolean = false,
    val t6ReduceOverdraw: Boolean = false,
    val t7OffMainThread: Boolean = false,
) {
    fun keys(): List<String> = buildList {
        if (t1StableType) add("T1A")
        if (t1TargetedUpdate) add("T1B")
        if (t2DeferredReads) add("T2")
        if (t3RememberDerived) add("T3")
        if (t4LazyKeys) add("T4")
        if (t5ImageSizing) add("T5")
        if (t6ReduceOverdraw) add("T6")
        if (t7OffMainThread) add("T7")
    }

    /** Nhãn ngắn để hiện trên giao diện và ghi vào kết quả đo. */
    val label: String
        get() {
            val k = keys()
            return when {
                k.isEmpty() -> "B0"
                k.size == ALL_KEYS.size -> "ALL"
                else -> k.joinToString("+").replace("T1A+T1B", "T1")
            }
        }

    companion object {
        const val EXTRA_FLAGS = "flags"
        val ALL_KEYS = listOf("T1A", "T1B", "T2", "T3", "T4", "T5", "T6", "T7")
        val ALL = parse("ALL")

        /**
         * Cú pháp: "B0", "ALL", danh sách "T1,T2,T5", hoặc thực nghiệm loại trừ "ALL-T3".
         * "T1" tương đương "T1A,T1B".
         */
        fun parse(spec: String?): OptFlags {
            if (spec.isNullOrBlank()) return OptFlags()
            val on = mutableSetOf<String>()
            for (part in spec.uppercase().replace(" ", "").split(',', ';', '+')) {
                when {
                    part.isEmpty() || part == "B0" -> Unit
                    part == "ALL" -> on += ALL_KEYS
                    part.startsWith("ALL-") -> {
                        on += ALL_KEYS
                        part.removePrefix("ALL-").split('-').forEach { on -= expand(it).toSet() }
                    }
                    else -> on += expand(part)
                }
            }
            return OptFlags(
                t1StableType = "T1A" in on,
                t1TargetedUpdate = "T1B" in on,
                t2DeferredReads = "T2" in on,
                t3RememberDerived = "T3" in on,
                t4LazyKeys = "T4" in on,
                t5ImageSizing = "T5" in on,
                t6ReduceOverdraw = "T6" in on,
                t7OffMainThread = "T7" in on,
            )
        }

        fun fromIntent(intent: Intent?): OptFlags = parse(intent?.getStringExtra(EXTRA_FLAGS))

        private fun expand(key: String): List<String> = if (key == "T1") listOf("T1A", "T1B") else listOf(key)
    }
}

val LocalOptFlags = staticCompositionLocalOf { OptFlags() }
