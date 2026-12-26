package design.tyncherov.uxtrainer.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

enum class MoltiMood(val key: String) {
    IDLE("idle"),
    HAPPY("happy"),
    CELEBRATE("celebrate"),
    FIRE("fire"),
    OOPS("oops"),
    ANGRY("angry"),
    SAD("sad"),
    SLEEP("sleep"),
    THINKING("thinking"),
    LOVE("love"),
    UX("ux"),
    QA("qa"),
}

@Serializable
private data class MoltiFrameStep(
    val id: String,
    val ms: Int,
)

@Serializable
private data class MoltiManifest(
    val staticFrames: Map<String, String> = emptyMap(),
    val loops: Map<String, List<List<MoltiFrameStep>>> = emptyMap(),
    val transitions: Map<String, Map<String, List<MoltiFrameStep>>> = emptyMap(),
)

private object MoltiAssetStore {
    private val json = Json { ignoreUnknownKeys = true }
    private var manifest: MoltiManifest? = null
    private val frameCache = LinkedHashMap<String, ImageBitmap>()

    private fun ensureManifest(context: Context): MoltiManifest {
        manifest?.let { return it }
        val loaded = runCatching {
            val raw = context.assets.open("molti/molti_manifest.json").bufferedReader().use { it.readText() }
            json.decodeFromString<MoltiManifest>(raw)
        }.getOrDefault(MoltiManifest())
        manifest = loaded
        return loaded
    }

    fun staticFrame(context: Context, mood: MoltiMood): String =
        ensureManifest(context).staticFrames[mood.key] ?: "${mood.key}_01"

    fun transition(context: Context, from: MoltiMood?, to: MoltiMood): List<MoltiFrameStep> {
        val key = from?.key ?: "_none"
        return ensureManifest(context).transitions[key]?.get(to.key).orEmpty()
    }

    fun loop(context: Context, mood: MoltiMood, tick: Int): List<MoltiFrameStep> {
        val variants = ensureManifest(context).loops[mood.key]
        if (variants.isNullOrEmpty()) {
            return listOf(MoltiFrameStep(staticFrame(context, mood), 1000))
        }
        return variants[tick % variants.size]
    }

    fun frame(context: Context, id: String): ImageBitmap? {
        frameCache[id]?.let { return it }
        val bmp = runCatching {
            context.assets.open("molti/$id.png").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull() ?: return null
        frameCache[id] = bmp
        return bmp
    }
}

@Composable
fun MoltiMascot(
    mood: MoltiMood,
    size: Dp = 92.dp,
    interactive: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var overrideMood by remember(mood) { mutableStateOf<MoltiMood?>(null) }
    var previousMood by remember { mutableStateOf<MoltiMood?>(null) }
    var currentFrameId by remember { mutableStateOf(MoltiAssetStore.staticFrame(context, mood)) }
    val tapTimes = remember { mutableStateListOf<Long>() }

    val activeMood = overrideMood ?: mood

    LaunchedEffect(activeMood) {
        val from = previousMood
        previousMood = activeMood

        val intro = MoltiAssetStore.transition(context, from, activeMood)
        for (step in intro) {
            currentFrameId = step.id
            delay(step.ms.coerceAtLeast(40).toLong())
        }

        var tick = 0
        while (true) {
            val seq = MoltiAssetStore.loop(context, activeMood, tick)
            tick += 1
            for (step in seq) {
                currentFrameId = step.id
                delay(step.ms.coerceAtLeast(40).toLong())
            }
        }
    }

    val image = MoltiAssetStore.frame(context, currentFrameId)
        ?: MoltiAssetStore.frame(context, MoltiAssetStore.staticFrame(context, activeMood))

    val tapModifier = if (interactive) {
        Modifier.clickable(
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
        ) {
            val now = System.currentTimeMillis()
            tapTimes.removeAll { now - it > 1500L }
            tapTimes.add(now)
            overrideMood = when {
                activeMood == MoltiMood.SLEEP || activeMood == MoltiMood.FIRE -> {
                    tapTimes.clear()
                    MoltiMood.IDLE
                }
                tapTimes.size >= 3 -> {
                    tapTimes.clear()
                    MoltiMood.FIRE
                }
                activeMood == MoltiMood.IDLE -> MoltiMood.HAPPY
                activeMood == MoltiMood.HAPPY -> MoltiMood.CELEBRATE
                else -> MoltiMood.IDLE
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .then(tapModifier),
        contentAlignment = Alignment.Center,
    ) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = "Мольти",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(size * 0.72f)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "M",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
