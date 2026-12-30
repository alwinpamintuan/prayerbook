package app.prayerbook.design

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.prayerbook.R

// Three 3× prints from design/review-0.10/src/prints.js. The parent owns the crop and shape.
@Composable
internal fun PedroPortrait(modifier: Modifier = Modifier) = Artwork(R.drawable.pedro_coast, modifier)

@Composable
internal fun JudeHarbor(modifier: Modifier = Modifier) = Artwork(R.drawable.jude_harbor, modifier)
