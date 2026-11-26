package br.com.fitway.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.max
import kotlin.math.roundToInt

@Immutable
data class ImageCrop(
    val frameWidth: Float,
    val frameHeight: Float,
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val mirrored: Boolean = false,
)

@Composable
fun CroppedImage(
    @DrawableRes image: Int,
    crop: ImageCrop,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    contentDescription: String? = null,
) {
    val bitmap = ImageBitmap.imageResource(image)
    val semantics = if (contentDescription != null) {
        Modifier.semantics {
            this.contentDescription = contentDescription
            role = Role.Image
        }
    } else {
        Modifier
    }
    Box(
        modifier
            .then(semantics)
            .clip(shape)
            .drawBehind { drawCropped(bitmap, crop) },
    )
}

private fun DrawScope.drawCropped(bitmap: ImageBitmap, crop: ImageCrop) {
    val unit = max(size.width / crop.frameWidth, size.height / crop.frameHeight)
    val originX = (size.width - crop.frameWidth * unit) / 2f
    val originY = (size.height - crop.frameHeight * unit) / 2f
    val target = Rect(
        left = originX + crop.left * unit,
        top = originY + crop.top * unit,
        right = originX + (crop.left + crop.width) * unit,
        bottom = originY + (crop.top + crop.height) * unit,
    )
    val cover = max(target.width / bitmap.width, target.height / bitmap.height)
    val drawSize = IntSize((bitmap.width * cover).roundToInt(), (bitmap.height * cover).roundToInt())
    val drawOffset = IntOffset(
        (target.center.x - drawSize.width / 2f).roundToInt(),
        (target.center.y - drawSize.height / 2f).roundToInt(),
    )
    clipRect(target.left, target.top, target.right, target.bottom) {
        scale(scaleX = if (crop.mirrored) -1f else 1f, scaleY = 1f, pivot = target.center) {
            drawImage(
                image = bitmap,
                dstOffset = drawOffset,
                dstSize = drawSize,
                filterQuality = FilterQuality.Medium,
            )
        }
    }
}
