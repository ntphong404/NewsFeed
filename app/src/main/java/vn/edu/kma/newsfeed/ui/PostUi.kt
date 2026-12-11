package vn.edu.kma.newsfeed.ui

import androidx.compose.runtime.Immutable
import vn.edu.kma.newsfeed.data.PostKind

/**
 * Dữ liệu một thẻ bài viết trên giao diện.
 * L1: thuộc tính tags có kiểu List nên trình biên dịch Compose coi cả lớp là KHÔNG ổn định.
 */
data class PostUi(
    val id: Long,
    val kind: PostKind,
    val topic: String,
    val title: String,
    val summary: String,
    val author: String,
    val tags: List<String>,
    val image: String?,
    val publishedAt: Long,
    /** null nghĩa là chưa tính sẵn (B0): phần tử tự định dạng khi hiển thị. */
    val timeLabel: String?,
    val likes: Int,
    val liked: Boolean,
)

/**
 * T1A: vỏ bọc được cam kết bất biến. Compose so sánh tham số kiểu này bằng equals,
 * nên một bài viết có nội dung không đổi sẽ được bỏ qua khi tính lại.
 */
@Immutable
data class StablePostUi(val ui: PostUi)
