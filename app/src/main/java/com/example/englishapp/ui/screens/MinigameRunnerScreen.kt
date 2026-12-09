package com.example.englishapp.ui.screens

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.view.Choreographer
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

fun MinigameRunnerScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 10).apply {
        setBackgroundColor(UiKit.bgCanvas(context))
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_lg))
    }

    val runnerLives = 3
    val runnerScore = 0

    lateinit var trackView: RunnerTrackView
    lateinit var pauseBtn: TextView

    pauseBtn = UiKit.button(
        context,
        "⏸ Pause",
        UiKit.color(context, R.color.zone_purple_soft),
        UiKit.color(context, R.color.zone_purple_text)
    ) {
        val paused = trackView.togglePause()
        pauseBtn.text = if (paused) "▶ Resume" else "⏸ Pause"
    }.apply {
        textSize = 12f
        setPadding(UiKit.dp(context, 12), UiKit.dp(context, 8), UiKit.dp(context, 12), UiKit.dp(context, 8))
    }

    page.addView(
        UiKit.topBar(
            context,
            "🐦 Vocabulary Run",
            "‹ Quit",
            { navigate("arcade") },
            pauseBtn
        )
    )

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.pill(
                context,
                "⭐ $runnerScore pts",
                UiKit.color(context, R.color.brand_gold_soft),
                UiKit.color(context, R.color.status_warning_text)
            ),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        addView(
            UiKit.pill(
                context,
                "❤️".repeat(runnerLives),
                UiKit.color(context, R.color.status_error_bg),
                UiKit.color(context, R.color.status_error_text)
            )
        )
    })

    val previewWords = viewModel.words.distinctBy { it.english.trim().lowercase() }
    var cycleOffset = 0

    fun fillSampleGateLabels(target: Array<String>) {
        if (previewWords.isEmpty()) {
            target[0] = "APPLE"
            target[1] = "CAT"
            target[2] = "DOG"
            return
        }
        for (i in 0 until 3) {
            target[i] = previewWords[(cycleOffset + i) % previewWords.size].english.uppercase()
        }
        cycleOffset = (cycleOffset + 1) % previewWords.size
    }

    page.addView(UiKit.card(context, padding = 14).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        addView(
            UiKit.text(
                context,
                "Swipe left/right or tap a lane to fly through the gates",
                13,
                UiKit.textSecondary(context),
                true,
                Gravity.CENTER
            )
        )
    })

    trackView = RunnerTrackView(
        context = context,
        onGatePassed = { labels -> fillSampleGateLabels(labels) }
    ).apply {
        minimumHeight = UiKit.dp(context, 260)
        fillSampleGateLabels(currentGateLabels())
    }
    page.addView(trackView, LinearLayout.LayoutParams(-1, 0, 1f))

    page.addView(UiKit.row(context, 10).apply {
        addView(
            UiKit.gradientButton(
                context,
                "⬅ Left",
                UiKit.color(context, R.color.zone_blue),
                UiKit.color(context, R.color.zone_blue_end),
                Color.WHITE
            ) {
                trackView.setTargetLane(0)
            },
            LinearLayout.LayoutParams(0, UiKit.dimen(context, R.dimen.button_height_md), 1f)
        )
        addView(
            UiKit.gradientButton(
                context,
                "⬆ Middle",
                UiKit.color(context, R.color.zone_green),
                UiKit.color(context, R.color.zone_green_end),
                Color.WHITE
            ) {
                trackView.setTargetLane(1)
            },
            LinearLayout.LayoutParams(0, UiKit.dimen(context, R.dimen.button_height_md), 1f)
        )
        addView(
            UiKit.gradientButton(
                context,
                "Right ➡",
                UiKit.color(context, R.color.zone_orange),
                UiKit.color(context, R.color.zone_orange_end),
                Color.WHITE
            ) {
                trackView.setTargetLane(2)
            },
            LinearLayout.LayoutParams(0, UiKit.dimen(context, R.dimen.button_height_md), 1f)
        )
    })

    val hostActivity = context as? Activity
    page.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View) {
            if (hostActivity != null &&
                hostActivity.requestedOrientation != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            ) {
                hostActivity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            trackView.startLoop()
        }

        override fun onViewDetachedFromWindow(v: View) {
            trackView.stopLoop()
            if (hostActivity != null && !hostActivity.isChangingConfigurations) {
                hostActivity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    })

    return page
}

