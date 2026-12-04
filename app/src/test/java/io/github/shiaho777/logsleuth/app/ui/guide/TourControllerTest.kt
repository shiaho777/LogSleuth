package io.github.shiaho777.logsleuth.app.ui.guide

import androidx.compose.runtime.saveable.SaverScope
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TourControllerTest {
    @Test
    fun onlyTheHighlightedActionAdvancesAndLateResultsDoNotRestartTheTour() {
        val tour = TourController("")
        tour.start("welcome")
        tour.complete(TourStep.RESUME)
        assertEquals(TourStep.PAUSE, tour.step)
        tour.complete(TourStep.PAUSE)
        tour.complete(TourStep.PAUSE)
        assertEquals(TourStep.RESUME, tour.step)
        tour.stop()
        tour.complete(TourStep.RESUME)
        assertNull(tour.step)
    }

    @Test
    fun restorationKeepsTheCurrentInstructionAndReturnDestinationWithoutStaleBounds() {
        val tour = TourController("")
        tour.start("settings/about")
        tour.complete(TourStep.PAUSE)
        tour.complete(TourStep.RESUME)
        tour.anchor = TourAnchor(TourStep.FILTER)
        val saved = with(TourController.Saver) { SaverScope { true }.save(tour) }
        val restored = requireNotNull(TourController.Saver.restore(requireNotNull(saved)))
        assertEquals("settings/about", restored.origin)
        assertEquals(TourStep.FILTER, restored.step)
        assertNull(restored.anchor)
    }
}
