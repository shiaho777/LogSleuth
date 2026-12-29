package io.github.shiaho777.logsleuth.app.ui

import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.test.core.app.ActivityScenario
import androidx.test.filters.SdkSuppress
import io.github.shiaho777.logsleuth.app.MainActivity
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ui.feice.mochi.effect.content.mochiBlur
import ui.feice.mochi.effect.metaball.MochiBlob
import ui.feice.mochi.effect.metaball.MochiMetaballColors
import ui.feice.mochi.effect.metaball.MochiMetaballFrame
import ui.feice.mochi.effect.metaball.drawMochiMetaball
import ui.feice.mochi.effect.metaball.rememberMochiMetaballRenderer

@SdkSuppress(minSdkVersion = 29, maxSdkVersion = 30)
class MochiCanvasTest {
    @Test
    fun blurAndTabBridgeFollowTheAnimatedValues() {
        val amount = mutableFloatStateOf(0f)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.setContent {
                    val renderer = rememberMochiMetaballRenderer()
                    val density = LocalDensity.current
                    Box(Modifier.fillMaxSize().background(Color.Black)) {
                        Canvas(Modifier.fillMaxSize().mochiBlur(continuous = true) {
                            with(density) { amount.floatValue.toDp() }
                        }) {
                            drawRect(Color.White, center - Offset(32f, 32f), Size(64f, 64f))
                        }
                        Canvas(Modifier.fillMaxSize()) {
                            val a = center + Offset(-22f, 96f)
                            val b = center + Offset(22f, 96f)
                            drawMochiMetaball(
                                renderer,
                                MochiMetaballFrame(
                                    MochiBlob(Rect(a, 20f), 20f),
                                    MochiBlob(Rect(b, 20f), 20f),
                                    fuse = amount.floatValue * 2,
                                ),
                                MochiMetaballColors(Color.White, Color.White, Color.Transparent),
                            )
                        }
                    }
                }
            }
            for (radius in listOf(0f, 8f, 0f)) {
                val ready = CountDownLatch(1)
                scenario.onActivity { activity ->
                    amount.floatValue = radius
                    val view = activity.window.decorView
                    view.postOnAnimation {
                        view.viewTreeObserver.registerFrameCommitCallback { ready.countDown() }
                        view.invalidate()
                    }
                }
                assertTrue(ready.await(5, TimeUnit.SECONDS))
                val captured = CountDownLatch(1)
                lateinit var pixels: Bitmap
                var status = -1
                scenario.onActivity { activity ->
                    val view = activity.window.decorView
                    pixels = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
                    PixelCopy.request(activity.window, pixels, {
                        status = it
                        captured.countDown()
                    }, Handler(Looper.getMainLooper()))
                }
                assertTrue(captured.await(5, TimeUnit.SECONDS))
                assertEquals(PixelCopy.SUCCESS, status)
                fun gray(x: Int, y: Int) = pixels.getPixel(pixels.width / 2 + x, pixels.height / 2 + y) and 255
                try {
                    assertTrue(gray(0, 0) > 235)
                    assertEquals(0, gray(70, 0))
                    if (radius == 0f) {
                        assertEquals(0, gray(33, 0))
                        assertEquals(0, gray(0, 96))
                    } else {
                        assertTrue(gray(33, 0) in 5..200)
                        assertTrue(gray(0, 33) in 5..200)
                        assertTrue(gray(0, 96) > 235)
                    }
                } finally {
                    pixels.recycle()
                }
            }
        }
    }
}
