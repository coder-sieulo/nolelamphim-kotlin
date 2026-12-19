package nolelamphim.vercel.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class VideoResizeMode(val displayName: String) {
    FIT("16:9 Chuẩn"),
    FILL("Kéo dãn"),
    ZOOM("Thu phóng 21:9"),
}

/**
 * @param url media URL a platform player can open directly (native playback).
 * @param fallbackUrl original embed page, used when [url] cannot be played natively.
 * @param initialPositionMs playback offset in milliseconds to seek to on start.
 * @param showControls whether to display the player transport bar and overlays.
 * @param onPositionChanged callback invoked periodically and on exit with current position & total duration.
 */
@Composable
expect fun VideoPlayer(
    url: String,
    fallbackUrl: String? = null,
    modifier: Modifier = Modifier,
    playbackSpeed: Float = 1f,
    resizeMode: VideoResizeMode = VideoResizeMode.FIT,
    seekDelta: Long = 0L,
    initialPositionMs: Long = 0L,
    showControls: Boolean = true,
    onPositionChanged: ((currentMs: Long, durationMs: Long) -> Unit)? = null,
    controller: PlaybackController? = null,
    allowEmbeddedPlayback: Boolean = true,
    onPlaybackStopped: (() -> Unit)? = null,
    onSourceFailed: ((positionMs: Long) -> Boolean)? = null,
)
