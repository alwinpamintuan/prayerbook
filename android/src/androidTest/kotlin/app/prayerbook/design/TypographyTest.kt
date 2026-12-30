package app.prayerbook.design

import androidx.compose.ui.unit.sp
import app.prayerbook.data.PrayerSize
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TypographyTest {
    @Test fun repeatedResponsesUseTheActualItalicFaceAndRespectClearType() {
        val standard = TextStyles(false, PrayerSize.STANDARD)
        assertEquals(standard.distancePrayer.copy(fontStyle = standard.coverEmphasis.fontStyle),
            standard.ritualResponse)
        for (style in listOf(TextStyles(true, PrayerSize.STANDARD), TextStyles(false, PrayerSize.EXTRA))) {
            assertEquals(style.distanceResponse, style.ritualResponse)
        }
    }

    @Test fun enlargedPrayerTextDoesNotResizeNavigationOrChangeTheResponseMeasure() {
        for (clear in listOf(false, true)) {
            val styles = PrayerSize.entries.map { TextStyles(clear, it) }
            assertEquals(listOf(16.sp, 20.sp, 27.sp, 32.sp), styles.map { it.prayer.fontSize })
            for (type in styles) {
                assertEquals(styles.first().navigation, type.navigation)
                assertEquals(styles.first().body, type.body)
                assertEquals(type.prayer, type.response.copy(fontWeight = type.prayer.fontWeight))
                assertEquals(clear, type.prayer.fontFamily == type.body.fontFamily)
            }
        }
    }

    @Test fun materialDefaultsFollowTheSameHierarchyAsCustomControls() {
        for (clear in listOf(false, true)) {
            val type = TextStyles(clear, PrayerSize.STANDARD)
            val roles = type.material
            assertEquals(type.action, roles.labelLargeEmphasized)
            assertEquals(type.section, roles.titleLargeEmphasized)
            assertEquals("tnum", type.counter.fontFeatureSettings)
            val emphasized = listOf(roles.headlineLargeEmphasized, roles.headlineSmallEmphasized,
                roles.titleLargeEmphasized, roles.labelLargeEmphasized)
            val defaults = listOf(roles.headlineLarge, roles.headlineSmall, roles.titleLarge, roles.labelLarge)
            assertEquals(listOf(32.sp, 24.sp, 22.sp, 14.sp), emphasized.map { it.fontSize })
            assertEquals(listOf(40.sp, 32.sp, 28.sp, 20.sp), emphasized.map { it.lineHeight })
            for ((plain, accent) in defaults.zip(emphasized)) {
                assertEquals(plain.fontSize, accent.fontSize)
                assertEquals(plain.lineHeight, accent.lineHeight)
                assertEquals(plain.fontFamily, accent.fontFamily)
                assertTrue(accent.fontWeight!! > plain.fontWeight!!)
            }
            val hierarchy = listOf(roles.bodySmall, roles.bodyLarge, roles.headlineSmall,
                roles.headlineMedium, roles.headlineLarge)
            assertTrue(hierarchy.zipWithNext().all { (a, b) -> a.fontSize < b.fontSize })
            assertTrue(hierarchy.all { it.fontFamily == type.body.fontFamily && it.lineHeight > it.fontSize })
        }
    }
}
