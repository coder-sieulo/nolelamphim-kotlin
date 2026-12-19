package nolelamphim.vercel.app

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import nolelamphim.vercel.app.ui.components.MiniPlayerData
import nolelamphim.vercel.app.ui.components.MiniPlayerManager

class MiniPlayerManagerTest {
    private val manager = MiniPlayerManager
    private fun episode(index: Int) =
        MiniPlayerData("probe", 0, index, "Movie", "Episode", null, "url-$index", null, 100L)

    @AfterTest
    fun cleanUp() {
        manager.close()
        repeat(33) { manager.consumeResumePosition("probe", 0, it) }
    }

    @Test
    fun progressDoesNotReplaceOverlayAndExpandsAtLatestPosition() {
        val data = episode(0)
        manager.minimize(data)
        manager.updatePosition(data, 2_000)
        assertSame(data, manager.activePlayer)
        manager.expand()
        assertEquals(2_000L, manager.consumeResumePosition("probe", 0, 0))
        assertEquals(0L, manager.consumeResumePosition("probe", 0, 0))
    }

    @Test
    fun lateCallbackCannotOverwriteNextEpisode() {
        val first = episode(0)
        val second = episode(1)
        manager.minimize(first)
        manager.minimize(second)
        manager.updatePosition(second, 3_000)
        manager.updatePosition(first, 9_000)
        manager.close()
        assertEquals(3_000L, manager.getResumePosition("probe", 0, 1))
    }

    @Test
    fun oldestHandoffsExpireAndRestartClearsStalePosition() {
        repeat(33) { manager.minimize(episode(it)) }
        assertEquals(0L, manager.getResumePosition("probe", 0, 0))
        assertEquals(100L, manager.getResumePosition("probe", 0, 1))
        manager.minimize(episode(1).copy(positionMs = 0))
        assertEquals(0L, manager.getResumePosition("probe", 0, 1))
    }
}
