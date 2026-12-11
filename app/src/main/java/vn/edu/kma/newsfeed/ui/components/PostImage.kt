package vn.edu.kma.newsfeed.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import coil3.compose.AsyncImage
import vn.edu.kma.newsfeed.LocalOptFlags
import vn.edu.kma.newsfeed.data.traced

fun assetUri(path: String) = "file:///android_asset/$path"

/**
 * Ảnh bìa của bài viết.
 *  - B0 (L5): giải mã bằng BitmapFactory ngay trong Composable, tức trên luồng chính, ở độ phân
 *    giải gốc 2000 × 1500 và không có bộ nhớ đệm. Phần tử cuộn ra khỏi màn hình rồi quay lại
 *    sẽ phải giải mã lại.
 *  - T5: Coil giải mã trên luồng nền, theo kích thước hiển thị, có bộ nhớ đệm RAM và đĩa.
 */
@Composable
fun PostImage(path: String, modifier: Modifier = Modifier) {
    val placeholder = MaterialTheme.colorScheme.surfaceContainer
    if (LocalOptFlags.current.t5ImageSizing) {
        AsyncImage(
            model = assetUri(path),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.background(placeholder),
        )
    } else {
        val context = LocalContext.current
        val bitmap = remember(path) {
            traced("NF_DecodeFullSize") {
                context.assets.open(path).use { BitmapFactory.decodeStream(it) }.asImageBitmap()
            }
        }
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    }
}
