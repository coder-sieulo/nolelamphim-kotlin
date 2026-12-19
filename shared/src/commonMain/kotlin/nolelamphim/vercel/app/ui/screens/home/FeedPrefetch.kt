package nolelamphim.vercel.app.ui.screens.home

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.size.Precision
import coil3.size.Scale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

// Warm only the first few distinct images. Never enqueue a whole catalogue or
// precompose offscreen rows just to download images.
@Composable
internal fun PrefetchHomePosters(state: HomeUiState, feed: LazyListState) {
    val context = LocalPlatformContext.current
    val density = LocalDensity.current
    LaunchedEffect(context, density, feed, state.latest, state.cinema, state.series, state.singles) {
        val loader = SingletonImageLoader.get(context)
        val seen = mutableSetOf<String>()
        suspend fun warm(url: String?, width: Int, height: Int) {
            if (url.isNullOrBlank() || !seen.add(url)) return
            snapshotFlow { feed.isScrollInProgress }.first { !it }
            val request = ImageRequest.Builder(context)
                .data(url)
                .size(with(density) { width.dp.roundToPx() }, with(density) { height.dp.roundToPx() })
                .scale(Scale.FILL)
                .precision(Precision.INEXACT)
                .build()
            loader.execute(request)
        }
        delay(650)
        for (movie in state.latest.take(3)) warm(movie.posterUrl ?: movie.thumbUrl, 136, 204)
        for (movie in state.cinema.take(3)) warm(movie.posterUrl ?: movie.thumbUrl, 148, 222)
        for (movie in state.series.take(2)) warm(movie.thumbUrl ?: movie.posterUrl, 224, 126)
        for (movie in state.singles.take(3)) warm(movie.posterUrl ?: movie.thumbUrl, 128, 192)
    }
}
