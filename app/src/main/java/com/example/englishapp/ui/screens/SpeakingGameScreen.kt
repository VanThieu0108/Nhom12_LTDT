package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun SpeakingGameScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(
        UiKit.topBar(
            context,
            "Speaking · Level ${viewModel.selectedSpeakingLevel}/${MainViewModel.SPEAKING_LEVEL_COUNT}",
            "‹ Map",
            { navigate("map:Speaking") },
            UiKit.pill(
                context,
                "❤️❤️❤️",
                UiKit.color(context, R.color.status_error_bg),
                UiKit.color(context, R.color.status_error_text)
            )
        )
    )

    when {
        viewModel.isVocabularyLoading -> {
            page.addView(UiKit.card(context, padding = 24).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, "🎙️", 40, gravity = Gravity.CENTER))
                addView(UiKit.text(context, "Loading speaking prompts...", 16, UiKit.textSecondary(context), true, Gravity.CENTER))
            }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 200)))
        }

        !viewModel.isSpeakingLessonReady -> {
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
                    viewModel.startSpeakingLesson()
                    navigate("speaking")
                })
                addView(UiKit.button(
                    context,
                    "Back to Speaking map",
                    UiKit.color(context, R.color.zone_purple_soft),
                    UiKit.color(context, R.color.zone_purple_text)
                ) {
                    navigate("map:Speaking")
                })
            }, LinearLayout.LayoutParams(-1, -2))
        }

        viewModel.isSpeakingLessonComplete -> {
            val passed = viewModel.wasSpeakingAttemptPassed
            page.addView(UiKit.card(
                context,
                if (passed) UiKit.color(context, R.color.status_success_bg) else UiKit.color(context, R.color.status_warning_bg),
                24
            ).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, if (passed) "🌟" else "💪", 44, gravity = Gravity.CENTER))
                addView(UiKit.text(
                    context,
                    if (passed) "Speaking level complete!" else "Keep practicing!",
                    21,
                    if (passed) UiKit.color(context, R.color.status_success_text) else UiKit.color(context, R.color.status_warning_text),
                    true,
                    Gravity.CENTER
                ))
                addView(UiKit.text(
                    context,
                    "${viewModel.speakingCorrectCount}/${MainViewModel.SPEAKING_QUESTIONS_PER_LEVEL} prompts practiced · 8 needed to pass",
                    14,
                    UiKit.textSecondary(context),
                    gravity = Gravity.CENTER
                ))
            })
            if (passed && viewModel.unlockedSpeakingLevel > viewModel.selectedSpeakingLevel) {
                page.addView(UiKit.gradientButton(
                    context,
                    "Next level ${viewModel.unlockedSpeakingLevel}  →",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.selectSpeakingLevel(viewModel.unlockedSpeakingLevel)
                    navigate("map:Speaking")
                })
            } else if (passed && viewModel.selectedSpeakingLevel == MainViewModel.SPEAKING_LEVEL_COUNT) {
                page.addView(UiKit.pill(
                    context,
                    "🎉 You completed all 50 Speaking levels!",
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
                    viewModel.startSpeakingLesson()
                    navigate("speaking")
                })
            }
            page.addView(UiKit.button(
                context,
                "Back to Speaking map",
                UiKit.color(context, R.color.zone_purple_soft),
                UiKit.color(context, R.color.zone_purple_text)
            ) {
                navigate("map:Speaking")
            })
        }

        else -> {
            page.addView(UiKit.card(context, padding = 14).apply {
                addView(UiKit.row(context, 8).apply {
                    gravity = Gravity.CENTER_VERTICAL
                    addView(
                        UiKit.text(
                            context,
                            "Prompt ${viewModel.activeWordIndex + 1} / ${MainViewModel.SPEAKING_QUESTIONS_PER_LEVEL}",
                            14,
                            UiKit.textPrimary(context),
                            true
                        ),
                        LinearLayout.LayoutParams(0, -2, 1f)
                    )
                    addView(
                        UiKit.pill(
                            context,
                            "${viewModel.speakingCorrectCount} practiced",
                            UiKit.color(context, R.color.zone_green_soft),
                            UiKit.color(context, R.color.zone_green_text)
                        )
                    )
                })
                val progress = (viewModel.activeWordIndex + 1).toFloat() / MainViewModel.SPEAKING_QUESTIONS_PER_LEVEL
                addView(UiKit.progressBar(context, progress, UiKit.color(context, R.color.zone_green)))
                addView(UiKit.text(context, viewModel.speakingDifficultyDescription, 12, UiKit.textSecondary(context)))
            })

            page.addView(UiKit.card(context, padding = 22).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                addView(
                    UiKit.pill(
                        context,
                        "🗣️  Say this out loud",
                        UiKit.color(context, R.color.zone_green_soft),
                        UiKit.color(context, R.color.zone_green_text)
                    )
                )
                addView(UiKit.text(context, viewModel.currentWord.english, 24, UiKit.textPrimary(context), true, Gravity.CENTER))

                val pronunciation = viewModel.currentWord.phonetic
                if (!pronunciation.isNullOrBlank()) {
                    val target = viewModel.currentWord.pronunciationText
                        ?.takeIf(String::isNotBlank)
                        ?: viewModel.currentWord.english
                    addView(
                        UiKit.pill(
                            context,
                            "🔤 $target  /$pronunciation/",
                            UiKit.color(context, R.color.zone_purple_soft),
                            UiKit.color(context, R.color.zone_purple_text)
                        ).apply { textSize = 14f }
                    )
                } else {
                    addView(UiKit.text(context, "Phonetic not available for this word", 12, UiKit.textMuted(context), gravity = Gravity.CENTER))
                }
                addView(UiKit.divider(context))
                addView(UiKit.text(context, viewModel.currentWord.vietnamese, 15, UiKit.textSecondary(context), true, Gravity.CENTER))
            })

            val micBtn = if (viewModel.isSpeakingQuestionAnswered) {
                UiKit.button(
                    context,
                    "✅  Practice marked",
                    UiKit.color(context, R.color.status_success_bg),
                    UiKit.color(context, R.color.status_success_text)
                ) {
                    viewModel.markSpeakingSuccess()
                    navigate("speaking")
                }.apply {
                    textSize = 17f
                    isEnabled = false
                    layoutParams = LinearLayout.LayoutParams(-1, UiKit.dp(context, 104))
                }
            } else {
                UiKit.gradientButton(
                    context,
                    "🎙️",
                    UiKit.color(context, R.color.zone_green),
                    UiKit.color(context, R.color.zone_green_end),
                    Color.WHITE,
                    24
                ) {
                    viewModel.markSpeakingSuccess()
                    navigate("speaking")
                }.apply {
                    textSize = 40f
                    isEnabled = true
                    layoutParams = LinearLayout.LayoutParams(-1, UiKit.dp(context, 112))
                }
            }
            page.addView(micBtn)

            page.addView(UiKit.text(
                context,
                if (viewModel.isSpeakingQuestionAnswered) "Nice work! Continue when you're ready."
                else "Say the prompt aloud, then tap the microphone to mark it practiced.",
                13,
                if (viewModel.isSpeakingQuestionAnswered) UiKit.color(context, R.color.status_success_text) else UiKit.textSecondary(context),
                true,
                Gravity.CENTER
            ))

            if (viewModel.isSpeakingQuestionAnswered) {
                page.addView(UiKit.gradientButton(
                    context,
                    "Continue  →",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.continueSpeakingLesson()
                    navigate("speaking")
                })
            }

            page.addView(UiKit.text(context, viewModel.vocabularyMessage, 11, UiKit.textMuted(context), gravity = Gravity.CENTER))
        }
    }
    return UiKit.scrollContent(context, page)
}
