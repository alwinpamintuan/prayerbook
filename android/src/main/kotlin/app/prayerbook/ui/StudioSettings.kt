package app.prayerbook.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import app.prayerbook.R
import app.prayerbook.data.Preferences
import app.prayerbook.design.*
import app.prayerbook.model.*

@Composable
fun StudioSettings(model: PrayerModel, prefs: Preferences) {
    val pick = rememberLauncherForActivityResult(OpenDocument()) { it?.let(model::pair) }
    val pairCode = remember { TextFieldState() }
    SettingsPage("Prayerbook Studio", model::back) {
        Column(Modifier.fillMaxWidth().padding(horizontal = Space.edge),
            verticalArrangement = Arrangement.spacedBy(Space.row)) {
            if (prefs.pairing.isNotEmpty()) {
                Text(words("Paired. Prayerbook checks for new albums when it opens on your home network.",
                    "Konektado. Tinitingnan ang mga bagong album kapag binuksan ang app sa inyong Wi-Fi."), style = Type.body)
                Primary(words("Sync now", "I-sync ngayon"), R.drawable.ic_refresh_cw, Modifier.fillMaxWidth()) { model.sync() }
                TextButton(onClick = { model.update(prefs.copy(pairing = "")) }, enabled = !model.syncing) {
                    Text(words("Forget this computer", "Kalimutan ang computer"))
                }
            } else {
                Text(words("Open Studio on the same Wi-Fi. Use the pairing file or paste its private code.",
                    "Buksan ang Studio sa parehong Wi-Fi. Gamitin ang pairing file o ang pribadong code."),
                    style = Type.body, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Primary(words("Open pairing file", "Buksan ang pairing file"), R.drawable.ic_folder_open, Modifier.fillMaxWidth()) {
                    pick.launch(arrayOf("*/*"))
                }
                OutlinedSecureTextField(pairCode, Modifier.fillMaxWidth(),
                    textObfuscationMode = TextObfuscationMode.Hidden,
                    label = { Text(words("Pairing code", "Code")) })
                if (pairCode.text.isNotBlank()) TextButton(onClick = { model.sync(pairCode.text.toString()) }, enabled = !model.syncing) {
                    Text(words("Pair with Studio", "Kumonekta sa Studio"))
                }
            }
            if (model.syncing) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }
}
