package dev.anilbeesetti.nextplayer.feature.videopicker.composables

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

object PinnedFolders {
    var paths by mutableStateOf(setOf<String>())
        private set

    private fun prefs(context: Context) = context.getSharedPreferences("pinned_folders", Context.MODE_PRIVATE)

    fun load(context: Context) {
        paths = prefs(context).getStringSet("paths", emptySet()).orEmpty().toSet()
    }

    fun toggle(context: Context, selected: List<String>) {
        load(context)
        paths = if (paths.containsAll(selected)) paths - selected.toSet() else paths + selected
        prefs(context).edit().putStringSet("paths", paths).apply()
    }
}

val PinIcon: ImageVector = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    .addPath(pathData = addPathNodes("M16,9V4h1V2H7v2h1v5c0,1.66 -1.34,3 -3,3v2h5.97v7l1,1 1,-1v-7H19v-2c-1.66,0 -3,-1.34 -3,-3z"), fill = SolidColor(Color.Black))
    .build()
