package nolelamphim.vercel.app.ui.components

import androidx.media3.exoplayer.DefaultLoadControl

/** Bound read-ahead when browsing episodes. Byte targets are soft limits, not heap caps. */
internal enum class StreamingBuffer(val minMs: Int, val maxMs: Int, val targetBytes: Int) {
    Standard(12_000, 24_000, 32 * 1024 * 1024),
    LowMemory(8_000, 16_000, 16 * 1024 * 1024);

    fun loadControl(): DefaultLoadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMsForStreaming(
            minMs, maxMs,
            DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
            DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
        )
        .setTargetBufferBytes(targetBytes)
        .build()

    companion object {
        fun forStream(url: String, lowRam: Boolean): StreamingBuffer? {
            // Preserve Media3 defaults for local files, progressive video and DASH.
            val path = url.substringBefore('?').substringBefore('#')
            if (!path.endsWith(".m3u8", ignoreCase = true)) return null
            if (!path.startsWith("https://", true) && !path.startsWith("http://", true)) return null
            return if (lowRam) LowMemory else Standard
        }
    }
}
