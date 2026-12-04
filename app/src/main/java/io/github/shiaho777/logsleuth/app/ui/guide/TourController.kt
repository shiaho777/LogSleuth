package io.github.shiaho777.logsleuth.app.ui.guide

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import io.github.shiaho777.logsleuth.app.R

internal enum class TourStep(@get:StringRes val title: Int, @get:StringRes val instruction: Int) {
    PAUSE(R.string.tour_pause_title, R.string.tour_pause_desc),
    RESUME(R.string.tour_resume_title, R.string.tour_resume_desc),
    FILTER(R.string.tour_filter_title, R.string.tour_filter_desc),
    SESSIONS(R.string.tour_sessions_title, R.string.tour_sessions_desc),
    SAMPLE(R.string.tour_sample_title, R.string.tour_sample_desc),
    BOOKMARKS(R.string.tour_bookmarks_title, R.string.tour_bookmarks_desc),
    JUMP(R.string.tour_jump_title, R.string.tour_jump_desc),
    CRASHES(R.string.tour_crashes_title, R.string.tour_crashes_desc),
    OPEN_CRASH(R.string.tour_event_title, R.string.tour_event_desc),
    RESULT(R.string.tour_result_title, R.string.tour_result_desc),
}

internal class TourAnchor(val step: TourStep) {
    var bounds by mutableStateOf<Rect?>(null)
}

internal class TourController(origin: String, step: TourStep? = null) {
    var origin by mutableStateOf(origin)
        private set
    var step by mutableStateOf(step)
        private set
    var anchor by mutableStateOf<TourAnchor?>(null)
    var message by mutableStateOf<Int?>(null)
        private set

    fun start(from: String) {
        origin = from
        step = TourStep.PAUSE
        message = null
    }

    fun complete(action: TourStep) {
        if (step == action && action != TourStep.RESULT) {
            step = TourStep.entries[action.ordinal + 1]
            message = null
        }
    }

    fun explain(action: TourStep, @StringRes reason: Int) {
        if (step == action) message = reason
    }

    fun stop() {
        step = null
        message = null
    }

    companion object {
        val Saver = listSaver<TourController, String>(
            save = { listOf(it.origin, it.step?.name.orEmpty()) },
            restore = { TourController(it[0], TourStep.entries.find { step -> step.name == it[1] }) },
        )
    }
}

internal val LocalTour = compositionLocalOf<TourController?> { null }

@Composable
internal fun Modifier.tourTarget(step: TourStep, area: Rect? = null): Modifier {
    val tour = LocalTour.current ?: return this
    if (tour.step != step) return this
    val anchor = remember(tour, step) { TourAnchor(step) }
    DisposableEffect(anchor) {
        tour.anchor = anchor
        onDispose { if (tour.anchor === anchor) tour.anchor = null }
    }
    return onGloballyPositioned {
        val visible = it.boundsInRoot()
        val bounds = area?.translate(it.localToRoot(Offset.Zero))?.intersect(visible) ?: visible
        anchor.bounds = bounds.takeUnless { rect -> rect.isEmpty }
    }
}
