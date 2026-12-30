package prayerbook.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import prayerbook.pack.Cue
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

private data class LabelRow(
    val start: String, val end: String = "", val speaker: String = "",
    val bead: String = "", val phrase: String = ""
) {
    fun serialize() = listOf(start, end.ifBlank { start }, phrase, speaker, bead).joinToString("\t")
}

private fun Cue.toRow() = LabelRow(
    (startMs / 1000.0).toString(), endMs?.let { (it / 1000.0).toString() }.orEmpty(),
    speaker, bead?.toString().orEmpty(), text
)

@Composable internal fun CueDialog(
    studio: StudioState, initial: List<Cue>, dismiss: () -> Unit, save: (List<Cue>) -> Unit
) {
    val rows = remember { initial.map { it.toRow() }.toMutableStateList() }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    Dialog(dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.widthIn(max = 920.dp).fillMaxWidth(.94f).fillMaxHeight(.86f)
            .clip(Round).background(SurfaceColor).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Title(studio.words("Timing marks", "Mga tanda ng oras"))
            Note(studio.words("Enter seconds or import Audacity labels. Leave an end blank to continue to the next phrase.", "Ilagay ang oras sa segundo o mag-import ng mga label mula sa Audacity. Iwang blangko ang dulo hanggang sa susunod na parirala."))
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), list, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(rows) { i, row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Field(studio.words("Start", "Simula"), row.start, Modifier.width(86.dp)) { rows[i] = row.copy(start = it) }
                        Field(studio.words("End", "Dulo"), row.end, Modifier.width(86.dp)) { rows[i] = row.copy(end = it) }
                        Field(studio.words("Speaker", "Boses"), row.speaker, Modifier.width(118.dp)) { rows[i] = row.copy(speaker = it) }
                        Field(studio.words("Bead", "Butil"), row.bead, Modifier.width(76.dp)) { rows[i] = row.copy(bead = it) }
                        Field(studio.words("Phrase", "Parirala"), row.phrase, Modifier.weight(1f)) { rows[i] = row.copy(phrase = it) }
                        TextButton(onClick = { rows.removeAt(i) }) { Text(studio.words("Delete", "Burahin")) }
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Action(studio.words("Add cue", "Magdagdag"), "plus") {
                    rows += LabelRow(rows.lastOrNull()?.end ?: "0")
                    scope.launch { list.scrollToItem(rows.lastIndex) }
                }
                Action(studio.words("Import labels", "Mag-import"), "folder_open") {
                    studio.pick("Open Audacity labels")?.let { file ->
                        studio.attempt {
                            require(file.length() in 1..4_194_304L) { "Use a label file under 4 MiB." }
                            val imported = parseCues(file.readText()).map { it.toRow() }
                            require(imported.isNotEmpty()) { "No cues were found in this file." }
                            rows.clear()
                            rows.addAll(imported)
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = dismiss) { Text(studio.words("Cancel", "Kanselahin")) }
                Action(studio.words("Save cues", "I-save"), "check", primary = true) {
                    studio.attempt {
                        val result = parseCues(rows.joinToString("\n") { it.serialize() })
                        var next = 0L
                        result.forEachIndexed { i, cue ->
                            require(cue.startMs >= next && (cue.bead == null || cue.bead in 0..999)) {
                                "Check the time or bead on row " + (i + 1) + "."
                            }
                            next = cue.endMs ?: cue.startMs + 1
                        }
                        save(result)
                    }
                }
            }
        }
    }
}

@Composable internal fun SharingDialog(s: StudioState) = with(s) {
    val addresses = remember { runCatching { localAddresses() }.getOrDefault(emptyList()) }
    var selected by remember { mutableStateOf(addresses.firstOrNull()) }
    var status by remember { mutableStateOf("") }
    var reset by remember { mutableStateOf(false) }
    val live = sharing
    AlertDialog(onDismissRequest = { if (!busy) sharingDialog = false },
        title = { Title(s.words("Home Wi-Fi", "Wi-Fi sa bahay")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                if (live == null) {
                    Note(s.words("Pair a phone to receive all published albums. Sharing works while Studio is open on the same home network.", "Ikonekta ang telepono para matanggap ang lahat ng nailathalang album. Panatilihing bukas ang Studio sa parehong Wi-Fi sa bahay."))
                    if (addresses.isEmpty()) Note(s.words("Connect this computer to your home network, then reopen this panel.", "Kumonekta muna sa Wi-Fi sa bahay, saka buksan ulit ito."), color = Gold)
                    addresses.forEach { address ->
                        Choice(address.hostAddress, selected == address, "wifi") { selected = address }
                    }
                    Action(s.words("Start sharing", "Simulang magbahagi"), "wifi", primary = true, enabled = selected != null && !busy) {
                        val address = selected ?: return@Action
                        runTask({ Sharing(home, address, catalog = library::catalog) }) {
                            sharing = it
                            status = ""
                        }
                    }
                    if (reset) {
                        Note(s.words("All paired phones will need a new pairing code.", "Kakailanganin ng bagong code ang lahat ng nakakonektang telepono."))
                        TextButton(onClick = {
                            attempt {
                                forgetDevices(home)
                                reset = false
                                status = s.words("All phones have been unpaired.", "Nadiskonekta na ang lahat ng telepono.")
                            }
                        }) { Text(s.words("Confirm unpairing", "Kumpirmahin")) }
                    } else TextButton(onClick = { reset = true }, enabled = !busy) {
                        Text(s.words("Unpair all phones", "Idiskonekta ang lahat ng telepono"))
                    }
                } else {
                    Note(s.words("Sharing at ", "Nagbabahagi sa ") + live.code.substringAfter("://").substringBefore('/') +
                        s.words(". Stop sharing before leaving your home network.", ". Ihinto ang pagbabahagi bago umalis sa Wi-Fi sa bahay."), color = Gold)
                    Note(s.words("On your phone, open Prayerbook and choose the Studio pairing option. Paste the code or open the pairing file.", "Sa Prayerbook sa telepono, piliin ang pagkonekta sa Studio. Idikit ang code o buksan ang file para sa pagkonekta."))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Action(s.words("Copy code", "Kopyahin ang code")) {
                            attempt {
                                Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(live.code), null)
                                status = s.words("Private pairing code copied.", "Nakopya ang pribadong code.")
                            }
                        }
                        Action(s.words("Save pairing file", "I-save ang file")) {
                            pick("Save a private pairing file", "Studio.prayerpair")?.let { file ->
                                attempt {
                                    require(file.extension.lowercase() == "prayerpair") { "Use the .prayerpair extension." }
                                    writeAtomic(file, replace = true) { it.write(live.code.toByteArray()) }
                                    status = s.words("Pairing file saved.", "Nai-save ang file.")
                                }
                            }
                        }
                    }
                    Note(s.words("Anyone with this code on your network can retrieve family albums. Keep it private.", "Maitatabi ng sinumang may code na ito sa inyong Wi-Fi ang mga album ng pamilya. Ingatang pribado ang code."))
                    Action(s.words("Stop sharing", "Ihinto ang pagbabahagi")) {
                        live.close()
                        sharing = null
                        status = s.words("Sharing stopped.", "Nakahinto ang pagbabahagi.")
                    }
                }
                if (status.isNotEmpty()) Note(status, color = Gold)
            }
        },
        confirmButton = { TextButton(onClick = { sharingDialog = false }, enabled = !busy) { Text(s.words("Done", "Tapos na")) } }
    )
}
