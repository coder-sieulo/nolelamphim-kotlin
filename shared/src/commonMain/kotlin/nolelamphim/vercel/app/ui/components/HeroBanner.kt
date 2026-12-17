package nolelamphim.vercel.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import nolelamphim.vercel.app.model.Movie
import nolelamphim.vercel.app.ui.theme.CinemaColors
import nolelamphim.vercel.app.ui.tv.TvActionButton

import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.clip
import androidx.compose.ui.util.lerp
import kotlin.math.absoluteValue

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
        HorizontalPager(state = pager, modifier = Modifier.padding(top = 10.dp)) { page ->
            val movie = movies[page]
            val pageOffset = (
                    (pager.currentPage - page)
                            + pager.currentPageOffsetFraction
                    )

            val fraction = 1f - pageOffset
                .absoluteValue
                .coerceIn(0f, 1f)
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .aspectRatio(1.5f)
                        .graphicsLayer {
                            val scale = lerp(
                                0.88f,
                                1f,
                                fraction
                            )

                            scaleX = scale
                            scaleY = scale

                            rotationZ = pageOffset * -4f

                            alpha = lerp(
                                0.55f,
                                1f,
                                fraction
                            )

                            shadowElevation = 8.dp.toPx()

                            shape = RoundedCornerShape(8.dp)
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onMovieClick(movie)
                        },
                ) {
                    AsyncImage(
                        model = movie.thumbUrl ?: movie.posterUrl,
                        contentDescription = movie.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .background(CinemaColors.SurfaceElevated)
                            .graphicsLayer {
                                translationX = pageOffset * size.width * 0.12f

                                val zoom = lerp(
                                    1.28f,
                                    1.05f,
                                    fraction
                                )

                                scaleX = zoom
                                scaleY = zoom
                            },
                    )

                    Text(
                        text = "35 MM",
                        color = CinemaColors.Paper,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .background(CinemaColors.Vermilion)
                            .padding(
                                horizontal = 10.dp,
                                vertical = 5.dp
                            )
                    )
                }
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        movie.name, Modifier.weight(1f).clickable { onMovieClick(movie) },
                        style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold,
                        maxLines = 2, overflow = TextOverflow.Ellipsis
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
                if (details.isNotEmpty()) Text(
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
