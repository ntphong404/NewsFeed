package vn.edu.kma.newsfeed.ui.feed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import vn.edu.kma.newsfeed.OptFlags

private data class FlagRow(val key: String, val title: String, val detail: String)

private val ROWS = listOf(
    FlagRow("T1A", "T1A · Kiểu dữ liệu ổn định", "Vỏ bọc @Immutable cho thẻ bài viết"),
    FlagRow("T1B", "T1B · Cập nhật đúng phần tử", "ViewModel không tạo lại cả danh sách khi thích"),
    FlagRow("T2", "T2 · Trì hoãn đọc trạng thái", "Dịch thanh tiêu đề trong graphicsLayer"),
    FlagRow("T3", "T3 · remember, derivedStateOf", "Lọc, sắp xếp trong ViewModel; debounce 150 ms"),
    FlagRow("T4", "T4 · key và contentType", "Khóa ổn định cho LazyColumn"),
    FlagRow("T5", "T5 · Xử lý ảnh", "Coil: giải mã nền, đúng kích thước, bộ đệm, tải trước"),
    FlagRow("T6", "T6 · Giảm vẽ chồng", "Bỏ nền thừa, alpha dùng ModulateAlpha"),
    FlagRow("T7", "T7 · Rời luồng chính", "Nạp JSON và định dạng thời gian ở luồng nền"),
)

/** Bảng chọn cấu hình để trình diễn trực tiếp B0 và các bản tối ưu. Áp dụng sẽ khởi động lại màn hình. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigSheet(current: OptFlags, onDismiss: () -> Unit, onApply: (OptFlags) -> Unit) {
    var on by remember { mutableStateOf(current.keys().toSet()) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
        ) {
            Text("CẤU HÌNH ĐO", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(OptFlags.parse(on.joinToString(",")).label, style = MaterialTheme.typography.displaySmall)
            Spacer(Modifier.height(12.dp))
            ROWS.forEach { row ->
                val checked = row.key in on
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .clickable(role = Role.Switch) { on = if (checked) on - row.key else on + row.key },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(row.title, style = MaterialTheme.typography.titleMedium)
                        Text(row.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = checked,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = MaterialTheme.colorScheme.onSurface,
                            checkedThumbColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { on = emptySet() }, shape = MaterialTheme.shapes.small) { Text("B0") }
                OutlinedButton(onClick = { on = OptFlags.ALL_KEYS.toSet() }, shape = MaterialTheme.shapes.small) { Text("Tất cả") }
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = { onApply(OptFlags.parse(on.joinToString(","))) },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onSurface,
                        contentColor = MaterialTheme.colorScheme.surface,
                    ),
                ) { Text("Áp dụng") }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
