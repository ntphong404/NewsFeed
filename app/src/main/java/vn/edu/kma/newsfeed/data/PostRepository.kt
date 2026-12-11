package vn.edu.kma.newsfeed.data

import android.content.res.AssetManager
import android.os.Trace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

class PostRepository(private val assets: AssetManager) {

    /** L7 – phiên bản B0: đọc và phân tích JSON ngay trên luồng gọi (luồng chính). */
    fun loadBlocking(): List<Post> = parse(readText())

    /** T7: đọc tệp trên Dispatchers.IO, phân tích trên Dispatchers.Default. */
    suspend fun load(): List<Post> = withContext(Dispatchers.IO) {
        val text = readText()
        withContext(Dispatchers.Default) { parse(text) }
    }

    private fun readText(): String = traced("NF_ReadJson") {
        assets.open("posts.json").bufferedReader().use { it.readText() }
    }

    private fun parse(text: String): List<Post> = traced("NF_ParseJson") {
        val arr = JSONArray(text)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val body = o.getJSONArray("body")
            val tags = o.getJSONArray("tags")
            Post(
                id = o.getLong("id"),
                kind = PostKind.valueOf(o.getString("kind")),
                topic = o.getString("topic"),
                title = o.getString("title"),
                summary = o.getString("summary"),
                body = List(body.length()) { body.getString(it) },
                author = o.getString("author"),
                tags = List(tags.length()) { tags.getString(it) },
                image = if (o.isNull("image")) null else o.getString("image"),
                publishedAt = o.getLong("publishedAt"),
                likes = o.getInt("likes"),
            )
        }
    }
}

/** Ghi một lát cắt có tên vào trace để đo bằng Perfetto hoặc TraceSectionMetric. */
inline fun <T> traced(name: String, block: () -> T): T {
    Trace.beginSection(name)
    try {
        return block()
    } finally {
        Trace.endSection()
    }
}
