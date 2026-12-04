package io.github.shiaho777.logsleuth.app.ui.guide

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateValueAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.theme.SleuthMotion
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
internal fun TourOverlay(tour: TourController, onExit: () -> Unit) {
    val step = tour.step ?: return
    BackHandler(onBack = onExit)
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screen = Rect(0f, 0f, constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val safe = WindowInsets.safeDrawing
        val safeArea = Rect(
            safe.getLeft(density, direction).toFloat(), safe.getTop(density).toFloat(),
            screen.right - safe.getRight(density, direction), screen.bottom - safe.getBottom(density),
        )
        val target = tour.anchor?.takeIf { it.step == step }?.bounds?.intersect(safeArea)?.takeUnless { it.isEmpty }
        val padded = target?.inflate(with(density) { 5.dp.toPx() })?.intersect(screen)
        var lastTarget by remember { mutableStateOf<Rect?>(null) }
        if (target != null) SideEffect { lastTarget = target }
        val placement = target ?: lastTarget?.intersect(safeArea)?.takeUnless { it.isEmpty }
        val destination = padded ?: placement
        Spotlight(step, screen, destination, visible = target != null)

        if (target == null) TouchShield(screen)
        else {
            TouchShield(Rect(0f, 0f, screen.right, target.top))
            TouchShield(Rect(0f, target.bottom, screen.right, screen.bottom))
            TouchShield(Rect(0f, target.top, target.left, target.bottom))
            TouchShield(Rect(target.right, target.top, screen.right, target.bottom))
        }

        val wide = maxWidth >= 620.dp
        val gap = with(density) { 12.dp.toPx() }
        val available = (safeArea.width - 2 * gap).coerceAtLeast(1f)
        val width = minOf(with(density) { 400.dp.toPx() }, if (wide) available * 0.46f else available)
        val sideBySide = wide && placement != null && maxOf(placement.left - safeArea.left, safeArea.right - placement.right) > width + 2 * gap
        val above = placement != null && placement.center.y > safeArea.center.y
        val limit = when {
            placement == null || sideBySide -> safeArea.height
            above -> placement.top - safeArea.top
            else -> safeArea.bottom - placement.bottom
        }
        val x = if (sideBySide && placement != null) {
            if (placement.center.x < safeArea.center.x) safeArea.right - gap - width else safeArea.left + gap
        } else safeArea.center.x - width / 2
        var height by remember { mutableIntStateOf(0) }
        val y = when {
            placement == null || sideBySide -> safeArea.center.y - height / 2f
            above -> placement.top - gap - height
            else -> placement.bottom + gap
        }.coerceIn(safeArea.top + gap, maxOf(safeArea.top + gap, safeArea.bottom - gap - height))
        val position = animateIntOffsetAsState(IntOffset(x.roundToInt(), y.roundToInt()), tween(230), label = "coachPlacement")
        CoachCard(
            step, tour.message, onExit,
            Modifier.absoluteOffset { position.value }
                .width(with(density) { width.toDp() })
                .heightIn(max = with(density) { (limit - 2 * gap).coerceAtLeast(1f).toDp() })
                .onSizeChanged { height = it.height },
        )
    }
}

@Composable
private fun CoachCard(step: TourStep, message: Int?, onExit: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        color = colors.surfaceContainerHigh,
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, colors.outlineVariant),
        shadowElevation = 8.dp,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 18.dp, end = 12.dp, bottom = 16.dp, top = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    TourStep.entries.forEach { item ->
                        Spacer(Modifier.width(if (item == step) 13.dp else 5.dp).height(4.dp)
                            .background(if (item.ordinal <= step.ordinal) colors.primary else colors.outlineVariant, CircleShape))
                    }
                }
                Text(stringResource(R.string.tour_progress, step.ordinal + 1, TourStep.entries.size),
                    style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                IconButton(onClick = onExit) { Icon(Icons.Default.Close, stringResource(R.string.tour_exit), Modifier.size(18.dp)) }
            }
            AnimatedContent(step, transitionSpec = { SleuthMotion.swap(18) }, label = "coachInstruction") { item ->
                Column(Modifier.padding(end = 6.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
                    val title = if (item == TourStep.RESULT && message == R.string.crashes_empty) R.string.nav_crashes else item.title
                    Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(stringResource(message ?: item.instruction), style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant)
                }
            }
            if (step == TourStep.RESULT) {
                TextButton(onClick = onExit, modifier = Modifier.align(Alignment.End)) { Text(stringResource(R.string.tour_done)) }
            }
        }
    }
}

@Composable
private fun Spotlight(step: TourStep, screen: Rect, destination: Rect?, visible: Boolean) {
    val accent = Color(0xFF9DE6CA)
    if (destination != null) {
        val focus = animateValueAsState(destination, Rect.VectorConverter, tween(300), label = "spotlight")
        val opacity = animateFloatAsState(if (!visible) 0f else 1f, tween(130), label = "focusVisibility")
        val pulse = remember { Animatable(1f) }
        LaunchedEffect(step, visible) {
            if (visible) {
                pulse.snapTo(0f)
                pulse.animateTo(1f, tween(900))
            }
        }
        val path = remember { Path() }
        Canvas(Modifier.fillMaxSize()) {
            val rect = focus.value
            val radius = CornerRadius(14.dp.toPx())
            path.rewind()
            path.fillType = PathFillType.EvenOdd
            path.addRect(screen)
            path.addRoundRect(RoundRect(rect, radius))
            drawPath(path, Color.Black.copy(alpha = 0.68f))
            drawRoundRect(Color.Black.copy(alpha = 0.68f * (1f - opacity.value)), rect.topLeft, rect.size, radius)
            val sweep = pulse.value
            if (sweep > 0f && sweep < 1f) {
                val y = rect.top + rect.height * sweep
                val inset = minOf(rect.width / 3f, 12.dp.toPx())
                drawLine(
                    Brush.horizontalGradient(listOf(Color.Transparent, accent, Color.Transparent), rect.left, rect.right),
                    Offset(rect.left + inset, y), Offset(rect.right - inset, y),
                    strokeWidth = 2.dp.toPx(), alpha = sin(PI * sweep).toFloat() * opacity.value * 0.65f,
                )
            }
            val glow = rect.inflate(2.dp.toPx() + 9.dp.toPx() * pulse.value)
            drawRoundRect(accent.copy(alpha = (1f - pulse.value) * opacity.value * 0.65f),
                glow.topLeft, glow.size, radius, style = Stroke(3.dp.toPx()))
            drawRoundRect(accent.copy(alpha = opacity.value), rect.topLeft, rect.size, radius, style = Stroke(2.dp.toPx()))
        }
    } else Spacer(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.68f)))
}

@Composable
private fun TouchShield(rect: Rect) {
    if (rect.isEmpty) return
    val density = LocalDensity.current
    Spacer(Modifier.absoluteOffset { IntOffset(rect.left.roundToInt(), rect.top.roundToInt()) }
        .size(with(density) { rect.width.toDp() }, with(density) { rect.height.toDp() })
        .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } })
}
