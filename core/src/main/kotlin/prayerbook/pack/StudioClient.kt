package prayerbook.pack

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.File
import java.io.InputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.Base64
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.X509TrustManager

/**
 * Single-purpose LAN protocol. The user transfers the pin and credential out of band.
 * No redirects, DNS, platform trust store changes or HTTP cleartext exceptions.
 */
class StudioClient(pairingCode: String) {
    private val host: InetAddress
    private val port: Int
    private val certificatePin: ByteArray
    private val credential: ByteArray

    init {
        val message = "Open a pairing file or paste a valid code from Prayerbook Studio."
        val match = Regex("""prayerbook://([0-9]{1,3}(?:\.[0-9]{1,3}){3}):([0-9]{1,5})/1/([a-zA-Z0-9_-]{43})/([a-zA-Z0-9_-]{43})""")
            .matchEntire(pairingCode.trim()) ?: throw IllegalArgumentException(message)
        val (address, portText, pin, secret) = match.destructured
        host = InetAddress.getByAddress(address.split('.').map {
            require(it.toInt() in 0..255) { message }
            it.toInt().toByte()
        }.toByteArray())
        port = portText.toInt()
        require((host.isSiteLocalAddress || host.isLoopbackAddress) && port in 1024..65535) { message }
        certificatePin = Base64.getUrlDecoder().decode(pin)
        credential = Base64.getUrlDecoder().decode(secret)
    }

    /** Returns only revisions installed by this sync. Use Packs.list for the full collection. */
    fun sync(root: File): List<InstalledAlbum> {
        val local = Packs.list(root).associate { it.album.id to it.album.version }
        val incoming = mutableListOf<InstalledAlbum>()
        val tls = SSLContext.getInstance("TLS").apply {
            init(null, arrayOf(StudioTrust(certificatePin)), null)
        }
        Socket().use { transport ->
            transport.connect(InetSocketAddress(host, port), 3500)
            transport.soTimeout = 15_000
            val ssl = tls.socketFactory.createSocket(transport, host.hostAddress, port, true) as SSLSocket
            ssl.use {
                ssl.enabledProtocols = ssl.supportedProtocols.filter { it == "TLSv1.3" || it == "TLSv1.2" }.toTypedArray()
                ssl.startHandshake()
                val input = DataInputStream(ssl.inputStream.buffered())
                val output = DataOutputStream(ssl.outputStream.buffered())
                output.writeUTF("Prayerbook/1")
                output.write(credential)
                output.flush()
                val count = input.readInt()
                require(count in 0..200) { "This Studio no longer recognizes the pairing. Pair again." }
                val seen = mutableSetOf<String>()
                repeat(count) {
                    val id = input.readUTF()
                    val version = input.readInt()
                    require(validAlbumId(id) && seen.add(id) && version > 0) { "Invalid Studio catalog." }
                    val needed = version > (local[id] ?: 0)
                    output.writeBoolean(needed)
                    output.flush()
                    if (needed) {
                        val bytes = input.readLong()
                        require(bytes in 1..MAX_ARCHIVE) { "Album size is out of range." }
                        incoming += Packs.installChecked(Part(input, bytes), root) { album ->
                            require(album.id == id && album.version == version) { "Album differs from its listing." }
                        }
                    }
                }
            }
        }
        return incoming
    }

    private class Part(private val source: InputStream, private var remaining: Long) : InputStream() {
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (remaining == 0L) return -1
            val n = source.read(b, off, minOf(remaining, len.toLong()).toInt())
            if (n < 0) throw EOFException("The transfer stopped before the album arrived.")
            remaining -= n
            return n
        }

        override fun read(): Int {
            val one = ByteArray(1)
            return if (read(one, 0, 1) < 0) -1 else one[0].toInt() and 255
        }
    }

    private class StudioTrust(private val pin: ByteArray) : X509TrustManager {
        override fun checkServerTrusted(chain: Array<out X509Certificate>, authType: String) {
            val cert = chain.firstOrNull() ?: throw CertificateException("Missing Studio identity.")
            cert.checkValidity()
            val actual = MessageDigest.getInstance("SHA-256").digest(cert.encoded)
            if (!MessageDigest.isEqual(actual, pin)) throw CertificateException("Studio identity changed.")
        }

        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()

        override fun checkClientTrusted(chain: Array<out X509Certificate>, authType: String) {
            throw CertificateException("No client certificates accepted.")
        }
    }
}
