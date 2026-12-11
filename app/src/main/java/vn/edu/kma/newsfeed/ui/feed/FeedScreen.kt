package vn.edu.kma.newsfeed.ui.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import vn.edu.kma.newsfeed.LocalOptFlags
import vn.edu.kma.newsfeed.ui.FeedViewModel
import vn.edu.kma.newsfeed.ui.PostUi
import vn.edu.kma.newsfeed.ui.components.NewsIcons
import vn.edu.kma.newsfeed.ui.components.assetUri

/** Thanh tiêu đề dịch lên khi cuộn xuống và hiện lại khi cuộn lên. */
private class CollapsingHeader(
    val offset: MutableFloatState,
    private val maxOffset: () -> Float,
) : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        offset.floatValue = (offset.floatValue + available.y).coerceIn(-maxOffset(), 0f)
        return Offset.Zero
    }
}

@Composable
fun FeedScreen(
    vm: FeedViewModel,
    onOpen: (Long) -> Unit,
    onOpenConfig: () -> Unit,
) {
    val flags = LocalOptFlags.current
    val posts by vm.posts.collectAsStateWithLifecycle()
    val query by vm.query.collectAsStateWithLifecycle()
    val topic by vm.topic.collectAsStateWithLifecycle()

    // L3 – B0: lọc và sắp xếp ngay trong Composable, chạy lại mỗi lần FeedScreen bị tính lại.
    // T3: lấy kết quả đã tính sẵn từ ViewModel.
    val visible: List<PostUi> = if (flags.t3RememberDerived) {
        vm.visiblePosts.collectAsStateWithLifecycle().value
    } else {
        FeedViewModel.filterAndSort(posts, query, topic)
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerOffset = remember { mutableFloatStateOf(0f) }
    val connection = remember { CollapsingHeader(headerOffset) { headerHeightPx.toFloat() } }
    val onLike = remember(vm) { { id: Long -> vm.onLike(id) } }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .nestedScroll(connection),
    ) {
        FeedList(
            posts = visible,
            listState = listState,
            topPadding = with(density) { headerHeightPx.toDp() },
            onLike = onLike,
            onOpen = onOpen,
        )

        // L2 – B0: đọc độ dịch chuyển trong pha Composition, nên FeedScreen (kéo theo cả phép lọc
        // của L3) bị tính lại ở mọi khung hình khi cuộn.
        // T2: đọc trong graphicsLayer { } (pha Drawing), bỏ qua Composition và Layout.
        val headerModifier = if (flags.t2DeferredReads) {
            Modifier.graphicsLayer { translationY = headerOffset.floatValue }
        } else {
            Modifier.offset(y = with(density) { headerOffset.floatValue.toDp() })
        }
        FeedHeader(
            configLabel = flags.label,
            query = query,
            onQueryChange = vm::onQueryChange,
            topic = topic,
            onTopicChange = vm::onTopicChange,
            onOpenConfig = onOpenConfig,
            modifier = headerModifier.onSizeChanged { headerHeightPx = it.height },
        )

        // Dải nền cố định sau thanh trạng thái: khi header trượt lên, nội dung bài viết
        // không lộ ra dưới giờ và biểu tượng pin. Giống nhau ở mọi cấu hình nên không ảnh hưởng phép đo.
        Box(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(MaterialTheme.colorScheme.background),
        )

        // L3 – B0: đọc trực tiếp chỉ số phần tử đầu tiên, tính lại mỗi khi cuộn qua một phần tử.
        // T3: derivedStateOf chỉ báo thay đổi khi kết quả đúng/sai thực sự đổi.
        val showToTop = if (flags.t3RememberDerived) {
            remember { derivedStateOf { listState.firstVisibleItemIndex > 2 } }.value
        } else {
            listState.firstVisibleItemIndex > 2
        }
        AnimatedVisibility(
            visible = showToTop,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(20.dp),
        ) {
            Surface(
                onClick = {
                    scope.launch {
                        listState.scrollToItem(0)
                        headerOffset.floatValue = 0f
                    }
                },
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("to_top")
                    .semantics { contentDescription = "Lên đầu trang" },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(NewsIcons.ArrowUp, contentDescription = null, modifier = Modifier.size(22.dp))
                }
            }
        }

        if (!vm.loaded.collectAsStateWithLifecycle().value) {
            Text(
                "Đang lên khuôn số báo…",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun FeedList(
    posts: List<PostUi>,
    listState: LazyListState,
    topPadding: androidx.compose.ui.unit.Dp,
    onLike: (Long) -> Unit,
    onOpen: (Long) -> Unit,
) {
    val flags = LocalOptFlags.current
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    if (flags.t5ImageSizing) ImagePrefetcher(posts, listState)

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(top = topPadding, bottom = bottom + 24.dp),
        modifier = Modifier.fillMaxSize().testTag("feed_list"),
    ) {
        if (flags.t4LazyKeys) {
            // T4: khóa ổn định theo id và loại nội dung để Lazy Layout tái sử dụng đúng phần tử.
            itemsIndexed(posts, key = { _, p -> p.id }, contentType = { _, p -> p.kind }) { i, p ->
                FeedEntry(p, i, onLike, onOpen)
            }
        } else {
            // L4 – B0: không có key và contentType.
            itemsIndexed(posts) { i, p -> FeedEntry(p, i, onLike, onOpen) }
        }
    }
}

/** T5: tải trước ảnh của 6 bài tiếp theo theo hướng cuộn. */
@Composable
private fun ImagePrefetcher(posts: List<PostUi>, listState: LazyListState) {
    val context = LocalContext.current
    val density = LocalDensity.current
    // Cùng kích thước với ảnh tin lớn (rộng màn hình trừ lề 2 × 20 dp, cao 220 dp)
    // để yêu cầu tải trước trùng khóa bộ nhớ đệm với yêu cầu hiển thị.
    val widthPx = LocalWindowInfo.current.containerSize.width - with(density) { 40.dp.roundToPx() }
    val heightPx = with(density) { 220.dp.roundToPx() }
    LaunchedEffect(posts, listState) {
        val loader = SingletonImageLoader.get(context)
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { first ->
                posts.drop(first + 1).take(6).forEach { p ->
                    p.image?.let { path ->
                        loader.enqueue(
                            ImageRequest.Builder(context).data(assetUri(path)).size(widthPx, heightPx).build(),
                        )
                    }
                }
            }
    }
}
