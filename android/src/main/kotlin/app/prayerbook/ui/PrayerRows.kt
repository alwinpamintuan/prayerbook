package app.prayerbook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import app.prayerbook.R
import app.prayerbook.design.*
import app.prayerbook.model.*

@Composable
fun Favorite(item: Item, stars: Set<String>, model: PrayerModel, scope: String? = null) {
    val saved = item.favoriteKey in stars
    val haptics = LocalHapticFeedback.current
    val action = if (saved) words("Remove from favorites", "Alisin sa paborito")
        else words("Add to favorites", "Gawing paborito")
    RoundAction(if (saved) R.drawable.ic_heart_filled else R.drawable.ic_heart,
        listOfNotNull(action, scope).joinToString(" · "),
        false, if (saved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) {
        haptics.performHapticFeedback(if (saved) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
        model.favorite(item)
    }
}

@Composable
fun ItemLine(actions: Actions, item: Item, stars: Set<String>, detail: String? = null,
             segment: RoundedCornerShape? = null, shelf: Shelf? = null, title: String = item.title,
             onOpen: () -> Unit = { actions.open(item) }) {
    val completed = item.part?.key in actions.model.prayed
    val rosary = item.id.startsWith("rosary-")
    val icon = when {
        completed && shelf == null -> R.drawable.ic_check
        item.youtube != null -> R.drawable.ic_external_link
        item.video -> R.drawable.ic_film
        item.media != null && item.cues.isEmpty() -> R.drawable.ic_audio_lines
        rosary || shelf != null -> null
        else -> R.drawable.ic_book_open
    }
    val subtitle = when {
        item.youtube != null -> words("Open in YouTube", "Buksan sa YouTube")
        item.opensMediaDirectly -> if (item.video) words("Local video", "Lokal na bidyo")
            else words("Recording on this device", "Rekording sa telepono")
        else -> detail
    }
    val leading: (@Composable () -> Unit)? = when {
        icon != null -> null
        rosary -> ({ Artwork(item.artwork, Modifier.size(Space.touch).clip(RoundedCornerShape(Space.row)), thumbnail = true) })
        shelf != null -> ({ Thumbnail(shelf, completed) })
        else -> null
    }
    Line(title, subtitle, icon, leading,
        trailing = if (item.guide?.privateReading == true) null else ({
            if (item.media != null && item.cues.isNotEmpty()) RecordingAction(actions, item)
            Favorite(item, stars, actions.model)
        }), segment = segment, verticalPadding = Space.gap, action = onOpen)
}

@Composable
internal fun Thumbnail(shelf: Shelf, completed: Boolean = false) {
    Box(Modifier.size(Space.touch)) {
        AlbumCover(shelf, Modifier.fillMaxSize().clip(Emblems.rosette))
        if (completed) {
            val colors = MaterialTheme.colorScheme
            Box(Modifier.align(Alignment.BottomEnd).size(19.dp).background(colors.primary, CircleShape),
                contentAlignment = Alignment.Center) {
                Symbol(R.drawable.ic_check, 14.dp, colors.onPrimary, words("Prayed", "Naidasal na"))
            }
        }
    }
}

/** The parent row already names the devotion. Keep day-specific reflections from Studio. */
@Composable
internal fun SeriesDayRow(
    actions: Actions, item: Item, part: Part, stars: Set<String>,
    nextNumber: Int?, segment: RoundedCornerShape,
) {
    val day = words("Day ${part.number}", "Araw ${part.number}")
    val title = if (item.title.endsWith(" · $day")) day else item.title
    val status = when {
        part.series == Series.STATIONS -> null
        part.key in actions.model.prayed -> words("Prayed", "Naidasal na")
        part.number == nextNumber -> words("Next prayer", "Susunod na dasal")
        else -> null
    }
    val detail = if (part.series.fromStudio && title != day && item.dayHeading(part) == item.title) {
        if (status == null) day else "$day · $status"
    } else status
    ItemLine(actions, item, stars, detail, segment, title = title)
}
