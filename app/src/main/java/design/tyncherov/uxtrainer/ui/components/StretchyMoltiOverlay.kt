package design.tyncherov.uxtrainer.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private val HANG_PHRASES_RU = listOf(
    "ой, тянусь!",
    "держись!",
    "не отклеюсь!",
    "бульк!",
    "я же желешка!",
    "ай, щекотно!",
    "выше уже потолок!",
    "сейчас чпокну!",
    "скольжу вниз!",
    "отпусти, я в космос!",
    "тянусь как сыр!",
    "ну всё, я жвачка...",
)

private val HANG_PHRASES_EN = listOf(
    "stretchy!",
    "holding on!",
    "won't unstick!",
    "bloop!",
    "i'm pure jelly!",
    "hey, that tickles!",
    "ceiling ahead!",
    "about to pop!",
    "slipping down!",
    "launch me to space!",
    "melted cheese mode!",
    "i'm gum now...",
)

private object HangingMoltiAssets {
    private val cache = HashMap<String, ImageBitmap>()

    fun frame(context: Context, id: String): ImageBitmap? {
        cache[id]?.let { return it }
        val bmp = runCatching {
            context.assets.open("molti/$id.png").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull() ?: return null
        cache[id] = bmp
        return bmp
    }
}

/**
 * Container that listens for top pull-down overscroll from nested scrollables
 * and stretches Molti out from beneath the status bar on an elastic slime tether.
 */
@Composable
fun StretchyMoltiContainer(
    lang: String,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val hangDelayPx = with(density) { 10.dp.toPx() }
    val maxPullPx = with(density) { 120.dp.toPx() }
    val maxTotalPullPx = hangDelayPx + maxPullPx + with(density) { 74.dp.toPx() }

    val pullPx = remember { Animatable(0f) }
    var didFireHaptic by remember { mutableStateOf(false) }
    var phraseIndex by remember { mutableIntStateOf(0) }

    val phrases = if (lang.startsWith("en", ignoreCase = true)) HANG_PHRASES_EN else HANG_PHRASES_RU

    val nestedScrollConnection = remember(maxTotalPullPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y < 0f && pullPx.value > 0f) {
                    val consumed = max(available.y, -pullPx.value)
                    val target = (pullPx.value + consumed).coerceAtLeast(0f)
                    scope.launch { pullPx.snapTo(target) }
                    return Offset(0f, consumed)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f) {
                    val damped = available.y * 0.62f
                    val next = (pullPx.value + damped).coerceAtMost(maxTotalPullPx)
                    scope.launch { pullPx.snapTo(next) }
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pullPx.value > 0f) {
                    pullPx.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.56f, stiffness = 260f),
                    )
                }
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (pullPx.value > 0f) {
                    pullPx.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.56f, stiffness = 260f),
                    )
                }
                return Velocity.Zero
            }
        }
    }

    val rawPx = max(0f, pullPx.value - hangDelayPx)
    val extraPx = max(0f, rawPx - maxPullPx)
    val p = (rawPx / maxPullPx).coerceIn(0f, 1f)
    val emerge = (p / 0.42f).coerceIn(0f, 1f)
    val e = emerge * emerge * (3f - 2f * emerge)
    val stretch = ((p - 0.42f) / 0.58f).coerceAtLeast(0f)
    val tension = (stretch + extraPx / with(density) { 140.dp.toPx() }).coerceIn(0f, 1f)
    val tetherLenDp = with(density) { (12.dp.toPx() * e + stretch * 44.dp.toPx() + min(26.dp.toPx(), extraPx * 0.35f)).toDp() }
    val collarScale = 0.4f + 0.6f * e
    val oozeOpacity = (rawPx / with(density) { 14.dp.toPx() }).coerceIn(0f, 1f)
    val isFull = p >= 0.94f

    LaunchedEffect(isFull) {
        if (isFull && !didFireHaptic) {
            didFireHaptic = true
            phraseIndex = (phraseIndex + 1) % phrases.size
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        } else if (!isFull) {
            didFireHaptic = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection),
    ) {
        content()

        if (rawPx > 0.5f) {
            val transition = rememberInfiniteTransition(label = "molti-hang")
            val sway by transition.animateFloat(
                initialValue = -1f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 560, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "sway",
            )
            val bob by transition.animateFloat(
                initialValue = -1f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bob",
            )

            val frameId = when {
                p < 0.55f -> "hang_01"
                p < 0.85f -> "hang_02"
                bob >= 0f -> "hang_03"
                else -> "hang_02"
            }
            val bitmap = remember(frameId) { HangingMoltiAssets.frame(context, frameId) }
            val moltiSize = 82.dp
            val canvasW = 64.dp
            val elasticYPx = with(density) { (bob * 1.4f * p).dp.toPx() }
            val moltiYPx = with(density) { ((-moltiSize + 4.dp).toPx() * (1f - e) + (tetherLenDp - 15.dp).toPx() * e) } + elasticYPx

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(240.dp)
                    .clipToBounds()
                    .zIndex(50f),
                contentAlignment = Alignment.TopCenter,
            ) {
                Box(
                    modifier = Modifier
                        .width(moltiSize)
                        .height(240.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            rotationZ = sway * 4.5f * e * p
                            alpha = oozeOpacity
                        },
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(canvasW)
                            .height(tetherLenDp + 14.dp),
                    ) {
                        val len = max(0f, size.height - 14.dp.toPx())
                        val cx = size.width / 2f
                        val topHalfW = ((24f - tension * 5f) * collarScale).dp.toPx()
                        val waistHalfW = max(3.5f, (13.5f - tension * 8.2f) * collarScale).dp.toPx()
                        val bottomHalfW = ((6.8f - tension * 1.1f) * collarScale).dp.toPx()
                        val endY = len + 14.dp.toPx()
                        val edgeEndY = len + 12.dp.toPx()

                        val bodyPath = Path().apply {
                            moveTo(cx - topHalfW, 0f)
                            cubicTo(
                                cx - topHalfW * 0.85f, len * 0.22f,
                                cx - waistHalfW * 1.15f, len * 0.36f,
                                cx - waistHalfW, len * 0.56f,
                            )
                            cubicTo(
                                cx - waistHalfW * 0.92f, len * 0.78f,
                                cx - bottomHalfW * 1.05f, len * 0.94f,
                                cx - bottomHalfW, endY,
                            )
                            lineTo(cx + bottomHalfW, endY)
                            cubicTo(
                                cx + bottomHalfW * 1.05f, len * 0.94f,
                                cx + waistHalfW * 0.92f, len * 0.78f,
                                cx + waistHalfW, len * 0.56f,
                            )
                            cubicTo(
                                cx + waistHalfW * 1.15f, len * 0.36f,
                                cx + topHalfW * 0.85f, len * 0.22f,
                                cx + topHalfW, 0f,
                            )
                            close()
                        }

                        val leftEdge = Path().apply {
                            moveTo(cx - topHalfW, 0f)
                            cubicTo(
                                cx - topHalfW * 0.85f, len * 0.22f,
                                cx - waistHalfW * 1.15f, len * 0.36f,
                                cx - waistHalfW, len * 0.56f,
                            )
                            cubicTo(
                                cx - waistHalfW * 0.92f, len * 0.78f,
                                cx - bottomHalfW * 1.05f, len * 0.94f,
                                cx - bottomHalfW, edgeEndY,
                            )
                        }

                        val rightEdge = Path().apply {
                            moveTo(cx + topHalfW, 0f)
                            cubicTo(
                                cx + topHalfW * 0.85f, len * 0.22f,
                                cx + waistHalfW * 1.15f, len * 0.36f,
                                cx + waistHalfW, len * 0.56f,
                            )
                            cubicTo(
                                cx + waistHalfW * 0.92f, len * 0.78f,
                                cx + bottomHalfW * 1.05f, len * 0.94f,
                                cx + bottomHalfW, edgeEndY,
                            )
                        }

                        val shineX = cx - waistHalfW * 0.48f
                        val shinePath = Path().apply {
                            moveTo(cx - topHalfW * 0.48f, 4.dp.toPx())
                            quadraticTo(shineX - 1.5.dp.toPx(), len * 0.42f, shineX, len * 0.78f)
                        }

                        drawPath(
                            path = bodyPath,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFB0E3FF),
                                    Color(0xFF7DC9FA),
                                    Color(0xFF9EDBFF),
                                ),
                            ),
                        )
                        drawPath(
                            path = shinePath,
                            color = Color.White.copy(alpha = 0.72f),
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                        )
                        val strokeColor = Color(0xFF2B4561)
                        drawPath(
                            path = leftEdge,
                            color = strokeColor,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawPath(
                            path = rightEdge,
                            color = strokeColor,
                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(moltiSize)
                                .graphicsLayer {
                                    transformOrigin = TransformOrigin(0.5f, 0f)
                                    translationY = moltiYPx
                                    scaleX = (0.52f + 0.48f * e) * (1f - tension * 0.06f)
                                    scaleY = (0.68f + 0.32f * e) * (1f + tension * 0.08f)
                                },
                        )
                    }

                    AnimatedVisibility(
                        visible = p > 0.82f,
                        enter = scaleIn(initialScale = 0.7f) + fadeIn(),
                        exit = scaleOut(targetScale = 0.7f) + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset {
                                IntOffset(
                                    x = with(density) { 68.dp.toPx() }.roundToInt(),
                                    y = with(density) { (tetherLenDp + 18.dp).toPx() }.roundToInt(),
                                )
                            },
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                            shadowElevation = 4.dp,
                        ) {
                            Text(
                                text = phrases[phraseIndex % phrases.size],
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
