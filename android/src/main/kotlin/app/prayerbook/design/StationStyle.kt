package app.prayerbook.design

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.em

/** The familiar exchange is slightly smaller than the meditation, with a body-size floor.
 * Keep the reader's typeface and the same clear-type and extra-large response treatments. */
internal fun TextStyles.stationText(exchange: Boolean, reply: Boolean): TextStyle {
    val base = if (exchange) supportingPrayer.copy(
        lineHeight = 1.34.em,
        lineBreak = LineBreak.Heading,
    ) else prayer
    return if (reply) base.copy(fontStyle = ritualResponse.fontStyle, fontWeight = ritualResponse.fontWeight)
    else base
}
