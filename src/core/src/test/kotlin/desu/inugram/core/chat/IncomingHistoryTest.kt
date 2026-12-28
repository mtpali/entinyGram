package desu.inugram.core.chat

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IncomingHistoryTest {
    @Test fun delayedPushCanOnlyAdvanceTheExpectedId() {
        val history = IncomingHistory()
        history.note(7, 42, 100)
        history.note(7, 40, 101)
        assertTrue(history.behind(7, 41, 41, 102))
        assertFalse(history.behind(7, 42, 42, 103))
        assertFalse(history.behind(7, 41, 41, 104))
        assertTrue(history.behind(7, 41, 43, 105))
    }

    @Test fun hintsAreTemporaryAndScopedToOneAccountAndPeer() {
        val history = IncomingHistory()
        history.note(7, 43, 0)
        assertTrue(history.hasRecent(7, 10))
        assertFalse(history.hasRecent(7, 900000))
        assertFalse(history.behind(8, 41, 41, 10))
        assertFalse(IncomingHistory().behind(7, 41, 41, 10))
        assertFalse(history.behind(7, 41, 41, 900000))
        history.note(7, 44, 900001)
        history.clear()
        assertFalse(history.behind(7, 41, 41, 900002))
        assertFalse(history.behind(-7, 41, 42, 10))
        assertFalse(history.behind(7, 0, 42, 10))
    }
}
