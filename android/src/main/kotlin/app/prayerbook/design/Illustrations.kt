@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package app.prayerbook.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import app.prayerbook.R
import prayerbook.pack.Seal

object Emblems {
    val rosette: Shape @Composable get() = MaterialShapes.Cookie12Sided.toShape()
}

/** A Studio key always refers to the same illustration, regardless of language or system palette. */
@get:DrawableRes
internal val Seal.illustration: Int
    get() = when (this) {
        Seal.ROSARY -> R.drawable.print_rosary
        Seal.MERCY -> R.drawable.print_mercy
        Seal.FAMILIAR -> R.drawable.print_familiar
        Seal.EVERYDAY -> R.drawable.print_everyday
        Seal.MARIAN -> R.drawable.print_marian
        Seal.FILIPINO -> R.drawable.print_filipino
        Seal.NOVENAS -> R.drawable.print_novenas
        Seal.LITANIES -> R.drawable.print_litanies
        Seal.STATIONS -> R.drawable.print_stations
        Seal.HEALING -> R.drawable.print_healing
        Seal.FAMILY -> R.drawable.print_family
        Seal.DEPARTED -> R.drawable.print_departed
        Seal.EUCHARIST -> R.drawable.print_eucharist
        Seal.CONFESSION -> R.drawable.print_confession
        Seal.SHRINES -> R.drawable.print_shrines
        Seal.OCCASIONS -> R.drawable.print_occasions
        Seal.SEASONS -> R.drawable.print_seasons
    }

@Composable
fun AlbumPrint(seal: Seal, modifier: Modifier = Modifier) {
    Image(painterResource(seal.illustration), contentDescription = null, modifier, contentScale = ContentScale.Crop)
}
