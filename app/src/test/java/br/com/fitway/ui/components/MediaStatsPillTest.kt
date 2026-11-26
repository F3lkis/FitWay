package br.com.fitway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.ui.theme.FigmaLinearGradient
import br.com.fitway.ui.theme.FitWayTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xxhdpi")
class MediaStatsPillTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pillHasFigmaHeight() {
        composeRule.setContent {
            FitWayTheme {
                MediaStatsPill(
                    stats = listOf(
                        MediaStat(R.drawable.ic_timer, "Tempo", "20 min"),
                        MediaStat(R.drawable.ic_flame, "Calorias", "95 kcal"),
                    ),
                    modifier = Modifier.testTag("pill"),
                )
            }
        }
        composeRule.onNodeWithTag("pill").assertHeightIsEqualTo(64.dp)
    }

    @Test
    fun figmaGradientFollowsTransformOnThinShapes() {
        val gradient = FigmaLinearGradient(
            a = -0.3209484f, b = 0.0440438f, c = 0.6123351f,
            stops = listOf(0f to Color.Red, 1f to Color.Blue),
        )
        composeRule.setContent {
            Box(
                Modifier
                    .testTag("gradient")
                    .size(258.dp, 64.dp)
                    .background(gradient.brush),
            )
        }
        val bitmap = composeRule.onNodeWithTag("gradient").captureToImage().asAndroidBitmap()
        val y = bitmap.height / 2
        for (u in listOf(0f, 0.5f, 1f)) {
            val x = ((bitmap.width - 1) * u).toInt()
            val expected = gradient.a * u + gradient.b * 0.5f + gradient.c
            val blue = (bitmap.getPixel(x, y) and 0xFF) / 255f
            assertEquals("posição no gradiente em u=$u", expected, blue, 0.02f)
        }
    }
}
