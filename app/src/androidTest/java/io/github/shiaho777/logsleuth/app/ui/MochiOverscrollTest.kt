package io.github.shiaho777.logsleuth.app.ui

import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ui.feice.mochi.effect.overscroll.MochiOverscrollEffect
import ui.feice.mochi.effect.overscroll.MochiOverscrollFactory

class MochiOverscrollTest {
    @Test
    fun expandingFilterKeepsTheCurrentViewportUntilActualMeasure() {
        val effect = MochiOverscrollFactory().createOverscrollEffect() as MochiOverscrollEffect
        exercise(effect, Offset(0f, 260f), IntSize(680, 1049), IntSize(680, 529))
    }

    @Test
    fun horizontalResizePreservesTheExplicitEffectAndSpring() {
        exercise(MochiOverscrollEffect(), Offset(-180f, 0f), IntSize(480, 88), IntSize(300, 88))
    }

    private fun exercise(effect: MochiOverscrollEffect, pull: Offset, initial: IntSize, target: IntSize) {
        effect.measure(initial, lookahead = false)
        effect.applyToScroll(pull, NestedScrollSource.UserInput) { Offset.Zero }
        val stretched = effect.offset
        assertTrue(stretched.getDistance() in 1f..pull.getDistance())
        effect.measure(target, lookahead = true)
        assertEquals(stretched, effect.offset)
        effect.measure(target, lookahead = false)
        assertTrue(effect.offset.getDistance() in 1f..<stretched.getDistance())
        effect.measure(initial, lookahead = true)
        effect.measure(initial, lookahead = false)
        assertEquals(stretched, effect.offset)

        val frames = mutableListOf<Offset>()
        val clock = object : MonotonicFrameClock {
            override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R {
                check(frames.size < 240)
                frames.add(effect.offset)
                return onFrame(frames.size * 16_666_667L)
            }
        }
        runBlocking(clock) { effect.applyToFling(Velocity.Zero) { Velocity.Zero } }
        assertTrue(frames.any { it.getDistance() in 1f..<stretched.getDistance() })
        assertEquals(Offset.Zero, effect.offset)
    }

    private fun MochiOverscrollEffect.measure(size: IntSize, lookahead: Boolean) {
        val scope = object : MeasureScope {
            override val isLookingAhead = lookahead
            override val density = 1f
            override val fontScale = 1f
            override val layoutDirection = LayoutDirection.Ltr
        }
        val child = object : Measurable, Placeable() {
            init { measuredSize = size }
            override val parentData: Any? = null
            override fun get(alignmentLine: AlignmentLine) = AlignmentLine.Unspecified
            override fun measure(constraints: Constraints) = this
            override fun minIntrinsicWidth(height: Int) = width
            override fun maxIntrinsicWidth(height: Int) = width
            override fun minIntrinsicHeight(width: Int) = height
            override fun maxIntrinsicHeight(width: Int) = height
            override fun placeAt(position: IntOffset, zIndex: Float, layerBlock: (GraphicsLayerScope.() -> Unit)?) = Unit
        }
        with(node as LayoutModifierNode) {
            val result = scope.measure(child, Constraints.fixed(size.width, size.height))
            assertEquals(size, IntSize(result.width, result.height))
        }
    }
}
