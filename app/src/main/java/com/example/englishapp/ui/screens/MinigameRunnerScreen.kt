package com.example.englishapp.ui.screens

import android.content.Context
<<<<<<< HEAD
import android.graphics.Color
=======
import android.animation.ObjectAnimator
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
>>>>>>> TrongMinh
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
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

fun MinigameRunnerScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 12).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(
        UiKit.topBar(
            context,
            "🏁 Vocabulary Run",
            "‹ Quit",
            { navigate("arcade") },
            UiKit.pill(
                context,
                "${viewModel.runnerDistance} m",
                UiKit.color(context, R.color.zone_green_soft),
                UiKit.color(context, R.color.zone_green_text)
            )
        )
    )

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.pill(
                context,
                "🏆 Best: ${maxOf(1_500, viewModel.runnerBestDistance)} m",
                UiKit.color(context, R.color.brand_gold_soft),
                UiKit.color(context, R.color.status_warning_text)
            ),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        addView(
            UiKit.pill(
                context,
                "❤️".repeat(viewModel.hearts.coerceAtLeast(0)).ifEmpty { "💔" },
                UiKit.color(context, R.color.status_error_bg),
                UiKit.color(context, R.color.status_error_text)
            )
        )
    })
<<<<<<< HEAD

    page.addView(UiKit.card(context, padding = 18).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        addView(UiKit.text(context, "Find the English word for", 13, UiKit.textSecondary(context), true, Gravity.CENTER))
        addView(UiKit.text(
            context,
            "🍎  ${viewModel.currentWord.vietnamese.uppercase()}",
            26,
            UiKit.textPrimary(context),
            true,
            Gravity.CENTER
        ))
    })

    val runnerOptions = viewModel.words.asSequence()
        .filter { it.english != viewModel.currentWord.english }
        .map { it.english.uppercase() }
        .distinct()
        .take(2)
        .toList()
        .let { (it + viewModel.currentWord.english.uppercase()).shuffled(kotlin.random.Random(viewModel.activeWordIndex)) }
    val laneLabels = listOf(
        runnerOptions.getOrElse(0) { viewModel.currentWord.english.uppercase() },
        viewModel.currentWord.english.uppercase(),
        runnerOptions.getOrElse(1) { viewModel.currentWord.english.uppercase() }
    )

    page.addView(UiKit.row(context, 8).apply {
        laneLabels.forEachIndexed { lane, label ->
            val activeLane = lane == viewModel.runnerLane
            val bg = if (activeLane) UiKit.color(context, R.color.brand_gold_soft) else UiKit.surfaceCard(context)
            val border = if (activeLane) UiKit.color(context, R.color.brand_gold) else UiKit.cardBorder(context)
            addView(UiKit.card(context, bg, 10).apply {
                gravity = Gravity.CENTER
                UiKit.outlinedBackground(this, bg, border, 18, if (activeLane) 2 else 1)
                addView(UiKit.text(context, "🚧", 24, gravity = Gravity.CENTER))
                addView(UiKit.text(context, label, 12, UiKit.textPrimary(context), true, Gravity.CENTER))
            }, LinearLayout.LayoutParams(0, UiKit.dp(context, 92), 1f))
        }
    })

    page.addView(UiKit.column(context, 4).apply {
        gravity = Gravity.CENTER
        setPadding(0, UiKit.dp(context, 12), 0, UiKit.dp(context, 12))
        UiKit.gradient(
            this,
            intArrayOf(UiKit.color(context, R.color.zone_green_soft), UiKit.color(context, R.color.status_success_bg)),
            24
        )
        addView(UiKit.text(context, "🌲      🌿       🌳       🌿      🌲", 22, UiKit.color(context, R.color.zone_green), gravity = Gravity.CENTER))
        addView(UiKit.text(context, "━━━━━━ 🛣️ ━━━━━━", 22, UiKit.textPrimary(context), true, Gravity.CENTER))
        addView(UiKit.text(context, "           🏃🏻‍♂️", 40))
        addView(UiKit.text(context, "🌳      🍃       🌲       🍃      🌳", 22, UiKit.color(context, R.color.zone_green), gravity = Gravity.CENTER))
    })

    page.addView(UiKit.text(context, "Choose a lane", 13, UiKit.textSecondary(context), true, Gravity.CENTER))
    page.addView(UiKit.row(context, 10).apply {
        addView(UiKit.gradientButton(
            context,
            "⬅ Left",
            UiKit.color(context, R.color.zone_blue),
            UiKit.color(context, R.color.zone_blue_end),
            Color.WHITE
        ) {
            viewModel.moveRunner(0)
            navigate("runner")
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 56), 1f))
        addView(UiKit.gradientButton(
            context,
            "⬆ Middle",
            UiKit.color(context, R.color.zone_green),
            UiKit.color(context, R.color.zone_green_end),
            Color.WHITE
        ) {
            viewModel.moveRunner(1)
            if (viewModel.runnerDistance >= 150) viewModel.completeGame("Vocabulary Run")
            navigate("runner")
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 56), 1f))
        addView(UiKit.gradientButton(
            context,
            "Right ➡",
            UiKit.color(context, R.color.zone_orange),
            UiKit.color(context, R.color.zone_orange_end),
            Color.WHITE
        ) {
            viewModel.moveRunner(2)
            navigate("runner")
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 56), 1f))
    })

    if (viewModel.feedback.isNotBlank()) {
        page.addView(
            UiKit.pill(
                context,
                viewModel.feedback,
                UiKit.color(context, R.color.status_success_bg),
                UiKit.color(context, R.color.status_success_text)
            )
        )
    }
    page.addView(UiKit.text(context, viewModel.vocabularyMessage, 11, UiKit.textMuted(context), gravity = Gravity.CENTER))
