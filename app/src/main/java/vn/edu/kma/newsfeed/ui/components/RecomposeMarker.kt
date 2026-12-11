package vn.edu.kma.newsfeed.ui.components

import android.os.Trace
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.SideEffect

/**
 * Ghi một lát cắt rỗng tên [name] vào trace mỗi khi hàm Composable chứa nó được tính lại.
 * Macrobenchmark đếm số lát cắt bằng TraceSectionMetric(name, Mode.Count), từ đó có số lần
 * Recomposition mà không cần thao tác tay trên Layout Inspector (mục 4.4.4 của báo cáo).
 * Khi không ghi trace, Trace.beginSection gần như không tốn chi phí.
 */
@Composable
@NonRestartableComposable
fun RecomposeMarker(name: String) {
    SideEffect {
        Trace.beginSection(name)
        Trace.endSection()
    }
}
