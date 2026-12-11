package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.example.englishapp.R
import com.example.englishapp.ui.CompletionPopup
import com.example.englishapp.ui.CompletionPopupAction
import com.example.englishapp.ui.CompletionPopupConfig
import com.example.englishapp.ui.RewardStat
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

private class MeteorBattleView(
    context: Context,
    private val crackLevel: Int,
    private val exploded: Boolean,
    private val gameOverImpact: Boolean,
    private val shotVersion: Int,
    private val shieldRescueVersion: Int,
    private val difficulty: Int,
    private val secondsRemaining: () -> Int
) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val shotStartedAt = SystemClock.uptimeMillis()
    private val impactStartedAt = SystemClock.uptimeMillis()
    private val shieldRescueStartedAt = SystemClock.uptimeMillis()
    private val playShotAnimation = shotVersion > 0 && shotVersion != lastAnimatedShotVersion
    private val playShieldRescue =
        shieldRescueVersion > 0 && shieldRescueVersion != lastAnimatedRescueVersion

    init {
        if (playShotAnimation) lastAnimatedShotVersion = shotVersion
        if (playShieldRescue) lastAnimatedRescueVersion = shieldRescueVersion
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(
            MeasureSpec.getSize(widthMeasureSpec),
            UiKit.dp(context, 210)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val density = resources.displayMetrics.density
        val width = width.toFloat()
        val height = height.toFloat()
        val now = SystemClock.uptimeMillis()
        paint.style = Paint.Style.FILL

        paint.shader = LinearGradient(
            0f, 0f, 0f, height,
            intArrayOf(0xFF101A3A.toInt(), 0xFF263B70.toInt(), 0xFF542E67.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, width, height, paint)
        paint.shader = null

        paint.color = 0x332D83C7
        canvas.drawCircle(width * 0.53f, height * 0.45f, height * 0.42f, paint)
        for (index in 0 until 24) {
            val x = ((index * 67 + 29) % width.toInt().coerceAtLeast(1)).toFloat()
            val y = ((index * 43 + 17) % (height * 0.72f).toInt().coerceAtLeast(1)).toFloat()
            val twinkle = 0.65f + ((now / 180 + index * 13) % 35) / 100f
            paint.color = if (index % 4 == 0) 0xFFFFE68A.toInt() else 0xFFDBE7FF.toInt()
            paint.alpha = (255 * twinkle).toInt()
            canvas.drawCircle(x, y, (1 + index % 3) * density, paint)
        }
        paint.alpha = 255

        val earthRadius = (width * 0.21f).coerceAtMost(68 * density)
        val earthX = width * 0.52f
        val earthY = height * 0.69f
        val approachProgress = ((METEOR_STAGE_SECONDS - secondsRemaining()).toFloat() /
            METEOR_STAGE_SECONDS).coerceIn(0f, 1f)
        val meteorRadius = (20 + difficulty.coerceAtMost(10)) * density *
            (1f + approachProgress * 0.42f)
        val sceneShipX = width * 0.2f
        val sceneShipY = height * 0.2f
        val playerShipX = width * 0.83f
        val playerShipY = height * 0.84f
        val meteorDrift = kotlin.math.sin(now / 720.0).toFloat()
        val startMeteorX = width * 0.79f + meteorDrift * width * 0.008f
        val startMeteorY = height * 0.22f
        val rescueProgress = if (playShieldRescue) {
            ((now - shieldRescueStartedAt) / MYSTERY_RESCUE_DURATION_MS.toFloat()).coerceIn(0f, 1f)
        } else 1f
        val mysteryShipActive = playShieldRescue && rescueProgress < 0.82f
        val mysteryShot = mysteryShipActive && rescueProgress in 0.28f..0.48f
        val rescuedMeteorExploded = playShieldRescue && rescueProgress >= 0.48f
        val impactProgress = if (gameOverImpact) {
            ((now - impactStartedAt) / METEOR_IMPACT_DURATION_MS.toFloat()).coerceIn(0f, 1f)
        } else 0f
        val easedImpact = impactProgress * impactProgress * (3f - 2f * impactProgress)
        val dangerProgress = maxOf(approachProgress * 0.72f, easedImpact)
        val meteorX = startMeteorX + (earthX - startMeteorX) * dangerProgress
        val impactY = earthY - earthRadius * 0.68f
        val meteorY = startMeteorY + (impactY - startMeteorY) * dangerProgress -
            meteorDrift * density * 1.5f * (1f - dangerProgress)
        val earthExploded = gameOverImpact && impactProgress >= 0.88f
        if (!earthExploded) {
            paint.color = 0x332D9DFF
            canvas.drawCircle(earthX, earthY, earthRadius * 1.22f, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 4 * density
            paint.color = 0x8857D9FF.toInt()
            canvas.drawArc(
                RectF(earthX - earthRadius * 1.08f, earthY - earthRadius * 1.08f,
                    earthX + earthRadius * 1.08f, earthY + earthRadius * 1.08f),
                198f, 144f, false, paint
            )
            val orbitBounds = RectF(
                earthX - earthRadius * 1.68f,
                earthY - earthRadius * 0.78f,
                earthX + earthRadius * 1.68f,
                earthY + earthRadius * 0.78f
            )
            paint.strokeWidth = 1.2f * density
            paint.color = 0x557EAAE8.toInt()
            canvas.drawOval(orbitBounds, paint)
            paint.style = Paint.Style.FILL
            paint.shader = LinearGradient(
                earthX - earthRadius, earthY - earthRadius,
                earthX + earthRadius, earthY + earthRadius,
                0xFF69D8F4.toInt(), 0xFF1552A5.toInt(), Shader.TileMode.CLAMP
            )
            canvas.drawCircle(earthX, earthY, earthRadius, paint)
            paint.shader = null
            val continents = Path().apply {
                moveTo(earthX - earthRadius * 0.78f, earthY - earthRadius * 0.2f)
                lineTo(earthX - earthRadius * 0.5f, earthY - earthRadius * 0.58f)
                lineTo(earthX - earthRadius * 0.2f, earthY - earthRadius * 0.42f)
                lineTo(earthX - earthRadius * 0.28f, earthY - earthRadius * 0.05f)
                lineTo(earthX - earthRadius * 0.56f, earthY + earthRadius * 0.12f)
                lineTo(earthX - earthRadius * 0.42f, earthY + earthRadius * 0.52f)
                lineTo(earthX - earthRadius * 0.68f, earthY + earthRadius * 0.42f)
                close()
                moveTo(earthX + earthRadius * 0.12f, earthY - earthRadius * 0.68f)
                lineTo(earthX + earthRadius * 0.62f, earthY - earthRadius * 0.46f)
                lineTo(earthX + earthRadius * 0.76f, earthY - earthRadius * 0.08f)
                lineTo(earthX + earthRadius * 0.48f, earthY + earthRadius * 0.12f)
                lineTo(earthX + earthRadius * 0.54f, earthY + earthRadius * 0.58f)
                lineTo(earthX + earthRadius * 0.18f, earthY + earthRadius * 0.42f)
                lineTo(earthX + earthRadius * 0.02f, earthY + earthRadius * 0.04f)
                close()
            }
            paint.color = 0xFF54C878.toInt()
            canvas.drawPath(continents, paint)
            paint.color = 0x88DAF7FF.toInt()
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2 * density
            val cloudOne = Path().apply {
                moveTo(earthX - earthRadius * 0.76f, earthY - earthRadius * 0.02f)
                cubicTo(earthX - earthRadius * 0.35f, earthY - earthRadius * 0.25f,
                    earthX + earthRadius * 0.05f, earthY + earthRadius * 0.22f,
                    earthX + earthRadius * 0.72f, earthY - earthRadius * 0.12f)
            }
            canvas.drawPath(cloudOne, paint)
            paint.style = Paint.Style.FILL

            val orbitAngle = now / 950.0
            val moonX = earthX + kotlin.math.cos(orbitAngle).toFloat() * earthRadius * 1.68f
            val moonY = earthY + kotlin.math.sin(orbitAngle).toFloat() * earthRadius * 0.78f
            paint.color = 0x668BAFFF
            canvas.drawCircle(moonX, moonY, 10 * density, paint)
            paint.shader = LinearGradient(
                moonX - 7 * density, moonY - 7 * density,
                moonX + 8 * density, moonY + 8 * density,
                0xFFF6F4E9.toInt(), 0xFF8F9DBB.toInt(), Shader.TileMode.CLAMP
            )
            canvas.drawCircle(moonX, moonY, 7 * density, paint)
            paint.shader = null
            paint.color = 0xFFB2B4BC.toInt()
            canvas.drawCircle(moonX - 2 * density, moonY - 1 * density, 1.5f * density, paint)
            canvas.drawCircle(moonX + 2.5f * density, moonY + 2 * density, 1f * density, paint)
        } else {
            val fragmentSpread = earthRadius * (0.25f + impactProgress * 0.48f)
            for (fragment in 0 until 8) {
                val angle = Math.toRadians(fragment * 45.0)
                val fragmentX = earthX + kotlin.math.cos(angle).toFloat() * fragmentSpread
                val fragmentY = earthY + kotlin.math.sin(angle).toFloat() * fragmentSpread
                paint.color = if (fragment % 2 == 0) 0xFF48AEE0.toInt() else 0xFF48B96B.toInt()
                canvas.drawCircle(fragmentX, fragmentY, earthRadius * (0.2f + (fragment % 3) * 0.04f), paint)
            }
        }
        val impactExploded = gameOverImpact && impactProgress >= 0.88f
        val shotElapsed = now - shotStartedAt
        val showShotImpact = exploded && (!playShotAnimation || shotElapsed >= METEOR_BULLET_DURATION_MS)
        if (gameOverImpact && !impactExploded) {
            val trailStartX = meteorX + (startMeteorX - meteorX) * 0.18f
            val trailStartY = meteorY + (startMeteorY - meteorY) * 0.18f
            val trailEndX = meteorX + (startMeteorX - meteorX) * 0.9f
            val trailEndY = meteorY + (startMeteorY - meteorY) * 0.9f
            paint.shader = LinearGradient(
                trailStartX, trailStartY, trailEndX, trailEndY,
                intArrayOf(0xFFFFF3A0.toInt(), 0xFFFF713B.toInt(), 0x00FF713B),
                null,
                Shader.TileMode.CLAMP
            )
            paint.strokeWidth = meteorRadius * 0.78f
            paint.strokeCap = Paint.Cap.ROUND
            canvas.drawLine(trailStartX, trailStartY, trailEndX, trailEndY, paint)
            paint.shader = null
            paint.strokeCap = Paint.Cap.BUTT
            val flicker = 0.8f + ((now / 55) % 5) * 0.09f
            paint.color = 0xFFFFB33E.toInt()
            canvas.drawCircle(
                meteorX + (startMeteorX - meteorX) * 0.45f,
                meteorY + (startMeteorY - meteorY) * 0.45f,
                meteorRadius * flicker,
                paint
            )
        } else if (!gameOverImpact && !exploded) {
            val flamePhase = ((now / 55) % 7).toInt()
            val flameLength = 2.8f + flamePhase * 0.12f
            val tail = Path().apply {
                moveTo(meteorX + meteorRadius * 0.42f, meteorY - meteorRadius * 0.38f)
                cubicTo(
                    meteorX + meteorRadius * 1.15f,
                    meteorY - meteorRadius * 1.05f,
                    meteorX + meteorRadius * 2.15f,
                    meteorY - meteorRadius * 1.62f,
                    meteorX + meteorRadius * flameLength,
                    meteorY - meteorRadius * 1.35f
                )
                cubicTo(
                    meteorX + meteorRadius * 2.1f,
                    meteorY - meteorRadius * 0.7f,
                    meteorX + meteorRadius * 1.2f,
                    meteorY + meteorRadius * 0.08f,
                    meteorX + meteorRadius * 0.42f,
                    meteorY + meteorRadius * 0.38f
                )
                close()
            }
            paint.shader = LinearGradient(
                meteorX + meteorRadius * 0.4f, meteorY,
                meteorX + meteorRadius * flameLength, meteorY - meteorRadius * 1.35f,
                intArrayOf(0xFFFFF9C2.toInt(), 0xFFFFA52E.toInt(), 0xFFE84225.toInt(), 0x00FF482B),
                floatArrayOf(0f, 0.32f, 0.72f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(tail, paint)
            paint.shader = null
            val innerFlame = Path().apply {
                moveTo(meteorX + meteorRadius * 0.38f, meteorY - meteorRadius * 0.12f)
                cubicTo(
                    meteorX + meteorRadius * 1.05f, meteorY - meteorRadius * 0.68f,
                    meteorX + meteorRadius * 1.9f, meteorY - meteorRadius * 1.12f,
                    meteorX + meteorRadius * (flameLength * 0.78f), meteorY - meteorRadius * 1.2f
                )
                cubicTo(
                    meteorX + meteorRadius * 1.7f, meteorY - meteorRadius * 0.52f,
                    meteorX + meteorRadius * 0.95f, meteorY + meteorRadius * 0.18f,
                    meteorX + meteorRadius * 0.38f, meteorY + meteorRadius * 0.18f
                )
                close()
            }
            paint.color = 0xFFFFE987.toInt()
            canvas.drawPath(innerFlame, paint)
            paint.color = 0xFFFFE078.toInt()
            canvas.drawCircle(meteorX + meteorRadius * 0.5f, meteorY, meteorRadius * 0.28f, paint)
        }
        val shotExplosionProgress = if (playShotAnimation) {
            ((shotElapsed - METEOR_BULLET_DURATION_MS) / METEOR_EXPLOSION_DURATION_MS.toFloat())
                .coerceIn(0f, 1f)
        } else 1f
        val rescueExplosionProgress = if (playShieldRescue && rescuedMeteorExploded) {
            ((rescueProgress - 0.48f) / 0.52f).coerceIn(0f, 1f)
        } else 1f
        if (showShotImpact || impactExploded || rescuedMeteorExploded) {
            val blastX = if (impactExploded) earthX else meteorX
            val blastY = if (impactExploded) impactY else meteorY
            val explosionProgress = when {
                impactExploded -> ((impactProgress - 0.88f) / 0.12f).coerceIn(0f, 1f)
                rescuedMeteorExploded -> rescueExplosionProgress
                else -> shotExplosionProgress
            }
            val blastScale = 0.55f + explosionProgress * 1.25f
            paint.color = 0x55FF532E.toInt()
            canvas.drawCircle(blastX, blastY, meteorRadius * (2.8f - explosionProgress) * blastScale, paint)
            paint.color = 0x99FF9D35.toInt()
            canvas.drawCircle(blastX, blastY, meteorRadius * (1.65f - explosionProgress * 0.55f), paint)
            paint.color = 0xFFFFEAA0.toInt()
            canvas.drawCircle(blastX, blastY, meteorRadius * (0.9f - explosionProgress * 0.65f), paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = (4f - explosionProgress * 2.5f) * density
            paint.color = 0xCCFFF0A0.toInt()
            val ringRadius = meteorRadius * (0.8f + explosionProgress * 2.5f)
            canvas.drawCircle(blastX, blastY, ringRadius, paint)
            paint.color = 0x99FF9D48.toInt()
            canvas.drawCircle(blastX, blastY, ringRadius * 0.72f, paint)
            paint.strokeWidth = 2.5f * density
            for (ray in 0 until 12) {
                val angle = Math.toRadians(ray * 30.0 + now / 8.0)
                val start = meteorRadius * (0.65f + explosionProgress * 0.3f)
                val end = meteorRadius * (1.5f + (ray % 3) * 0.25f + explosionProgress * 1.3f)
                paint.color = when (ray % 3) {
                    0 -> 0xFFFFF0A0.toInt()
                    1 -> 0xFFFF8B3D.toInt()
                    else -> 0xFFFFD56D.toInt()
                }
                canvas.drawLine(
                    blastX + kotlin.math.cos(angle).toFloat() * start,
                    blastY + kotlin.math.sin(angle).toFloat() * start,
                    blastX + kotlin.math.cos(angle).toFloat() * end,
                    blastY + kotlin.math.sin(angle).toFloat() * end,
                    paint
                )
            }
            paint.style = Paint.Style.FILL
            for (particle in 0 until 10) {
                val angle = Math.toRadians(particle * 36.0 + 17)
                val distance = meteorRadius * (0.5f + explosionProgress * (1.4f + particle % 3))
                paint.color = if (particle % 2 == 0) 0xFFFFD56D.toInt() else 0xFFFF693B.toInt()
                paint.alpha = (255 * (1f - explosionProgress * 0.72f)).toInt()
                canvas.drawCircle(
                    blastX + kotlin.math.cos(angle).toFloat() * distance,
                    blastY + kotlin.math.sin(angle).toFloat() * distance,
                    meteorRadius * (0.12f + (1f - explosionProgress) * 0.1f),
                    paint
                )
            }
            paint.alpha = 255
            if (explosionProgress < 1f) postInvalidateDelayed(16)
        } else {
            val rock = Path().apply {
                moveTo(meteorX - meteorRadius * 0.9f, meteorY - meteorRadius * 0.08f)
                lineTo(meteorX - meteorRadius * 0.72f, meteorY - meteorRadius * 0.7f)
                lineTo(meteorX - meteorRadius * 0.15f, meteorY - meteorRadius)
                lineTo(meteorX + meteorRadius * 0.47f, meteorY - meteorRadius * 0.82f)
                lineTo(meteorX + meteorRadius * 0.96f, meteorY - meteorRadius * 0.25f)
                lineTo(meteorX + meteorRadius * 0.82f, meteorY + meteorRadius * 0.48f)
                lineTo(meteorX + meteorRadius * 0.2f, meteorY + meteorRadius * 0.94f)
                lineTo(meteorX - meteorRadius * 0.48f, meteorY + meteorRadius * 0.76f)
                close()
            }
            paint.shader = LinearGradient(
                meteorX - meteorRadius, meteorY - meteorRadius,
                meteorX + meteorRadius, meteorY + meteorRadius,
                intArrayOf(0xFFFFB36B.toInt(), 0xFFBA563D.toInt(), 0xFF65364B.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(rock, paint)
            paint.shader = null
            paint.color = 0x77FFE0A0.toInt()
            canvas.drawCircle(meteorX - meteorRadius * 0.35f, meteorY - meteorRadius * 0.27f, meteorRadius * 0.15f, paint)
            paint.color = 0x66502B3A.toInt()
            canvas.drawCircle(meteorX + meteorRadius * 0.38f, meteorY + meteorRadius * 0.2f, meteorRadius * 0.13f, paint)
            canvas.drawCircle(meteorX - meteorRadius * 0.18f, meteorY + meteorRadius * 0.42f, meteorRadius * 0.09f, paint)
            if (crackLevel > 0) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2.7f * density
                paint.color = 0xFF442B3D.toInt()
                val crack = Path().apply {
                    moveTo(meteorX - meteorRadius * 0.08f, meteorY - meteorRadius * 0.85f)
                    lineTo(meteorX + meteorRadius * 0.1f, meteorY - meteorRadius * 0.25f)
                    lineTo(meteorX - meteorRadius * 0.35f, meteorY + meteorRadius * 0.05f)
                    lineTo(meteorX - meteorRadius * 0.08f, meteorY + meteorRadius * 0.45f)
                }
                canvas.drawPath(crack, paint)
                if (crackLevel >= 2) {
                    canvas.drawLine(meteorX + meteorRadius * 0.1f, meteorY - meteorRadius * 0.25f,
                        meteorX + meteorRadius * 0.55f, meteorY - meteorRadius * 0.48f, paint)
                }
                if (crackLevel >= 3) {
                    canvas.drawLine(meteorX - meteorRadius * 0.35f, meteorY + meteorRadius * 0.05f,
                        meteorX - meteorRadius * 0.72f, meteorY + meteorRadius * 0.3f, paint)
                    canvas.drawLine(meteorX - meteorRadius * 0.08f, meteorY + meteorRadius * 0.45f,
                        meteorX + meteorRadius * 0.3f, meteorY + meteorRadius * 0.78f, paint)
                }
                paint.color = 0xFFFFD078.toInt()
                paint.strokeWidth = 1.2f * density
                canvas.drawLine(meteorX - meteorRadius * 0.06f, meteorY - meteorRadius * 0.82f,
                    meteorX + meteorRadius * 0.1f, meteorY - meteorRadius * 0.25f, paint)
                paint.style = Paint.Style.FILL
            }
        }

        val shipX = playerShipX
        val shipY = playerShipY
        val playerDirection = Math.toDegrees(
            kotlin.math.atan2((meteorY - shipY).toDouble(), (meteorX - shipX).toDouble())
        ).toFloat()
        canvas.save()
        canvas.rotate(playerDirection, shipX, shipY)
        val engineFlicker = (17 + ((now / 85) % 8).toInt()) * density
        paint.shader = LinearGradient(
            shipX - engineFlicker, shipY, shipX, shipY,
            0x00FF5638, 0xFFFFE078.toInt(), Shader.TileMode.CLAMP
        )
        val shipFlame = Path().apply {
            moveTo(shipX - 8 * density, shipY - 5 * density)
            lineTo(shipX - engineFlicker, shipY)
            lineTo(shipX - 8 * density, shipY + 5 * density)
            close()
        }
        canvas.drawPath(shipFlame, paint)
        paint.shader = null

        val shipGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x5538DDFB
        }
        canvas.drawOval(
            RectF(shipX - 28 * density, shipY - 19 * density,
                shipX + 35 * density, shipY + 19 * density),
            shipGlow
        )
        paint.color = 0xFF17254D.toInt()
        val wings = Path().apply {
            moveTo(shipX - 14 * density, shipY)
            lineTo(shipX - 32 * density, shipY - 20 * density)
            lineTo(shipX - 7 * density, shipY - 13 * density)
            lineTo(shipX + 3 * density, shipY)
            lineTo(shipX - 7 * density, shipY + 13 * density)
            lineTo(shipX - 32 * density, shipY + 20 * density)
            close()
        }
        canvas.drawPath(wings, paint)
        paint.color = 0xFF41D8F2.toInt()
        val ship = Path().apply {
            moveTo(shipX + 30 * density, shipY)
            lineTo(shipX + 8 * density, shipY - 8 * density)
            lineTo(shipX - 15 * density, shipY - 9 * density)
            lineTo(shipX - 22 * density, shipY - 18 * density)
            lineTo(shipX - 17 * density, shipY - 5 * density)
            lineTo(shipX - 25 * density, shipY)
            lineTo(shipX - 17 * density, shipY + 5 * density)
            lineTo(shipX - 22 * density, shipY + 18 * density)
            lineTo(shipX - 15 * density, shipY + 9 * density)
            lineTo(shipX + 8 * density, shipY + 8 * density)
            close()
        }
        paint.shader = LinearGradient(
            shipX, shipY - 18 * density, shipX, shipY + 18 * density,
            intArrayOf(0xFFB8F8FF.toInt(), 0xFF36BFE8.toInt(), 0xFF1762B5.toInt()),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(ship, paint)
        paint.shader = null
        paint.color = 0xFFD5FBFF.toInt()
        val hullHighlight = Path().apply {
            moveTo(shipX + 24 * density, shipY)
            lineTo(shipX + 6 * density, shipY - 4 * density)
            lineTo(shipX - 12 * density, shipY - 4 * density)
            lineTo(shipX - 6 * density, shipY)
            close()
        }
        canvas.drawPath(hullHighlight, paint)
        paint.color = 0xFFBDF8FF.toInt()
        canvas.drawOval(RectF(shipX - 2 * density, shipY - 5 * density,
            shipX + 12 * density, shipY + 5 * density), paint)
        paint.color = 0xFF8DA8FF.toInt()
        canvas.drawCircle(shipX - 13 * density, shipY - 12 * density, 2.5f * density, paint)
        canvas.drawCircle(shipX - 13 * density, shipY + 12 * density, 2.5f * density, paint)
        canvas.restore()

        if (playShotAnimation && !gameOverImpact &&
            !mysteryShot && shotElapsed < METEOR_BULLET_DURATION_MS
        ) {
            val progress = (shotElapsed / METEOR_BULLET_DURATION_MS.toFloat()).coerceIn(0f, 1f)
            if (progress < 1f) {
                val angle = Math.toRadians(playerDirection.toDouble())
                val muzzleX = shipX + kotlin.math.cos(angle).toFloat() * 30 * density
                val muzzleY = shipY + kotlin.math.sin(angle).toFloat() * 30 * density
                val targetX = meteorX - kotlin.math.cos(angle).toFloat() * meteorRadius * 0.7f
                val targetY = meteorY - kotlin.math.sin(angle).toFloat() * meteorRadius * 0.7f
                val bulletX = muzzleX + (targetX - muzzleX) * progress
                val bulletY = muzzleY + (targetY - muzzleY) * progress
                paint.color = 0xAAFFF176.toInt()
                paint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(muzzleX, muzzleY, bulletX, bulletY, paint.apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 14 * density
                })
                paint.color = 0xAAFFF176.toInt()
                canvas.drawLine(muzzleX, muzzleY, bulletX, bulletY, paint.apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 7 * density
                })
                paint.color = 0xFFFFFFFF.toInt()
                canvas.drawLine(muzzleX, muzzleY, bulletX, bulletY, paint.apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 2.5f * density
                })
                paint.strokeCap = Paint.Cap.BUTT
                paint.style = Paint.Style.FILL
                paint.color = 0xFFFFF176.toInt()
                canvas.drawCircle(bulletX, bulletY, 10 * density, paint.apply { alpha = 110 })
                paint.alpha = 255
                canvas.drawRoundRect(
                    RectF(bulletX - 4 * density, bulletY - 10 * density,
                        bulletX + 4 * density, bulletY + 10 * density),
                    3 * density,
                    3 * density,
                    paint
                )
                postInvalidateDelayed(16)
            }
        }
        if (mysteryShipActive) {
            val mysteryDockX = sceneShipX
            val mysteryDockY = sceneShipY
            val mysteryStartY = height + 38 * density
            val entryProgress = (rescueProgress / 0.28f).coerceIn(0f, 1f)
            val mysteryShipX = mysteryDockX
            val mysteryShipY = if (rescueProgress < 0.28f) {
                mysteryStartY + (mysteryDockY - mysteryStartY) * entryProgress
            } else {
                mysteryDockY
            }
            val shipDirection = Math.toDegrees(
                kotlin.math.atan2(
                    (meteorY - mysteryShipY).toDouble(),
                    (meteorX - mysteryShipX).toDouble()
                )
            ).toFloat()
            if (mysteryShot) {
                val angleRadians = Math.toRadians(shipDirection.toDouble())
                val beamStartX = mysteryShipX + kotlin.math.cos(angleRadians).toFloat() * 23 * density
                val beamStartY = mysteryShipY + kotlin.math.sin(angleRadians).toFloat() * 23 * density
                val beamEndX = meteorX - meteorRadius * 0.6f
                val beamEndY = meteorY
                paint.color = 0xCC9CFFFF.toInt()
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 4 * density
                paint.strokeCap = Paint.Cap.ROUND
                canvas.drawLine(
                    beamStartX, beamStartY,
                    beamEndX, beamEndY,
                    paint
                )
                paint.strokeCap = Paint.Cap.BUTT
                paint.style = Paint.Style.FILL
                paint.color = 0xAAE2FFFF.toInt()
                canvas.drawCircle(meteorX, meteorY, meteorRadius * 1.15f, paint)
            }
            val teleportProgress = ((rescueProgress - 0.58f) / 0.24f).coerceIn(0f, 1f)
            if (rescueProgress >= 0.58f) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = (2.5f + teleportProgress * 2f) * density
                paint.color = 0xAAE8C8FF.toInt()
                paint.alpha = (170 * (1f - teleportProgress * 0.72f)).toInt()
                canvas.drawOval(
                    RectF(
                        mysteryShipX - (22 + teleportProgress * 32) * density,
                        mysteryShipY - (15 + teleportProgress * 20) * density,
                        mysteryShipX + (22 + teleportProgress * 32) * density,
                        mysteryShipY + (15 + teleportProgress * 20) * density
                    ),
                    paint
                )
                paint.style = Paint.Style.FILL
                for (spark in 0 until 8) {
                    val angle = Math.toRadians(spark * 45.0 + now / 5.0)
                    val sparkDistance = (18 + teleportProgress * 34) * density
                    paint.color = if (spark % 2 == 0) 0xFFE6D0FF.toInt() else 0xFF72E9FF.toInt()
                    paint.alpha = (255 * (1f - teleportProgress * 0.72f)).toInt()
                    canvas.drawCircle(
                        mysteryShipX + kotlin.math.cos(angle).toFloat() * sparkDistance,
                        mysteryShipY + kotlin.math.sin(angle).toFloat() * sparkDistance * 0.55f,
                        (2.5f - teleportProgress) * density,
                        paint
                    )
                }
                paint.alpha = 255
            }
            val mysteryCraft = Path().apply {
                moveTo(25 * density, 0f)
                lineTo(-8 * density, -12 * density)
                lineTo(-21 * density, 0f)
                lineTo(-8 * density, 12 * density)
                close()
            }
            paint.color = 0x773BFFFF
            paint.alpha = if (rescueProgress >= 0.58f) {
                (119 * (1f - teleportProgress)).toInt()
            } else {
                119
            }
            canvas.drawCircle(mysteryShipX, mysteryShipY, 24 * density, paint)
            paint.alpha = 255
            paint.color = 0xFFB88CFF.toInt()
            paint.alpha = if (rescueProgress >= 0.58f) {
                (255 * (1f - teleportProgress)).toInt()
            } else {
                255
            }
            canvas.save()
            canvas.translate(mysteryShipX, mysteryShipY)
            canvas.rotate(shipDirection)
            canvas.drawPath(mysteryCraft, paint)
            canvas.restore()
            paint.color = 0xFFE9F9FF.toInt()
            paint.alpha = if (rescueProgress >= 0.58f) {
                (255 * (1f - teleportProgress)).toInt()
            } else {
                255
            }
            val cockpit = RectF(1 * density, -4 * density, 13 * density, 4 * density)
            canvas.save()
            canvas.translate(mysteryShipX, mysteryShipY)
            canvas.rotate(shipDirection)
            canvas.drawOval(cockpit, paint)
            canvas.restore()
            paint.alpha = 255
            postInvalidateDelayed(16)
        }
        if ((!exploded && !gameOverImpact) ||
            (gameOverImpact && impactProgress < 1f)
        ) {
            postInvalidateDelayed(if (gameOverImpact) 16 else 70)
        }
        if (playShotAnimation && shotElapsed < METEOR_BULLET_DURATION_MS) {
            postInvalidateDelayed(16)
        }
    }

    companion object {
        private var lastAnimatedShotVersion = 0
        private var lastAnimatedRescueVersion = 0
        private const val METEOR_STAGE_SECONDS = 15
        private const val METEOR_BULLET_DURATION_MS = 650L
        private const val METEOR_EXPLOSION_DURATION_MS = 700L
        private const val METEOR_IMPACT_DURATION_MS = 1_700L
        private const val MYSTERY_RESCUE_DURATION_MS = 1_800L
    }
}

private fun meteorTimerView(context: Context, viewModel: MainViewModel): TextView =
    UiKit.text(context, "", 13, UiKit.WHITE, true, Gravity.CENTER).apply {
        UiKit.background(this, UiKit.color(context, R.color.meteor_card_bg), 30)
        setPadding(UiKit.dp(context, 12), UiKit.dp(context, 7), UiKit.dp(context, 12), UiKit.dp(context, 7))
        val handler = Handler(Looper.getMainLooper())
        val ticker = object : Runnable {
            override fun run() {
                text = "⏱️ ${viewModel.meteorSecondsRemaining}s"
                setTextColor(
                    if (viewModel.meteorSecondsRemaining <= 5 && !viewModel.meteorRoundResolved)
                        UiKit.color(context, R.color.status_error_text) else UiKit.WHITE
                )
                handler.postDelayed(this, 200)
            }
        }
        addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) {
                handler.removeCallbacks(ticker)
                ticker.run()
            }

            override fun onViewDetachedFromWindow(view: View) {
                handler.removeCallbacks(ticker)
            }
        })
    }

