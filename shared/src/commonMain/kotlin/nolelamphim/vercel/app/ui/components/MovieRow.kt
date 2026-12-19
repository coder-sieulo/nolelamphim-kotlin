package nolelamphim.vercel.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size

import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.platform.LocalDensity

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import nolelamphim.vercel.app.ui.theme.SectionThemes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import nolelamphim.vercel.app.model.Movie
import nolelamphim.vercel.app.ui.theme.LocalSectionTheme
import nolelamphim.vercel.app.ui.theme.CinemaColors
import nolelamphim.vercel.app.ui.theme.LocalIsTv
import nolelamphim.vercel.app.ui.theme.cinemaFocusable


@Composable
fun MovieRow(
    title: String,
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAll: (() -> Unit)? = null,
    rowFocusRequester: FocusRequester? = null,
    onRowFocused: (() -> Unit)? = null,
    onRowReady: (() -> Unit)? = null,
) {
    if (movies.isEmpty()) return

    val isTv = LocalIsTv.current
    if (isTv) {
        TvPosterRow(title, movies, onMovieClick, modifier, onSeeAll, rowFocusRequester, onRowFocused, onRowReady)
        return
    }
    val cardWidth = 136.dp
    val listState = rememberLazyListState()
    val horizontalPadding = if (isTv) 24.dp else 16.dp

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(if (isTv) 21.dp else 18.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isTv) CinemaColors.TvOrange else CinemaColors.Primary),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = CinemaColors.TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            if (onSeeAll != null) {
                Row(
                    modifier = Modifier
                        .cinemaFocusable(
                            onClick = onSeeAll,
                            shape = RoundedCornerShape(8.dp),
                            scaleFocused = 1.05f,
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (isTv) "Khám phá tất cả" else "Xem tất cả",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isTv) Color(0xFF96949A) else CinemaColors.Primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Xem tất cả",
                        tint = if (isTv) Color(0xFF96949A) else CinemaColors.Primary,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }


        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(if (isTv) 16.dp else 12.dp),
        ) {
            items(
                items = movies,
                key = { it.id },
                contentType = { "movie_card" },
            ) { movie ->
                MovieCard(
                    movie = movie,
                    onClick = { onMovieClick(movie) },
                    modifier = Modifier.width(cardWidth),
                )
            }
        }
    }
}

/**
 * Showcase Netflix-style Top 10 Ranking Row with stylized bold rank numbers that glow on focus
 */
@Composable
fun TopRankingRow(
    title: String,
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (movies.isEmpty()) return

    val isTv = LocalIsTv.current
    if (isTv) {
        // The catalogue does not supply a daily ranking signal.
        TvPosterRow("Nổi bật", movies.take(10), onMovieClick, modifier)
        return
    }
    val listState = rememberLazyListState()
    val topMovies = movies.take(10)
    val section = LocalSectionTheme.current
    val horizontalPadding = 18.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(section.background)
            .padding(top = 22.dp, bottom = 26.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(section.accent),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = section.title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                letterSpacing = (-0.5).sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "TOP 10",
                style = MaterialTheme.typography.labelSmall,
                color = section.accent,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp,
            )
        }

        Spacer(Modifier.height(12.dp))
        LazyRow(
            state = listState,
            contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            itemsIndexed(
                items = topMovies,
                key = { _, movie -> movie.id },
                contentType = { _, _ -> "ranking_card" },
            ) { index, movie ->
                TopRankingItem(
                    rank = index + 1,
                    movie = movie,
                    onClick = { onMovieClick(movie) },
                    isTv = isTv,
                )
            }
        }
    }
}

@Composable
private fun TopRankingItem(
    rank: Int,
    movie: Movie,
    onClick: () -> Unit,
    isTv: Boolean,
) {
    val section = LocalSectionTheme.current
    var isCardFocused by remember { mutableStateOf(false) }

    val rankScale by animateFloatAsState(
        targetValue = if (isCardFocused) (if (isTv) 1.14f else 1.08f) else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "rank-scale",
    )

    Box(
        modifier = Modifier.width(if (isTv) 200.dp else 182.dp),
    ) {
        val fontSize = if (isTv) 104.sp else 96.sp
        val lineHeight = if (isTv) 98.sp else 92.sp

        val rankModifier = Modifier
            .align(Alignment.BottomStart)
            .offset(x = (-6).dp, y = (-58).dp)
            .zIndex(2f)
            .graphicsLayer {
                scaleX = rankScale
                scaleY = rankScale
            }

        val rankStyle = MaterialTheme.typography.displayLarge.copy(
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            lineHeight = lineHeight,
            drawStyle = Stroke(
                width = with(LocalDensity.current) {
                    3.dp.toPx()
                },
                join = StrokeJoin.Round,
            ),
        )
        Box(modifier = rankModifier) {
            Text(
                text = rank.toString(),
                style = rankStyle.copy(
                    shadow = Shadow(
                        color = section.accent.copy(alpha = 0.75f),
                        offset = Offset.Zero,
                        blurRadius = 18f,
                    ),
                ),
                color = section.accent,
                maxLines = 1,
                modifier = Modifier
                    .offset(x = 4.dp, y = 5.dp)
                    .clearAndSetSemantics { },
            )
            Text(
                text = rank.toString(),
                style = rankStyle,
                color = section.title,
                maxLines = 1,
            )
        }

        // Movie Card sitting slightly shifted over the rank number
        Box(
            modifier = Modifier
                .width(if (isTv) 160.dp else 148.dp)
                .align(Alignment.CenterEnd),
        ) {
            MovieCard(
                movie = movie,
                onClick = onClick,
                onFocusChanged = { isCardFocused = it },
                modifier = Modifier.fillMaxWidth(),
            )

            // Top-left Cinefy Rank Badge for Top 3 movies on TV
            if (isTv && rank <= 3) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(CinemaColors.TvRankGradient)
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "#$rank",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF201108),
                    )
                }
            }
        }
    }
}

