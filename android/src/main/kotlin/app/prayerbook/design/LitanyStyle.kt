package app.prayerbook.design

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Keep the same line breaks as an invocation moves into and out of focus. */
internal val TextStyles.invocation: TextStyle
    get() = prayer.copy(fontSize = (prayer.fontSize.value + 1).sp, lineHeight = 1.37.em,
        lineBreak = LineBreak.Heading)

internal val TextStyles.invocationResponse: TextStyle
    get() = invocation.copy(fontStyle = ritualResponse.fontStyle, fontWeight = ritualResponse.fontWeight)
