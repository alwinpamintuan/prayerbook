package prayerbook.studio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import prayerbook.design.CollectionSeal
import prayerbook.devotions.Devotions
import prayerbook.pack.Seal

/** Browsing and changing preview language leave the current editor session intact. */
@Composable internal fun StarterCollections(state: StudioState) = with(state) {
    val starters = Devotions.albums
    var selected by remember { mutableStateOf(starterAlbum(state.album.id) ?: starters.first()) }
    val published = state.releases.firstOrNull { it.album.id == selected.id }
    val latest = maxOf(selected.version, published?.album?.version ?: 0)
    val available = !state.busy && latest < Int.MAX_VALUE
    Box(Modifier.fillMaxWidth().height(148.dp)) {
        Artwork(null, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(
            listOf(Ground, Color(0xb2181420), Color(0x65181420))
        )))
        Row(Modifier.fillMaxSize().padding(horizontal = 30.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Label(words("Included with Prayerbook", "Kasama sa Prayerbook"))
                Title(words("Starter collections", "Mga koleksiyon"), 34)
                Note(words("Preview the original texts, then prepare a revision for your phone.", "Basahin ang orihinal, saka ihanda ang bagong bersyon para sa telepono."), color = Warm)
            }
            Action(words("Back to editor", "Bumalik sa editor"), "chevron_left", enabled = !state.busy) { state.browsingStarters = false }
        }
    }
    if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    Row(Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Label(starters.size.toString() + words(" collections", " koleksiyon"))
        Spacer(Modifier.weight(1f))
        LanguageChoices(state)
    }
    HorizontalDivider(color = Line)
    Row(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        val scroll = rememberLazyListState(initialFirstVisibleItemIndex = starters.indexOf(selected))
        Box(Modifier.fillMaxHeight().fillMaxWidth(.36f)) {
            LazyColumn(Modifier.fillMaxSize().selectableGroup().padding(end = 10.dp), state = scroll,
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                items(starters, key = { it.id }) { album ->
                    val chosen = album.id == selected.id
                    Row(Modifier.fillMaxWidth().clip(Round)
                        .background(if (chosen) Accent else Color.Transparent)
                        .selectable(selected = chosen) { selected = album }
                        .heightIn(min = 50.dp).padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CollectionSeal(Seal.resolve(album.id, album.seal), Modifier.size(36.dp))
                        Text(album.title(filipino), Modifier.weight(1f), fontSize = 15.sp,
                            lineHeight = 21.sp, fontWeight = FontWeight.Medium,
                            color = if (chosen) Gold else Warm, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        if (chosen) Mark("chevron_right", Gold, 16)
                    }
                }
            }
            VerticalScrollbar(rememberScrollbarAdapter(scroll), Modifier.align(Alignment.CenterEnd).fillMaxHeight())
        }
        Column(Modifier.weight(1f).fillMaxHeight().clip(Round).background(Subtle).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Title(selected.title(filipino))
            Note(selected.details(filipino, original = true), color = Gold)
            HorizontalDivider(color = Line)
            key(selected.id, filipino) {
                ScrollArea(Modifier.weight(1f).fillMaxWidth()) {
                    for (entry in selected.entries) {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(if (filipino) entry.titleFil else entry.titleEn,
                                color = Gold, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            PrayerPreview(entry, selected, filipino)
                        }
                    }
                }
            }
            HorizontalDivider(color = Line)
            Note(when {
                latest == Int.MAX_VALUE -> words("This collection has reached its last revision.", "Ito na ang huling bersyon ng koleksiyong ito.")
                published?.album?.version == selected.version -> words(
                    "Both editions use revision ${selected.version}. Choose Edit published to keep your family changes in revision ${latest + 1}.",
                    "Parehong bersyon ${selected.version}. I-edit ang nailathala para mapanatili ang mga pagbabago sa bersyon ${latest + 1}.")
                published != null -> words(
                    "You published revision ${published.album.version}. Continue your edits or start from the original text for revision ${latest + 1}.",
                    "Nailathala mo ang bersyon ${published.album.version}. Para sa bersyon ${latest + 1}, ipagpatuloy ang pag-edit o magsimula sa orihinal.")
                else -> words("Your draft will be revision ${latest + 1}. The original stays available here.",
                    "Bersyon ${latest + 1} ang ihahanda mo. Mananatili rito ang orihinal.")
            })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (published != null) {
                    Action(words("Edit published", "I-edit ang nailathala"), primary = true, enabled = available) { state.open(published.file, filipino) }
                }
                Action(words("Use original text", "Gamitin ang orihinal"), "arrow_right", primary = published == null, enabled = available) {
                    state.startCollection(selected.id, filipino)
                }
            }
        }
    }
}
