package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import com.example.englishapp.R
import com.example.englishapp.ui.CompletionPopup
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel
import java.util.Locale

fun ListeningGameScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }
    var speechEngine: TextToSpeech? = null
    var speechReady = false
    speechEngine = TextToSpeech(context) { status ->
        speechReady = status == TextToSpeech.SUCCESS
        if (speechReady) speechEngine?.language = Locale.US
    }
    page.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(view: View) = Unit
        override fun onViewDetachedFromWindow(view: View) {
            speechEngine?.stop()
            speechEngine?.shutdown()
            speechEngine = null
        }
    })

    page.addView(
        UiKit.topBar(
            context,
            "Listening · Level ${viewModel.selectedListeningLevel}/${MainViewModel.LISTENING_LEVEL_COUNT}",
            "‹ Map",
            { navigate("map:Listening") },
            UiKit.pill(
                context,
                "❤️".repeat(viewModel.hearts.coerceAtLeast(0)).ifEmpty { "💔" },
                UiKit.color(context, R.color.status_error_bg),
                UiKit.color(context, R.color.status_error_text)
            )
        )
    )

    when {
        viewModel.isVocabularyLoading -> {
            page.addView(UiKit.card(context, padding = 24).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, "🔊", 40, gravity = Gravity.CENTER))
                addView(UiKit.text(context, "Loading listening lesson...", 16, UiKit.textSecondary(context), true, Gravity.CENTER))
            }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 200)))
        }

        !viewModel.isListeningLessonReady -> {
            page.addView(UiKit.card(context, padding = 22).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, "🔌", 38, gravity = Gravity.CENTER))
                addView(UiKit.text(context, viewModel.vocabularyMessage, 14, UiKit.textSecondary(context), true, Gravity.CENTER))
                addView(UiKit.gradientButton(
                    context,
                    "Retry",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.startListeningLesson()
                    navigate("listening")
                })
                addView(UiKit.button(
                    context,
                    "Back to level map",
                    UiKit.color(context, R.color.zone_purple_soft),
                    UiKit.color(context, R.color.zone_purple_text)
                ) {
                    navigate("map:Listening")
                })
            }, LinearLayout.LayoutParams(-1, -2))
        }

        viewModel.isListeningLessonComplete -> {
            val passed = viewModel.wasListeningAttemptPassed
            page.addView(UiKit.card(
                context,
                if (passed) UiKit.color(context, R.color.status_success_bg) else UiKit.color(context, R.color.status_warning_bg),
                24
            ).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, if (passed) "🌟" else "💪", 44, gravity = Gravity.CENTER))
                addView(UiKit.text(
                    context,
                    if (passed) "Listening level complete!" else "Almost there!",
                    21,
                    if (passed) UiKit.color(context, R.color.status_success_text) else UiKit.color(context, R.color.status_warning_text),
                    true,
                    Gravity.CENTER
                ))
                addView(UiKit.text(
                    context,
                    "${viewModel.listeningCorrectCount}/${MainViewModel.LISTENING_QUESTIONS_PER_LEVEL} correct · 8 needed to pass",
                    14,
                    UiKit.textSecondary(context),
                    gravity = Gravity.CENTER
                ))
            })
            if (passed && viewModel.unlockedListeningLevel > viewModel.selectedListeningLevel) {
                page.addView(UiKit.gradientButton(
                    context,
                    "Next level ${viewModel.unlockedListeningLevel}  →",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.selectListeningLevel(viewModel.unlockedListeningLevel)
                    navigate("map:Listening")
                })
            } else if (passed && viewModel.selectedListeningLevel == MainViewModel.LISTENING_LEVEL_COUNT) {
                page.addView(UiKit.pill(
                    context,
                    "🎉 You completed all 50 Listening levels!",
                    UiKit.color(context, R.color.status_success_bg),
                    UiKit.color(context, R.color.status_success_text)
                ))
            } else {
                page.addView(UiKit.gradientButton(
                    context,
                    "Try this level again",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.startListeningLesson()
                    navigate("listening")
                })
            }
            page.addView(UiKit.button(
                context,
                "Back to Listening map",
                UiKit.color(context, R.color.zone_purple_soft),
                UiKit.color(context, R.color.zone_purple_text)
            ) {
                navigate("map:Listening")
            })
        }

        else -> {
            page.addView(UiKit.card(context, padding = 14).apply {
                addView(UiKit.row(context, 8).apply {
                    gravity = Gravity.CENTER_VERTICAL
                    addView(
                        UiKit.text(
                            context,
                            "Question ${viewModel.activeWordIndex + 1} / ${viewModel.words.size}",
                            14,
                            UiKit.textPrimary(context),
                            true
                        ),
                        LinearLayout.LayoutParams(0, -2, 1f)
                    )
                    addView(
                        UiKit.pill(
                            context,
                            "${viewModel.listeningCorrectCount}/${viewModel.listeningQuestionCount} correct",
                            UiKit.color(context, R.color.zone_blue_soft),
                            UiKit.color(context, R.color.zone_blue_text)
                        )
                    )
                })
                val progress = (viewModel.activeWordIndex + 1).toFloat() / MainViewModel.LISTENING_QUESTIONS_PER_LEVEL
                addView(UiKit.progressBar(context, progress, UiKit.color(context, R.color.zone_blue)))
            })

            page.addView(UiKit.text(context, "Listen & Choose", 24, UiKit.textPrimary(context), true, Gravity.CENTER))
            page.addView(UiKit.text(
                context,
                "Tap the speaker, then choose the word or phrase you heard.",
                14,
                UiKit.textSecondary(context),
                gravity = Gravity.CENTER
            ))
            page.addView(
                UiKit.gradientButton(
                    context,
                    "🔊   Play Audio",
                    UiKit.color(context, R.color.zone_blue),
                    UiKit.color(context, R.color.zone_blue_end),
                    Color.WHITE,
                    22
                ) {
                    val engine = speechEngine
                    if (speechReady && engine != null) {
                        val rate = 0.8f + (viewModel.selectedListeningLevel - 1) *
                            (0.45f / (MainViewModel.LISTENING_LEVEL_COUNT - 1))
                        engine.setSpeechRate(rate)
                        engine.speak(viewModel.currentWord.english, TextToSpeech.QUEUE_FLUSH, null, "listening-word")
                    } else {
                        Toast.makeText(context, "Audio is still loading. Tap again in a moment.", Toast.LENGTH_SHORT).show()
                    }
                }.apply {
                    textSize = 20f
                    layoutParams = LinearLayout.LayoutParams(-1, UiKit.dp(context, 92))
                }
            )

            page.addView(UiKit.text(context, "Which word or phrase did you hear?", 14, UiKit.textSecondary(context), true, Gravity.CENTER))

            val choices = (viewModel.currentWord.distractors.take(viewModel.listeningOptionDistractorCount) +
                viewModel.currentWord.english)
                .distinct()
                .shuffled(java.util.Random(
                    viewModel.selectedListeningLevel * 100L + viewModel.activeWordIndex
                ))

            choices.forEach { answer ->
                val selected = viewModel.selectedAnswer == answer
                val isCorrectChoice = answer == viewModel.currentWord.english
                val bg = when {
                    selected && isCorrectChoice -> UiKit.color(context, R.color.status_success_bg)
                    selected -> UiKit.color(context, R.color.status_error_bg)
                    else -> UiKit.surfaceCard(context)
                }
                val fg = when {
                    selected && isCorrectChoice -> UiKit.color(context, R.color.status_success_text)
                    selected -> UiKit.color(context, R.color.status_error_text)
                    else -> UiKit.textPrimary(context)
                }
                val border = when {
                    selected && isCorrectChoice -> UiKit.color(context, R.color.zone_green)
                    selected -> UiKit.color(context, R.color.status_error_border)
                    else -> UiKit.cardBorder(context)
                }
                page.addView(UiKit.button(context, answer, bg, fg) {
                    viewModel.selectListeningAnswer(answer)
                    navigate("listening")
                }.apply {
                    isEnabled = viewModel.selectedAnswer == null
                    UiKit.applyRippleSurface(this, bg, border, 18, if (selected) 2 else 1)
                })
            }

            if (viewModel.selectedAnswer != null) {
                val isCorrect = viewModel.selectedAnswer == viewModel.currentWord.english
                page.addView(
                    UiKit.pill(
                        context,
                        if (isCorrect) "✅ Correct! +10 points" else "Almost! Keep listening and try the next one.",
                        if (isCorrect) UiKit.color(context, R.color.status_success_bg) else UiKit.color(context, R.color.status_warning_bg),
                        if (isCorrect) UiKit.color(context, R.color.status_success_text) else UiKit.color(context, R.color.status_warning_text)
                    )
                )
                page.addView(UiKit.gradientButton(
                    context,
                    "Continue  →",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.continueListeningLesson()
                    navigate("listening")
                })
            }

            page.addView(UiKit.text(context, "⭐ ${viewModel.score} points · ${viewModel.vocabularyMessage}", 12, UiKit.textMuted(context), true, Gravity.CENTER))
        }
    }
    val rootScroll = UiKit.scrollContent(context, page)
    if (viewModel.isListeningLessonReady && viewModel.isListeningLessonComplete) {
        val level = viewModel.selectedListeningLevel
        val reward = viewModel.lastCompletedProgressResult
            ?.takeIf { it.zone == "listening" && it.level == level }
        CompletionPopup.attachLessonCompletion(
            hostView = rootScroll,
            context = context,
            zoneKey = "listening",
            zoneTitle = "Listening",
            level = level,
            maxLevel = MainViewModel.LISTENING_LEVEL_COUNT,
            unlockedLevel = viewModel.unlockedListeningLevel,
            correctCount = viewModel.listeningCorrectCount,
            totalQuestions = MainViewModel.LISTENING_QUESTIONS_PER_LEVEL,
            requiredCorrect = MainViewModel.LISTENING_REQUIRED_CORRECT,
            passed = viewModel.wasListeningAttemptPassed,
            pointsPerCorrect = 10,
            reward = reward,
            accentStartColor = UiKit.color(context, R.color.zone_blue),
            accentEndColor = UiKit.color(context, R.color.zone_blue_end),
            onContinueNext = {
                viewModel.selectListeningLevel(viewModel.unlockedListeningLevel)
                navigate("map:Listening")
            },
            onRetry = {
                viewModel.startListeningLesson()
                navigate("listening")
            },
            onBackToMap = { navigate("map:Listening") }
        )
    }
    return rootScroll
}
