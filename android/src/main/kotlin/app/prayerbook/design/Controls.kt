package app.prayerbook.design

import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import app.prayerbook.R
import kotlinx.coroutines.*
import java.io.File

/** Spring back from the actual press scale. Clickable retains keyboard and accessibility actions. */
fun Modifier.press(onClick: () -> Unit): Modifier = composed {
    val interaction = remember { MutableInteractionSource() }
    val down by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (down) .965f else 1f,
        MaterialTheme.motionScheme.fastSpatialSpec(), label = "press")
    val focus = if (focused) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, Space.corner) else Modifier
    graphicsLayer { scaleX = scale; scaleY = scale }.then(focus)
        .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
}

@Composable
fun Symbol(id: Int, size: Dp = 22.dp, color: Color = LocalContentColor.current, label: String? = null) =
    Icon(painterResource(id), label, Modifier.size(size)
        // A triangle's visual center is left of its bounds.
        .offset(x = if (id == R.drawable.ic_play) size * .045f else 0.dp), tint = color)

@Composable
fun ChangingSymbol(id: Int, size: Dp, label: String, color: Color = LocalContentColor.current) {
    val enter = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    MotionContent(id, label = "control state",
        modifier = Modifier.clearAndSetSemantics { contentDescription = label },
        transitionSpec = {
            (scaleIn(initialScale = .65f, animationSpec = enter) +
                fadeIn(tween(120))) togetherWith (scaleOut(targetScale = .75f, animationSpec = tween(90)) + fadeOut(tween(90)))
        }) { icon -> Symbol(icon, size, color) }
}

@Composable
fun RoundAction(icon: Int, label: String, tonal: Boolean = true, tint: Color = MaterialTheme.colorScheme.onSurface,
                size: Dp = Space.touch, action: () -> Unit) {
    val container = if (tonal) MaterialTheme.colorScheme.surfaceContainer else Color.Transparent
    IconButton(onClick = action, modifier = Modifier.size(size.coerceAtLeast(Space.touch)),
        colors = IconButtonDefaults.iconButtonColors(containerColor = container)) {
        if (icon == R.drawable.ic_heart || icon == R.drawable.ic_heart_filled ||
            icon == R.drawable.ic_play || icon == R.drawable.ic_pause) ChangingSymbol(icon, 22.dp, label, tint)
        else Symbol(icon, 22.dp, tint, label)
    }
}

