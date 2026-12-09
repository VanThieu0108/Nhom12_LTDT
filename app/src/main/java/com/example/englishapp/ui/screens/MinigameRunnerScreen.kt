package com.example.englishapp.ui.screens

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.TypedValue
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

    trackView = RunnerTrackView(context).apply {
        minimumHeight = UiKit.dp(context, 300)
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

private class RunnerTrackView(context: Context) : View(context) {

    private val density = resources.displayMetrics.density
    private val cornerRadiusPx = UiKit.dimen(context, R.dimen.radius_xl).toFloat()

    // Theme colors resolved once
    private val skyTopColor = UiKit.color(context, R.color.runner_sky_top)
    private val skyBottomColor = UiKit.color(context, R.color.runner_sky_bottom)
    private val groundTopColor = UiKit.color(context, R.color.runner_ground_top)
    private val groundBottomColor = UiKit.color(context, R.color.runner_ground_bottom)
    private val birdBlueLight = UiKit.color(context, R.color.runner_bird_blue_light)
    private val birdBlueMid = UiKit.color(context, R.color.runner_bird_body)
    private val birdBlueDark = UiKit.color(context, R.color.runner_bird_blue_dark)

    // Pre-allocated Paints (zero allocation in onDraw)
    private val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_cloud)
    }
    private val groundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_road)
    }
    private val roadEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_road_edge)
        strokeWidth = 2.5f * density
    }
    private val guardrailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_guardrail)
    }
    private val guardrailHighlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_guardrail_highlight)
    }
    private val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_lane_dash)
        strokeCap = Paint.Cap.ROUND
    }
    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_bird_shadow)
    }
    private val birdBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val birdBellyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_bird_belly)
    }
    private val birdShinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_bird_shine)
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
        textSize = spToPx(24f)
        typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
    }
    private val pauseSubTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xDDFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        textSize = spToPx(14f)
        typeface = Typeface.create("sans-serif-rounded", Typeface.NORMAL)
    }

    // Pre-allocated geometry & cached perspective paths
    private val clipPath = Path()
    private val clipRect = RectF()
    private val roadPath = Path()
    private val leftGuardrailPath = Path()
    private val rightGuardrailPath = Path()
    private val leftGuardrailTopPath = Path()
    private val rightGuardrailTopPath = Path()
    private val rectF = RectF()
    private val wingRectF = RectF()
    private val shadowRectF = RectF()
    private val beakPath = Path()

    // Pre-allocated cloud data (normalized x, y, radiusPx-scale, speedFraction/sec)
    private val cloudCount = 4
    private val cloudNormX = floatArrayOf(0.18f, 0.56f, 0.88f, 0.36f)
    private val cloudNormY = floatArrayOf(0.10f, 0.16f, 0.08f, 0.22f)
    private val cloudScale = floatArrayOf(1.05f, 0.85f, 1.15f, 0.72f)
    private val cloudSpeed = floatArrayOf(0.018f, 0.013f, 0.022f, 0.011f)

    // Perspective constants (z in [zNear..zFar])
    private val zNear = 1.0f
    private val zFar = 10.0f
    private val minScale = zNear / zFar
    private val dashSpacingZ = 1.15f
    private val dashLengthZ = 0.52f

    // Cached layout metrics computed in onSizeChanged
    private var horizonY = 0f
    private var centerX = 0f
    private var horizonRoadW = 0f
    private var bottomRoadW = 0f
    private var birdRadius = 0f
    private var baseBirdY = 0f
    private var birdRoadW = 0f

    // Game motion state
    private var targetLane = 1
    private var currentLanePos = 1f
    private var flightTime = 0f
    private var dashScrollZ = 0f
    private var speedZ = 3.2f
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

    private fun spToPx(sp: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, resources.displayMetrics)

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
        val lerpFactor = min(1f, dt * 13f)
        currentLanePos += (targetLane - currentLanePos) * lerpFactor

        // Clouds drift slowly across the sky
        for (i in 0 until cloudCount) {
            var nx = cloudNormX[i] + cloudSpeed[i] * dt
            if (nx > 1.22f) nx = -0.22f
            cloudNormX[i] = nx
        }

        // Lane dashes scroll from horizon toward bottom matching game speed
        dashScrollZ = (dashScrollZ + speedZ * dt) % dashSpacingZ
    }

    private fun perspectiveT(z: Float): Float {
        val scale = zNear / z.coerceIn(zNear, zFar)
        return ((scale - minScale) / (1f - minScale)).coerceIn(0f, 1f)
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
        if (w <= 0 || h <= 0) return

        val wf = w.toFloat()
        val hf = h.toFloat()
        centerX = wf * 0.5f
        horizonY = hf * 0.35f
        horizonRoadW = wf * 0.16f
        bottomRoadW = wf * 0.94f

        // Shaders prepared once in onSizeChanged
        skyPaint.shader = LinearGradient(
            0f, 0f, 0f, horizonY,
            skyTopColor, skyBottomColor, Shader.TileMode.CLAMP
        )
        groundPaint.shader = LinearGradient(
            0f, horizonY, 0f, hf,
            groundTopColor, groundBottomColor, Shader.TileMode.CLAMP
        )

        clipPath.reset()
        clipRect.set(0f, 0f, wf, hf)
        clipPath.addRoundRect(clipRect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)

        val topLeft = centerX - horizonRoadW / 2f
        val topRight = centerX + horizonRoadW / 2f
        val botLeft = centerX - bottomRoadW / 2f
        val botRight = centerX + bottomRoadW / 2f

        roadPath.reset()
        roadPath.moveTo(topLeft, horizonY)
        roadPath.lineTo(topRight, horizonY)
        roadPath.lineTo(botRight, hf)
        roadPath.lineTo(botLeft, hf)
        roadPath.close()

        val railTopW = 5f * density
        val railBotW = 16f * density
        val railTopInset = 2.5f * density
        val railBotInset = 7f * density

        leftGuardrailPath.reset()
        leftGuardrailPath.moveTo(topLeft - railTopW, horizonY)
        leftGuardrailPath.lineTo(topLeft, horizonY)
        leftGuardrailPath.lineTo(botLeft, hf)
        leftGuardrailPath.lineTo(botLeft - railBotW, hf)
        leftGuardrailPath.close()

        rightGuardrailPath.reset()
        rightGuardrailPath.moveTo(topRight, horizonY)
        rightGuardrailPath.lineTo(topRight + railTopW, horizonY)
        rightGuardrailPath.lineTo(botRight + railBotW, hf)
        rightGuardrailPath.lineTo(botRight, hf)
        rightGuardrailPath.close()

        leftGuardrailTopPath.reset()
        leftGuardrailTopPath.moveTo(topLeft - railTopW, horizonY)
        leftGuardrailTopPath.lineTo(topLeft - railTopW + railTopInset, horizonY)
        leftGuardrailTopPath.lineTo(botLeft - railBotW + railBotInset, hf)
        leftGuardrailTopPath.lineTo(botLeft - railBotW, hf)
        leftGuardrailTopPath.close()

        rightGuardrailTopPath.reset()
        rightGuardrailTopPath.moveTo(topRight + railTopW - railTopInset, horizonY)
        rightGuardrailTopPath.lineTo(topRight + railTopW, horizonY)
        rightGuardrailTopPath.lineTo(botRight + railBotW, hf)
        rightGuardrailTopPath.lineTo(botRight + railBotW - railBotInset, hf)
        rightGuardrailTopPath.close()

        // Bird geometry & gradient shader cached once
        baseBirdY = hf * 0.80f
        val birdT = ((baseBirdY - horizonY) / (hf - horizonY)).coerceIn(0f, 1f)
        birdRoadW = horizonRoadW + (bottomRoadW - horizonRoadW) * birdT
        birdRadius = (birdRoadW / 3f * 0.24f).coerceIn(18f * density, 28f * density)

        birdBodyPaint.shader = RadialGradient(
            -birdRadius * 0.25f,
            -birdRadius * 0.30f,
            birdRadius * 1.35f,
            intArrayOf(birdBlueLight, birdBlueMid, birdBlueDark),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        canvas.save()
        canvas.clipPath(clipPath)

        // 1. Sky gradient + drifting overlapping-circle clouds
        canvas.drawRect(0f, 0f, w, horizonY + 1f, skyPaint)
        for (i in 0 until cloudCount) {
            val cx = cloudNormX[i] * w
            val cy = cloudNormY[i] * h
            val r = 16f * density * cloudScale[i]
            canvas.drawCircle(cx - r * 0.85f, cy + r * 0.15f, r * 0.72f, cloudPaint)
            canvas.drawCircle(cx, cy - r * 0.10f, r, cloudPaint)
            canvas.drawCircle(cx + r * 0.90f, cy + r * 0.12f, r * 0.78f, cloudPaint)
        }

        // 2. Ground + trapezoid 3-lane road + blue guardrails
        canvas.drawRect(0f, horizonY, w, h, groundPaint)
        canvas.drawPath(roadPath, roadPaint)

        // Road inner edge lines
        val topLeft = centerX - horizonRoadW / 2f
        val topRight = centerX + horizonRoadW / 2f
        val botLeft = centerX - bottomRoadW / 2f
        val botRight = centerX + bottomRoadW / 2f
        canvas.drawLine(topLeft, horizonY, botLeft, h, roadEdgePaint)
        canvas.drawLine(topRight, horizonY, botRight, h, roadEdgePaint)

        // Blue side guardrails + bright top highlight
        canvas.drawPath(leftGuardrailPath, guardrailPaint)
        canvas.drawPath(rightGuardrailPath, guardrailPaint)
        canvas.drawPath(leftGuardrailTopPath, guardrailHighlightPaint)
        canvas.drawPath(rightGuardrailTopPath, guardrailHighlightPaint)

        // 3. Perspective dashed lane dividers (thin & short far away -> thick & long near bottom)
        var zRaw = zFar + dashSpacingZ - dashScrollZ
        while (zRaw - dashLengthZ < zFar && zRaw > zNear || zRaw > zNear) {
            val zStart = zRaw.coerceAtMost(zFar)
            val zEnd = (zRaw - dashLengthZ).coerceAtLeast(zNear)
            if (zStart > zEnd) {
                val zMid = (zStart + zEnd) * 0.5f
                val tStart = perspectiveT(zStart)
                val tEnd = perspectiveT(zEnd)
                val scaleMid = zNear / zMid.coerceIn(zNear, zFar)

                val yStart = horizonY + (h - horizonY) * tStart
                val yEnd = horizonY + (h - horizonY) * tEnd
                val roadWStart = horizonRoadW + (bottomRoadW - horizonRoadW) * tStart
                val roadWEnd = horizonRoadW + (bottomRoadW - horizonRoadW) * tEnd

                dashPaint.strokeWidth = (6.5f * density * scaleMid).coerceAtLeast(1.2f * density)

                // Divider 1 (-1/6 road width) and Divider 2 (+1/6 road width)
                val x1Start = centerX - roadWStart / 6f
                val x1End = centerX - roadWEnd / 6f
                canvas.drawLine(x1Start, yStart, x1End, yEnd, dashPaint)

                val x2Start = centerX + roadWStart / 6f
                val x2End = centerX + roadWEnd / 6f
                canvas.drawLine(x2Start, yStart, x2End, yEnd, dashPaint)
            }
            zRaw -= dashSpacingZ
        }

        // 4. Blue bird near bottom (smooth lane glide, tilt, bobbing, flapping wing, shadow)
        val birdX = centerX + (currentLanePos - 1f) * (birdRoadW / 3f)
        val bobAmp = 5.5f * density
        val bobOffset = sin(flightTime * 7.5f) * bobAmp
        val birdY = baseBirdY + bobOffset

        // Ground shadow on road
        val shadowScale = 1f - (bobOffset / (bobAmp * 3.8f))
        val shadowY = baseBirdY + birdRadius * 1.25f
        shadowRectF.set(
            birdX - birdRadius * 0.95f * shadowScale,
            shadowY - birdRadius * 0.28f * shadowScale,
            birdX + birdRadius * 0.95f * shadowScale,
            shadowY + birdRadius * 0.28f * shadowScale
        )
        canvas.drawOval(shadowRectF, shadowPaint)

        val tiltDeg = ((targetLane - currentLanePos) * 20f).coerceIn(-20f, 20f)
        val wingAngle = sin(flightTime * 16f) * 28f

        canvas.save()
        canvas.translate(birdX, birdY)
        canvas.rotate(tiltDeg)

        // Round blue body (gradient shader)
        canvas.drawCircle(0f, 0f, birdRadius, birdBodyPaint)

        // Soft belly patch
        rectF.set(-birdRadius * 0.62f, -birdRadius * 0.05f, birdRadius * 0.62f, birdRadius * 0.82f)
        canvas.drawOval(rectF, birdBellyPaint)

        // Glossy highlight spot on top-left
        rectF.set(-birdRadius * 0.56f, -birdRadius * 0.68f, -birdRadius * 0.14f, -birdRadius * 0.34f)
        canvas.drawOval(rectF, birdShinePaint)

        // Flapping wing on left side
        val wingPivotX = -birdRadius * 0.42f
        val wingPivotY = birdRadius * 0.05f
        canvas.save()
        canvas.rotate(wingAngle, wingPivotX, wingPivotY)
        wingRectF.set(
            wingPivotX - birdRadius * 0.78f,
            wingPivotY - birdRadius * 0.30f,
            wingPivotX + birdRadius * 0.20f,
            wingPivotY + birdRadius * 0.30f
        )
        canvas.drawOval(wingRectF, birdWingPaint)
        canvas.restore()

        // Eyes
        val eyeY = -birdRadius * 0.30f
        val eyeOffsetX = birdRadius * 0.28f
        val eyeR = birdRadius * 0.16f
        canvas.drawCircle(-eyeOffsetX * 0.35f, eyeY, eyeR, birdEyePaint)
        canvas.drawCircle(eyeOffsetX * 1.15f, eyeY, eyeR, birdEyePaint)
        canvas.drawCircle(-eyeOffsetX * 0.35f + eyeR * 0.28f, eyeY - eyeR * 0.30f, eyeR * 0.35f, birdEyeHighlightPaint)
        canvas.drawCircle(eyeOffsetX * 1.15f + eyeR * 0.28f, eyeY - eyeR * 0.30f, eyeR * 0.35f, birdEyeHighlightPaint)

        // Yellow triangular beak
        beakPath.reset()
        beakPath.moveTo(birdRadius * 0.12f, -birdRadius * 0.12f)
        beakPath.lineTo(birdRadius * 0.72f, birdRadius * 0.06f)
        beakPath.lineTo(birdRadius * 0.12f, birdRadius * 0.26f)
        beakPath.close()
        canvas.drawPath(beakPath, birdBeakPaint)

        canvas.restore()

        // 5. Pause overlay
        if (isPaused) {
            canvas.drawRect(0f, 0f, w, h, pauseOverlayPaint)
            canvas.drawText("PAUSED", w / 2f, h * 0.48f, pauseTextPaint)
            canvas.drawText("Tap Resume to keep flying", w / 2f, h * 0.54f, pauseSubTextPaint)
        }

        canvas.restore()
    }
}
