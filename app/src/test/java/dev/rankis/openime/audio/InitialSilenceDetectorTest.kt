package dev.rankis.openime.audio

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InitialSilenceDetectorTest {
    @Test fun isolatedNoiseDoesNotPreventTimeout() {
        val detector = InitialSilenceDetector(5)
        assertFalse(detector.expired(0, 0))
        assertFalse(detector.expired(8_000, 5_000))
        assertTrue(detector.expired(0, 5_040))
    }

    @Test fun sustainedActivityDisarmsTimeoutForRestOfRecording() {
        val detector = InitialSilenceDetector(3)
        assertFalse(detector.expired(1_200, 120))
        assertFalse(detector.expired(700, 240))
        assertFalse(detector.expired(0, 60_000))
    }

    @Test fun disabledTimeoutAllowsIndefiniteSilence() {
        assertFalse(InitialSilenceDetector(0).expired(0, 600_000))
    }
}
