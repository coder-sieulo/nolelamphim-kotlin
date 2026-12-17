package nolelamphim.vercel.app.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import nolelamphim.shared.generated.resources.Res
import nolelamphim.shared.generated.resources.nllp_splash
import nolelamphim.vercel.app.di.AppContainer
import nolelamphim.vercel.app.getPlatform
import org.jetbrains.compose.resources.imageResource

private const val INTRO_MS = 3000
private const val DOCK_MS = 680
private const val LOGO_ASPECT = 800f / 490f

private class LogoDestination {
    var bounds by mutableStateOf<Rect?>(null)
}

private val LocalDestination = compositionLocalOf<LogoDestination?> { null }

// The header and the animated logo use the same crop of the original PNG.
@Composable
internal fun HeaderLogo(modifier: Modifier = Modifier) {
    val destination = LocalDestination.current
    val logo = imageResource(Res.drawable.nllp_splash)
    Canvas(modifier.aspectRatio(LOGO_ASPECT).onGloballyPositioned { coordinates ->
        destination?.bounds = Rect(coordinates.positionInRoot(), coordinates.size.toSize())
    }) {
        if (destination == null) {
            val factor = size.width / 800f
            withTransform({
                scale(factor, factor, Offset.Zero)
                translate(-112f, -267f)
            }) { drawImage(logo) }
        }
    }
}

// Each trace is a reveal mask in the 1024 × 1024 PNG's original coordinate space.
private class Trace(val start: Int, val duration: Int, val color: Color, data: String) {
    val measure = PathMeasure().apply { setPath(PathParser().parsePathString(data).toPath(), false) }
    val segment = Path()
    var progress = 0f
    var distance = 0f

    fun advance(ms: Float) {
        progress = ((ms - start) / duration).coerceIn(0f, 1f)
        distance = measure.length * (.35f * progress + .65f * smooth(progress))
        segment.reset()
        if (distance > 0f) measure.getSegment(0f, distance, segment, true)
    }
}

