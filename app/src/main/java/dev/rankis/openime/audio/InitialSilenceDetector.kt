package dev.rankis.openime.audio

internal class InitialSilenceDetector(timeoutSeconds: Int) {
    private val timeoutMillis = timeoutSeconds * 1000L
    private var consecutivePeaks = 0
    private var listening = timeoutSeconds > 0

    fun expired(peak: Int, elapsedMillis: Long): Boolean {
        if (!listening) return false
        // Two adjacent meter samples above roughly -40 dBFS exclude isolated clicks.
        consecutivePeaks = if (peak >= 328) consecutivePeaks + 1 else 0
        if (consecutivePeaks >= 2) listening = false
        return listening && consecutivePeaks == 0 && elapsedMillis >= timeoutMillis
    }
}
