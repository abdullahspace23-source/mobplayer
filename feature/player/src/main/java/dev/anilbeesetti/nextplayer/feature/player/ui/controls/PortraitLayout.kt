package dev.anilbeesetti.nextplayer.feature.player.ui.controls

import android.content.res.Configuration
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun isPortraitLayout(): Boolean = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

@Composable
fun portraitTopBlockHeight(): Dp {
    val inset = WindowInsets.systemBars.union(WindowInsets.displayCutout).asPaddingValues().calculateTopPadding()
        return inset + 120.dp
}

@Composable
fun portraitVideoHeight(): Dp = (LocalConfiguration.current.screenWidthDp * 9 / 16).dp

@Composable
fun portraitTopBlock(modifier: Modifier): Modifier =
    if (isPortraitLayout()) modifier.height(portraitTopBlockHeight()) else modifier

@Composable
fun portraitVideoModifier(): Modifier =
    if (isPortraitLayout()) {
                Modifier.padding(top = portraitTopBlockHeight() - 120.dp).height(portraitVideoHeight())
    } else {
        Modifier
    }

@Composable
fun PortraitVideoSpacer() {
        Spacer(modifier = Modifier.height(maxOf(0.dp, portraitVideoHeight() - 208.dp)))
}
