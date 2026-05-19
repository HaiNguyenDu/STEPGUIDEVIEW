package com.hainguyenduy.stepguideview

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.core.graphics.toColorInt
import com.hainguyenduy.stepguideview.model.GuideStep
import com.hainguyenduy.stepguideview.model.ViewRegion
import com.hainguyenduy.stepguideview.utils.LocaleUtils
import kotlin.math.max

class GuideView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private var currentIndex = 0
    private var steps: List<GuideStep> = emptyList()
    private var targetView: View? = null
    private val targetRect = RectF()

    private var isAnimatingTransition = false
    private var pulseAnimator: ValueAnimator? = null
    private var animatedInnerRadius = 0f
    private var baseInnerRadius = 0f
    private var animatedOutlineRadius = 0f
    private var baseOutlineRadius = 0f
    private var viewRegion = ViewRegion.TOP

    private var onGuideFinishedListener: (() -> Unit)? = null
    private var onStepChangedListener: ((index: Int, step: GuideStep) -> Unit)? = null

    var pulseDuration: Long = 1000L
    var transitionDuration: Long = 300L

    @ColorInt
    var overlayColor: Int = "#CC000000".toColorInt()
        set(value) {
            field = value
            overlayPaint.color = value
            invalidate()
        }

    @ColorInt
    var titleTextColor: Int = Color.WHITE
        set(value) {
            field = value
            titleView.setTextColor(value)
        }

    @ColorInt
    var descriptionTextColor: Int = "#CCFFFFFF".toColorInt()
        set(value) {
            field = value
            descriptionView.setTextColor(value)
        }

    private val titleView = TextView(context)
    private val descriptionView = TextView(context)

    private val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = "#CC000000".toColorInt()
        style = Paint.Style.FILL
    }

    private val clearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
        style = Paint.Style.FILL
    }

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
        setBackgroundColor(Color.TRANSPARENT)
        visibility = GONE

        titleView.apply {
            setTextColor(titleTextColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
            gravity = Gravity.START
            textAlignment = TEXT_ALIGNMENT_TEXT_START
        }

        descriptionView.apply {
            setTextColor(descriptionTextColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = Typeface.DEFAULT
            maxLines = 4
            layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT)
            gravity = Gravity.START
            textAlignment = TEXT_ALIGNMENT_TEXT_START
        }

        addView(titleView)
        addView(descriptionView)
    }

    fun setOnGuideFinishedListener(listener: () -> Unit) {
        onGuideFinishedListener = listener
    }

    fun setOnStepChangedListener(listener: (index: Int, step: GuideStep) -> Unit) {
        onStepChangedListener = listener
    }

    fun setTitleTextSize(sp: Float) {
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
    }

    fun setDescriptionTextSize(sp: Float) {
        descriptionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
    }

    fun show(steps: List<GuideStep>) {
        if (steps.isEmpty()) return
        visibility = VISIBLE
        this.steps = steps
        currentIndex = -1
        transitionWithAnimation()
    }

    fun show(vararg steps: GuideStep) = show(steps.toList())

    fun dismiss() {
        visibility = GONE
        stopPulseAnimation()
        isAnimatingTransition = false
    }

    private fun advanceToNextStep() {
        currentIndex++
        if (currentIndex >= steps.size) {
            dismiss()
            onGuideFinishedListener?.invoke()
            return
        }
        val step = steps[currentIndex]
        targetView = step.targetView
        titleView.text = step.title
        descriptionView.text = step.description
        baseInnerRadius = 0f
        baseOutlineRadius = 0f
        invalidate()
        onStepChangedListener?.invoke(currentIndex, step)
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event?.action == MotionEvent.ACTION_DOWN) {
            val x = event.x
            val y = event.y
            if (x > targetRect.left && x < targetRect.right &&
                y > targetRect.top && y < targetRect.bottom
            ) {
                steps.getOrNull(currentIndex)?.onTargetClick?.invoke()
            }
            transitionWithAnimation()
        }
        return true
    }

    private fun transitionWithAnimation() {
        if (isAnimatingTransition) return
        isAnimatingTransition = true
        stopPulseAnimation()
        titleView.visibility = GONE
        descriptionView.visibility = GONE

        ValueAnimator.ofFloat(baseOutlineRadius, 0f).apply {
            duration = transitionDuration
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                animatedOutlineRadius = it.animatedValue as Float
                invalidate()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    advanceToNextStep()
                    if (visibility == GONE) return
                    post {
                        ValueAnimator.ofFloat(0f, baseOutlineRadius).apply {
                            duration = transitionDuration
                            interpolator = AccelerateDecelerateInterpolator()
                            addUpdateListener {
                                animatedOutlineRadius = it.animatedValue as Float
                                invalidate()
                            }
                            addListener(object : AnimatorListenerAdapter() {
                                override fun onAnimationEnd(animation: Animator) {
                                    isAnimatingTransition = false
                                    titleView.visibility = VISIBLE
                                    descriptionView.visibility = VISIBLE
                                    startPulseAnimation()
                                }
                            })
                        }.start()
                    }
                }
            })
        }.start()
    }

    private fun startPulseAnimation() {
        pulseAnimator?.cancel()
        pulseAnimator = ValueAnimator.ofFloat(1f, 1.2f).apply {
            duration = pulseDuration
            interpolator = AccelerateDecelerateInterpolator()
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener {
                animatedInnerRadius = baseInnerRadius * (it.animatedValue as Float)
                invalidate()
            }
        }
        pulseAnimator?.start()
    }

    private fun stopPulseAnimation() {
        pulseAnimator?.cancel()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopPulseAnimation()
    }

    override fun dispatchDraw(canvas: Canvas) {
        targetView?.let { target ->
            val location = IntArray(2)
            target.getLocationInWindow(location)

            val guideLocation = IntArray(2)
            getLocationInWindow(guideLocation)

            val relX = (location[0] - guideLocation[0]).toFloat()
            val relY = (location[1] - guideLocation[1]).toFloat()

            targetRect.set(relX, relY, relX + target.width, relY + target.height)

            val centerX = targetRect.centerX()
            val centerY = targetRect.centerY()

            if (baseInnerRadius == 0f && target.width > 0) {
                val windowWidth = resources.displayMetrics.widthPixels
                baseInnerRadius = max(target.width, target.height) / 2f
                baseOutlineRadius = baseInnerRadius + windowWidth * 2 / 3f
                animatedInnerRadius = baseInnerRadius
                viewRegion = if (relY > height / 2f) ViewRegion.BOTTOM else ViewRegion.TOP
            }

            canvas.drawCircle(centerX, centerY, animatedOutlineRadius, overlayPaint)
            canvas.drawCircle(centerX, centerY, animatedInnerRadius, clearPaint)
            updateTextPosition()
            super.dispatchDraw(canvas)
        }
    }

    private fun updateTextPosition() {
        if (targetRect.isEmpty) return

        val centerX = targetRect.centerX()
        val centerY = targetRect.centerY()
        val margin = 50f
        var marginStart = 120f
        var maxWidth = (baseOutlineRadius - marginStart - margin).toInt()

        when {
            descriptionView.lineCount >= 3 && centerX >= width / 2 && centerY <= height / 2 -> {
                marginStart = 300f
                maxWidth = (baseOutlineRadius - marginStart).toInt()
            }
            centerX < width / 2 && descriptionView.lineCount >= 3 -> {
                marginStart = 80f
                maxWidth = (baseOutlineRadius - marginStart - margin - 20f).toInt()
            }
        }

        titleView.maxWidth = maxWidth
        descriptionView.maxWidth = maxWidth

        val isRtl = LocaleUtils.isRTL()
        val xOffset = if (isRtl) {
            if (centerX + baseOutlineRadius >= width) width - marginStart - titleView.width
            else centerX + baseOutlineRadius - marginStart - titleView.width
        } else {
            if (centerX - baseOutlineRadius > 0) centerX - baseOutlineRadius + marginStart
            else marginStart
        }

        val descXOffset = if (isRtl) {
            if (centerX + baseOutlineRadius >= width) width - marginStart - descriptionView.width
            else centerX + baseOutlineRadius - marginStart - descriptionView.width
        } else xOffset

        when (viewRegion) {
            ViewRegion.BOTTOM -> {
                titleView.x = xOffset
                titleView.y = centerY - descriptionView.height - baseInnerRadius - 20f - titleView.height - margin
                descriptionView.x = descXOffset
                descriptionView.y = centerY - baseInnerRadius - descriptionView.height - margin
            }
            ViewRegion.TOP -> {
                titleView.x = xOffset
                titleView.y = centerY + baseInnerRadius + margin
                descriptionView.x = descXOffset
                descriptionView.y = centerY + baseInnerRadius + margin + 20f + titleView.height
            }
        }
    }
}
