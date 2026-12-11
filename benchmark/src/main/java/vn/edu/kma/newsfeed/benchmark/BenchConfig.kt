package vn.edu.kma.newsfeed.benchmark

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until

const val TARGET_PACKAGE = "vn.edu.kma.newsfeed"

/**
 * Tham số truyền từ dòng lệnh Gradle, ví dụ:
 *   -Pandroid.testInstrumentationRunnerArguments.flags=ALL-T3
 *   -Pandroid.testInstrumentationRunnerArguments.compilation=none|partial|full
 *   -Pandroid.testInstrumentationRunnerArguments.iterations=10
 */
object BenchConfig {
    private val args get() = InstrumentationRegistry.getArguments()

    val flags: String get() = args.getString("flags") ?: "B0"

    val iterations: Int get() = args.getString("iterations")?.toIntOrNull() ?: 10

    val compilationMode: CompilationMode
        get() = when (args.getString("compilation")?.lowercase()) {
            "none" -> CompilationMode.None()
            "full" -> CompilationMode.Full()
            // Trạng thái người dùng nhận được sau khi cài: dùng Baseline Profile nếu APK có.
            else -> CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.UseIfAvailable)
        }
}

/** Mở bảng tin với cấu hình cờ hiện tại và chờ phần tử đầu tiên hiện ra. */
fun MacrobenchmarkScope.openFeed(flags: String = BenchConfig.flags) {
    startActivityAndWait { intent -> intent.putExtra("flags", flags) }
    device.wait(Until.hasObject(By.res("feed_item_0")), 15_000)
}

fun MacrobenchmarkScope.feedList(): UiObject2 {
    val list = device.findObject(By.res("feed_list"))
        ?: error("Không tìm thấy feed_list. Ứng dụng đã mở chưa?")
    // Tránh vuốt sát mép màn hình (dễ kích hoạt cử chỉ hệ thống).
    list.setGestureMargin(device.displayWidth / 5)
    return list
}

fun UiObject2.flingTimes(direction: Direction, times: Int, scope: MacrobenchmarkScope) {
    repeat(times) {
        fling(direction)
        scope.device.waitForIdle()
    }
}
