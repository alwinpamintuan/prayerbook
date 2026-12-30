package prayerbook.studio

import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.Closeable
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.math.BigInteger
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.SocketException
import java.nio.file.Files
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import java.security.spec.ECGenParameterSpec
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Base64
import java.util.Date
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLServerSocket
import javax.net.ssl.SSLSocket
import kotlin.concurrent.thread

internal fun localAddresses(): List<InetAddress> =
    NetworkInterface.getNetworkInterfaces().asSequence()
        .filter { it.isUp && !it.isLoopback }
        .flatMap { it.inetAddresses.asSequence() }
        .filter { it is Inet4Address && it.isSiteLocalAddress }
        .distinct().toList()

private fun encoded(input: ByteArray) = Base64.getUrlEncoder().withoutPadding().encodeToString(input)

/** Files live under the current Windows user's LocalAppData, outside the exported album tree. */
private class StudioIdentity(folder: File) {
    val context: SSLContext
    val pin: String
    val token: ByteArray

    init {
        Files.createDirectories(folder.toPath())
        val keyFile = File(folder, "studio.p12")
        val tokenFile = File(folder, "pairing.key")
        val random = SecureRandom()
        if (!tokenFile.exists()) writeAtomic(tokenFile) { it.write(ByteArray(32).also(random::nextBytes)) }
        token = tokenFile.readBytes()
        require(token.size == 32) { "Unreadable Studio pairing settings." }
        val keyPassword = File(folder, "keystore.key")
        if (!keyPassword.exists()) writeAtomic(keyPassword) { it.write(ByteArray(32).also(random::nextBytes)) }
        val password = encoded(keyPassword.readBytes()).toCharArray()
        val store = KeyStore.getInstance("PKCS12")
        if (keyFile.exists()) {
            keyFile.inputStream().use { store.load(it, password) }
        } else {
            val keys = KeyPairGenerator.getInstance("EC").apply {
                initialize(ECGenParameterSpec("secp256r1"), random)
            }.generateKeyPair()
            val name = X500Name("CN=Prayerbook Studio")
            val now = Instant.now()
            val cert = JcaX509CertificateConverter().getCertificate(
                JcaX509v3CertificateBuilder(
                    name, BigInteger(128, random).setBit(127),
                    Date.from(now.minus(1, ChronoUnit.DAYS)),
                    Date.from(now.plus(3650, ChronoUnit.DAYS)), name, keys.public
                ).build(JcaContentSignerBuilder("SHA256withECDSA").build(keys.private))
            )
            store.load(null)
            store.setKeyEntry("studio", keys.private, password, arrayOf(cert))
            writeAtomic(keyFile) { store.store(it, password) }
        }
        pin = encoded(MessageDigest.getInstance("SHA-256").digest(store.getCertificate("studio").encoded))
        val managers = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        managers.init(store, password)
        context = SSLContext.getInstance("TLS").apply { init(managers.keyManagers, null, random) }
        password.fill('\u0000')
    }
}

/** Only published albums are visible, and only while the user explicitly enables sharing. */
internal class Sharing(
    home: File,
    address: InetAddress,
    port: Int = 45678,
    private val catalog: () -> List<Published>
) : Closeable {
    private val identity = StudioIdentity(File(home, "identity"))
    private val server: SSLServerSocket
    private val active = ConcurrentHashMap.newKeySet<SSLSocket>()
    private val permits = Semaphore(3)
    private val watchdog = Executors.newSingleThreadScheduledExecutor { task ->
        Thread(task, "Studio timeouts").apply { isDaemon = true }
    }
    val code: String

    init {
        require(address is Inet4Address && (address.isSiteLocalAddress || address.isLoopbackAddress))
        server = identity.context.serverSocketFactory.createServerSocket(port, 4, address) as SSLServerSocket
        server.enabledProtocols = server.supportedProtocols.filter {
            it == "TLSv1.3" || it == "TLSv1.2"
        }.toTypedArray()
        code = "prayerbook://" + address.hostAddress + ":" + server.localPort + "/1/" +
            identity.pin + "/" + encoded(identity.token)
        thread(name = "Studio listener", isDaemon = true) {
            while (!server.isClosed) {
                val phone = try { server.accept() as SSLSocket } catch (_: SocketException) { break }
                if (!permits.tryAcquire()) {
                    phone.close()
                    continue
                }
                active.add(phone)
                if (server.isClosed) {
                    phone.close()
                    break
                }
                thread(name = "Studio transfer", isDaemon = true) {
                    try {
                        phone.use { serve(it) }
                    } catch (_: Exception) {
                        // Interrupted transfers, bad credentials and closed sockets are isolated to this client.
                    } finally {
                        permits.release()
                        active.remove(phone)
                    }
                }
            }
        }
    }

    private fun serve(phone: SSLSocket) {
        phone.soTimeout = 15_000
        val timeout = watchdog.schedule({ phone.close() }, 15, TimeUnit.MINUTES)
        try {
            val input = DataInputStream(phone.inputStream.buffered())
            val output = DataOutputStream(phone.outputStream.buffered())
            if (input.readUTF() != "Prayerbook/1") return
            val token = ByteArray(32).also { input.readFully(it) }
            if (!MessageDigest.isEqual(identity.token, token)) {
                output.writeInt(-1)
                output.flush()
                return
            }
            // Between album requests the phone extracts and verifies the previous revision.
            // Give a paired device time for a full-sized video on slower flash storage.
            phone.soTimeout = 180_000
            val albums = catalog()
            require(albums.size <= 200)
            output.writeInt(albums.size)
            output.flush()
            for (release in albums) {
                output.writeUTF(release.album.id)
                output.writeInt(release.album.version)
                output.flush()
                if (input.readBoolean()) {
                    output.writeLong(release.file.length())
                    release.file.inputStream().use { it.copyTo(output, 64 * 1024) }
                    output.flush()
                }
            }
        } finally {
            timeout.cancel(false)
        }
    }

    override fun close() {
        server.close()
        active.forEach { runCatching { it.close() } }
        watchdog.shutdownNow()
    }
}

internal fun forgetDevices(home: File) {
    val folder = File(home, "identity")
    Files.deleteIfExists(File(folder, "studio.p12").toPath())
    Files.deleteIfExists(File(folder, "pairing.key").toPath())
    Files.deleteIfExists(File(folder, "keystore.key").toPath())
}
