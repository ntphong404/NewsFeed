package vn.edu.kma.newsfeed.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import vn.edu.kma.newsfeed.OptFlags
import vn.edu.kma.newsfeed.data.Post
import vn.edu.kma.newsfeed.data.PostRepository
import vn.edu.kma.newsfeed.data.relativeTimeLabel
import vn.edu.kma.newsfeed.data.traced

class FeedViewModel(
    private val repository: PostRepository,
    private val flags: OptFlags,
) : ViewModel() {

    private var source: List<Post> = emptyList()
    private val likedIds = mutableSetOf<Long>()

    private val _posts = MutableStateFlow<List<PostUi>>(emptyList())
    val posts: StateFlow<List<PostUi>> = _posts.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    val query = MutableStateFlow("")
    val topic = MutableStateFlow<String?>(null)

    /**
     * T3: lọc và sắp xếp chạy trong ViewModel, trên Dispatchers.Default, chỉ khi danh sách,
     * từ khóa hoặc chủ đề thay đổi. Từ khóa được làm trễ 150 ms.
     * Chỉ được thu thập khi T3 bật.
     */
    @OptIn(FlowPreview::class)
    val visiblePosts: StateFlow<List<PostUi>> by lazy {
        combine(_posts, query.debounce(150), topic) { list, q, t -> filterAndSort(list, q, t) }
            .flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), persistentListOf())
    }

    /** T7: nạp dữ liệu ngoài luồng chính. */
    fun loadAsync() {
        if (_loaded.value) return
        viewModelScope.launch {
            val list = repository.load()
            val built = kotlinx.coroutines.withContext(Dispatchers.Default) { buildAll(list) }
            source = list
            _posts.value = built
            _loaded.value = true
        }
    }

    /** B0: dữ liệu đã được nạp trên luồng chính, chỉ việc đưa vào. */
    fun setSource(list: List<Post>) {
        if (_loaded.value) return
        source = list
        _posts.value = buildAll(list)
        _loaded.value = true
    }

    fun bodyOf(id: Long): List<String> = source.firstOrNull { it.id == id }?.body.orEmpty()

    fun onQueryChange(value: String) { query.value = value }

    fun onTopicChange(value: String?) { topic.value = value }

    fun onLike(id: Long) {
        if (!likedIds.add(id)) likedIds.remove(id)
        if (flags.t1TargetedUpdate) {
            // T1B: chỉ thay đúng một phần tử; các đối tượng PostUi khác giữ nguyên định danh.
            _posts.update { current ->
                val list = current as PersistentList<PostUi>
                val i = list.indexOfFirst { it.id == id }
                if (i < 0) list else {
                    val p = list[i]
                    list.set(i, p.copy(liked = !p.liked, likes = p.likes + if (p.liked) -1 else 1))
                }
            }
        } else {
            // L1 – B0: ánh xạ lại toàn bộ danh sách, tạo mới mọi đối tượng.
            _posts.value = buildAll(source)
        }
    }

    private fun buildAll(list: List<Post>): List<PostUi> {
        val now = System.currentTimeMillis()
        val built = list.map { it.toUi(now) }
        return if (flags.t1TargetedUpdate) built.toPersistentList() else built
    }

    private fun Post.toUi(now: Long): PostUi {
        val liked = id in likedIds
        return PostUi(
            id = id,
            kind = kind,
            topic = topic,
            title = title,
            summary = summary,
            author = author,
            tags = ArrayList(tags),
            image = image,
            publishedAt = publishedAt,
            timeLabel = if (flags.t7OffMainThread) relativeTimeLabel(publishedAt, now) else null,
            likes = likes + if (liked) 1 else 0,
            liked = liked,
        )
    }

    companion object {
        /** Dùng chung cho đường B0 (gọi trong Composable) và T3 (gọi trong ViewModel). */
        fun filterAndSort(list: List<PostUi>, query: String, topic: String?): List<PostUi> =
            traced("NF_FilterSort") {
                list.asSequence()
                    .filter { topic == null || it.topic == topic }
                    .filter { query.isBlank() || it.title.contains(query, ignoreCase = true) ||
                        it.summary.contains(query, ignoreCase = true) }
                    .sortedByDescending { it.publishedAt }
                    .toList()
            }
    }
}
