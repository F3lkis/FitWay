package br.com.fitway.ui.components

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.core.view.WindowCompat

@Composable
fun statusBarsAtLeast(designTop: Dp): WindowInsets =
    WindowInsets.statusBars.union(WindowInsets(top = designTop))

@Composable
fun navigationBarsAtLeast(designBottom: Dp): WindowInsets =
    WindowInsets.navigationBars.union(WindowInsets(bottom = designBottom))

@Composable
fun SystemBarsAppearance(lightBackground: Boolean) {
    val activity = LocalActivity.current ?: return
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = lightBackground
            isAppearanceLightNavigationBars = lightBackground
        }
    }
}
