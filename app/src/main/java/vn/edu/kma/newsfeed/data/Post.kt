package vn.edu.kma.newsfeed.data

enum class PostKind { LARGE_IMAGE, TEXT_ONLY, AD }

/** Bài viết như đọc từ tệp posts.json. */
data class Post(
    val id: Long,
    val kind: PostKind,
    val topic: String,
    val title: String,
    val summary: String,
    val body: List<String>,
    val author: String,
    val tags: List<String>,
    val image: String?,
    val publishedAt: Long,
    val likes: Int,
)
