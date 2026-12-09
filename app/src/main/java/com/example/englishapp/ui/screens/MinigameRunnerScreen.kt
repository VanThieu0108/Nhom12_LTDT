package com.example.englishapp.ui.screens

import android.content.Context
import android.animation.ObjectAnimator
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

private fun RunnerBackView(context: Context, collision: Boolean): View =
    object : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            setMeasuredDimension(
                UiKit.dp(context, 72),
                UiKit.dp(context, 78)
            )
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val density = context.resources.displayMetrics.density
            paint.style = Paint.Style.FILL

            paint.color = if (collision) 0xFFE87979.toInt() else 0xFFFFC875.toInt()
            canvas.drawRoundRect(
                RectF(24 * density, 30 * density, 48 * density, 58 * density),
                8 * density,
                8 * density,
                paint
            )

            paint.color = 0xFFF0B57A.toInt()
            canvas.drawCircle(36 * density, 18 * density, 10 * density, paint)
            paint.color = 0xFF5C3825.toInt()
            canvas.drawArc(
                RectF(26 * density, 7 * density, 46 * density, 27 * density),
                180f,
                180f,
                true,
                paint
            )

            paint.color = 0xFF44A6F4.toInt()
            canvas.drawRoundRect(
                RectF(18 * density, 35 * density, 54 * density, 57 * density),
                7 * density,
                7 * density,
                paint
            )
            paint.color = 0xFF26405C.toInt()
            canvas.drawRoundRect(
                RectF(21 * density, 29 * density, 51 * density, 50 * density),
                5 * density,
                5 * density,
                paint
            )

            paint.strokeWidth = 5 * density
            paint.style = Paint.Style.STROKE
            paint.color = 0xFF26405C.toInt()
            canvas.drawLine(29 * density, 56 * density, 24 * density, 72 * density, paint)
            canvas.drawLine(43 * density, 56 * density, 48 * density, 72 * density, paint)
            paint.strokeWidth = 4 * density
            canvas.drawLine(21 * density, 39 * density, 12 * density, 53 * density, paint)
            canvas.drawLine(51 * density, 39 * density, 60 * density, 53 * density, paint)
        }
    }.apply {
        layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 72), UiKit.dp(context, 78))
    }

private fun runnerCountdownView(context: Context, viewModel: MainViewModel): TextView =
    UiKit.text(context, "", 12, UiKit.BLUE, true, Gravity.CENTER).apply {
        UiKit.background(this, 0xFFDFF3FF.toInt(), 30)
        setPadding(UiKit.dp(context, 11), UiKit.dp(context, 7), UiKit.dp(context, 11), UiKit.dp(context, 7))
        val handler = Handler(Looper.getMainLooper())
        val update = object : Runnable {
            override fun run() {
                text = if (viewModel.runnerRoundResolved) {
                    "⏱️ Done"
                } else {
                    "⏱️ ${viewModel.runnerSecondsRemaining}s"
                }
                setTextColor(
                    if (viewModel.runnerSecondsRemaining <= 3 && !viewModel.runnerRoundResolved)
                        0xFFD84343.toInt() else UiKit.BLUE
                )
                handler.postDelayed(this, 200)
            }
        }
        addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(view: View) {
                handler.removeCallbacks(update)
                update.run()
            }

            override fun onViewDetachedFromWindow(view: View) {
                handler.removeCallbacks(update)
            }
        })
    }

