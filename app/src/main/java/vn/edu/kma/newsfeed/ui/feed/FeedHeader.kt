package vn.edu.kma.newsfeed.ui.feed

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import vn.edu.kma.newsfeed.ui.components.NewsIcons
import vn.edu.kma.newsfeed.ui.theme.NewsTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

val TOPICS = listOf("Công nghệ", "Kinh tế", "Thể thao", "Văn hóa", "Giáo dục", "Sức khỏe", "Du lịch", "Khoa học")

/**
 * Phần đầu báo: tên báo, dòng ngày tháng, đường kẻ đôi, ô tìm kiếm và thanh chuyên mục.
 * Nhấn giữ tên báo để mở bảng chọn cấu hình tối ưu (phục vụ trình diễn B0 so với bản tối ưu).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeedHeader(
    configLabel: String,
    query: String,
    onQueryChange: (String) -> Unit,
    topic: String?,
    onTopicChange: (String?) -> Unit,
    onOpenConfig: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateLine = remember {
        val today = LocalDate.now()
        val fmt = DateTimeFormatter.ofPattern("EEEE, d 'tháng' M, yyyy", Locale.forLanguageTag("vi-VN"))
        today.format(fmt).uppercase() to "SỐ ${today.dayOfYear}"
    }
    Column(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .padding(top = 12.dp),
    ) {
        Text(
            text = "NewsFeed",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = {}, onLongClick = onOpenConfig, onLongClickLabel = "Mở cấu hình đo"),
        )
        Spacer(Modifier.height(6.dp))
        Row(
            Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                dateLine.first,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                configLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 10.dp),
            )
            Text(dateLine.second, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        DoubleRule()
        SearchBox(query, onQueryChange)
        TopicTabs(topic, onTopicChange)
        Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outline))
    }
}

/** Đường kẻ đôi đậm–mảnh dưới tên báo, như trang nhất báo in. */
@Composable
private fun DoubleRule() {
    val rule = NewsTheme.colors.rule
    Column(Modifier.padding(horizontal = 20.dp)) {
        Box(Modifier.fillMaxWidth().height(3.dp).background(rule))
        Spacer(Modifier.height(2.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(rule))
    }
}

@Composable
private fun SearchBox(query: String, onQueryChange: (String) -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 20.dp)
            .heightIn(min = 52.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(NewsIcons.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("Tìm trong số báo hôm nay", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().testTag("search_box"),
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                NewsIcons.Close,
                contentDescription = "Xóa từ khóa",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(40.dp)
                    .clickable(role = Role.Button) { onQueryChange("") }
                    .padding(10.dp),
            )
        }
    }
}

/** Thanh chuyên mục: chữ hoa giãn chữ, chuyên mục đang chọn có gạch chân màu son. */
@Composable
private fun TopicTabs(selected: String?, onSelect: (String?) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        TopicTab("Tất cả", selected == null) { onSelect(null) }
        TOPICS.forEach { t -> TopicTab(t, selected == t) { onSelect(if (selected == t) null else t) } }
    }
}

@Composable
private fun TopicTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        Modifier
            .heightIn(min = 44.dp)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(12.dp))
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Box(
            Modifier
                .height(3.dp)
                .width(if (selected) 24.dp else 0.dp)
                .background(MaterialTheme.colorScheme.primary),
        )
    }
}
