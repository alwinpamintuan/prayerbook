package prayerbook.studio

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.skia.Image
import java.io.File

internal val Ground = Color(0xff181420)
internal val SurfaceColor = Color(0xff2a2333)
internal val Gold = Color(0xfff3ce9f)
internal val Warm = Color(0xfffff8ee)
internal val Muted = Color(0xffc5bdcb)
internal val Line = Color.White.copy(alpha = 0.12f)
internal val Accent = Gold.copy(alpha = 0.12f)
internal val Subtle = Color.White.copy(alpha = 0.045f)
internal val Round = RoundedCornerShape(14.dp)

internal val colors = darkColorScheme(
    primary = Gold, onPrimary = Ground, background = Ground, onBackground = Warm,
    onSurface = Warm, surface = SurfaceColor, onSurfaceVariant = Muted,
    secondary = Gold, surfaceVariant = SurfaceColor, outline = Color(0xff665a6f),
    surfaceContainerHigh = SurfaceColor
)

private fun resource(name: String) = Library::class.java.getResourceAsStream("/" + name)!!.use { it.readBytes() }

@Composable internal fun Mark(name: String, color: Color = Gold, size: Int = 19) {
    val paths = remember(name) {
        val xml = resource("ic_$name.xml").decodeToString()
        Regex("""android:pathData="([^"]+)"""").findAll(xml).map {
            PathParser().parsePathString(it.groupValues[1]).toPath()
        }.toList()
    }
    Canvas(Modifier.size(size.dp)) {
        scale(this.size.width / 24f, pivot = Offset.Zero) {
            paths.forEach { drawPath(it, color, style = Stroke(1.75f, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
        }
    }
}

private val book by lazy { Image.makeFromEncoded(resource("book.webp")).toComposeImageBitmap() }

@Composable internal fun Artwork(file: File?, modifier: Modifier) {
    val image = remember(file, file?.lastModified()) {
        runCatching {
            if (file == null || file.length() !in 1..12L * 1024 * 1024) return@runCatching book
            val decoded = Image.makeFromEncoded(file.readBytes())
            if (decoded.width.toLong() * decoded.height > 24_000_000) book else decoded.toComposeImageBitmap()
        }.getOrDefault(book)
    }
    Image(image, null, contentScale = ContentScale.Crop, modifier = modifier)
}

@Composable internal fun Title(value: String, size: Int = 26, modifier: Modifier = Modifier) {
    Text(value, modifier, color = Warm, fontFamily = FontFamily.Serif, fontSize = size.sp,
        lineHeight = (size * 1.24f).sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
}

@Composable internal fun Note(value: String, modifier: Modifier = Modifier, color: Color = Muted) {
    Text(value, modifier, fontSize = 13.sp, lineHeight = 19.sp, color = color)
}

@Composable internal fun Label(value: String) {
    Text(value.uppercase(), color = Gold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.7.sp)
}

@Composable internal fun Field(
    label: String, value: String, modifier: Modifier = Modifier.fillMaxWidth(),
    lines: Int = 1, change: (String) -> Unit
) {
    OutlinedTextField(
        value, change, modifier, label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = lines == 1, minLines = lines, maxLines = if (lines == 1) 1 else 8,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Ground.copy(alpha = 0.28f), focusedContainerColor = Ground.copy(alpha = 0.45f),
            unfocusedBorderColor = Color.White.copy(alpha = .19f)
        )
    )
}

@Composable internal fun Action(
    text: String, icon: String? = null, primary: Boolean = false,
    enabled: Boolean = true, modifier: Modifier = Modifier, click: () -> Unit
) {
    Button(
        onClick = click, modifier = modifier.heightIn(min = 40.dp), enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) Gold else Subtle, contentColor = if (primary) Ground else Warm
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
        border = if (primary) null else BorderStroke(1.dp, Line)
    ) {
        if (icon != null) {
            Mark(icon, LocalContentColor.current, 17)
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable internal fun Choice(text: String, selected: Boolean, icon: String? = null, click: () -> Unit) {
    val color = if (selected) Gold else Muted
    Row(
        Modifier.clip(Round).background(if (selected) Accent else Color.Transparent)
            .clickable(onClick = click).padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (icon != null) Mark(icon, color, 16)
        Text(text, fontSize = 14.sp, color = color, fontWeight = FontWeight.Medium)
    }
}

@Composable internal fun ScrollArea(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val state = rememberScrollState()
    Box(modifier) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(state).padding(end = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp), content = content
        )
        VerticalScrollbar(rememberScrollbarAdapter(state), Modifier.align(Alignment.CenterEnd).fillMaxHeight())
    }
}
