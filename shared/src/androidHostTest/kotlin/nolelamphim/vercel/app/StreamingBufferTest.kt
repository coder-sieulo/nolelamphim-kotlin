package nolelamphim.vercel.app

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import nolelamphim.vercel.app.ui.components.StreamingBuffer

class StreamingBufferTest {
    @Test
    fun signedPlaylistsUseDevicePolicy() {
        assertEquals(StreamingBuffer.Standard, StreamingBuffer.forStream("https://example.org/main.M3U8?token=1", false))
        assertEquals(StreamingBuffer.LowMemory, StreamingBuffer.forStream("http://example.org/video.m3u8#start", true))
    }

    @Test
    fun unrelatedMediaKeepPlayerDefaults() {
        for (url in listOf("file:///movies/a.m3u8", "https://example.org/movie.mp4?file=x.m3u8", "https://example.org/main.mpd")) {
            assertNull(StreamingBuffer.forStream(url, true))
        }
    }

    @Test
    fun constrainedDevicesReadAheadLess() {
        val low = StreamingBuffer.LowMemory
        val standard = StreamingBuffer.Standard
        assertTrue(low.targetBytes < standard.targetBytes)
        assertTrue(low.maxMs < standard.maxMs)
        for (policy in StreamingBuffer.entries) {
            assertTrue(policy.minMs in 2_000..policy.maxMs)
        }
    }
}
