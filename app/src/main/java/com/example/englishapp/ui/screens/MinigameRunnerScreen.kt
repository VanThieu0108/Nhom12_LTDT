package com.example.englishapp.ui.screens

import android.app.Activity
import android.content.Context
<<<<<<< HEAD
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
=======
import android.animation.ObjectAnimator
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
>>>>>>> TrongMinh
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
<<<<<<< HEAD
import com.example.englishapp.R
=======
>>>>>>> TrongMinh
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel
import com.example.englishapp.viewmodel.RunnerQuestion
import com.example.englishapp.viewmodel.RunnerQuestionGenerator
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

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
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 8).apply {
        setBackgroundColor(UiKit.bgCanvas(context))
        setPadding(padH, UiKit.dimen(context, R.dimen.space_sm), padH, UiKit.dimen(context, R.dimen.space_md))
    }
<<<<<<< HEAD

    val runnerLives = 3
    val runnerScore = 0
    val questionGenerator = RunnerQuestionGenerator(viewModel.words)

    if (!questionGenerator.hasEnoughVocabulary) {
        page.addView(UiKit.topBar(context, "🐦 Vocabulary Run", "‹ Quit", { navigate("arcade") }))
        page.addView(UiKit.card(context, padding = 22).apply {
            gravity = Gravity.CENTER
            addView(UiKit.text(context, "📚", 40, gravity = Gravity.CENTER))
            addView(
                UiKit.text(
                    context,
                    "Cần ít nhất 3 từ vựng để chơi Vocabulary Run",
                    18,
                    UiKit.textPrimary(context),
                    true,
                    Gravity.CENTER
                )
            )
            addView(
                UiKit.text(
                    context,
                    "Hãy bấm Sync từ vựng ở trang chủ hoặc kiểm tra kết nối máy chủ rồi thử lại.",
                    13,
                    UiKit.textSecondary(context),
                    false,
                    Gravity.CENTER
                )
            )
            addView(
                UiKit.gradientButton(
                    context,
                    "Back to Arcade",
                    UiKit.color(context, R.color.zone_blue),
                    UiKit.color(context, R.color.zone_blue_end),
                    Color.WHITE
                ) { navigate("arcade") }
            )
        })
        return page
    }

    lateinit var trackView: RunnerTrackView
    lateinit var pauseBtn: TextView
    lateinit var meaningText: TextView
    lateinit var gateProgressFill: View
    val wordChipViews = ArrayList<TextView>(3)
    var activeLaneIndex = 1
    var currentQuestion: RunnerQuestion? = questionGenerator.nextQuestion()

    val gateBorderColorRes = intArrayOf(
        R.color.runner_gate_border_left,
        R.color.runner_gate_border_mid,
        R.color.runner_gate_border_right
    )
    val gateSoftColorRes = intArrayOf(
        R.color.zone_blue_soft,
        R.color.zone_purple_soft,
        R.color.zone_green_soft
    )
    val gateTextColorRes = intArrayOf(
        R.color.zone_blue_text,
        R.color.zone_purple_text,
        R.color.zone_green_text
    )

    fun refreshWordChipsHighlight() {
        for (lane in 0 until 3) {
            val chip = wordChipViews.getOrNull(lane) ?: continue
            val isSelected = lane == activeLaneIndex
            val bg = if (isSelected) UiKit.color(context, gateSoftColorRes[lane]) else UiKit.surfaceInput(context)
            val border = if (isSelected) UiKit.color(context, gateBorderColorRes[lane]) else UiKit.cardBorder(context)
            val fg = if (isSelected) UiKit.color(context, gateTextColorRes[lane]) else UiKit.textSecondary(context)
            UiKit.outlinedBackground(chip, bg, border, 12, if (isSelected) 2 else 1)
            chip.setTextColor(fg)
        }
    }

    fun applyQuestionToHud(question: RunnerQuestion?) {
        if (question == null) return
        meaningText.text = question.targetWord.vietnamese.uppercase()
        for (lane in 0 until 3) {
            wordChipViews.getOrNull(lane)?.text = question.laneWords.getOrElse(lane) { "" }.uppercase()
        }
        trackView.setGateWords(question.laneWords)
        refreshWordChipsHighlight()
    }

    // Compact corner top bar: Quit on left; Score, Lives, Pause tucked neatly on right
    pauseBtn = UiKit.button(
        context,
        "⏸",
        UiKit.color(context, R.color.zone_purple_soft),
        UiKit.color(context, R.color.zone_purple_text)
    ) {
        val paused = trackView.togglePause()
        pauseBtn.text = if (paused) "▶" else "⏸"
    }.apply {
        textSize = 14f
        setPadding(UiKit.dp(context, 10), UiKit.dp(context, 6), UiKit.dp(context, 10), UiKit.dp(context, 6))
    }

    page.addView(UiKit.row(context, 6).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.button(context, "‹ Quit", UiKit.surfaceCard(context), UiKit.textPrimary(context)) {
                navigate("arcade")
            }.apply {
                textSize = 12f
                setPadding(UiKit.dp(context, 10), UiKit.dp(context, 6), UiKit.dp(context, 10), UiKit.dp(context, 6))
            }
        )
        addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        addView(
            UiKit.pill(
                context,
                "⭐ $runnerScore",
                UiKit.color(context, R.color.brand_gold_soft),
                UiKit.color(context, R.color.status_warning_text)
            ).apply {
                textSize = 11f
                setPadding(UiKit.dp(context, 9), UiKit.dp(context, 5), UiKit.dp(context, 9), UiKit.dp(context, 5))
            }
        )
        addView(
            UiKit.pill(
                context,
                "❤️".repeat(runnerLives),
                UiKit.color(context, R.color.status_error_bg),
                UiKit.color(context, R.color.status_error_text)
            ).apply {
                textSize = 11f
                setPadding(UiKit.dp(context, 9), UiKit.dp(context, 5), UiKit.dp(context, 9), UiKit.dp(context, 5))
            }
        )
        addView(pauseBtn)
    })

    // Top HUD rounded card: target Vietnamese meaning + thin progress bar + 3 lane word summary chips
    page.addView(UiKit.card(context, padding = 12).apply {
        addView(
            UiKit.text(
                context,
                "Bay vào từ mang nghĩa:",
                12,
                UiKit.textSecondary(context),
                true,
                Gravity.CENTER
            )
        )
        meaningText = UiKit.text(
            context,
            currentQuestion?.targetWord?.vietnamese?.uppercase().orEmpty(),
            21,
            UiKit.textPrimary(context),
            true,
            Gravity.CENTER
        )
        addView(meaningText)

        // Thin gate-approach progress bar (uses scaleX with pivotX=0 for zero relayout cost per frame)
        val progressTrack = FrameLayoutCompatTrack(context)
        gateProgressFill = progressTrack.fillView
        addView(progressTrack.trackView)

        // 3 compact chips summarizing the 3 lane words
        addView(UiKit.row(context, 6).apply {
            for (lane in 0 until 3) {
                val chip = UiKit.text(
                    context,
                    currentQuestion?.laneWords?.getOrElse(lane) { "" }?.uppercase().orEmpty(),
                    12,
                    UiKit.textSecondary(context),
                    true,
                    Gravity.CENTER
                ).apply {
                    setSingleLine(true)
                    setPadding(UiKit.dp(context, 6), UiKit.dp(context, 6), UiKit.dp(context, 6), UiKit.dp(context, 6))
                }
                wordChipViews.add(chip)
                addView(chip, LinearLayout.LayoutParams(0, -2, 1f))
            }
        })
    })

    trackView = RunnerTrackView(
        context = context,
        onLaneChanged = { lane ->
            activeLaneIndex = lane
            refreshWordChipsHighlight()
        },
        onApproachProgress = { progress ->
            gateProgressFill.scaleX = progress.coerceIn(0.02f, 1f)
        },
        onGateReachedBird = {
            currentQuestion = questionGenerator.nextQuestion()
            applyQuestionToHud(currentQuestion)
        }
    ).apply {
        minimumHeight = UiKit.dp(context, 250)
    }
    applyQuestionToHud(currentQuestion)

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
                UiKit.color(context, R.color.zone_purple),
                UiKit.color(context, R.color.zone_purple_end),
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
                UiKit.color(context, R.color.zone_green),
                UiKit.color(context, R.color.zone_green_end),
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
=======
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
>>>>>>> TrongMinh
}

