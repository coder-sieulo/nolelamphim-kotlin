package nolelamphim.vercel.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import coil3.compose.AsyncImage
import nolelamphim.vercel.app.data.local.WatchEntry
import nolelamphim.vercel.app.ui.theme.CinemaColors
import nolelamphim.vercel.app.ui.theme.LocalIsTv
import nolelamphim.vercel.app.ui.theme.cinemaFocusable

@Composable
fun ContinueWatchingRow(
    entries: List<WatchEntry>,
    onEntryClick: (WatchEntry) -> Unit,
    modifier: Modifier = Modifier,
    rowFocusRequester: FocusRequester? = null,
    onRowFocused: (() -> Unit)? = null,
    onRowReady: (() -> Unit)? = null,
    onLibrary: (() -> Unit)? = null,
) {
    if (entries.isEmpty()) return

    val isTv = LocalIsTv.current
    if (isTv) {
        TvContinueWatchingRow(entries, onEntryClick, modifier, rowFocusRequester, onRowFocused, onRowReady)
        return
    }
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Xem tiếp", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium,
                color = CinemaColors.Ink)
            if (onLibrary != null) androidx.compose.material3.TextButton(onClick = onLibrary) {
                Text("Thư viện")
            }
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(entries, key = { it.slug }) { entry ->
                WatchTicket(entry, { onEntryClick(entry) }, Modifier.fillParentMaxWidth())
            }
        }
    }
}

@Composable
private fun TvContinueWatchingRow(
    entries: List<WatchEntry>,
    onEntryClick: (WatchEntry) -> Unit,
    modifier: Modifier = Modifier,
    rowFocusRequester: FocusRequester? = null,
    onRowFocused: (() -> Unit)? = null,
    onRowReady: (() -> Unit)? = null,
) {
    val listState = rememberLazyListState()
    var focusedSlug by rememberSaveable { mutableStateOf(entries.first().slug) }
    val restoreSlug = focusedSlug.takeIf { slug -> entries.any { it.slug == slug } } ?: entries.first().slug
    val defaultRequester = remember { FocusRequester() }
    val fallbackRequester = rowFocusRequester ?: defaultRequester
    LaunchedEffect(rowFocusRequester) {
        if (rowFocusRequester == null) return@LaunchedEffect
        val index = entries.indexOfFirst { it.slug == restoreSlug }.coerceAtLeast(0)
        val entry = entries[index]
        val itemKey = "${entry.slug}-${entry.serverIndex}-${entry.episodeIndex}"
        snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 0 }
        if (listState.layoutInfo.visibleItemsInfo.none { it.key == itemKey }) listState.scrollToItem(index)
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.any { it.key == itemKey } }.first { it }
        withFrameNanos { }
        onRowReady?.invoke()
    }
    Column(modifier = modifier.fillMaxWidth()
        .onFocusChanged { if (it.hasFocus) onRowFocused?.invoke() }.focusGroup()) {
        Text(
            text = "Xem tiếp",
            style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
            color = CinemaColors.TvWhite,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
        )
        LazyRow(
            state = listState,
            modifier = Modifier.focusRestorer(fallback = fallbackRequester).focusGroup(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(entries, key = { "${it.slug}-${it.serverIndex}-${it.episodeIndex}" }, contentType = { "tv_continue" }) { entry ->
                TvContinueWatchingCard(
                    entry = entry,
                    onClick = { onEntryClick(entry) },
                    onFocusChanged = { focused -> if (focused) focusedSlug = entry.slug },
                    modifier = Modifier
                        .width(340.dp)
                        .then(if (entry.slug == restoreSlug) Modifier.focusRequester(fallbackRequester) else Modifier),
                )
            }
        }
    }
}

/** Shared by Home and the TV library; unknown duration never shows a fabricated bar. */
@Composable
fun TvContinueWatchingCard(
    entry: WatchEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocusChanged: ((Boolean) -> Unit)? = null,
) {
    WatchTicket(entry, onClick, modifier, onFocusChanged)
}

@Composable
fun WatchTicket(
    entry: WatchEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFocusChanged: ((Boolean) -> Unit)? = null,
) {
    val tv = LocalIsTv.current
    val shape = RoundedCornerShape(5.dp)
    val position = entry.positionMs.coerceAtLeast(0L)
    val progress = if (entry.durationMs > 0L) {
        (position.toDouble() / entry.durationMs).toFloat().coerceIn(0f, 1f)
    } else null
    val episode = entry.episodeName.trim().let { name ->
        when {
            name.isBlank() -> "Tập ${entry.episodeIndex + 1}"
            name.all { it.isDigit() } -> "Tập $name"
            else -> name
        }
    }
    val remainingMs = (entry.durationMs - position).coerceAtLeast(0L)
    val remainingMinutes = remainingMs / 60_000L + if (remainingMs % 60_000L > 0L) 1L else 0L
    val progressLabel = when {
        progress != null -> "Còn $remainingMinutes phút"
        position > 0L -> "Đã xem ${position / 60_000L}:${((position / 1000L) % 60L).toString().padStart(2, '0')}"
        else -> "Xem tiếp"
    }
    val action = if (tv) Modifier.cinemaFocusable(
        onClick = onClick, shape = shape, scaleFocused = 1f, onFocusChanged = onFocusChanged,
    ) else Modifier.clickable(onClick = onClick)
    Row(
        modifier.then(action).clip(shape).background(if (tv) CinemaColors.TvPosterBg else CinemaColors.Ink),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(model = entry.posterUrl, contentDescription = null, contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth(.32f).height(if (tv) 120.dp else 104.dp))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("$episode · $progressLabel", color = CinemaColors.Amber,
                style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(entry.name, color = CinemaColors.Paper, style = MaterialTheme.typography.titleMedium,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (progress != null) {
                Box(Modifier.fillMaxWidth().height(4.dp).background(CinemaColors.TvLine)) {
                    Box(Modifier.fillMaxWidth(progress).height(4.dp).background(CinemaColors.Amber))
                }
            }
        }
        if (!tv) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(9) { Box(Modifier.width(1.dp).height(4.dp).background(CinemaColors.TvMuted)) }
            }
            Icon(Icons.Default.PlayArrow, null, tint = CinemaColors.Amber,
                modifier = Modifier.padding(horizontal = 10.dp).size(24.dp))
        }
    }
}
