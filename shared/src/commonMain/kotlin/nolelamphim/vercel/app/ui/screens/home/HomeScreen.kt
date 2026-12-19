package nolelamphim.vercel.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import nolelamphim.vercel.app.data.local.WatchEntry
import nolelamphim.vercel.app.di.AppContainer
import nolelamphim.vercel.app.model.Movie
import nolelamphim.vercel.app.ui.components.FilmShelf
import nolelamphim.vercel.app.ui.components.ShelfKind
import nolelamphim.vercel.app.ui.components.CinemaTicketRow
import nolelamphim.vercel.app.ui.components.ContinueWatchingRow
import nolelamphim.vercel.app.ui.components.EmptyView
import nolelamphim.vercel.app.ui.components.ErrorView
import nolelamphim.vercel.app.ui.components.HeroBannerCarousel
import nolelamphim.vercel.app.ui.components.HomeSkeletonScreen
import nolelamphim.vercel.app.ui.components.MovieRow
import nolelamphim.vercel.app.ui.components.SpotlightMovieCard
import nolelamphim.vercel.app.ui.components.TopRankingRow
import nolelamphim.vercel.app.ui.screens.catalog.CatalogType
import nolelamphim.vercel.app.ui.screens.splash.HeaderLogo
import nolelamphim.vercel.app.ui.theme.LocalSectionTheme
import nolelamphim.vercel.app.ui.theme.SectionThemes
import nolelamphim.vercel.app.ui.theme.CinemaColors
import nolelamphim.vercel.app.ui.theme.LocalIsTv
import nolelamphim.vercel.app.ui.theme.cinemaFocusable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onPlay: (Movie) -> Unit,
    onLibrary: () -> Unit,
    onMovieClick: (Movie) -> Unit,
    onSeeAll: (String) -> Unit,
    onContinueClick: (WatchEntry) -> Unit,
    onOpenSearch: (() -> Unit)? = null,
    onOpenFilter: (() -> Unit)? = null,
    onSearchSubmit: ((String) -> Unit)? = null,
    viewModel: HomeViewModel = viewModel {
        HomeViewModel(AppContainer.movieRepository, AppContainer.localLibrary)
    },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val history by viewModel.continueWatching.collectAsStateWithLifecycle()
    val continueWatching = remember(history) {
        history.filter { it.durationMs <= 0 || it.positionMs.toDouble() / it.durationMs < .95 }
    }
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val isTv = LocalIsTv.current
    if (isTv) {
        nolelamphim.vercel.app.ui.tv.TvHomeLibraryScreen(
            state = state,
            entries = continueWatching,
            onPlay = onPlay,
            onMovieClick = onMovieClick,
            onContinueClick = onContinueClick,
            onSeeAll = onSeeAll,
            onRetry = viewModel::load,
        )
        return
    }
    var isSearchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val waitingForFeed = state.isLoading ||
        (state.latest.isEmpty() && (state.error != null || state.hero == null))
    if (waitingForFeed) {
        Box(Modifier.fillMaxSize()) {
            when {
                state.isLoading -> HomeSkeletonScreen()

                state.error != null && state.latest.isEmpty() -> ErrorView(
                    message = state.error.orEmpty(),
                    onRetry = viewModel::load,
                )

                state.hero == null && state.latest.isEmpty() -> EmptyView(
                    message = "Chưa có phim để hiển thị",
                    actionLabel = "Tải lại",
                    onAction = viewModel::load,
                )
            }
            MobileBrandHeader(onSearch = { onOpenSearch?.invoke() ?: onSearchSubmit?.invoke("") }, onFilter = onOpenFilter)
        }
        return
    }

    val featured = state.cinema.ifEmpty { state.latest }
    val heroMovies = remember(state.hero, featured) {
        (listOfNotNull(state.hero) + featured).distinctBy { it.id }.take(10)
    }
    val topMovies = remember(featured) { featured.take(10) }
    val listState = rememberLazyListState()
    PrefetchHomePosters(state, listState)
    val savedSlugs = remember(favorites) { favorites.map { it.slug }.toSet() }
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = viewModel::refresh,
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaColors.Background),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (heroMovies.isNotEmpty()) {
                    item(key = "row_hero", contentType = "hero_carousel") {
                        HeroBannerCarousel(
                            movies = heroMovies,
                            onMovieClick = onMovieClick,
                            onPlay = onPlay,
                            savedSlugs = savedSlugs,
                            onSave = viewModel::toggleFavorite,
                        )
                    }
                }


                if (continueWatching.isNotEmpty()) {
                    item(key = "row_continue_watching", contentType = "continue_row") {
                        ContinueWatchingRow(
                            entries = continueWatching,
                            onEntryClick = onContinueClick,
                            onLibrary = onLibrary,
                        )
                    }
                }

                if (state.latest.isNotEmpty()) {
                    item(key = "row_latest", contentType = "movie_row") {
                        MovieRow(
                            title = "Mới cập nhật",
                            movies = state.latest,
                            onMovieClick = onMovieClick,
                            onSeeAll = { onSeeAll(CatalogType.LATEST) },
                        )
                    }
                }

                item(key = "row_categories", contentType = "category_row") {
                    QuickCategoryFilterRow(onSelectCategory = onSeeAll)
                }

                if (topMovies.isNotEmpty()) {
                    item(key = "row_top10", contentType = "top10_row") {
                        CompositionLocalProvider(LocalSectionTheme provides SectionThemes.Midnight) {
                            TopRankingRow(
                                title = "Top 10 hôm nay",
                                movies = topMovies,
                                onMovieClick = onMovieClick,
                            )
                        }
                    }
                }

                item(key = "row_topics", contentType = "topics") {
                    MovieTopics(onSeeAll)
                }

                if (state.cinema.isNotEmpty()) {
                    item(key = "row_cinema", contentType = "cinema_tickets") {
                        CinemaTicketRow(
                            movies = state.cinema,
                            onMovieClick = onMovieClick,
                            onSeeAll = { onSeeAll(CatalogType.CINEMA) },
                        )
                    }
                }

                val spotlight = state.singles.firstOrNull() ?: state.latest.getOrNull(2)
                if (spotlight != null) {
                    item(key = "row_spotlight_${spotlight.id}", contentType = "spotlight_card") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                        ) {
                            SpotlightMovieCard(
                                movie = spotlight,
                                onClick = { onMovieClick(spotlight) },
                            )
                        }
                    }
                }

                if (state.series.isNotEmpty()) {
                    item(key = "row_series", contentType = "backdrop_row") {
                        FilmShelf(
                            kind = ShelfKind.Series,
                            movies = state.series,
                            onMovieClick = onMovieClick,
                            onSeeAll = { onSeeAll(CatalogType.SERIES) },
                        )
                    }
                }

                if (state.singles.isNotEmpty()) {
                    item(key = "row_singles", contentType = "singles_row") {
                        FilmShelf(
                            kind = ShelfKind.Singles,
                            movies = state.singles,
                            onMovieClick = onMovieClick,
                            onSeeAll = { onSeeAll(CatalogType.SINGLES) },
                        )
                    }
                }
            }

            // Keep search accessible while browsing the feed.
            MobileBrandHeader(
                onSearch = { isSearchExpanded = !isSearchExpanded },
                onFilter = onOpenFilter,
                modifier = Modifier.align(Alignment.TopCenter),
            )

            // Scrim when search dropdown is open
            if (isSearchExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.65f))
                        .clickable { isSearchExpanded = false },
                )
            }

            // Floating Web-like Search Dropdown Panel
            AnimatedVisibility(
                visible = isSearchExpanded,
                enter = slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 58.dp, start = 16.dp, end = 16.dp),
            ) {
                val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
                HomeSearchDropdown(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    searchHistory = searchHistory,
                    onSearch = { q ->
                        val cleanQuery = q.trim()
                        if (cleanQuery.isNotBlank()) {
                            isSearchExpanded = false
                            if (onSearchSubmit != null) {
                                onSearchSubmit(cleanQuery)
                            } else {
                                onOpenSearch?.invoke()
                            }
                        }
                    },
                    onClose = { isSearchExpanded = false },
                )
            }


        }
    }
}

