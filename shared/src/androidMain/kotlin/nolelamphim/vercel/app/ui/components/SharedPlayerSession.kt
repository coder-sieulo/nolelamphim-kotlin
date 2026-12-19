package nolelamphim.vercel.app.ui.components

import android.app.ActivityManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory

object SharedPlayerSession {
    private var exoPlayer: ExoPlayer? = null
    private var currentStreamUrl: String? = null
    private var currentSessionKey: String? = null

    private val main = Handler(Looper.getMainLooper())
    private var surfaces = 0
    private var transferring = false
    private val releaseOrphan = Runnable { if (surfaces == 0) forceRelease() }

    init {
        MiniPlayerManager.onRetainSession = {
            transferring = exoPlayer != null
        }
        MiniPlayerManager.onReleaseSession = {
            forceRelease()
        }
    }

    fun getOrCreate(
        context: Context,
        streamUrl: String,
        initialPositionMs: Long = 0L,
        sessionKey: String = streamUrl,
    ): ExoPlayer {
        val existing = exoPlayer
        if (existing != null && currentStreamUrl == streamUrl && currentSessionKey == sessionKey) {
            // Reusing running player session - seamlessly continuous!
            return existing
        }

        // URL changed or player was released: create new
        forceRelease()

        val appContext = context.applicationContext
        val dataSourceFactory = PngWrappedTsDataSource.Factory(
            DefaultDataSource.Factory(appContext),
        )
        val builder = ExoPlayer.Builder(appContext)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setSeekBackIncrementMs(10_000L)
            .setSeekForwardIncrementMs(10_000L)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                /* handleAudioFocus = */ true,
            )

        val activityManager = appContext.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        StreamingBuffer.forStream(streamUrl, activityManager?.isLowRamDevice == true)?.let {
            builder.setLoadControl(it.loadControl())
        }

        try {
            builder.setHandleAudioBecomingNoisy(true)
        } catch (_: Throwable) {
            // Some TV custom ROMs don't support noisy audio receiver
        }

        val newPlayer = builder.build()
        try {
            if (streamUrl.isNotBlank()) {
                newPlayer.setMediaItem(MediaItem.fromUri(streamUrl))
                if (initialPositionMs > 0L) {
                    newPlayer.seekTo(initialPositionMs)
                }
                newPlayer.playWhenReady = true
                newPlayer.prepare()
            }
        } catch (t: Throwable) {
            android.util.Log.e("SharedPlayerSession", "Failed to setMediaItem for $streamUrl", t)
        }

        exoPlayer = newPlayer
        currentStreamUrl = streamUrl
        currentSessionKey = sessionKey
        return newPlayer
    }

    fun attach(player: ExoPlayer) {
        if (player !== exoPlayer) return
        main.removeCallbacks(releaseOrphan)
        surfaces++
        transferring = false
    }

    fun detach(player: ExoPlayer) {
        // The previous episode can dispose after a new one has already started.
        if (player !== exoPlayer || surfaces == 0) return
        surfaces--
        if (surfaces != 0) return
        // Fullscreen swaps surfaces in one Compose transaction. Mini-player navigation
        // may also wait for episode metadata, but an abandoned handoff must expire.
        main.postDelayed(releaseOrphan, if (transferring) 10_000L else 0L)
    }

    fun forceRelease() {
        main.removeCallbacks(releaseOrphan)
        surfaces = 0
        transferring = false
        exoPlayer?.release()
        exoPlayer = null
        currentStreamUrl = null
        currentSessionKey = null
    }

    fun currentPosition(): Long = exoPlayer?.currentPosition?.coerceAtLeast(0L) ?: 0L
    fun duration(): Long = exoPlayer?.duration?.coerceAtLeast(0L) ?: 0L
}