=======
    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(UiKit.pill(context, "${"❤️".repeat(viewModel.hearts)}", 0xFFFFE8B1.toInt()), LinearLayout.LayoutParams(-2, -2))
        addView(UiKit.pill(
            context,
            if (viewModel.runnerRoundResolved) "⏱️ Kết thúc lượt" else "⏱️ ${viewModel.runnerSecondsRemaining}s",
            if (viewModel.runnerSecondsRemaining <= 3 && !viewModel.runnerRoundResolved)
                0xFFFFC7C2.toInt() else 0xFFDFF3FF.toInt()
        ), LinearLayout.LayoutParams(-2, -2))
        addView(UiKit.card(context, 0xFFF7FBFF.toInt(), 8).apply {
            val progress = (viewModel.runnerDistance * 100 / 300).coerceIn(0, 100)
            val milestones = listOf(
                Triple(100, "⭐", "+5"),
                Triple(200, "💎", "+10"),
                Triple(300, "🏆", "+20")
            )
            addView(UiKit.text(context, "Hành trình $progress%", 11, UiKit.INK, true, Gravity.CENTER))
            addView(UiKit.row(context, 4).apply {
                gravity = Gravity.CENTER
                milestones.forEach { (distance, icon, reward) ->
                    val reached = distance <= viewModel.runnerDistance
                    addView(UiKit.pill(
                        context,
                        "$icon ${distance}m · $reward 🪙",
                        if (reached) 0xFFFFD65A.toInt() else 0xFFE3EDF6.toInt()
                    ), LinearLayout.LayoutParams(0, -2, 1f))
                }
            })
        }, LinearLayout.LayoutParams(0, -2, 1f))
    })
    page.addView(UiKit.text(context, "Find the English word for", 15, UiKit.MUTED, gravity = Gravity.CENTER))
    page.addView(UiKit.text(
        context,
        " ${viewModel.runnerCurrentWord.vietnamese.uppercase()}",
        27,
        UiKit.INK,
        true,
        Gravity.CENTER
    ))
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
    page.addView(UiKit.card(context, 0xFFB8DCB0.toInt(), 10).apply {
        post {
            scaleX = 0.94f
            scaleY = 0.94f
            animate().scaleX(1f).scaleY(1f).setDuration(260).start()
        }
        addView(UiKit.text(context, "🏁  RUNNER TRACK  🏁", 13, 0xFF438B50.toInt(), true, Gravity.CENTER))
        addView(UiKit.row(context, 5).apply {
            for (lane in 0..2) {
                val isPlayerLane = lane == viewModel.runnerLane
                val collision = viewModel.runnerRoundResolved &&
                    viewModel.runnerLastAnswerCorrect == false && isPlayerLane
                addView(UiKit.column(context, 0).apply {
                    gravity = Gravity.CENTER
                    setPadding(UiKit.dp(context, 3), UiKit.dp(context, 7), UiKit.dp(context, 3), UiKit.dp(context, 7))
                    UiKit.background(this, if (isPlayerLane) 0xFFEAF7E7.toInt() else 0xFF8FBE91.toInt(), 14)
                    addView(UiKit.text(context, if (collision) "💥" else "🚧", 25, gravity = Gravity.CENTER))
                    addView(UiKit.text(context, if (collision) "🧱" else "│", 25, UiKit.WHITE, true, Gravity.CENTER))
                    if (isPlayerLane) {
                        val runnerView = RunnerBackView(context, collision)
                        addView(runnerView)
                        runnerView.post {
                            val movement = if (collision) {
                                ObjectAnimator.ofFloat(runnerView, "translationX", 0f, -12f, 12f, 0f)
                            } else {
                                ObjectAnimator.ofFloat(runnerView, "translationY", 0f, -8f, 0f)
                            }
                            movement.duration = if (collision) 380 else 650
                            if (!collision) movement.repeatCount = ObjectAnimator.INFINITE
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
>>>>>>> TrongMinh
    return UiKit.scrollContent(context, page)
}