@Composable
private fun HomeSearchDropdown(
    query: String,
    onQueryChange: (String) -> Unit,
    searchHistory: List<String>,
    onSearch: (String) -> Unit,
    onClose: () -> Unit,
) {
    val trendingTags = listOf(
        "Chiếu rạp",
        "Phim bộ",
        "Phim lẻ",
        "Mới nhất",
        "Anime",
        "Tình cảm",
        "Hành động",
        "Kinh dị",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .shadow(24.dp, RoundedCornerShape(18.dp), spotColor = Color.Black)
            .clip(RoundedCornerShape(18.dp))
            .background(CinemaColors.Surface)
            .border(1.dp, CinemaColors.Ink.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
            .padding(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Header Row: Title & Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(CinemaColors.Primary),
                    )
                    Text(
                        text = "Tìm kiếm phim",
                        style = MaterialTheme.typography.titleMedium,
                        color = CinemaColors.Ink,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(CinemaColors.Ink.copy(alpha = 0.08f))
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Đóng",
                        tint = CinemaColors.Ink.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Input Field with Action Button
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Nhập tên phim, diễn viên, đạo diễn...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaColors.TextMuted,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Tìm kiếm",
                        tint = CinemaColors.Primary,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(end = 6.dp),
                    ) {
                        if (query.isNotBlank()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Xóa",
                                    tint = CinemaColors.TextMuted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CinemaColors.Primary)
                                .clickable { onSearch(query) }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Tìm",
                                style = MaterialTheme.typography.labelMedium,
                                color = CinemaColors.Paper,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CinemaColors.Surface,
                    unfocusedContainerColor = CinemaColors.Surface,
                    focusedBorderColor = CinemaColors.Primary,
                    unfocusedBorderColor = CinemaColors.BorderSubtle,
                    focusedTextColor = CinemaColors.Ink,
                    unfocusedTextColor = CinemaColors.Ink,
                    cursorColor = CinemaColors.Primary,
                ),
            )

            // Trending Suggestions
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Gợi ý thịnh hành",
                    style = MaterialTheme.typography.labelSmall,
                    color = CinemaColors.TextSecondary,
                    fontWeight = FontWeight.SemiBold,
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 2.dp),
                ) {
                    items(trendingTags) { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(CinemaColors.Ink.copy(alpha = 0.07f))
                                .border(1.dp, CinemaColors.Ink.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                                .clickable { onSearch(tag) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = CinemaColors.Ink,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            // Search History
            if (searchHistory.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Tìm kiếm gần đây",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaColors.TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 2.dp),
                    ) {
                        items(searchHistory.take(6)) { historyQuery ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CinemaColors.Surface)
                                    .border(1.dp, CinemaColors.Primary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                                    .clickable { onSearch(historyQuery) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = CinemaColors.Primary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = historyQuery,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CinemaColors.Ink,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val quickCategories by lazy {
    listOf(
        CategoryHubItem("Chiếu rạp", CatalogType.CINEMA, CinemaColors.Primary),
        CategoryHubItem("Phim bộ", CatalogType.SERIES, CinemaColors.NeonCyan),
        CategoryHubItem("Phim lẻ", CatalogType.SINGLES, CinemaColors.NeonViolet),
        CategoryHubItem("Mới nhất", CatalogType.LATEST, CinemaColors.NeonEmerald),
    )
}

@Composable
private fun QuickCategoryFilterRow(
    onSelectCategory: (String) -> Unit,
) {
    // Four fixed shortcuts fit in a single scrollable row without a nested lazy layout.
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        quickCategories.forEach { item ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(CinemaColors.Surface)
                    .border(1.dp, item.accentColor.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                    .cinemaFocusable(
                        onClick = { onSelectCategory(item.type) },
                        shape = RoundedCornerShape(22.dp),
                        scaleFocused = 1.06f,
                    )
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = CinemaColors.Ink,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

private data class CategoryHubItem(
    val label: String,
    val type: String,
    val accentColor: Color,
)

@Composable
private fun MobileBrandHeader(
    onSearch: () -> Unit,
    onFilter: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().background(CinemaColors.Paper).statusBarsPadding().padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
            HeaderLogo(Modifier.width(70.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = "NÔ LỆ LÀM PHIM",
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = CinemaColors.Ink,
            )
            IconButton(onClick = onSearch) { Icon(Icons.Default.Search, "Tìm kiếm", tint = CinemaColors.Ink) }
            if (onFilter != null) IconButton(onClick = onFilter) {
                Icon(Icons.Default.Tune, "Bộ lọc", tint = CinemaColors.Ink)
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(CinemaColors.Ink))
    }
}
