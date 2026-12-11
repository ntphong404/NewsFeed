package vn.edu.kma.newsfeed.ui.detail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import vn.edu.kma.newsfeed.data.legacyTimeLabel
import vn.edu.kma.newsfeed.ui.PostUi
import vn.edu.kma.newsfeed.ui.components.NewsIcons
import vn.edu.kma.newsfeed.ui.components.PostImage
import vn.edu.kma.newsfeed.ui.theme.NewsTheme

@Composable
fun DetailScreen(post: PostUi, body: List<String>, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("detail"),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
        ) {
            post.image?.let { PostImage(it, Modifier.fillMaxWidth().height(300.dp)) }
            Column(Modifier.padding(horizontal = 22.dp)) {
                Spacer(Modifier.height(if (post.image == null) 96.dp else 22.dp))
                Text(post.topic.uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                Text(post.title, style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(28.dp).height(2.dp).background(NewsTheme.colors.rule))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "${post.author}  ·  ${post.timeLabel ?: legacyTimeLabel(post.publishedAt)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(22.dp))
                Text(
                    post.summary,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(18.dp))
                body.forEachIndexed { i, paragraph ->
                    Text(
                        text = if (i == 0) dropCap(paragraph) else buildAnnotatedString { append(paragraph) },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(14.dp))
                }
                Spacer(Modifier.height(40.dp))
            }
        }

        // Nút quay lại nổi trên ảnh, nền giấy để luôn đọc được trên mọi ảnh.
        Surface(
            onClick = onBack,
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
            contentColor = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .statusBarsPadding()
                .padding(14.dp)
                .size(48.dp)
                .testTag("back"),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(NewsIcons.ArrowBack, contentDescription = "Quay lại", modifier = Modifier.size(22.dp))
            }
        }
    }
}

/** Chữ cái đầu đoạn phóng to, đậm, như cách mở bài của báo in. */
@Composable
private fun dropCap(text: String) = buildAnnotatedString {
    if (text.isEmpty()) return@buildAnnotatedString
    withStyle(SpanStyle(fontSize = 44.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)) {
        append(text.first())
    }
    append(text.substring(1))
}