internal enum class ShelfKind(val title: String) {
    Series("Phim bộ"),
    Singles("Phim lẻ đặc sắc"),
}

@Composable
internal fun FilmShelf(
    kind: ShelfKind,
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    onSeeAll: () -> Unit,
) {
    if (movies.isEmpty()) return
    val series = kind == ShelfKind.Series
    val theme = if (series) SectionThemes.Series else SectionThemes.Singles
    CompositionLocalProvider(LocalSectionTheme provides theme) {
        Column(Modifier.fillMaxWidth().background(theme.background).padding(vertical = 6.dp)) {
            if (!series) {
                Column(Modifier.padding(horizontal = 18.dp)) {
                    Spacer(Modifier.fillMaxWidth().height(2.dp).background(theme.title))
                    Spacer(Modifier.height(3.dp))
                    Spacer(Modifier.fillMaxWidth().height(1.dp).background(theme.title))
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 18.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    kind.title, modifier = Modifier.weight(1f),
                    color = if (series) theme.accent else theme.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp,
                )
                TextButton(onClick = onSeeAll) {
                    Text("Xem tất cả", color = theme.accent, fontWeight = FontWeight.Bold)
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(if (series) 8.dp else 12.dp),
            ) {
                items(movies, key = { it.slug }) { movie ->
                    if (series) {
                        BackdropMovieCard(movie, { onMovieClick(movie) }, Modifier.width(224.dp))
                    } else {
                        MovieCard(movie, { onMovieClick(movie) }, Modifier.width(128.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TvPosterRow(
    title: String,
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier = Modifier,
    onSeeAll: (() -> Unit)? = null,
    rowFocusRequester: FocusRequester? = null,
    onRowFocused: (() -> Unit)? = null,
    onRowReady: (() -> Unit)? = null,
) {
    val listState = rememberLazyListState()
    var focusedSlug by rememberSaveable { mutableStateOf(movies.first().slug) }
    val restoreSlug = focusedSlug.takeIf { slug -> movies.any { it.slug == slug } } ?: movies.first().slug
    val defaultRequester = remember { FocusRequester() }
    val fallbackRequester = rowFocusRequester ?: defaultRequester
    LaunchedEffect(rowFocusRequester) {
        if (rowFocusRequester == null) return@LaunchedEffect
        val index = movies.indexOfFirst { it.slug == restoreSlug }.coerceAtLeast(0)
        val itemKey = movies[index].id
        snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 0 }
        if (listState.layoutInfo.visibleItemsInfo.none { it.key == itemKey }) listState.scrollToItem(index)
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.any { it.key == itemKey } }.first { it }
        withFrameNanos { }
        onRowReady?.invoke()
    }
    Column(
        modifier = modifier.fillMaxWidth()
            .onFocusChanged { if (it.hasFocus) onRowFocused?.invoke() }.focusGroup()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                color = CinemaColors.TvWhite,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (onSeeAll != null) {
                Text(
                    text = "Xem tất cả",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                    color = CinemaColors.TvMuted,
                    modifier = Modifier
                        .cinemaFocusable(
                            onClick = onSeeAll,
                            shape = RoundedCornerShape(8.dp),
                            scaleFocused = 1f,
                            focusedBorderColor = CinemaColors.Amber,
                        )
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                )
            }
        }
        LazyRow(
            state = listState,
            modifier = Modifier.focusRestorer(fallback = fallbackRequester).focusGroup(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(movies, key = { it.id }, contentType = { "tv_poster" }) { movie ->
                MovieCard(
                    movie = movie,
                    onClick = { onMovieClick(movie) },
                    onFocusChanged = { focused -> if (focused) focusedSlug = movie.slug },
                    modifier = Modifier
                        .width(152.dp)
                        .then(if (movie.slug == restoreSlug) Modifier.focusRequester(fallbackRequester) else Modifier),
                )
            }
        }
    }
}
