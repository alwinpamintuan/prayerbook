package prayerbook.studio

import prayerbook.pack.Album
import prayerbook.pack.Cue
import prayerbook.pack.Entry
import prayerbook.pack.Guide
import prayerbook.pack.Occasion
import java.io.File
import java.net.InetAddress
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files
import java.util.concurrent.TimeUnit

/** Disposable, loopback-only Studio for the opt-in Android transfer test. */
fun main(args: Array<String>) {
    val exchange = File(args.single())
    require(exchange.isDirectory && exchange.list()?.isEmpty() == true)
    val home = Files.createTempDirectory(exchange.toPath(), "studio-").toFile()
    val pairing = File(exchange, "test.prayerpair")
    try {
        val library = Library(home)
        // A short silent PCM file exercises extraction and digest checks without personal media.
        val silence = File(home, "silent.wav").apply {
            writeBytes(ByteBuffer.allocate(1644).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("RIFF".toByteArray()).putInt(1636).put("WAVEfmt ".toByteArray()).putInt(16)
                putShort(1).putShort(1).putInt(8000).putInt(16000).putShort(2).putShort(16)
                put("data".toByteArray()).putInt(1600)
            }.array())
        }
        val entry = Entry("quiet", "Silence", "Katahimikan", textEn = "Pause", textFil = "Sandali",
            guide = Guide(occasions = listOf(Occasion.FAMILY)))
        val source = Album("test.loopback", 2, "Studio test", "Pagsubok", entries = listOf(entry))
        val draft = Draft(source).attach(silence) { asset ->
            source.copy(entries = listOf(entry.copy(
                mediaFil = asset, cuesFil = listOf(Cue(0, "Sandali", 100, "Lead", 1))
            )))
        }
        library.publish(draft)
        Sharing(home, InetAddress.getByName("127.0.0.1"), 45796, library::catalog).use { sharing ->
            writeAtomic(pairing) { it.write(sharing.code.toByteArray()) }
            val until = System.nanoTime() + TimeUnit.SECONDS.toNanos(120)
            val stop = File(exchange, "stop")
            while (!stop.exists() && System.nanoTime() < until) Thread.sleep(100)
        }
    } finally {
        pairing.delete()
        home.deleteRecursively()
    }
}
