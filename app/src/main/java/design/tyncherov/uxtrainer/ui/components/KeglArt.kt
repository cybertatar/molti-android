package design.tyncherov.uxtrainer.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import design.tyncherov.uxtrainer.R
import design.tyncherov.uxtrainer.ui.theme.BrandColors
import java.io.File

enum class KeglMood { HAPPY, CELEBRATE, SAD }

val AVATAR_PRESETS: List<Pair<String, Color>> = listOf(
    "kegl-mint" to BrandColors.KeglMint,
    "kegl-sky" to Color(0xFFBFDBFE),
    "kegl-lemon" to Color(0xFFFEF08A),
    "kegl-night" to Color(0xFF1F2438),
)

private fun drawableForPreset(presetId: String): Int = when (presetId) {
    "kegl-sky", "kegl-blue" -> R.drawable.kegl_blue
    "kegl-lemon", "kegl-yellow", "kegl-peach" -> R.drawable.kegl_yellow
    "kegl-night", "kegl-lavender", "kegl-rose" -> R.drawable.kegl_night
    else -> R.drawable.kegl_mint
}

fun copyAvatarToInternalStorage(context: Context, uri: Uri): String? = runCatching {
    val target = File(context.filesDir, "custom_avatar.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        target.outputStream().use { output -> input.copyTo(output) }
    }
    target.absolutePath
}.getOrNull()

/**
 * Renders the canonical pixel-art Kegle mascot from the original iOS/Mini App PNG assets
 * using nearest-neighbor (`FilterQuality.None`) so every pixel stays razor-sharp.
 */
@Composable
fun KeglPixelSprite(
    mood: KeglMood = KeglMood.HAPPY,
    size: Dp = 64.dp,
    presetId: String = "kegl-mint",
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resId = remember(presetId, mood) {
        when {
            mood == KeglMood.SAD -> R.drawable.kegl_night
            else -> drawableForPreset(presetId)
        }
    }
    val bitmap = remember(resId) {
        BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = "Molti",
            contentScale = ContentScale.Crop,
            filterQuality = FilterQuality.High,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(size * 0.24f)),
        )
    }
}

@Composable
fun KeglAvatarBadge(
    presetId: String,
    size: Dp = 44.dp,
    customAvatarUri: String? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val customBitmap = remember(customAvatarUri) {
        if (customAvatarUri.isNullOrBlank()) null
        else runCatching {
            val file = File(customAvatarUri)
            if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
        }.getOrNull()
    }
    val resId = drawableForPreset(presetId)
    val presetBitmap = remember(resId) {
        BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()
    }
    val bg = AVATAR_PRESETS.firstOrNull { it.first == presetId }?.second ?: BrandColors.KeglMint

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center,
    ) {
        when {
            customBitmap != null -> Image(
                bitmap = customBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            presetBitmap != null -> Image(
                bitmap = presetBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.None,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
