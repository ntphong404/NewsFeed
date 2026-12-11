package vn.edu.kma.newsfeed.benchmark

import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.TraceSectionMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.StaleObjectException
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.regex.Pattern

/**
 * Năm kịch bản đo S1–S5 (Bảng 4.2 trong báo cáo).
 * Cấu hình cờ (B0, T1…T7, ALL, ALL-Tx) và chế độ biên dịch truyền qua tham số dòng lệnh,
 * xem [BenchConfig] và tệp run_bench.ps1.
 */
@OptIn(ExperimentalMetricApi::class)
@RunWith(AndroidJUnit4::class)
class FeedBenchmarks {

    @get:Rule
    val rule = MacrobenchmarkRule()

    private val recomposeCount = TraceSectionMetric("NF_RC_PostCard", TraceSectionMetric.Mode.Count)
    // Mode.Sum xuất cả NF_FilterSortSumMs lẫn NF_FilterSortCount, không khai báo thêm Mode.Count cho cùng mốc.
    private val filterTime = TraceSectionMetric("NF_FilterSort", TraceSectionMetric.Mode.Sum)
    private val filterCount = TraceSectionMetric("NF_FilterSort", TraceSectionMetric.Mode.Count)
    private val decodeTime = TraceSectionMetric("NF_DecodeFullSize", TraceSectionMetric.Mode.Sum)
    private val parseTime = TraceSectionMetric("NF_ParseJson", TraceSectionMetric.Mode.Sum)

    /** S1: khởi động lạnh tới khi bảng tin hiển thị. */
    @Test
    fun s1_coldStartup() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(StartupTimingMetric(), parseTime),
        compilationMode = BenchConfig.compilationMode,
        iterations = BenchConfig.iterations,
        startupMode = StartupMode.COLD,
        setupBlock = { pressHome() },
    ) {
        openFeed()
    }

    /** S2: cuộn nhanh bảng tin xuống 5 lần rồi lên 5 lần. */
    @Test
    fun s2_flingFeed() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric(), recomposeCount, decodeTime, filterCount),
        compilationMode = BenchConfig.compilationMode,
        iterations = BenchConfig.iterations,
        startupMode = StartupMode.WARM,
        setupBlock = { openFeed() },
    ) {
        val list = feedList()
        list.flingTimes(Direction.DOWN, 5, this)
        list.flingTimes(Direction.UP, 5, this)
    }

    /** S3: cuộn chậm để thanh tiêu đề co giãn. */
    @Test
    fun s3_slowScrollHeader() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric(), recomposeCount, filterTime),
        compilationMode = BenchConfig.compilationMode,
        iterations = BenchConfig.iterations,
        startupMode = StartupMode.WARM,
        setupBlock = { openFeed() },
    ) {
        var list = feedList()
        // Nếu danh sách bị dựng lại giữa chừng (UiObject2 cũ hết hạn), tìm lại rồi vuốt tiếp.
        // Cấu hình nào không gặp trường hợp này thì hành vi giữ nguyên như trước.
        fun scrollOnce(dir: Direction) {
            try {
                list.scroll(dir, 0.6f, 800)
            } catch (e: StaleObjectException) {
                list = feedList()
                list.scroll(dir, 0.6f, 800)
            }
            device.waitForIdle()
        }
        repeat(4) { scrollOnce(Direction.DOWN) }
        repeat(4) { scrollOnce(Direction.UP) }
    }

    /** S4: gõ từ khóa tìm kiếm từng ký tự. */
    @Test
    fun s4_typeSearch() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric(), filterTime),
        compilationMode = BenchConfig.compilationMode,
        iterations = BenchConfig.iterations,
        startupMode = StartupMode.WARM,
        setupBlock = { openFeed() },
    ) {
        val box = device.findObject(By.res("search_box")) ?: error("Không tìm thấy search_box")
        val word = "thị trường"
        for (end in 1..word.length) {
            box.text = word.substring(0, end)
            device.waitForIdle()
        }
        box.text = ""
        device.waitForIdle()
    }

    /** S5: bấm nút thích liên tục trên các bài viết đang hiển thị. */
    @Test
    fun s5_tapLikes() = rule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric(), recomposeCount),
        compilationMode = BenchConfig.compilationMode,
        iterations = BenchConfig.iterations,
        startupMode = StartupMode.WARM,
        setupBlock = { openFeed() },
    ) {
        val buttons = device.findObjects(By.res(Pattern.compile("like_\\d+")))
        check(buttons.isNotEmpty()) { "Không tìm thấy nút thích nào trên màn hình" }
        repeat(10) { k ->
            buttons[k % buttons.size].click()
            device.waitForIdle()
        }
    }
}
