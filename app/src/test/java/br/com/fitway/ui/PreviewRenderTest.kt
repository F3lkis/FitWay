package br.com.fitway.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import androidx.compose.ui.tooling.PreviewActivity
import androidx.test.core.app.ActivityScenario
import br.com.fitway.ui.sample.PreviewData
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

data class PreviewSpec(
    val name: String,
    val composable: String,
    val providerClass: String? = null,
    val index: Int = 0,
) {
    override fun toString() = name
}

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h844dp-xxhdpi")
class PreviewRenderTest(private val preview: PreviewSpec) {

    companion object {
        private val previewFunction = Regex(
            """@Preview\((?:[^()]|\([^)]*\))*\)\s*@Composable\s*(?:private\s+)?fun\s+(\w+)\(\s*(?:@PreviewParameter\((\w+)::class\))?""",
        )
        private val sourceRoot = File("src/main/java")

        private fun providerSize(provider: String): Int = when (provider) {
            "RoutinePreviewProvider" -> PreviewData.routines.size
            "ChallengePreviewProvider" -> PreviewData.challenges.size
            else -> error("provider desconhecido: $provider")
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun previews(): List<Array<Any>> = sourceRoot.walkTopDown()
            .filter { it.extension == "kt" }
            .flatMap { file ->
                val pkg = Regex("""^package\s+([\w.]+)""", RegexOption.MULTILINE).find(file.readText())!!.groupValues[1]
                val facade = "$pkg.${file.nameWithoutExtension}Kt"
                previewFunction.findAll(file.readText()).flatMap { match ->
                    val function = match.groupValues[1]
                    val provider = match.groupValues[2].ifBlank { null }
                    val base = "${file.nameWithoutExtension}-$function"
                    if (provider == null) {
                        sequenceOf(PreviewSpec(base, "$facade.$function"))
                    } else {
                        (0 until providerSize(provider)).asSequence().map { index ->
                            PreviewSpec("$base-$index", "$facade.$function", "br.com.fitway.ui.sample.$provider", index)
                        }
                    }
                }
            }
            .sortedBy { it.name }
            .map { arrayOf<Any>(it) }
            .toList()
    }

    @Test
    fun rendersWithoutErrors() {
        val app = RuntimeEnvironment.getApplication()
        val intent = Intent(app, PreviewActivity::class.java).putExtra("composable", preview.composable)
        preview.providerClass?.let {
            intent.putExtra("parameterProviderClassName", it).putExtra("parameterProviderIndex", preview.index)
        }
        ActivityScenario.launch<PreviewActivity>(intent).use { scenario ->
            repeat(5) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)) }
            scenario.onActivity { activity ->
                val view = activity.window.decorView
                assertTrue("preview sem conteúdo: ${preview.name}", view.width > 0 && view.height > 0)
                val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                view.draw(Canvas(bitmap))
                val dir = File("build/outputs/previews").apply { mkdirs() }
                File(dir, "${preview.name}.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
    }
}