fun MinigameRunnerScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val page = UiKit.column(context, 12).apply {
        setPadding(UiKit.dp(context, 14), UiKit.dp(context, 12), UiKit.dp(context, 14), UiKit.dp(context, 18))
    }
    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(UiKit.button(context, "Quit", UiKit.WHITE, UiKit.MUTED) { navigate("arcade") })
        addView(UiKit.text(context, "🏁 Vocabulary Run", 19, UiKit.INK, true, Gravity.CENTER), LinearLayout.LayoutParams(0, -2, 1f))
        addView(UiKit.text(context, "${viewModel.runnerDistance} m", 14, UiKit.INK, true))
    })
    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(UiKit.pill(context, "${"❤️".repeat(viewModel.hearts)}", 0xFFFFE8B1.toInt()), LinearLayout.LayoutParams(-2, -2))
        addView(runnerCountdownView(context, viewModel), LinearLayout.LayoutParams(-2, -2))
        addView(UiKit.pill(
            context,
            "🔥 ${viewModel.runnerStreak}  ·  Lv ${viewModel.runnerDifficulty}" +
                if (viewModel.runnerScoreMultiplierAnswers > 0) "  ·  x2 ×${viewModel.runnerScoreMultiplierAnswers}" else "",
            if (viewModel.runnerStreak >= 3) 0xFFFFE0A3.toInt() else 0xFFE3EDF6.toInt()
        ), LinearLayout.LayoutParams(0, -2, 1f))
    })
    page.addView(UiKit.card(context, 0xFFF7FBFF.toInt(), 8).apply {
        val progress = (viewModel.runnerDistance % 100) / 100f
        val nextReward = 5 + viewModel.runnerNextMilestone / 100
        addView(UiKit.text(
            context,
            "♾️ Endless run · ${viewModel.runnerDistance} m  →  ${viewModel.runnerNextMilestone} m milestone",
            12,
            UiKit.INK,
            true,
            Gravity.CENTER
        ))
        addView(LinearLayout(context).apply {
            UiKit.background(this, 0xFFE1EAF1.toInt(), 10)
            addView(View(context).apply {
                UiKit.background(this, UiKit.GREEN, 10)
                scaleX = progress.coerceAtLeast(0.06f)
                pivotX = 0f
            }, LinearLayout.LayoutParams(0, UiKit.dp(context, 8), progress.coerceAtLeast(0.06f)))
            addView(View(context), LinearLayout.LayoutParams(0, UiKit.dp(context, 8), (1f - progress).coerceAtLeast(0.01f)))
        }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 8)))
        addView(UiKit.text(
            context,
            "🏅 Reach ${viewModel.runnerNextMilestone} m for +$nextReward coins",
            11,
            UiKit.MUTED,
            gravity = Gravity.CENTER
        ))
    })
    page.addView(UiKit.card(context, UiKit.WHITE, 16).apply {
        addView(UiKit.text(
            context,
            "${viewModel.runnerBiomeEmoji}  ${viewModel.runnerBiomeName}  ${viewModel.runnerBiomeEmoji}",
            13,
            UiKit.PURPLE,
            true,
            Gravity.CENTER
        ))
        addView(UiKit.text(context, "Which English word means…?", 15, UiKit.MUTED, true, Gravity.CENTER))
        addView(UiKit.text(
            context,
            viewModel.runnerCurrentWord.vietnamese.uppercase(),
            25,
            UiKit.INK,
            true,
            Gravity.CENTER
        ))
        addView(UiKit.text(
            context,
            "Combo x${viewModel.runnerStreak}  ·  Difficulty ${viewModel.runnerDifficulty}  ·  Answer for rewards!",
            11,
            if (viewModel.runnerStreak >= 3) 0xFFC17A00.toInt() else UiKit.MUTED,
            gravity = Gravity.CENTER
        ))
    })
    val laneLabels = viewModel.runnerOptions.map(String::uppercase)
    page.addView(UiKit.row(context, 6).apply {
        laneLabels.forEachIndexed { lane, label ->
            val selected = lane == viewModel.runnerLane && viewModel.runnerRoundResolved
            addView(UiKit.card(context, if (selected) {
                if (viewModel.runnerLastAnswerCorrect == true) 0xFFD8F6E5.toInt() else 0xFFFFDCD6.toInt()
            } else 0xFFE7F4FE.toInt(), 8).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, if (selected) {
                    if (viewModel.runnerLastAnswerCorrect == true) "✅" else "❌"
                } else "🚧", 26, gravity = Gravity.CENTER))
                addView(UiKit.text(context, label, 11, UiKit.INK, true, Gravity.CENTER))
            }, LinearLayout.LayoutParams(0, UiKit.dp(context, 90), 1f))
        }
    })
    page.addView(UiKit.text(context, if (viewModel.runnerRoundResolved) {
        if (viewModel.isRunnerGameOver) {
            if (viewModel.hearts == 0) "Run over — you ran out of hearts." else "Finish line reached! Great run!"
        } else "Round paused — check your answer, then continue."
    } else "Choose the lane with the correct English word.", 12, UiKit.MUTED, gravity = Gravity.CENTER))
    page.addView(UiKit.card(context, viewModel.runnerBiomeColor, 10).apply {
        post {
            scaleX = 0.94f
            scaleY = 0.94f
            animate().scaleX(1f).scaleY(1f).setDuration(260).start()
        }
        UiKit.gradient(
            this,
            when (viewModel.runnerBiomeIndex) {
                0 -> intArrayOf(0xFFBFE4AA.toInt(), 0xFF88CFA0.toInt())
                1 -> intArrayOf(0xFFFFE6A6.toInt(), 0xFF8ED7E8.toInt())
                2 -> intArrayOf(0xFF49427F.toInt(), 0xFF8978C9.toInt())
                else -> intArrayOf(0xFFFFC1DC.toInt(), 0xFFFFE4A8.toInt())
            },
            22
        )
        val scenery = when (viewModel.runnerBiomeIndex) {
            0 -> "🌲     🦋     🌳     🍄     🌲"
            1 -> "☀️     🐚     🌊     🏝️     ☀️"
            2 -> "🌙     ✨     🪐     ⭐     ☄️"
            else -> "🍬     🍭     🍡     🍬     🍭"
        }
        addView(UiKit.text(context, scenery, 23, gravity = Gravity.CENTER))
        addView(UiKit.text(
            context,
            when (viewModel.runnerBiomeIndex) {
                0 -> "🌿  FOREST DASH  🌿"
                1 -> "🌊  BEACH SPRINT  🌊"
                2 -> "🚀  COSMIC RUN  🚀"
                else -> "🍭  CANDY CANYON  🍭"
            },
            12,
            UiKit.INK,
            true,
            Gravity.CENTER
        ))
        addView(UiKit.row(context, 5).apply {
            for (lane in 0..2) {
                val isPlayerLane = lane == viewModel.runnerLane
                val collision = viewModel.runnerRoundResolved &&
                    viewModel.runnerLastAnswerCorrect == false && isPlayerLane
                addView(UiKit.column(context, 0).apply {
                    gravity = Gravity.CENTER
                    setPadding(UiKit.dp(context, 3), UiKit.dp(context, 7), UiKit.dp(context, 3), UiKit.dp(context, 7))
                    val trailColor = if (viewModel.runnerBiomeIndex == 2) 0xFF655A9B.toInt() else 0xFF8FBE91.toInt()
                    UiKit.background(this, if (collision) 0xFFFFD1CA.toInt() else if (isPlayerLane) 0xFFEAF7E7.toInt() else trailColor, 14)
                    val obstacles = when (viewModel.runnerBiomeIndex) {
                        0 -> listOf("🪵", "🪨", "🍄", "🌿")
                        1 -> listOf("🐚", "🪸", "🪣", "🦀")
                        2 -> listOf("🪐", "☄️", "👾", "⭐")
                        else -> listOf("🍬", "🍭", "🍩", "🧁")
                    }
                    val obstacle = obstacles[(viewModel.activeRunnerIndex + lane + viewModel.runnerDistance / 25) % obstacles.size]
                    addView(UiKit.text(context, if (collision) "💥" else obstacle, 25, gravity = Gravity.CENTER))
                    addView(UiKit.text(context, if (collision) "💫" else "┊", 25, UiKit.WHITE, true, Gravity.CENTER))
                    if (isPlayerLane) {
                        val runnerView = RunnerBackView(context, collision)
                        addView(runnerView)
                        runnerView.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                            override fun onViewAttachedToWindow(view: View) = Unit

                            override fun onViewDetachedFromWindow(view: View) {
                                (runnerView.tag as? ObjectAnimator)?.cancel()
                                runnerView.tag = null
                            }
                        })
                        runnerView.post {
                            (runnerView.tag as? ObjectAnimator)?.cancel()
                            val movement = if (collision) {
                                ObjectAnimator.ofFloat(runnerView, "translationX", 0f, -12f, 12f, 0f)
                            } else {
                                ObjectAnimator.ofFloat(runnerView, "translationY", 0f, -8f, 0f)
                            }
                            movement.duration = if (collision) 380 else 650
                            if (!collision) movement.repeatCount = ObjectAnimator.INFINITE
                            runnerView.tag = movement
                            movement.start()
                        }
                    } else {
                        addView(UiKit.text(context, "  ", 38, gravity = Gravity.CENTER))
                    }
                    addView(UiKit.text(context, when (lane) {
                        0 -> "LEFT"
                        1 -> "MIDDLE"
                        else -> "RIGHT"
                    }, 10, UiKit.INK, true, Gravity.CENTER))
                }, LinearLayout.LayoutParams(0, UiKit.dp(context, 150), 1f))
            }
        })
    })
    page.addView(UiKit.text(context, "Choose a lane", 14, UiKit.MUTED, gravity = Gravity.CENTER))
    page.addView(UiKit.row(context, 12).apply {
        val enabled = !viewModel.runnerRoundResolved && !viewModel.isRunnerGameOver
        val leftButton = UiKit.card(context, UiKit.BLUE, 16).apply {
            gravity = Gravity.CENTER
            isClickable = enabled
            isFocusable = enabled
            alpha = if (enabled) 1f else 0.45f
            setPadding(UiKit.dp(context, 8), UiKit.dp(context, 10), UiKit.dp(context, 8), UiKit.dp(context, 10))
            addView(UiKit.text(context, "⬅", 25, UiKit.WHITE, true, Gravity.CENTER))
            addView(UiKit.text(context, "LEFT", 12, UiKit.WHITE, true, Gravity.CENTER))
            setOnClickListener {
                if (enabled) {
                    animate().scaleX(0.92f).scaleY(0.92f).setDuration(90).withEndAction {
                        animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    }
                    viewModel.moveRunner(0)
                    navigate("runner")
                }
            }
        }
        val middleButton = UiKit.card(context, UiKit.GREEN, 16).apply {
            gravity = Gravity.CENTER
            isClickable = enabled
            isFocusable = enabled
            alpha = if (enabled) 1f else 0.45f
            setPadding(UiKit.dp(context, 8), UiKit.dp(context, 10), UiKit.dp(context, 8), UiKit.dp(context, 10))
            addView(UiKit.text(context, "⬆", 25, UiKit.WHITE, true, Gravity.CENTER))
            addView(UiKit.text(context, "MIDDLE", 12, UiKit.WHITE, true, Gravity.CENTER))
            setOnClickListener {
                if (enabled) {
                    animate().scaleX(0.92f).scaleY(0.92f).setDuration(90).withEndAction {
                        animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    }
                    viewModel.moveRunner(1)
                    navigate("runner")
                }
            }
        }
        val rightButton = UiKit.card(context, UiKit.ORANGE, 16).apply {
            gravity = Gravity.CENTER
            isClickable = enabled
            isFocusable = enabled
            alpha = if (enabled) 1f else 0.45f
            setPadding(UiKit.dp(context, 8), UiKit.dp(context, 10), UiKit.dp(context, 8), UiKit.dp(context, 10))
            addView(UiKit.text(context, "➡", 25, UiKit.WHITE, true, Gravity.CENTER))
            addView(UiKit.text(context, "RIGHT", 12, UiKit.WHITE, true, Gravity.CENTER))
            setOnClickListener {
                if (enabled) {
                    animate().scaleX(0.92f).scaleY(0.92f).setDuration(90).withEndAction {
                        animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    }
                    viewModel.moveRunner(2)
                    navigate("runner")
                }
            }
        }
        addView(leftButton, LinearLayout.LayoutParams(0, UiKit.dp(context, 60), 1f))
        addView(middleButton, LinearLayout.LayoutParams(0, UiKit.dp(context, 60), 1f))
        addView(rightButton, LinearLayout.LayoutParams(0, UiKit.dp(context, 60), 1f))
    })
    if (viewModel.feedback.isNotBlank()) {
        page.addView(UiKit.card(context, if (viewModel.runnerLastAnswerCorrect == false) 0xFFFFF0ED.toInt() else 0xFFEAF9F0.toInt(), 12).apply {
            addView(UiKit.text(context, viewModel.feedback, 14, if (viewModel.runnerLastAnswerCorrect == false) UiKit.ORANGE else UiKit.GREEN, true, Gravity.CENTER))
        })
    }
    if (viewModel.runnerRewardMessage.isNotBlank()) {
        page.addView(UiKit.pill(context, viewModel.runnerRewardMessage, 0xFFFFF1C9.toInt(), 0xFF8A5A00.toInt()))
    }
    if (viewModel.runnerRoundResolved) {
        page.addView(UiKit.button(
            context,
            if (viewModel.isRunnerGameOver) "🔁 Play again" else "Continue ➜",
            if (viewModel.isRunnerGameOver) UiKit.PURPLE else UiKit.GREEN,
            UiKit.WHITE
        ) {
            if (viewModel.isRunnerGameOver) {
                viewModel.resetRunnerGame()
            } else {
                viewModel.continueRunner()
            }
            navigate("runner")
        })
    }
    return UiKit.scrollContent(context, page)
}
