package vn.edu.kma.newsfeed

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import vn.edu.kma.newsfeed.data.PostRepository
import vn.edu.kma.newsfeed.ui.FeedViewModel
import vn.edu.kma.newsfeed.ui.detail.DetailScreen
import vn.edu.kma.newsfeed.ui.feed.ConfigSheet
import vn.edu.kma.newsfeed.ui.feed.FeedScreen
import vn.edu.kma.newsfeed.ui.theme.NewsFeedTheme

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalComposeUiApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val flags = OptFlags.fromIntent(intent)
        enableEdgeToEdge()
        // T6: Compose đã tự vẽ nền, nên bỏ nền của cửa sổ để bớt một lớp vẽ chồng.
        if (flags.t6ReduceOverdraw) window.setBackgroundDrawable(null)

        setContent {
            CompositionLocalProvider(LocalOptFlags provides flags) {
                NewsFeedTheme {
                    // testTagsAsResourceId giúp UiAutomator tìm phần tử theo testTag (By.res).
                    androidx.compose.foundation.layout.Box(Modifier.semantics { testTagsAsResourceId = true }) {
                        NewsFeedApp(flags, onApplyConfig = ::restartWith)
                    }
                }
            }
        }
    }

    /** Khởi động lại màn hình với cấu hình mới (dùng khi trình diễn). */
    private fun restartWith(flags: OptFlags) {
        startActivity(
            Intent(this, MainActivity::class.java)
                .putExtra(OptFlags.EXTRA_FLAGS, flags.keys().joinToString(",").ifEmpty { "B0" }),
        )
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }
}

@Composable
private fun NewsFeedApp(flags: OptFlags, onApplyConfig: (OptFlags) -> Unit) {
    val context = LocalContext.current
    val repository = remember { PostRepository(context.assets) }
    val vm: FeedViewModel = viewModel(
        factory = viewModelFactory { initializer { FeedViewModel(repository, flags) } },
    )

    if (flags.t7OffMainThread) {
        LaunchedEffect(Unit) { vm.loadAsync() }
    } else {
        // L7 – B0: đọc và phân tích 500 bài viết ngay trong Composable, trên luồng chính.
        val posts = remember { repository.loadBlocking() }
        LaunchedEffect(posts) { vm.setSource(posts) }
    }

    var openId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showConfig by remember { mutableStateOf(false) }
    val posts by vm.posts.collectAsStateWithLifecycle()
    val opened = openId?.let { id -> posts.firstOrNull { it.id == id } }

    AnimatedContent(
        targetState = opened,
        transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
        contentKey = { it?.id },
        label = "screen",
    ) { post ->
        if (post == null) {
            FeedScreen(vm = vm, onOpen = { openId = it }, onOpenConfig = { showConfig = true })
        } else {
            DetailScreen(post = post, body = vm.bodyOf(post.id), onBack = { openId = null })
        }
    }

    if (showConfig) {
        ConfigSheet(current = flags, onDismiss = { showConfig = false }, onApply = onApplyConfig)
    }
}
