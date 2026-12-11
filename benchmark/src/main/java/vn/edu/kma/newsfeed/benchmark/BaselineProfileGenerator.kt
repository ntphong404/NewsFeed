package vn.edu.kma.newsfeed.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Kỹ thuật T8: sinh Baseline Profile bằng cách đi qua các luồng sử dụng chính.
 * Chạy cả đường B0 và đường ALL để hồ sơ bao phủ mã của mọi cấu hình đo.
 * Kết quả (baseline-prof.txt) được chép vào app/src/main/baseline-prof.txt, xem README.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() = rule.collect(
        packageName = TARGET_PACKAGE,
        includeInStartupProfile = true,
    ) {
        for (flags in listOf("ALL", "B0")) {
            pressHome()
            openFeed(flags)
            val list = feedList()
            list.flingTimes(Direction.DOWN, 3, this)
            list.flingTimes(Direction.UP, 3, this)

            device.findObject(By.res("search_box"))?.let {
                it.text = "kinh"
                device.waitForIdle()
                it.text = ""
                device.waitForIdle()
            }
            device.findObject(By.res("like_0"))?.click()
            device.waitForIdle()

            device.findObject(By.res("feed_item_0"))?.click()
            device.wait(Until.hasObject(By.res("detail")), 5_000)
            device.pressBack()
            device.waitForIdle()
        }
    }
}
