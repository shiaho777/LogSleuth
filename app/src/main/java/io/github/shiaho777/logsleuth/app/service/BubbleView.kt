package io.github.shiaho777.logsleuth.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.compose.ui.graphics.toArgb
import io.github.shiaho777.logsleuth.app.R
import io.github.shiaho777.logsleuth.app.ui.theme.sleuthColors
import kotlin.math.abs

/**
 * Floating control pill: [record toggle] [bookmark] [hide]. The whole pill is
 * draggable — a move past touch slop is treated as a drag, otherwise the
 * tapped button handles the event.
 */
@SuppressLint("ViewConstructor")
class BubbleView(context: Context) : LinearLayout(context) {

    var onToggleRecording: (() -> Unit)? = null
    var onBookmark: (() -> Unit)? = null
    var onHide: (() -> Unit)? = null
    var onDrag: ((Float, Float) -> Unit)? = null

    private var recording = false
    private val density = resources.displayMetrics.density
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop

    private var themeMode = "system"
    private var dynamicColor = false
    private val pill = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = 28f * density
    }
    private val recordButton = actionButton(R.drawable.ic_bubble_record, R.string.record_start) {
        onToggleRecording?.invoke()
    }
    private val bookmarkButton = actionButton(R.drawable.ic_bubble_bookmark, R.string.notif_action_bookmark) {
        onBookmark?.invoke()
    }
    private val hideButton = actionButton(R.drawable.ic_bubble_close, R.string.bubble_hide) {
        onHide?.invoke()
    }

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        background = pill
        val pad = (4 * density).toInt()
        setPadding(pad, pad, pad, pad)
        addView(recordButton)
        addView(bookmarkButton)
        addView(hideButton)
        updatePalette()
    }

    fun setTheme(mode: String, dynamicColor: Boolean) {
        if (themeMode == mode && this.dynamicColor == dynamicColor) return
        themeMode = mode
        this.dynamicColor = dynamicColor
        updatePalette()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        updatePalette()
    }

    private fun updatePalette() {
        val dark = when (themeMode) {
            "dark" -> true
            "light" -> false
            else -> resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        }
        val colors = sleuthColors(context, dark, dynamicColor)
        pill.setColor(colors.surfaceContainerHigh.toArgb())
        pill.setStroke(density.toInt().coerceAtLeast(1), (if (recording) colors.error else colors.outline).toArgb())
        recordButton.setColorFilter((if (recording) colors.onError else colors.error).toArgb())
        bookmarkButton.setColorFilter(colors.primary.toArgb())
        hideButton.setColorFilter(colors.onSurfaceVariant.toArgb())
        val ripple = ColorStateList.valueOf(colors.onSurface.copy(alpha = 0.16f).toArgb())
        for (button in listOf(recordButton, bookmarkButton, hideButton)) {
            val fill = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(if (recording && button === recordButton) colors.error.toArgb() else android.graphics.Color.TRANSPARENT)
            }
            button.background = RippleDrawable(ripple, fill, GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(android.graphics.Color.WHITE)
            })
        }
    }

    fun setRecording(value: Boolean) {
        if (recording == value) return
        recording = value
        recordButton.setImageResource(
            if (value) R.drawable.ic_bubble_stop else R.drawable.ic_bubble_record,
        )
        recordButton.contentDescription = context.getString(
            if (value) R.string.record_stop else R.string.record_start,
        )
        updatePalette()
        recordButton.animate().cancel()
        recordButton.scaleX = 0.85f
        recordButton.scaleY = 0.85f
        recordButton.animate().scaleX(1f).scaleY(1f).setDuration(180L).start()
    }

    private fun actionButton(icon: Int, description: Int, onClick: () -> Unit): ImageButton =
        ImageButton(context).apply {
            setImageResource(icon)
            contentDescription = context.getString(description)
            val size = (48 * density).toInt()
            layoutParams = LayoutParams(size, size)
            val pad = (12 * density).toInt()
            setPadding(pad, pad, pad, pad)
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            setOnClickListener {
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                onClick()
            }
        }

    private var downX = 0f
    private var downY = 0f
    private var lastX = 0f
    private var lastY = 0f

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                lastX = event.rawX
                lastY = event.rawY
            }

            MotionEvent.ACTION_MOVE -> {
                if (abs(event.rawX - downX) > touchSlop ||
                    abs(event.rawY - downY) > touchSlop
                ) {
                    lastX = event.rawX
                    lastY = event.rawY
                    return true
                }
            }
        }
        return super.onInterceptTouchEvent(event)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_MOVE -> {
                val dx = event.rawX - lastX
                val dy = event.rawY - lastY
                lastX = event.rawX
                lastY = event.rawY
                if (dx != 0f || dy != 0f) onDrag?.invoke(dx, dy)
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> return true
        }
        return super.onTouchEvent(event)
    }
}