private class FrameLayoutCompatTrack(context: Context) {
    val fillView: View = View(context).apply {
        UiKit.background(this, UiKit.color(context, R.color.brand_gold_end), 999)
        pivotX = 0f
        scaleX = 0.02f
    }

    val trackView: android.widget.FrameLayout = android.widget.FrameLayout(context).apply {
        UiKit.background(this, UiKit.surfaceElevated(context), 999)
        val heightPx = UiKit.dp(context, 5)
        layoutParams = LinearLayout.LayoutParams(-1, heightPx)
        addView(fillView, android.widget.FrameLayout.LayoutParams(-1, heightPx))
    }
}

private class RunnerTrackView(
    context: Context,
    private val onLaneChanged: (Int) -> Unit,
    private val onApproachProgress: (Float) -> Unit,
    private val onGateReachedBird: () -> Unit
) : View(context) {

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
    private val gateBorderColors = intArrayOf(
        UiKit.color(context, R.color.runner_gate_border_left),
        UiKit.color(context, R.color.runner_gate_border_mid),
        UiKit.color(context, R.color.runner_gate_border_right)
    )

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
    private val gateShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_gate_shadow)
    }
    private val gatePillarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_gate_pillar)
    }
    private val gateBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_gate_bg)
    }
    private val gateBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }
    private val gateTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = UiKit.color(context, R.color.runner_gate_text)
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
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
    private val pillarRectF = RectF()
    private val gateShadowRectF = RectF()
    private val wingRectF = RectF()
    private val shadowRectF = RectF()
    private val beakPath = Path()
    private val gateWords = Array(3) { "" }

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
    private var zBird = 1.4f

    // Game motion state
    private var targetLane = 1
    private var currentLanePos = 1f
    private var flightTime = 0f
    private var dashScrollZ = 0f
    private var gateZ = zFar
    private var speedZ = 2.6f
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

    fun setGateWords(words: List<String>) {
        for (i in 0 until 3) {
            gateWords[i] = words.getOrElse(i) { "" }.uppercase()
        }
    }

    fun setTargetLane(lane: Int) {
        if (isPaused) return
        val clamped = lane.coerceIn(0, 2)
        if (clamped != targetLane) {
            targetLane = clamped
            onLaneChanged(clamped)
        }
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

        // Lane dashes and gates advance in depth z using the same speedZ
        dashScrollZ = (dashScrollZ + speedZ * dt) % dashSpacingZ
        gateZ -= speedZ * dt

        val span = (zFar - zBird).coerceAtLeast(0.1f)
        val approachProgress = ((zFar - gateZ) / span).coerceIn(0f, 1f)
        onApproachProgress(approachProgress)

        if (gateZ <= zBird) {
            gateZ = zFar
            onGateReachedBird()
        }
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

        // Bird geometry, depth zBird, & gradient shader cached once
        baseBirdY = hf * 0.80f
        val birdT = ((baseBirdY - horizonY) / (hf - horizonY)).coerceIn(0f, 1f)
        val birdScale = minScale + (1f - minScale) * birdT
        zBird = zNear / birdScale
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

        val topLeft = centerX - horizonRoadW / 2f
        val topRight = centerX + horizonRoadW / 2f
        val botLeft = centerX - bottomRoadW / 2f
        val botRight = centerX + bottomRoadW / 2f
        canvas.drawLine(topLeft, horizonY, botLeft, h, roadEdgePaint)
        canvas.drawLine(topRight, horizonY, botRight, h, roadEdgePaint)

        canvas.drawPath(leftGuardrailPath, guardrailPaint)
        canvas.drawPath(rightGuardrailPath, guardrailPaint)
        canvas.drawPath(leftGuardrailTopPath, guardrailHighlightPaint)
        canvas.drawPath(rightGuardrailTopPath, guardrailHighlightPaint)

        // 3. Perspective dashed lane dividers
        var zRaw = zFar + dashSpacingZ - dashScrollZ
        while (zRaw > zNear) {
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

                val x1Start = centerX - roadWStart / 6f
                val x1End = centerX - roadWEnd / 6f
                canvas.drawLine(x1Start, yStart, x1End, yEnd, dashPaint)

                val x2Start = centerX + roadWStart / 6f
                val x2End = centerX + roadWEnd / 6f
                canvas.drawLine(x2Start, yStart, x2End, yEnd, dashPaint)
            }
            zRaw -= dashSpacingZ
        }

        // 4. Perspective 3 word gates (drawn before bird since gateZ >= zBird)
        drawPerspectiveGates(canvas, h)

        // 5. Blue bird near bottom
        drawBlueBird(canvas)

        // 6. Pause overlay
        if (isPaused) {
            canvas.drawRect(0f, 0f, w, h, pauseOverlayPaint)
            canvas.drawText("PAUSED", w / 2f, h * 0.48f, pauseTextPaint)
            canvas.drawText("Tap ▶ to keep flying", w / 2f, h * 0.54f, pauseSubTextPaint)
        }

        canvas.restore()
    }

    private fun drawPerspectiveGates(canvas: Canvas, h: Float) {
        val zClamped = gateZ.coerceIn(zBird, zFar)
        val tGate = perspectiveT(zClamped)
        val gateScale = zNear / zClamped
        val birdScale = zNear / zBird
        val relScale = (gateScale / birdScale).coerceIn(0.14f, 1.0f)

        val groundY = horizonY + (h - horizonY) * tGate
        val roadWAtZ = horizonRoadW + (bottomRoadW - horizonRoadW) * tGate
        val laneW = roadWAtZ / 3f

        val boardW = laneW * 0.86f
        val boardH = 54f * density * relScale
        val pillarH = 26f * density * relScale
        val pillarW = (5.5f * density * relScale).coerceAtLeast(1.5f * density)
        val boardBottom = groundY - pillarH
        val boardTop = boardBottom - boardH
        val boardCenterY = (boardTop + boardBottom) * 0.5f
        val corner = 12f * density * relScale

        gateBorderPaint.strokeWidth = (3f * density * relScale).coerceAtLeast(1.2f * density)

        val showText = boardW >= 42f * density && tGate >= 0.08f
        val baseTextSize = (16f * density * relScale).coerceAtLeast(8f * density)

        for (lane in 0 until 3) {
            val laneCenterX = centerX + (lane - 1f) * laneW
            val left = laneCenterX - boardW * 0.5f
            val right = laneCenterX + boardW * 0.5f

            // Ground shadow oval right below the gate
            gateShadowRectF.set(
                left + boardW * 0.08f,
                groundY - 4f * density * relScale,
                right - boardW * 0.08f,
                groundY + 5f * density * relScale
            )
            canvas.drawOval(gateShadowRectF, gateShadowPaint)

            // Gate pillars connecting sign board to road
            val leftPillarX = left + boardW * 0.14f
            val rightPillarX = right - boardW * 0.14f - pillarW
            pillarRectF.set(leftPillarX, boardBottom - 2f * density * relScale, leftPillarX + pillarW, groundY)
            canvas.drawRoundRect(pillarRectF, pillarW * 0.4f, pillarW * 0.4f, gatePillarPaint)
            pillarRectF.set(rightPillarX, boardBottom - 2f * density * relScale, rightPillarX + pillarW, groundY)
            canvas.drawRoundRect(pillarRectF, pillarW * 0.4f, pillarW * 0.4f, gatePillarPaint)

            // Rounded sign board + distinct border color per lane
            rectF.set(left, boardTop, right, boardBottom)
            canvas.drawRoundRect(rectF, corner, corner, gateBgPaint)
            gateBorderPaint.color = gateBorderColors[lane]
            canvas.drawRoundRect(rectF, corner, corner, gateBorderPaint)

            // Word text rendered only once gate is large enough to stay crisp
            if (showText) {
                val label = gateWords[lane]
                gateTextPaint.textSize = baseTextSize
                val maxTextW = boardW * 0.84f
                val measured = gateTextPaint.measureText(label)
                if (measured > maxTextW && measured > 0f) {
                    gateTextPaint.textSize = baseTextSize * (maxTextW / measured)
                }
                val textY = boardCenterY - (gateTextPaint.descent() + gateTextPaint.ascent()) * 0.5f
                canvas.drawText(label, laneCenterX, textY, gateTextPaint)
            }
        }
    }

    private fun drawBlueBird(canvas: Canvas) {
        val birdX = centerX + (currentLanePos - 1f) * (birdRoadW / 3f)
        val bobAmp = 5.5f * density
        val bobOffset = sin(flightTime * 7.5f) * bobAmp
        val birdY = baseBirdY + bobOffset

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

        canvas.drawCircle(0f, 0f, birdRadius, birdBodyPaint)

        rectF.set(-birdRadius * 0.62f, -birdRadius * 0.05f, birdRadius * 0.62f, birdRadius * 0.82f)
        canvas.drawOval(rectF, birdBellyPaint)

        rectF.set(-birdRadius * 0.56f, -birdRadius * 0.68f, -birdRadius * 0.14f, -birdRadius * 0.34f)
        canvas.drawOval(rectF, birdShinePaint)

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

        val eyeY = -birdRadius * 0.30f
        val eyeOffsetX = birdRadius * 0.28f
        val eyeR = birdRadius * 0.16f
        canvas.drawCircle(-eyeOffsetX * 0.35f, eyeY, eyeR, birdEyePaint)
        canvas.drawCircle(eyeOffsetX * 1.15f, eyeY, eyeR, birdEyePaint)
        canvas.drawCircle(-eyeOffsetX * 0.35f + eyeR * 0.28f, eyeY - eyeR * 0.30f, eyeR * 0.35f, birdEyeHighlightPaint)
        canvas.drawCircle(eyeOffsetX * 1.15f + eyeR * 0.28f, eyeY - eyeR * 0.30f, eyeR * 0.35f, birdEyeHighlightPaint)

        beakPath.reset()
        beakPath.moveTo(birdRadius * 0.12f, -birdRadius * 0.12f)
        beakPath.lineTo(birdRadius * 0.72f, birdRadius * 0.06f)
        beakPath.lineTo(birdRadius * 0.12f, birdRadius * 0.26f)
        beakPath.close()
        canvas.drawPath(beakPath, birdBeakPaint)

        canvas.restore()
    }
}