private fun smooth(value: Float): Float {
    val t = value.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun logoTraces() = listOf(
    Trace(40, 1170, Color(0xFFFF6292),
        "M355 542 L258 376 C245 353 210 365 210 390 V634 A26 26 0 0 0 262 634 V476 L359 647 C373 671 408 661 408 634 V416"),
    Trace(530, 1240, Color(0xFFEF6AAF),
        "M355 542 V416 A52.5 52.5 0 0 1 460 416 V607 A53 53 0 0 0 513 660 H615 A53 53 0 0 0 668 607 V571"),
    Trace(980, 1060, Color(0xFFCB6AD2),
        "M616 549 V586 Q616 608 594 608 H534 Q512 608 512 586 V390 A26 26 0 0 1 564 390 V532 Q564 548 581 548 H723"),
    Trace(1560, 920, Color(0xFF898AFF),
        "M616 525 V401 Q616 364 654 364 H723 A92 92 0 0 1 723 548 H701"),
    Trace(1830, 680, Color(0xFF777BFF),
        "M668 524 V416 H721 A40 40 0 0 1 721 496 H694"),
)

@Composable
internal fun LaunchScreen(content: @Composable () -> Unit) {
    var finished by rememberSaveable { mutableStateOf(false) }
    val destination = remember { LogoDestination() }
    // Keep the navigation tree mounted so the home feed loads during the reveal.
    Box(Modifier.fillMaxSize().onPreviewKeyEvent { event ->
        !finished && when (event.key) {
            Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight,
            Key.DirectionCenter, Key.Enter, Key.NumPadEnter, Key.Spacebar -> true
            else -> false
        }
    }) {
        CompositionLocalProvider(LocalDestination provides if (finished) null else destination) {
            Box(if (finished) Modifier else Modifier.clearAndSetSemantics { }) { content() }
        }
        if (!finished) {
            val tv = remember { getPlatform().isTv }
            val reduced = remember { tv && AppContainer.tvPreferences.reducedMotion.value }
            val clock = remember { Animatable(if (reduced) INTRO_MS.toFloat() else 0f) }
            LaunchedEffect(Unit) {
                if (reduced) {
                    delay(600)
                } else {
                    val total = INTRO_MS + DOCK_MS
                    clock.animateTo(total.toFloat(), tween(total, easing = LinearEasing))
                }
                finished = true
            }
            SplashScreen(tv, destination) { clock.value }
        }
    }
}

@Composable
private fun SplashScreen(tv: Boolean, destination: LogoDestination, time: () -> Float) {
    var origin by remember { mutableStateOf<Rect?>(null) }
    fun progress() = smooth((time() - INTRO_MS) / DOCK_MS)
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.matchParentSize()
                .graphicsLayer { alpha = 1f - progress() }
                .background(if (tv) Color(0xFF0C0C15) else Color(0xFFF9F4E9)),
        )
        val width = minOf(maxWidth * .82f, maxHeight * .58f, 540.dp)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Measure outside the transformed layer to avoid feeding its motion back into the origin.
            Box(Modifier.width(width).onGloballyPositioned { coordinates ->
                origin = Rect(coordinates.positionInRoot(), coordinates.size.toSize())
            }) {
                LogoReveal(Modifier.fillMaxWidth().graphicsLayer {
                    val from = origin
                    val to = destination.bounds
                    val t = progress()
                    if (from != null && to != null && from.width > 0f && to.width > 0f) {
                        val delta = to.center - from.center
                        translationX = delta.x * t
                        translationY = delta.y * t
                        scaleX = 1f + (to.width / from.width - 1f) * t
                        scaleY = scaleX
                    } else {
                        alpha = 1f - t
                    }
                }, time)
            }
            Text(
                text = "NÔ LỆ LÀM PHIM",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (tv) Color(0xFFF8F0EC) else Color(0xFF171811),
                fontSize = if (tv) 16.sp else 12.sp,
                letterSpacing = if (tv) 5.sp else 4.sp,
                modifier = Modifier.graphicsLayer {
                    val reveal = smooth((time() - 2040f) / 660f)
                    alpha = reveal * (1f - smooth((time() - INTRO_MS) / 230f))
                    translationY = (1f - reveal) * 8.dp.toPx()
                },
            )
        }
    }
}

@Composable
private fun LogoReveal(modifier: Modifier, time: () -> Float) {
    val logo = imageResource(Res.drawable.nllp_splash)
    val traces = remember { logoTraces() }
    val pen = remember { Stroke(width = 40f, cap = StrokeCap.Round, join = StrokeJoin.Round) }
    Canvas(modifier.aspectRatio(LOGO_ASPECT).graphicsLayer {
        // Isolate SrcIn from the opaque splash background.
        compositingStrategy = CompositingStrategy.Offscreen
    }) {
        val ms = time()
        val factor = size.width / 800f
        withTransform({
            scale(factor, factor, Offset.Zero)
            translate(-112f, -267f)
        }) {
            if (ms >= 2590f) {
                drawImage(logo)
                return@withTransform
            }
            traces.forEach { trace ->
                trace.advance(ms)
                if (trace.distance > 0f) drawPath(trace.segment, Color.White, style = pen)
            }
            drawImage(logo, blendMode = BlendMode.SrcIn)
            if (ms > 2480f) drawImage(logo, alpha = smooth((ms - 2480f) / 110f))

            traces.forEach { trace ->
                val t = trace.progress
                if (t <= 0f || t >= 1f) return@forEach
                val head = trace.measure.getPosition(trace.distance)
                val intensity = minOf(1f, t * 9f, (1f - t) * 8f)
                val glow = Brush.radialGradient(
                    0f to Color(0xFFFFF6F2),
                    .13f to trace.color,
                    .38f to trace.color.copy(alpha = .4f),
                    1f to trace.color.copy(alpha = 0f),
                    center = head, radius = 57f,
                )
                drawCircle(glow, radius = 57f, center = head, alpha = intensity)
                drawCircle(Color.White, radius = 4.5f, center = head, alpha = intensity)
            }
        }
    }
}
