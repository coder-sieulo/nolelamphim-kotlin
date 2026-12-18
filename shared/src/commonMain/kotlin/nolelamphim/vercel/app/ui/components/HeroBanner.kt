package nolelamphim.vercel.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import kotlin.math.absoluteValue
import nolelamphim.vercel.app.model.Movie
import nolelamphim.vercel.app.ui.theme.CinemaColors
import nolelamphim.vercel.app.ui.tv.TvActionButton

@Composable
fun HeroBannerCarousel(
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    onPlay: (Movie) -> Unit,
    savedSlugs: Set<String>,
    onSave: (Movie) -> Unit,
) {
    if (movies.isEmpty()) return
    val pager = rememberPagerState(pageCount = { movies.size })
    Column(Modifier.statusBarsPadding().padding(top = 68.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), Arrangement.SpaceBetween) {
            Text("Phim chọn lọc", color = CinemaColors.Primary, style = MaterialTheme.typography.labelMedium)
            Text("${pager.currentPage + 1} / ${movies.size}", style = MaterialTheme.typography.labelMedium)
        }
        StackedPosterCarousel(movies, pager, onMovieClick)
        val movie = movies[pager.currentPage.coerceIn(movies.indices)]
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    movie.name, Modifier.weight(1f).clickable { onMovieClick(movie) },
                    style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold,
                    minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                val saved = movie.slug in savedSlugs
                IconButton(onClick = { onSave(movie) }) {
                    Icon(
                        if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        if (saved) "Bỏ lưu" else "Lưu phim",
                        tint = CinemaColors.Vermilion,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            val details = listOfNotNull(
                movie.year?.takeIf { it > 0 }?.toString(),
                movie.originName.takeIf { it.isNotBlank() && it != movie.name })
            Text(
                details.joinToString("   /   "), color = CinemaColors.TextSecondary,
                maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium
            )
            Row(
                Modifier.padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Button(
                    onClick = { onPlay(movie) }, modifier = Modifier.weight(2f).heightIn(min = 52.dp),
                    shape = RoundedCornerShape(5.dp), contentPadding = PaddingValues(8.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Xem phim", fontWeight = FontWeight.Bold)
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(Modifier.fillMaxWidth().height(26.dp)) {
                        // Decorative ticket motif, derived from this title's identifier.
                        val bits = movie.slug.hashCode()
                        val unit = size.width / 64
                        repeat(32) { i ->
                            val x = (2 * i + 1) * unit
                            drawLine(
                                CinemaColors.Ink, Offset(x, 0f), Offset(x, size.height),
                                unit * if (((bits ushr i) and 1) == 1) 1.5f else .7f
                            )
                        }
                    }
                    Text("NLLP  ${movie.id}", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun StackedPosterCarousel(
    movies: List<Movie>,
    pager: PagerState,
    onMovieClick: (Movie) -> Unit,
) {
    val cardShape = RoundedCornerShape(8.dp)
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp)
            .padding(top = 34.dp, bottom = 10.dp)
            .heightIn(max = 300.dp).aspectRatio(1.5f)
    ) {
        val current = pager.currentPage
        // Keep the outgoing ticket and precompose the next back layer during a swipe.
        for (index in maxOf(0, current - 1)..minOf(movies.lastIndex, current + 3)) {
            val movie = movies[index]
            key(movie.slug, index) {
                Box(
                    Modifier.matchParentSize().zIndex(-index.toFloat())
                        .graphicsLayer {
                            val offset = index - pager.currentPage - pager.currentPageOffsetFraction
                            val depth = offset.coerceIn(0f, 2f)
                            val exit = (-offset).coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(.5f, .8f)
                            scaleX = 1f - depth * .045f
                            scaleY = scaleX
                            translationY = -depth * 18.dp.toPx()
                            translationX = depth * 8.dp.toPx() - exit * size.width * 1.25f
                            rotationZ = depth * 1.2f - exit * 8f
                            alpha = (3f - offset).coerceIn(0f, 1f) * (1f - depth * .18f)
                            shadowElevation = (9f - depth * 3f).dp.toPx()
                            shape = cardShape
                            clip = true
                        }
                        .background(CinemaColors.SurfaceElevated)
                        .border(2.dp, CinemaColors.Paper, cardShape)
                ) {
                    AsyncImage(
                        model = movie.thumbUrl ?: movie.posterUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().graphicsLayer {
                            val offset = (index - pager.currentPage - pager.currentPageOffsetFraction)
                                .coerceIn(-1f, 1f)
                            translationX = -offset * size.width * .08f
                            scaleX = lerp(1.03f, 1.2f, offset.absoluteValue)
                            scaleY = scaleX
                        }
                    )
                    Text(
                        "35 MM", color = CinemaColors.Paper,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.clearAndSetSemantics {}
                            .background(CinemaColors.Vermilion)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
        // The pager handles gestures and accessibility without clipping the stack.
        HorizontalPager(state = pager, modifier = Modifier.matchParentSize().zIndex(1f)) { page ->
            val movie = movies[page]
            Box(Modifier.fillMaxSize().clickable { onMovieClick(movie) }
                .semantics { contentDescription = movie.name })
        }
    }
}

@Composable
fun HeroBanner(
    movie: Movie,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    onPlay: ((Movie) -> Unit)? = null,
    playModifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth().heightIn(min = 300.dp).background(CinemaColors.TvBackground)) {
        AsyncImage(
            model = movie.thumbUrl ?: movie.posterUrl, contentDescription = null,
            contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize()
        )
        Box(
            Modifier.matchParentSize().background(
                Brush.horizontalGradient(
                    0f to CinemaColors.TvBackground, .38f to CinemaColors.TvBackground.copy(alpha = .92f),
                    .88f to CinemaColors.TvBackground.copy(alpha = .08f)
                )
            )
        )
        Column(
            Modifier.align(Alignment.CenterStart).fillMaxWidth(.62f).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Phim chọn lọc", color = CinemaColors.Amber, style = MaterialTheme.typography.titleMedium)
            Text(
                movie.name, color = CinemaColors.Paper, style = MaterialTheme.typography.headlineLarge,
                fontSize = 40.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            val metadata = listOfNotNull(
                movie.year?.takeIf { it > 0 }?.toString(),
                movie.originName.takeIf { it.isNotBlank() && it != movie.name })
            if (metadata.isNotEmpty()) Text(
                metadata.joinToString("   ·   "), color = CinemaColors.TvMuted,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (onPlay != null) TvActionButton(
                    "Xem phim", { onPlay(movie) }, playModifier,
                    icon = Icons.Default.PlayArrow, primary = true
                )
                TvActionButton("Chi tiết", { onMovieClick(movie) }, primary = onPlay == null)
            }
        }
    }
}
