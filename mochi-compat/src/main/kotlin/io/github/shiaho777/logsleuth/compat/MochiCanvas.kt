@file:Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE")
@file:JvmName("MochiCanvas")

package io.github.shiaho777.logsleuth.compat

import android.os.Build
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.CompositingStrategy
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt
import ui.feice.mochi.effect.content.blurSigma
import ui.feice.mochi.effect.content.continuousBlurRadius
import ui.feice.mochi.effect.content.StepRatio
import ui.feice.mochi.effect.content.steppedBlurLevel
import ui.feice.mochi.effect.glow.MochiGlowState
import ui.feice.mochi.effect.glow.drawGlow
import ui.feice.mochi.effect.metaball.MochiBlob
import ui.feice.mochi.effect.metaball.MochiMetaballColors
import ui.feice.mochi.effect.metaball.MochiMetaballFrame
import ui.feice.mochi.effect.metaball.MochiMetaballRenderer
import ui.feice.mochi.effect.metaball.MochiMetaballShadow
import ui.feice.mochi.utils.usesDirectGl

internal fun useShadowShader(): Boolean = when (Build.VERSION.SDK_INT) {
    in 28..32 -> false
    else -> Build.VERSION.SDK_INT >= 33 || usesDirectGl
}

internal fun useCanvasBlur(): Boolean = Build.VERSION.SDK_INT in 29..30

private val samples = floatArrayOf(-1.48f, -0.55f, 0f, 0.55f, 1.48f)

@JvmName("mochiBlurLayer")
internal fun Modifier.canvasBlur(
    continuous: Boolean,
    overflow: Dp,
    alpha: (() -> Float)?,
    radius: () -> Dp,
): Modifier {
    return drawWithCache {
        val plan = derivedStateOf {
            val px = radius().toPx()
            if (continuous) continuousBlurRadius(px) else {
                val level = steppedBlurLevel(px)
                if (level < 0) 0f else StepRatio.pow(level)
            }
        }
        val active = derivedStateOf { plan.value > 0f }
        if (!active.value || size.minDimension < 1f) {
            return@drawWithCache onDrawWithContent {
                if (alpha == null || alpha() > 0.001f) drawContent()
            }
        }
        val source = obtainGraphicsLayer()
        val horizontal = obtainGraphicsLayer()
        val result = obtainGraphicsLayer()
        result.compositingStrategy = CompositingStrategy.Offscreen
        source.blendMode = BlendMode.Plus
        horizontal.blendMode = BlendMode.Plus
        source.alpha = 1f / samples.size
        horizontal.alpha = 1f / samples.size
        onDrawWithContent {
            if (alpha != null && alpha() <= 0.001f) return@onDrawWithContent
            val r = plan.value
            val sigma = blurSigma(r)
            val factor = max(1f, sigma / 1.35f)
            val spread = sigma / factor
            val pad = ceil((overflow.toPx().coerceAtLeast(0f) + 3f * sigma) / factor)
            val bounds = IntSize(
                ceil(size.width / factor + pad * 2).toInt(),
                ceil(size.height / factor + pad * 2).toInt(),
            )
            source.record(bounds) {
                translate(pad, pad) {
                    scale(1f / factor, Offset.Zero) { this@onDrawWithContent.drawContent() }
                }
            }
            horizontal.record(bounds) {
                for (x in samples) translate(left = x * spread) { drawLayer(source) }
            }
            result.record(bounds) {
                for (y in samples) translate(top = y * spread) { drawLayer(horizontal) }
            }
            scale(factor, Offset.Zero) {
                translate(-pad, -pad) { drawLayer(result) }
            }
        }
    }
}

@JvmName("drawMochiMetaball")
internal fun DrawScope.canvasMetaball(
    renderer: MochiMetaballRenderer,
    frame: MochiMetaballFrame,
    colors: MochiMetaballColors,
    shadow: MochiMetaballShadow,
    smoothing: Float,
    glow: MochiGlowState?,
    glowOrigin: Offset,
): Boolean {
    val a = frame.a
    val b = frame.b
    val horizontal = abs(a.rect.center.y - b.rect.center.y) < 0.01f
    if (Build.VERSION.SDK_INT >= 33 || colors.a != colors.b || colors.a.alpha == 0f ||
        (colors.shadow.alpha > 0f && shadow != MochiMetaballShadow.None) ||
        (!horizontal && abs(a.rect.center.x - b.rect.center.x) >= 0.01f)
    ) return false
    val pathA = renderer.pathA.get(a.rect, a.cornerRadius, smoothing)
    val pathB = renderer.pathB.get(b.rect, b.cornerRadius, smoothing)
    val body = Path.combine(PathOperation.Union, pathA, pathB)
    if (frame.fuse > 0f) body.addBridge(a, b, horizontal, frame.fuse)
    drawPath(body, colors.a)
    if (glow != null && glow.intensity > 0.001f) {
        drawGlow(glow, Outline.Generic(body), glow.center - glowOrigin, base = colors.a)
    }
    return true
}

private fun Path.addBridge(a: MochiBlob, b: MochiBlob, horizontal: Boolean, fuse: Float) {
    fun MochiBlob.center() = if (horizontal) rect.center.x else rect.center.y
    fun MochiBlob.extent() = if (horizontal) rect.height / 2 else rect.width / 2
    fun MochiBlob.distance(x: Float, y: Float): Float {
        val r = min(cornerRadius, rect.minDimension / 2)
        val dx = abs(x - center()) - (if (horizontal) rect.width else rect.height) / 2 + r
        val dy = y - extent() + r
        return if (dx <= 0 || dy <= 0) max(dx, dy) - r else sqrt(dx * dx + dy * dy) - r
    }
    val start = min(a.center(), b.center())
    val end = max(a.center(), b.center())
    val mid = if (horizontal) a.rect.center.y else a.rect.center.x
    val count = ceil((end - start) / 2f).toInt()
    if (count == 0) return
    val edge = FloatArray(count + 1)
    for (i in 0..count) {
        val x = start + (end - start) * i / count
        var low = 0f
        var high = max(a.extent(), b.extent()) + fuse / 4
        repeat(10) {
            val y = (low + high) / 2
            val da = a.distance(x, y)
            val db = b.distance(x, y)
            val overlap = max(0f, fuse - abs(da - db))
            if (min(da, db) < overlap * overlap / (4 * fuse)) low = y else high = y
        }
        edge[i] = low
    }
    val bridge = Path()
    for (j in 0..2 * count + 1) {
        val i = if (j <= count) j else 2 * count + 1 - j
        val u = start + (end - start) * i / count
        val v = mid + if (j <= count) edge[i] else -edge[i]
        val x = if (horizontal) u else v
        val y = if (horizontal) v else u
        if (j == 0) bridge.moveTo(x, y) else bridge.lineTo(x, y)
    }
    bridge.close()
    op(this, bridge, PathOperation.Union)
}
