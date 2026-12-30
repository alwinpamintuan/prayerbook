package app.prayerbook.data

import java.io.ByteArrayInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PairingFileTest {
    @Test fun shortProviderReadsDoNotTruncateTheCode() {
        val stream = object : ByteArrayInputStream("  fixture-code\r\n".toByteArray()) {
            override fun read(b: ByteArray, off: Int, len: Int) = super.read(b, off, minOf(2, len))
            override fun available() = 0
        }
        assertEquals("fixture-code", readPairingCode(stream))
    }

    @Test fun limitsApplyBeforeTrimming() {
        val longest = "x".repeat(511)
        assertEquals(longest, readPairingCode(longest.byteInputStream()))
        for (invalid in listOf("", " ", longest + " ", longest + "abc")) {
            assertThrows(IllegalArgumentException::class.java) { readPairingCode(invalid.byteInputStream()) }
        }
    }
}