@Composable
fun Primary(label: String, icon: Int, modifier: Modifier = Modifier, action: () -> Unit) {
    val compact = enlargedText
    Button(onClick = action, modifier = modifier.heightIn(min = 56.dp),
        shapes = ButtonDefaults.shapes(pressedShape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)),
        contentPadding = PaddingValues(horizontal = if (compact) 12.dp else 20.dp, vertical = 12.dp)) {
        if (!compact) {
            Symbol(icon, 21.dp, MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.width(10.dp))
        }
        Text(label, style = Type.action, color = MaterialTheme.colorScheme.onPrimary, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

/** Callers own the outer gutter, whether it comes from a grid, a list, or a fixed toolbar. */
@Composable
fun PageHeading(title: String, modifier: Modifier = Modifier, supporting: String? = null,
                actions: @Composable RowScope.() -> Unit) {
    Row(modifier.fillMaxWidth().padding(top = if (supporting == null) Space.gap else Space.row),
        horizontalArrangement = Arrangement.spacedBy(Space.small), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, Modifier.semantics { heading() }, style = pageHeading)
            if (supporting != null) {
                Text(supporting, style = Type.detail, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        actions()
    }
}

@Composable
fun Header(title: String, back: () -> Unit, end: (@Composable RowScope.() -> Unit)? = null) {
    val stacked = enlargedText && end != null
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = Space.small, vertical = Space.hair)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            RoundAction(R.drawable.ic_arrow_left, words("Back", "Bumalik"), tonal = false, action = back)
            if (stacked) Spacer(Modifier.weight(1f)) else {
                Spacer(Modifier.width(Space.hair))
                Text(title, style = Type.strong, modifier = Modifier.weight(1f).semantics { heading() },
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            end?.invoke(this)
        }
        if (stacked) Text(title, style = Type.strong, modifier = Modifier.padding(horizontal = Space.gap)
            .semantics { heading() }, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun SectionAction(label: String, icon: Int? = null, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(start = Space.small)) {
        if (icon != null) {
            Symbol(icon, 18.dp)
            Spacer(Modifier.width(Space.hair))
        }
        Text(label, style = Type.label)
    }
}

@Composable
fun Section(title: String, topSpacing: Dp? = null, action: (@Composable () -> Unit)? = null) {
    val inset = Modifier.fillMaxWidth().padding(horizontal = Space.edge)
        .padding(top = topSpacing ?: if (action == null) Space.section else Space.gap,
            bottom = if (action == null) Space.gap else 0.dp)
    if (enlargedText && action != null) {
        Column(inset.padding(bottom = Space.small), verticalArrangement = Arrangement.spacedBy(Space.hair)) {
            Text(title, style = Type.section, modifier = Modifier.semantics { heading() })
            action()
        }
        return
    }
    Row(if (action != null) inset.heightIn(min = Space.touch) else inset,
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = Type.section, modifier = Modifier.weight(1f).semantics { heading() })
        action?.invoke()
    }
}

@Composable
fun Artwork(
    art: Int, modifier: Modifier, file: File? = null,
    alignment: Alignment = Alignment.Center, thumbnail: Boolean = false,
) {
    val image = if (file == null) null else key(file) {
        produceState<ImageBitmap?>(null) {
            value = withContext(Dispatchers.IO) {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.path, options)
                val edge = maxOf(options.outWidth, options.outHeight)
                if (edge !in 1..32000) return@withContext null
                options.inSampleSize = Integer.highestOneBit((edge / 640).coerceAtLeast(1))
                options.inJustDecodeBounds = false
                BitmapFactory.decodeFile(file.path, options)?.asImageBitmap()
            }
        }.value
    }
    if (image == null) Image(printPainter(art, thumbnail), null, modifier, alignment, ContentScale.Crop)
    else Image(image, null, modifier, alignment, ContentScale.Crop)
}

fun segmentShape(index: Int, count: Int) = segmentShape(index == 0, index == count - 1)

fun segmentShape(first: Boolean, last: Boolean): RoundedCornerShape {
    val top = if (first) 22.dp else 6.dp
    val bottom = if (last) 22.dp else 6.dp
    return RoundedCornerShape(top, top, bottom, bottom)
}

@Composable
fun Line(title: String, detail: String? = null, icon: Int? = null, leading: (@Composable () -> Unit)? = null,
         trailing: (@Composable () -> Unit)? = null, segment: RoundedCornerShape? = null,
         verticalPadding: Dp = if (segment == null) 0.dp else Space.small,
         container: Color = MaterialTheme.colorScheme.surfaceContainer,
         detailColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
         action: () -> Unit) {
    val surface = if (segment != null) Modifier.padding(horizontal = Space.edge, vertical = 2.dp)
        .press(action).clip(segment).background(container)
        .padding(start = Space.gap, end = if (trailing == null) Space.gap else Space.hair,
            top = verticalPadding, bottom = verticalPadding)
    else Modifier.press(action).padding(horizontal = Space.edge, vertical = verticalPadding)
    Row(Modifier.fillMaxWidth().then(surface).heightIn(min = Space.touch),
        horizontalArrangement = Arrangement.spacedBy(Space.small),
        verticalAlignment = Alignment.CenterVertically) {
        if (icon != null && !enlargedText) Box(Modifier.size(Space.touch).background(MaterialTheme.colorScheme.secondaryContainer,
            if (icon == R.drawable.ic_check) Emblems.rosette else CircleShape), contentAlignment = Alignment.Center) {
            Symbol(icon, 21.dp, MaterialTheme.colorScheme.onSecondaryContainer)
        }
        if (!enlargedText) leading?.invoke()
        Column(Modifier.weight(1f).padding(start = if (!enlargedText && (icon != null || leading != null)) Space.hair else 0.dp)) {
            Text(title, style = Type.strong, maxLines = if (enlargedText) Int.MAX_VALUE else 3, overflow = TextOverflow.Ellipsis)
            if (!detail.isNullOrBlank()) Text(detail, style = Type.detail, color = detailColor,
                maxLines = if (enlargedText) Int.MAX_VALUE else 2, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) Row(verticalAlignment = Alignment.CenterVertically) { trailing() }
        else Symbol(R.drawable.ic_chevron_right, 18.dp, MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun Choice(label: String, selected: Boolean, modifier: Modifier = Modifier, action: () -> Unit) {
    ToggleButton(checked = selected, onCheckedChange = { action() },
        colors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer, contentColor = MaterialTheme.colorScheme.onSurface,
            checkedContainerColor = MaterialTheme.colorScheme.primary, checkedContentColor = MaterialTheme.colorScheme.onPrimary
        ), modifier = modifier.heightIn(min = Space.touch).semantics { this.selected = selected }) {
        Text(label, style = if (selected) Type.action else Type.label)
    }
}

/** Fit equal columns without leaving a single choice stranded on a new line. */
@Composable
fun <T> ChoiceGrid(options: List<T>, minWidth: Dp, selected: T, label: @Composable (T) -> String, onChange: (T) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val width = minWidth * LocalDensity.current.fontScale
        val columns = (options.size downTo 2).firstOrNull {
            options.size % it == 0 && width * it + Space.small * (it - 1) <= maxWidth
        } ?: 1
        Column(verticalArrangement = Arrangement.spacedBy(Space.small)) {
            for (group in options.chunked(columns)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.small)) {
                    for (option in group) {
                        Choice(label(option), selected == option, Modifier.weight(1f)) { onChange(option) }
                    }
                }
            }
        }
    }
}

/** Long settings and the prayer index should open on a complete viewport, without a half-height stop. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionsSheet(
    onDismissRequest: () -> Unit,
    confirmDismiss: () -> Boolean = { true },
    content: @Composable ColumnScope.() -> Unit,
) {
    // Consult the latest draft before a swipe or Back can hide an editor.
    val canDismiss by rememberUpdatedState(confirmDismiss)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
            confirmValueChange = { it != SheetValue.Hidden || canDismiss() }
        ),
        content = content
    )
}
