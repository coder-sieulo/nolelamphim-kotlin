package nolelamphim.vercel.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString

@Suppress("DEPRECATION")
@Composable
internal fun rememberCopyMovieLink(slug: String, notify: (String) -> Unit): () -> Unit {
    val clipboard = LocalClipboardManager.current
    return {
        clipboard.setText(AnnotatedString("https://nolelamphim.vercel.app/phim/$slug"))
        notify("Đã sao chép liên kết phim")
    }
}
