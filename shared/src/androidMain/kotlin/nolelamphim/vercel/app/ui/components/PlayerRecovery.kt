package nolelamphim.vercel.app.ui.components

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.HttpDataSource
import kotlinx.coroutines.delay

internal fun Context.hasPlaybackNetwork(): Boolean {
    val manager = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
    val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}

private fun PlaybackException.canRetrySource(): Boolean {
    if (errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS) {
        val status = (cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode ?: return true
        return status == 408 || status == 429 || status >= 500
    }
    return errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
        errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ||
        errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED ||
        errorCode == PlaybackException.ERROR_CODE_TIMEOUT
}

private fun PlaybackException.isSourceError(): Boolean =
    canRetrySource() || errorCode in 2000..3999 ||
        errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED

/** Runs only after Media3 gives up. The effect is cancelled on background, disposal or a new session. */
@Composable
internal fun rememberRecoveryMessage(
    player: Player,
    failure: PlaybackException?,
    foreground: Boolean,
    playing: Boolean,
    onSourceFailed: ((Long) -> Boolean)?,
): String? {
    val app = LocalContext.current.applicationContext
    val failover by rememberUpdatedState(onSourceFailed)
    var retries by remember(player) { mutableStateOf(0) }
    var message by remember(player, failure) { mutableStateOf<String?>(null) }
    LaunchedEffect(player, playing) {
        if (playing) {
            delay(15_000)
            if (player.isPlaying) retries = 0
        }
    }
    LaunchedEffect(player, failure, foreground) {
        message = null
        if (failure == null || !foreground || !failure.isSourceError() || !player.playWhenReady) return@LaunchedEffect
        // No network listeners retained by the Activity. Poll only while playback is interrupted.
        var disconnected = false
        while (!app.hasPlaybackNetwork()) {
            disconnected = true
            message = "Mất kết nối. Đang chờ mạng trở lại…"
            delay(1_000)
            if (!player.playWhenReady || player.playerError !== failure) return@LaunchedEffect
        }
        if (disconnected || (failure.canRetrySource() && retries < 2)) {
            message = "Đang kết nối lại…"
            if (!disconnected) delay(1_000L shl retries)
            if (player.playerError !== failure || !player.playWhenReady) return@LaunchedEffect
            if (!disconnected) retries++
            player.prepare()
        } else if (player.playerError === failure && player.playWhenReady) {
            message = if (failover?.invoke(player.currentPosition.coerceAtLeast(0)) == true) {
                "Đang chuyển nguồn phát…"
            } else null
        }
    }
    return message
}
