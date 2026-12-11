package vn.edu.kma.newsfeed.ui.feed

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import vn.edu.kma.newsfeed.LocalOptFlags
import vn.edu.kma.newsfeed.data.PostKind
import vn.edu.kma.newsfeed.data.legacyTimeLabel
import vn.edu.kma.newsfeed.ui.PostUi
import vn.edu.kma.newsfeed.ui.StablePostUi
import vn.edu.kma.newsfeed.ui.components.NewsIcons
import vn.edu.kma.newsfeed.ui.components.PostImage
import vn.edu.kma.newsfeed.ui.components.RecomposeMarker
import vn.edu.kma.newsfeed.ui.theme.CountStyle
import vn.edu.kma.newsfeed.ui.theme.NewsTheme
import vn.edu.kma.newsfeed.ui.theme.NumeralStyle

/** Điểm vào cho một phần tử danh sách: chọn đường T1A (kiểu ổn định) hay B0. */
@Composable
fun FeedEntry(post: PostUi, index: Int, onLike: (Long) -> Unit, onOpen: (Long) -> Unit) {
    if (LocalOptFlags.current.t1StableType) {
        StableFeedItem(StablePostUi(post), index, onLike, onOpen)
    } else {
        FeedItem(post, index, onLike, onOpen)
    }
}

/** T1A: tham số ổn định nên hàm được bỏ qua khi bài viết không đổi nội dung. */
@Composable
private fun StableFeedItem(item: StablePostUi, index: Int, onLike: (Long) -> Unit, onOpen: (Long) -> Unit) {
    FeedItem(item.ui, index, onLike, onOpen)
}

@Composable
fun FeedItem(post: PostUi, index: Int, onLike: (Long) -> Unit, onOpen: (Long) -> Unit) {
    RecomposeMarker("NF_RC_PostCard")
    val flags = LocalOptFlags.current

    // Hiệu ứng hiện dần khi phần tử xuất hiện.
    // B0 (L6): Modifier.alpha(giá trị) đọc giá trị trong pha Composition nên phần tử bị tính lại
    // ở mọi khung của hiệu ứng, và lớp alpha mặc định có thể phải vẽ qua vùng đệm phụ.
    // T6: đọc trong graphicsLayer { } (pha Drawing) với ModulateAlpha, không cần vùng đệm phụ.
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) { appear.animateTo(1f, tween(durationMillis = 280)) }
    val appearModifier = if (flags.t6ReduceOverdraw) {
        Modifier.graphicsLayer {
            alpha = appear.value
            compositingStrategy = CompositingStrategy.ModulateAlpha
        }
    } else {
        Modifier.alpha(appear.value)
    }

    // B0 (L6): mỗi phần tử tự tô lại màu nền trùng với nền phía sau, tạo thêm lớp vẽ chồng.
    val redundantBackground = if (flags.t6ReduceOverdraw) Modifier
    else Modifier.background(MaterialTheme.colorScheme.background)

    val time = post.timeLabel ?: legacyTimeLabel(post.publishedAt)
    val modifier = Modifier
        .fillMaxWidth()
        .then(redundantBackground)
        .then(appearModifier)
        .testTag("feed_item_$index")
        .clickable(role = Role.Button) { onOpen(post.id) }

    when (post.kind) {
        PostKind.LARGE_IMAGE -> LeadStory(post, time, index, onLike, modifier)
        PostKind.TEXT_ONLY -> BriefStory(post, time, index, onLike, modifier)
        PostKind.AD -> SponsoredCard(post, modifier)
    }
}

@Composable
private fun LeadStory(post: PostUi, time: String, index: Int, onLike: (Long) -> Unit, modifier: Modifier) {
    val flags = LocalOptFlags.current
    Column(modifier) {
        Column(
            Modifier
                .then(if (flags.t6ReduceOverdraw) Modifier else Modifier.background(MaterialTheme.colorScheme.background))
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 14.dp),
        ) {
            post.image?.let {
                PostImage(it, Modifier.fillMaxWidth().height(220.dp).clip(MaterialTheme.shapes.small))
                Spacer(Modifier.height(14.dp))
            }
            Eyebrow(post.topic, time)
            Spacer(Modifier.height(6.dp))
            Text(
                post.title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                post.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        post.author,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(6.dp))
                    TagRow(post.tags)
                }
                LikeButton(post, index, onLike)
            }
        }
        HorizontalDivider(Modifier.padding(horizontal = 20.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun BriefStory(post: PostUi, time: String, index: Int, onLike: (Long) -> Unit, modifier: Modifier) {
    val flags = LocalOptFlags.current
    Column(modifier) {
        Row(
            Modifier
                .then(if (flags.t6ReduceOverdraw) Modifier else Modifier.background(MaterialTheme.colorScheme.background))
                .padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 14.dp),
        ) {
            Text(
                text = "%02d".format((index % 100) + 1),
                style = NumeralStyle,
                color = NewsTheme.colors.numeral,
                modifier = Modifier.width(64.dp),
            )
            Column(Modifier.weight(1f)) {
                Eyebrow(post.topic, time)
                Spacer(Modifier.height(4.dp))
                Text(
                    post.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3, overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        post.author,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    LikeButton(post, index, onLike)
                }
            }
        }
        HorizontalDivider(Modifier.padding(horizontal = 20.dp), thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun SponsoredCard(post: PostUi, modifier: Modifier) {
    Box(modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = NewsTheme.colors.sponsored,
            contentColor = NewsTheme.colors.onSponsored,
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                post.image?.let {
                    PostImage(it, Modifier.size(92.dp).clip(MaterialTheme.shapes.medium))
                    Spacer(Modifier.width(14.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text("TÀI TRỢ", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(post.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(2.dp))
                    Text(post.summary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun Eyebrow(topic: String, time: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(topic.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            "  ·  $time",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TagRow(tags: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        tags.take(3).forEach { tag ->
            Text(
                "#$tag",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier
                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), MaterialTheme.shapes.extraSmall)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun LikeButton(post: PostUi, index: Int, onLike: (Long) -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (post.liked) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "likeScale",
    )
    val tint = if (post.liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button) { onLike(post.id) }
            .testTag("like_$index")
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (post.liked) NewsIcons.HeartFilled else NewsIcons.Heart,
            contentDescription = if (post.liked) "Bỏ thích" else "Thích",
            tint = tint,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale },
        )
        Spacer(Modifier.width(6.dp))
        AnimatedContent(
            targetState = post.likes,
            transitionSpec = {
                val up = targetState > initialState
                (slideInVertically { if (up) it else -it } + fadeIn()) togetherWith
                    (slideOutVertically { if (up) -it else it } + fadeOut())
            },
            label = "likeCount",
        ) { count ->
            Text(count.toString(), style = CountStyle, color = tint)
        }
    }
}