fun MinigameMeteorScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val spaceBg = UiKit.color(context, R.color.meteor_space_bg)
    val cardBg = UiKit.color(context, R.color.meteor_card_bg)
    val keyBg = UiKit.color(context, R.color.meteor_key_bg)
    val mutedText = UiKit.color(context, R.color.meteor_text_muted)
    val gold = UiKit.color(context, R.color.brand_gold)
    val padH = UiKit.dimen(context, R.dimen.space_md)

    if (viewModel.isVocabularyLoading) {
        val page = UiKit.column(context, 12).apply {
            setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
            setBackgroundColor(spaceBg)
            addView(UiKit.topBar(context, "🚀 Meteor Defense", "‹ Quit", { navigate("arcade") }))
            addView(UiKit.card(context, cardBg, 20).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, "📚", 40, gravity = Gravity.CENTER))
                addView(UiKit.text(
                    context,
                    "Đang tải từ vựng từ máy chủ...",
                    18,
                    UiKit.WHITE,
                    true,
                    Gravity.CENTER
                ))
                addView(UiKit.text(
                    context,
                    "Meteor sẽ bắt đầu sau khi tải xong danh sách từ backend.",
                    13,
                    mutedText,
                    false,
                    Gravity.CENTER
                ))
            })
        }
        return UiKit.scrollContent(context, page).apply {
            setBackgroundColor(spaceBg)
        }
    }

    viewModel.ensureMeteorGameStarted()
    val page = UiKit.column(context, 12).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
        setBackgroundColor(spaceBg)
    }

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(UiKit.button(context, "‹ Quit", cardBg, UiKit.WHITE) {
            viewModel.saveMeteorProgressOnExit()
            navigate("arcade")
        }.apply {
            UiKit.applyRippleSurface(this, cardBg, 0x33FFFFFF, 14)
        })
        addView(
            UiKit.text(context, "🚀 Meteor Defense", 18, UiKit.WHITE, true, Gravity.CENTER),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        addView(UiKit.pill(context, "⭐ ${viewModel.meteorRunScore}", cardBg, gold))
    })

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.text(
                context,
                "WAVE ${viewModel.meteorStage} · DIFFICULTY ${viewModel.meteorDifficulty}",
                13,
                UiKit.WHITE,
                true
            ),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        addView(meteorTimerView(context, viewModel), LinearLayout.LayoutParams(-2, -2))
        addView(UiKit.pill(context, "❤️".repeat(viewModel.hearts.coerceAtLeast(0)), cardBg, UiKit.WHITE))
    })

    if (viewModel.meteorShieldCharges > 0) {
        page.addView(
            UiKit.text(
                context,
                "🛡 Energy shield ×${viewModel.meteorShieldCharges}",
                13,
                UiKit.color(context, R.color.zone_blue_text),
                true,
                Gravity.CENTER
            )
        )
    }

    page.addView(
        MeteorBattleView(
            context = context,
            crackLevel = viewModel.meteorCrackLevel,
            exploded = viewModel.meteorRoundWon,
            gameOverImpact = viewModel.hearts <= 0,
            shotVersion = viewModel.meteorShotAnimationVersion,
            shieldRescueVersion = viewModel.meteorShieldRescueVersion,
            difficulty = viewModel.meteorDifficulty,
            secondsRemaining = { viewModel.meteorSecondsRemaining }
        ),
        LinearLayout.LayoutParams(-1, UiKit.dp(context, 210))
    )

    if (viewModel.isMeteorGameOver) {
        val errorBg = UiKit.color(context, R.color.status_error_bg)
        page.addView(UiKit.card(context, errorBg, 18).apply {
            UiKit.outlinedBackground(this, errorBg, UiKit.color(context, R.color.status_error_border), 18)
            addView(
                UiKit.text(
                    context,
                    "💥 GAME OVER 💥",
                    25,
                    UiKit.color(context, R.color.status_error_text),
                    true,
                    Gravity.CENTER
                )
            )
            addView(
                UiKit.text(
                    context,
                    if (viewModel.meteorVocabularyExhausted) "You discovered every word!" else "The meteor hit Earth!",
                    16,
                    UiKit.textPrimary(context),
                    true,
                    Gravity.CENTER
                )
            )
            addView(UiKit.text(context, "Run score: ${viewModel.meteorRunScore}", 21, gold, true, Gravity.CENTER))
            if (viewModel.feedback.isNotBlank()) {
                addView(
                    UiKit.text(
                        context,
                        viewModel.feedback,
                        13,
                        UiKit.color(context, R.color.status_error_text),
                        gravity = Gravity.CENTER
                    )
                )
            }
        })
        page.addView(UiKit.button(context, "🔁 Play again", UiKit.PURPLE, UiKit.WHITE) {
            viewModel.resetMeteorGame()
            navigate("meteor")
        })
    } else {
        page.addView(UiKit.card(context, cardBg, 15).apply {
            UiKit.outlinedBackground(this, cardBg, UiKit.cardBorder(context), 18)
            addView(
                UiKit.text(context, "Protect Earth! Spell the word:", 14, mutedText, gravity = Gravity.CENTER)
            )
            addView(
                UiKit.text(context, viewModel.meteorCurrentWord.vietnamese, 21, UiKit.WHITE, true, Gravity.CENTER)
            )
            val targetDisplay = viewModel.meteorTarget.map { letter ->
                if (letter in viewModel.meteorRevealedCharacters) letter.uppercaseChar() else '_'
            }.joinToString("   ")
            addView(UiKit.text(context, targetDisplay, 25, gold, true, Gravity.CENTER))
            addView(
                UiKit.text(
                    context,
                    "Crack charge ${viewModel.meteorCrackLevel}/3 · ${viewModel.meteorTarget.length} letters",
                    12,
                    mutedText,
                    gravity = Gravity.CENTER
                )
            )
        })

        page.addView(
            UiKit.text(
                context,
                "Tap a letter to fire! Repeated letters light up together.",
                12,
                mutedText,
                gravity = Gravity.CENTER
            )
        )

        val hintAvailable = viewModel.meteorHintCharges > 0
        page.addView(
            UiKit.button(
                context,
                "💡 Hint · ${viewModel.meteorHintCharges} left",
                if (hintAvailable) UiKit.color(context, R.color.status_warning_bg)
                else UiKit.color(context, R.color.locked_surface),
                if (hintAvailable) UiKit.color(context, R.color.status_warning_text)
                else UiKit.color(context, R.color.locked_text)
            ) {
                if (viewModel.useMeteorHint()) navigate("meteor")
            }.apply {
                isEnabled = hintAvailable && !viewModel.meteorRoundResolved
                alpha = if (isEnabled) 1f else 0.6f
            }
        )

        listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM").forEach { letters ->
            page.addView(UiKit.row(context, 3).apply {
                letters.forEach { letter ->
                    val char = letter.lowercaseChar()
                    val revealed = char in viewModel.meteorRevealedCharacters
                    val hinted = char in viewModel.meteorHintedCharacters
                    val enabled = !viewModel.meteorRoundResolved && !revealed
                    val keyBackground = when {
                        revealed -> UiKit.color(context, R.color.status_success_bg)
                        hinted -> UiKit.color(context, R.color.status_warning_bg)
                        else -> keyBg
                    }
                    val keyText = when {
                        revealed -> UiKit.color(context, R.color.status_success_text)
                        hinted -> UiKit.color(context, R.color.status_warning_text)
                        else -> UiKit.WHITE
                    }
                    val key = UiKit.button(context, letter.toString(), keyBackground, keyText) {
                        viewModel.submitMeteorLetter(letter)
                        navigate("meteor")
                    }.apply {
                        isEnabled = enabled
                        alpha = if (enabled) 1f else 0.48f
                        setPadding(UiKit.dp(context, 2), UiKit.dp(context, 9), UiKit.dp(context, 2), UiKit.dp(context, 9))
                        UiKit.applyRippleSurface(this, keyBackground, 0x22FFFFFF, 10)
                    }
                    addView(key, LinearLayout.LayoutParams(0, UiKit.dp(context, 45), 1f))
                }
            })
        }

        if (viewModel.feedback.isNotBlank()) {
            val feedbackBg = if (viewModel.meteorRoundWon) {
                UiKit.color(context, R.color.status_success_bg)
            } else {
                UiKit.color(context, R.color.status_error_bg)
            }
            val feedbackText = if (viewModel.meteorRoundWon) {
                UiKit.color(context, R.color.status_success_text)
            } else {
                UiKit.color(context, R.color.status_error_text)
            }
            page.addView(UiKit.card(context, feedbackBg, 12).apply {
                addView(UiKit.text(context, viewModel.feedback, 13, feedbackText, true, Gravity.CENTER))
            })
        }

        if (viewModel.meteorRoundResolved) {
            page.addView(
                UiKit.button(
                    context,
                    if (viewModel.meteorRoundWon) "Next wave 🚀" else "Next wave ➜",
                    UiKit.GREEN,
                    UiKit.WHITE
                ) {
                    viewModel.continueMeteorStage()
                    navigate("meteor")
                }
            )
        }
    }

    val rootScroll = UiKit.scrollContent(context, page).apply {
        setBackgroundColor(spaceBg)
    }

    when {
        viewModel.isMeteorGameOver -> {
            val exhausted = viewModel.meteorVocabularyExhausted
            val wavesCleared = (viewModel.meteorStage - if (exhausted) 0 else 1).coerceAtLeast(0)
            CompletionPopup.attach(
                rootScroll,
                context,
                CompletionPopupConfig(
                    key = "meteor:gameover:${viewModel.meteorStage}:${viewModel.meteorRunScore}",
                    badgeIcon = if (exhausted) "🏆" else "💥",
                    title = if (exhausted) "Hoàn thành xuất sắc!" else "Kết thúc ván chơi!",
                    subtitle = if (exhausted) {
                        "Bạn đã chinh phục toàn bộ từ vựng!"
                    } else {
                        "Thiên thạch đã chạm Trái Đất ở Wave ${viewModel.meteorStage}"
                    },
                    accentStartColor = UiKit.color(context, R.color.zone_purple),
                    accentEndColor = UiKit.color(context, R.color.zone_purple_end),
                    rewards = listOf(
                        RewardStat(
                            "⭐",
                            "Tổng điểm",
                            "${viewModel.meteorRunScore} Điểm",
                            CompletionPopup.TILE_GOLD_BG,
                            CompletionPopup.TILE_GOLD_TEXT
                        ),
                        RewardStat(
                            "⚡",
                            "Kinh nghiệm",
                            "+20 XP",
                            CompletionPopup.TILE_PURPLE_BG,
                            CompletionPopup.TILE_PURPLE_TEXT
                        ),
                        RewardStat(
                            "🚀",
                            "Wave đã qua",
                            "$wavesCleared Wave",
                            CompletionPopup.TILE_BLUE_BG,
                            CompletionPopup.TILE_BLUE_TEXT
                        )
                    ),
                    primaryAction = CompletionPopupAction(
                        label = "Chơi lại 🔁",
                        startColor = UiKit.color(context, R.color.zone_purple),
                        endColor = UiKit.color(context, R.color.zone_purple_end),
                        textColor = UiKit.WHITE
                    ) {
                        viewModel.resetMeteorGame()
                        navigate("meteor")
                    },
                    secondaryAction = CompletionPopupAction(
                        label = "Quay về",
                        startColor = UiKit.color(context, R.color.zone_blue),
                        endColor = UiKit.color(context, R.color.zone_blue_end),
                        isSecondary = true
                    ) {
                        viewModel.saveMeteorProgressOnExit()
                        navigate("arcade")
                    }
                )
            )
        }

        viewModel.meteorRoundResolved && viewModel.meteorRoundWon -> {
            CompletionPopup.attach(
                rootScroll,
                context,
                CompletionPopupConfig(
                    key = "meteor:wave:${viewModel.meteorStage}:won:${viewModel.meteorRunScore}",
                    badgeIcon = "🚀",
                    title = "Chúc mừng qua màn!",
                    subtitle = "Phá hủy thiên thạch Wave ${viewModel.meteorStage} · Độ khó ${viewModel.meteorDifficulty}",
                    accentStartColor = UiKit.color(context, R.color.zone_green),
                    accentEndColor = UiKit.color(context, R.color.zone_green_end),
                    rewards = listOf(
                        RewardStat(
                            "🪙",
                            "Xu thưởng",
                            "+${viewModel.meteorLastWaveCoins} Xu",
                            CompletionPopup.TILE_GOLD_BG,
                            CompletionPopup.TILE_GOLD_TEXT
                        ),
                        RewardStat(
                            "⭐",
                            "Điểm Wave",
                            "+${viewModel.meteorLastWavePoints} Điểm",
                            CompletionPopup.TILE_BLUE_BG,
                            CompletionPopup.TILE_BLUE_TEXT
                        ),
                        RewardStat(
                            "🏆",
                            "Tổng điểm",
                            "${viewModel.meteorRunScore} Điểm",
                            CompletionPopup.TILE_GREEN_BG,
                            CompletionPopup.TILE_GREEN_TEXT
                        )
                    ),
                    note = viewModel.meteorRewardMessage.takeIf { it.isNotBlank() },
                    primaryAction = CompletionPopupAction(
                        label = "Chơi tiếp (Wave ${viewModel.meteorStage + 1}) 🚀",
                        startColor = UiKit.color(context, R.color.zone_green),
                        endColor = UiKit.color(context, R.color.zone_green_end),
                        textColor = UiKit.WHITE
                    ) {
                        viewModel.continueMeteorStage()
                        navigate("meteor")
                    },
                    secondaryAction = CompletionPopupAction(
                        label = "Quay về",
                        startColor = UiKit.color(context, R.color.zone_blue),
                        endColor = UiKit.color(context, R.color.zone_blue_end),
                        isSecondary = true
                    ) {
                        viewModel.saveMeteorProgressOnExit()
                        navigate("arcade")
                    }
                )
            )
        }

        viewModel.meteorRoundResolved -> {
            CompletionPopup.attach(
                rootScroll,
                context,
                CompletionPopupConfig(
                    key = "meteor:wave:${viewModel.meteorStage}:shield",
                    badgeIcon = "🛡",
                    title = "Lá chắn đã cứu bạn!",
                    subtitle = "Wave ${viewModel.meteorStage} · Còn ${viewModel.meteorShieldCharges} lá chắn",
                    accentStartColor = UiKit.color(context, R.color.zone_blue),
                    accentEndColor = UiKit.color(context, R.color.zone_blue_end),
                    rewards = listOf(
                        RewardStat(
                            "⭐",
                            "Tổng điểm",
                            "${viewModel.meteorRunScore} Điểm",
                            CompletionPopup.TILE_GOLD_BG,
                            CompletionPopup.TILE_GOLD_TEXT
                        ),
                        RewardStat(
                            "❤️",
                            "Mạng còn lại",
                            "${viewModel.hearts}/3",
                            CompletionPopup.TILE_GREEN_BG,
                            CompletionPopup.TILE_GREEN_TEXT
                        )
                    ),
                    note = viewModel.feedback.takeIf { it.isNotBlank() },
                    primaryAction = CompletionPopupAction(
                        label = "Chơi tiếp ➜",
                        startColor = UiKit.color(context, R.color.zone_green),
                        endColor = UiKit.color(context, R.color.zone_green_end),
                        textColor = UiKit.WHITE
                    ) {
                        viewModel.continueMeteorStage()
                        navigate("meteor")
                    },
                    secondaryAction = CompletionPopupAction(
                        label = "Quay về",
                        startColor = UiKit.color(context, R.color.zone_blue),
                        endColor = UiKit.color(context, R.color.zone_blue_end),
                        isSecondary = true
                    ) {
                        viewModel.saveMeteorProgressOnExit()
                        navigate("arcade")
                    }
                )
            )
        }
    }

    return rootScroll
}
