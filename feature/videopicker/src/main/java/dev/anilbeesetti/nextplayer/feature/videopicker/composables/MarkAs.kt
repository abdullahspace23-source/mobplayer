package dev.anilbeesetti.nextplayer.feature.videopicker.composables

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import dev.anilbeesetti.nextplayer.core.model.NewMarks

object NewMarksStore {
    private fun prefs(context: Context) = context.getSharedPreferences("new_marks", Context.MODE_PRIVATE)

    fun load(context: Context) {
        NewMarks.values = prefs(context).all.mapNotNull { (path, mark) -> (mark as? Long)?.let { path to it } }.toMap()
    }

    fun set(context: Context, paths: List<String>, isNew: Boolean) {
        val mark = System.currentTimeMillis() * if (isNew) 1 else -1
        val editor = prefs(context).edit()
        paths.forEach { editor.putLong(it, mark) }
        editor.apply()
        load(context)
    }
}

val BrushIcon: ImageVector = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
    .addPath(
        pathData = addPathNodes("M20.7,3.3c-0.5,-0.5 -1.3,-0.4 -2,0.3L10.5,12.4l1.9,1.9 8,-8.9c0.8,-0.9 0.9,-1.6 0.3,-2.1zM9.6,13.3c-2,-0.3 -3.6,1 -3.9,3 -0.2,1.5 -1,2.6 -2.7,3.2 2.6,1.4 6.1,1.2 7.6,-0.8 1,-1.3 1.1,-2.9 0.8,-3.6z"),
        fill = SolidColor(Color.Black),
    )
    .build()

@Composable
fun MarkAsDialog(onDismiss: () -> Unit, onMark: (Boolean) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Mark as") },
        text = {
            Column {
                listOf("New" to true, "None" to false).forEach { (label, isNew) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onMark(isNew) }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = false, onClick = null)
                        Text(label, modifier = Modifier.padding(start = 16.dp))
                    }
                }
            }
        },
        confirmButton = {},
    )
}