private class RunnerTrackView(
    context: Context,
    private val onGatePassed: (Array<String>) -> Unit
) : View(context) {

    private val density = resources.displayMetrics.density
    private val cornerRadiusPx = UiKit.dimen(context, R.dimen.radius_xl).toFloat()

    // Pre-allocated Paints (zero allocation in onDraw)
    private val grassPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_grass)
    }
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_road)
    }
    private val roadEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_road_edge)
        strokeWidth = 3f * density
    }
    private val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_lane_dash)
        strokeWidth = 3f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val gateBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_gate_bg)
    }
    private val gateBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = UiKit.color(context, R.color.runner_gate_border)
        strokeWidth = 2.5f * density
    }
    private val gatePillarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_gate_pillar)
    }
    private val gateTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_gate_text)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_bird_shadow)
    }
    private val birdBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_bird_body)
    }
    private val birdBellyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_bird_belly)
    }
    private val birdWingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_bird_wing)
    }
    private val birdBeakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_bird_beak)
    }
    private val birdEyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_bird_eye)
    }
    private val birdEyeHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
    }
    private val pauseOverlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_pause_scrim)
    }
    private val pauseTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        textSize = 24f * resources.displayMetrics.scaledDensity
        typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
    }
    private val pauseSubTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xDDFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        textSize = 14f * resources.displayMetrics.scaledDensity
        typeface = Typeface.create("sans-serif-rounded", Typeface.NORMAL)
    }

    // Pre-allocated geometry & buffers
    private val clipPath = Path()
    private val clipRect = RectF()
    private val rectF = RectF()
    private val pillarRectF = RectF()
    private val wingRectF = RectF()
    private val shadowRectF = RectF()
    private val beakPath = Path()
    private val gateLabels = Array(3) { "" }

    // Game motion state
    private var targetLane = 1
    private var currentLanePos = 1f
    private var flightTime = 0f
    private var roadScroll = 0f
    private var gateProgress = 0.05f
    private var isPaused = false
    private var loopRunning = false
    private var lastFrameNanos = 0L

    private var swipeHandledInDrag = false
    private val swipeThresholdPx = 28f * density

    private val gestureDetector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(e: MotionEvent): Boolean {
                swipeHandledInDrag = false
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }

            override fun onScroll(
                e1: MotionEvent?,
                e2: MotionEvent,
                distanceX: Float,
                distanceY: Float
            ): Boolean {
                if (e1 == null || swipeHandledInDrag || isPaused) return false
                val dx = e2.x - e1.x
                val dy = e2.y - e1.y
                if (abs(dx) > swipeThresholdPx && abs(dx) > abs(dy)) {
                    swipeHandledInDrag = true
                    stepLane(if (dx > 0f) 1 else -1)
                    return true
                }
                return false
            }

            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                if (e1 == null || swipeHandledInDrag || isPaused) return false
                val dx = e2.x - e1.x
                if (abs(dx) > swipeThresholdPx * 0.6f && abs(velocityX) > abs(velocityY)) {
                    swipeHandledInDrag = true
                    stepLane(if (dx > 0f) 1 else -1)
                    return true
                }
                return false
            }
        }
    )

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!loopRunning || isPaused) return
            val dt = if (lastFrameNanos == 0L) {
                0.016f
            } else {
                ((frameTimeNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            }
            lastFrameNanos = frameTimeNanos
            updateSimulation(dt)
            invalidate()
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    fun currentGateLabels(): Array<String> = gateLabels

    fun setTargetLane(lane: Int) {
        if (isPaused) return
        targetLane = lane.coerceIn(0, 2)
    }

    fun stepLane(delta: Int) {
        setTargetLane(targetLane + delta)
    }

    fun togglePause(): Boolean {
        isPaused = !isPaused
        if (isPaused) {
            stopChoreographerOnly()
        } else {
            lastFrameNanos = 0L
            startLoop()
        }
        invalidate()
        return isPaused
    }

    fun startLoop() {
        if (loopRunning || isPaused || !isAttachedToWindow) return
        loopRunning = true
        lastFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(frameCallback)
    }

    fun stopLoop() {
        loopRunning = false
        stopChoreographerOnly()
    }

    private fun stopChoreographerOnly() {
        loopRunning = false
        Choreographer.getInstance().removeFrameCallback(frameCallback)
    }

    private fun updateSimulation(dt: Float) {
        flightTime += dt
        val lerpFactor = min(1f, dt * 14f)
        currentLanePos += (targetLane - currentLanePos) * lerpFactor

        val dashPeriod = 54f * density
        roadScroll = (roadScroll + 260f * density * dt) % dashPeriod

        gateProgress += dt * 0.34f
        if (gateProgress >= 1.0f) {
            gateProgress = 0.02f
            onGatePassed(gateLabels)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val handled = gestureDetector.onTouchEvent(event)
        if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
            parent?.requestDisallowInterceptTouchEvent(false)
        }
        return handled || super.onTouchEvent(event)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        clipPath.reset()
        clipRect.set(0f, 0f, w.toFloat(), h.toFloat())
        clipPath.addRoundRect(clipRect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.save()
        canvas.clipPath(clipPath)

        // Grass shoulders
        canvas.drawRect(0f, 0f, w, h, grassPaint)

        // Road surface (3 lanes)
        val roadLeft = w * 0.07f
        val roadRight = w * 0.93f
        val roadWidth = roadRight - roadLeft
        val laneWidth = roadWidth / 3f

        canvas.drawRect(roadLeft, 0f, roadRight, h, roadPaint)
        canvas.drawLine(roadLeft, 0f, roadLeft, h, roadEdgePaint)
        canvas.drawLine(roadRight, 0f, roadRight, h, roadEdgePaint)

        // Scrolling lane dashes
        val dashLength = 26f * density
        val dashPeriod = 54f * density
        for (divider in 1..2) {
            val x = roadLeft + laneWidth * divider
            var y = roadScroll - dashPeriod
            while (y < h) {
                canvas.drawLine(x, y, x, y + dashLength, dashPaint)
                y += dashPeriod
            }
        }

        // Approaching 3 word gates (far top -> near bottom)
        val startY = h * 0.10f
        val endY = h * 0.92f
        val gateCenterY = startY + (endY - startY) * gateProgress
        val perspectiveScale = 0.62f + 0.38f * gateProgress
        val baseGateW = laneWidth * 0.84f * perspectiveScale
        val baseGateH = 44f * density * perspectiveScale
        val pillarW = 6f * density * perspectiveScale
        val pillarH = 18f * density * perspectiveScale

        for (lane in 0 until 3) {
            val laneCenterX = roadLeft + laneWidth * (lane + 0.5f)
            val left = laneCenterX - baseGateW / 2f
            val top = gateCenterY - baseGateH / 2f
            val right = laneCenterX + baseGateW / 2f
            val bottom = gateCenterY + baseGateH / 2f

            // Gate pillars
            pillarRectF.set(left + 4f * density, bottom - 2f * density, left + 4f * density + pillarW, bottom + pillarH)
            canvas.drawRoundRect(pillarRectF, 3f * density, 3f * density, gatePillarPaint)
            pillarRectF.set(right - 4f * density - pillarW, bottom - 2f * density, right - 4f * density, bottom + pillarH)
            canvas.drawRoundRect(pillarRectF, 3f * density, 3f * density, gatePillarPaint)

            // Gate sign board
            rectF.set(left, top, right, bottom)
            val gateRadius = 12f * density * perspectiveScale
            canvas.drawRoundRect(rectF, gateRadius, gateRadius, gateBgPaint)
            canvas.drawRoundRect(rectF, gateRadius, gateRadius, gateBorderPaint)

            // Gate word text scaled cleanly inside board
            val label = gateLabels[lane]
            val targetTextSize = (15f * density * perspectiveScale).coerceAtLeast(9f * density)
            gateTextPaint.textSize = targetTextSize
            val maxTextW = baseGateW * 0.86f
            val measured = gateTextPaint.measureText(label)
            if (measured > maxTextW && measured > 0f) {
                gateTextPaint.textSize = targetTextSize * (maxTextW / measured)
            }
            val textY = gateCenterY - (gateTextPaint.descent() + gateTextPaint.ascent()) / 2f
            canvas.drawText(label, laneCenterX, textY, gateTextPaint)
        }

        // Bird character (flying + bobbing + wing flapping + smooth lane tilt)
        val birdX = roadLeft + laneWidth * (currentLanePos + 0.5f)
        val baseBirdY = h * 0.78f
        val bobAmplitude = 5f * density
        val bobOffset = sin(flightTime * 7.5f) * bobAmplitude
        val birdY = baseBirdY + bobOffset
        val unit = (laneWidth * 0.16f).coerceIn(14f * density, 22f * density)

        // Ground shadow (shrinks subtly as bird bobs higher)
        val shadowScale = 1f - (bobOffset / (bobAmplitude * 4f))
        val shadowY = baseBirdY + unit * 1.45f
        shadowRectF.set(
            birdX - unit * 1.05f * shadowScale,
            shadowY - unit * 0.30f * shadowScale,
            birdX + unit * 1.05f * shadowScale,
            shadowY + unit * 0.30f * shadowScale
        )
        canvas.drawOval(shadowRectF, shadowPaint)

        val tiltDeg = ((targetLane - currentLanePos) * 20f).coerceIn(-20f, 20f)
        val wingAngle = sin(flightTime * 16f) * 28f

        canvas.save()
        canvas.translate(birdX, birdY)
        canvas.rotate(tiltDeg)

        // Oval body
        rectF.set(-unit * 1.05f, -unit * 0.65f, unit * 1.05f, unit * 0.90f)
        canvas.drawOval(rectF, birdBodyPaint)

        // Belly highlight oval
        rectF.set(-unit * 0.68f, -unit * 0.12f, unit * 0.68f, unit * 0.78f)
        canvas.drawOval(rectF, birdBellyPaint)

        // Round head
        val headX = unit * 0.42f
        val headY = -unit * 0.72f
        val headR = unit * 0.58f
        canvas.drawCircle(headX, headY, headR, birdBodyPaint)

        // Triangle beak
        beakPath.reset()
        beakPath.moveTo(headX + headR * 0.80f, headY - headR * 0.20f)
        beakPath.lineTo(headX + headR * 1.55f, headY + headR * 0.05f)
        beakPath.lineTo(headX + headR * 0.76f, headY + headR * 0.32f)
        beakPath.close()
        canvas.drawPath(beakPath, birdBeakPaint)

        // Eye + sparkle
        val eyeX = headX + headR * 0.30f
        val eyeY = headY - headR * 0.15f
        canvas.drawCircle(eyeX, eyeY, headR * 0.17f, birdEyePaint)
        canvas.drawCircle(eyeX + headR * 0.05f, eyeY - headR * 0.06f, headR * 0.06f, birdEyeHighlightPaint)

        // Flapping oval wing
        val wingPivotX = -unit * 0.22f
        val wingPivotY = -unit * 0.05f
        canvas.save()
        canvas.rotate(wingAngle, wingPivotX, wingPivotY)
        wingRectF.set(
            wingPivotX - unit * 0.85f,
            wingPivotY - unit * 0.34f,
            wingPivotX + unit * 0.25f,
            wingPivotY + unit * 0.34f
        )
        canvas.drawOval(wingRectF, birdWingPaint)
        canvas.restore()

        canvas.restore()

        // Pause overlay
        if (isPaused) {
            canvas.drawRect(0f, 0f, w, h, pauseOverlayPaint)
            canvas.drawText("PAUSED", w / 2f, h * 0.48f, pauseTextPaint)
            canvas.drawText("Tap Resume to keep flying", w / 2f, h * 0.54f, pauseSubTextPaint)
        }

        canvas.restore()
    }
}
