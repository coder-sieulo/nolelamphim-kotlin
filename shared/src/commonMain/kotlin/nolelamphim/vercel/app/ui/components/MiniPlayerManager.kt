package nolelamphim.vercel.app.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class MiniPlayerData(
    val slug: String,
    val serverIndex: Int,
    val episodeIndex: Int,
    val movieName: String,
    val episodeName: String,
    val posterUrl: String?,
    val playbackUrl: String,
    val embedUrl: String?,
    val positionMs: Long = 0L,
)

object MiniPlayerManager {
    var activePlayer by mutableStateOf<MiniPlayerData?>(null)
        private set

    // Short-lived handoff positions only. Long-term history belongs to LocalLibrary.
    private const val MAX_HANDOFFS = 32
    private val resumePositions = linkedMapOf<String, Long>()

    var onRetainSession: (() -> Unit)? = null
    var onReleaseSession: (() -> Unit)? = null

    fun minimize(data: MiniPlayerData) {
        onRetainSession?.invoke()
        activePlayer = data
        if (data.positionMs <= 0L) {
            resumePositions.remove("${data.slug}/${data.serverIndex}/${data.episodeIndex}")
        } else {
            setResumePosition(data.slug, data.serverIndex, data.episodeIndex, data.positionMs)
        }
    }

    fun expand() {
        onRetainSession?.invoke()
        activePlayer = null
    }

    // Position is not rendered by the floating UI. Updating activePlayer here
    // would recompose the navigation overlay on every playback tick.
    fun updatePosition(source: MiniPlayerData, positionMs: Long) {
        if (activePlayer !== source) return
        setResumePosition(source.slug, source.serverIndex, source.episodeIndex, positionMs)
    }

    private fun setResumePosition(slug: String, serverIndex: Int, episodeIndex: Int, positionMs: Long) {
        if (positionMs <= 0L) return
        val key = "$slug/$serverIndex/$episodeIndex"
        resumePositions.remove(key)
        resumePositions[key] = positionMs
        if (resumePositions.size > MAX_HANDOFFS) resumePositions.remove(resumePositions.keys.first())
    }

    fun consumeResumePosition(slug: String, serverIndex: Int, episodeIndex: Int): Long {
        val key = "$slug/$serverIndex/$episodeIndex"
        return resumePositions.remove(key) ?: 0L
    }

    fun getResumePosition(slug: String, serverIndex: Int, episodeIndex: Int): Long {
        val key = "$slug/$serverIndex/$episodeIndex"
        return resumePositions[key] ?: 0L
    }

    fun close() {
        activePlayer = null
        onReleaseSession?.invoke()
    }
}
