package br.com.fitway.ui.art

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import br.com.fitway.R
import br.com.fitway.ui.components.CroppedImage
import br.com.fitway.ui.components.ImageCrop
import br.com.fitway.ui.theme.FitWayColors

enum class ArtSlot(val width: Float, val height: Float) {
    Featured(280f, 174f),
    Plan(100f, 100f),
    Tile(72f, 72f),
    Warmup(66f, 66f),
    AdjustPlan(62.857f, 62.857f),
    Round(58f, 58f),
    Video(350f, 250f),
    ChallengeVideo(350f, 163f),
    Banner(350f, 180f),
    ;

    val centered: ImageCrop get() = ImageCrop(width, height, 0f, 0f, width, height)
}

class Art(@DrawableRes val drawable: Int, private val crops: Map<ArtSlot, ImageCrop> = emptyMap()) {
    fun crop(slot: ArtSlot): ImageCrop = crops[slot] ?: slot.centered
}

object WorkoutArt {

    private fun crop(slot: ArtSlot, left: Float, top: Float, width: Float, height: Float, mirrored: Boolean = false) =
        slot to ImageCrop(slot.width, slot.height, left, top, width, height, mirrored)

    private val registry: Map<String, Art> = mapOf(
        "legs" to Art(
            R.drawable.img_workout_legs,
            mapOf(
                crop(ArtSlot.Featured, -122f, -110f, 504f, 336f),
                crop(ArtSlot.Video, -152f, -120f, 624f, 416f),
                crop(ArtSlot.ChallengeVideo, -152f, -78.24f, 624f, 271.232f),
            ),
        ),
        "gym" to Art(R.drawable.img_workout_gym, mapOf(crop(ArtSlot.Featured, -23f, -14f, 304f, 203f))),
        "home_banner" to Art(
            R.drawable.img_banner_home_workout,
            mapOf(crop(ArtSlot.Banner, -4f, -36f, 378f, 252f, mirrored = true)),
        ),
        "pushups" to Art(
            R.drawable.img_plan_pushups,
            mapOf(
                crop(ArtSlot.Plan, -21.111f, -1.111f, 151.111f, 101.111f),
                crop(ArtSlot.AdjustPlan, -13.27f, -0.698f, 94.984f, 63.556f),
            ),
        ),
        "squat_gym" to Art(R.drawable.img_plan_squat, mapOf(crop(ArtSlot.Plan, -58.889f, -20f, 222.222f, 146.667f))),
        "plank_home" to Art(R.drawable.img_plan_plank, mapOf(crop(ArtSlot.Plan, -45.556f, -7.778f, 168.889f, 112.222f))),
        "abs" to Art(R.drawable.img_abs, mapOf(crop(ArtSlot.Tile, -4f, -2f, 112f, 75f))),
        "shoulders" to Art(R.drawable.img_shoulders, mapOf(crop(ArtSlot.Tile, -26f, -10f, 130f, 86f))),
        "plank" to Art(R.drawable.img_plank, mapOf(crop(ArtSlot.Tile, -24f, -1f, 98f, 74f))),
        "biceps" to Art(
            R.drawable.img_biceps,
            mapOf(crop(ArtSlot.Tile, -8f, -2f, 116f, 77f), crop(ArtSlot.Round, -5f, -5f, 84f, 55f)),
        ),
        "warmup_legs" to Art(
            R.drawable.img_warmup_legs,
            mapOf(
                crop(ArtSlot.Warmup, -37f, -5f, 108f, 72f),
                crop(ArtSlot.AdjustPlan, -37.286f, -5.286f, 108f, 72f),
            ),
        ),
        "warmup_back" to Art(R.drawable.img_warmup_back, mapOf(crop(ArtSlot.Warmup, -9f, -24f, 94f, 94f))),
        "jumping_jacks" to Art(R.drawable.img_jumping_jacks, mapOf(crop(ArtSlot.Round, -8f, -1f, 90f, 60f))),
        "squats" to Art(R.drawable.img_round_squats, mapOf(crop(ArtSlot.Round, -42f, -5f, 129f, 72f))),
        "senior_gym" to Art(R.drawable.img_senior_gym),
        "senior_home" to Art(R.drawable.img_senior_home),
        "outdoor_circuit" to Art(R.drawable.img_outdoor_circuit),
        "home_strength" to Art(R.drawable.img_home_strength),
        "warmup_pretraining" to Art(R.drawable.img_warmup_pretraining),
        "warmup_quick" to Art(R.drawable.img_warmup_quick),
        "warmup_full_body" to Art(R.drawable.img_warmup_full_body),
        "challenge_climber" to Art(R.drawable.img_challenge_climber),
    )

    val keys: List<String> get() = registry.keys.toList()

    fun of(key: String?): Art? = key?.let(registry::get)
}

@Composable
fun WorkoutImage(
    imageKey: String?,
    slot: ArtSlot,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
) {
    val art = WorkoutArt.of(imageKey)
    if (art == null) {
        Box(modifier.background(FitWayColors.Slate, shape))
    } else {
        CroppedImage(image = art.drawable, crop = art.crop(slot), modifier = modifier, shape = shape)
    }
}
