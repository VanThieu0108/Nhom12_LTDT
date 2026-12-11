package com.example.englishapp.ui.screens

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.CompletionPopup
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel
import kotlin.random.Random

fun ReadingGameScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    if (!viewModel.isReadingLessonReady) {
        page.addView(UiKit.topBar(context, "Reading Quest", "‹", { navigate("map:Reading") }))
        page.addView(UiKit.card(context, padding = 22).apply {
            gravity = Gravity.CENTER
            addView(UiKit.text(context, "📖", 38, gravity = Gravity.CENTER))
            addView(UiKit.text(context, viewModel.vocabularyMessage, 15, UiKit.textSecondary(context), true, Gravity.CENTER))
            addView(UiKit.gradientButton(
                context,
                "Retry Level ${viewModel.selectedReadingLevel}",
                UiKit.color(context, R.color.zone_orange),
                UiKit.color(context, R.color.zone_orange_end),
                UiKit.color(context, R.color.white)
            ) {
                viewModel.startReadingLesson()
                navigate("reading")
            }.apply { isEnabled = !viewModel.isVocabularyLoading })
        })
        return UiKit.scrollContent(context, page)
    }

    if (viewModel.isReadingLessonComplete) {
        val passed = viewModel.wasReadingAttemptPassed
        page.addView(UiKit.topBar(context, "Reading Quest", "‹", { navigate("map:Reading") }))
        page.addView(UiKit.card(
            context,
            if (passed) UiKit.color(context, R.color.status_success_bg) else UiKit.color(context, R.color.status_warning_bg),
            24
        ).apply {
            gravity = Gravity.CENTER
            addView(UiKit.text(context, if (passed) "🌟" else "💪", 44, gravity = Gravity.CENTER))
            addView(UiKit.text(
                context,
                if (passed) "Level ${viewModel.selectedReadingLevel} complete!" else "Let's try again!",
                22,
                if (passed) UiKit.color(context, R.color.status_success_text) else UiKit.color(context, R.color.zone_orange_text),
                true,
                Gravity.CENTER
            ))
            addView(UiKit.text(
                context,
                "${viewModel.readingCorrectCount}/${MainViewModel.READING_QUESTIONS_PER_LEVEL} correct · 8 needed to pass",
                15,
                UiKit.textSecondary(context),
                gravity = Gravity.CENTER
            ))
        })
        page.addView(UiKit.gradientButton(
            context,
            if (passed) "Continue to level map" else "Retry level",
            UiKit.color(context, R.color.brand_gold),
            UiKit.color(context, R.color.brand_gold_end),
            UiKit.color(context, R.color.on_brand_gold)
        ) {
            if (passed) {
                navigate("map:Reading")
            } else {
                viewModel.startReadingLesson()
                navigate("reading")
            }
        })
        val rootScroll = UiKit.scrollContent(context, page)
        val level = viewModel.selectedReadingLevel
        val reward = viewModel.lastCompletedProgressResult
            ?.takeIf { it.zone == "reading" && it.level == level }
        CompletionPopup.attachLessonCompletion(
            hostView = rootScroll,
            context = context,
            zoneKey = "reading",
            zoneTitle = "Reading",
            level = level,
            maxLevel = MainViewModel.READING_LEVEL_COUNT,
            unlockedLevel = viewModel.unlockedReadingLevel,
            correctCount = viewModel.readingCorrectCount,
            totalQuestions = MainViewModel.READING_QUESTIONS_PER_LEVEL,
            requiredCorrect = MainViewModel.READING_REQUIRED_CORRECT,
            passed = passed,
            pointsPerCorrect = 10,
            reward = reward,
            accentStartColor = UiKit.color(context, R.color.zone_orange),
            accentEndColor = UiKit.color(context, R.color.zone_orange_end),
            onContinueNext = {
                viewModel.selectReadingLevel(viewModel.unlockedReadingLevel)
                navigate("map:Reading")
            },
            onRetry = {
                viewModel.startReadingLesson()
                navigate("reading")
            },
            onBackToMap = { navigate("map:Reading") }
        )
        return rootScroll
    }

    page.addView(
        UiKit.topBar(
            context,
            "Reading · Level ${viewModel.selectedReadingLevel}",
            "‹",
            { navigate("map:Reading") },
            UiKit.pill(
                context,
                "❤️".repeat(viewModel.hearts.coerceAtLeast(0)).ifEmpty { "💔" },
                UiKit.color(context, R.color.status_error_bg),
                UiKit.color(context, R.color.status_error_text)
            )
        )
    )

    page.addView(UiKit.card(context, padding = 14).apply {
        addView(UiKit.row(context, 8).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.text(
                    context,
                    "Question ${viewModel.activeWordIndex + 1} / ${MainViewModel.READING_QUESTIONS_PER_LEVEL}",
                    14,
                    UiKit.textPrimary(context),
                    true
                ),
                LinearLayout.LayoutParams(0, -2, 1f)
            )
            addView(
                UiKit.pill(
                    context,
                    "${viewModel.readingCorrectCount} correct",
                    UiKit.color(context, R.color.zone_orange_soft),
                    UiKit.color(context, R.color.zone_orange_text)
                )
            )
        })
        val progress = (viewModel.activeWordIndex + 1).toFloat() / MainViewModel.READING_QUESTIONS_PER_LEVEL
        addView(UiKit.progressBar(context, progress, UiKit.color(context, R.color.zone_orange)))
    })

    page.addView(UiKit.card(context, padding = 22).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        val passage = viewModel.currentWord.readingPassage
        addView(
            UiKit.pill(
                context,
                if (passage == null) "📖  Read this word" else "📖  Read in context",
                UiKit.color(context, R.color.zone_orange_soft),
                UiKit.color(context, R.color.zone_orange_text)
            )
        )
        if (passage != null) {
            addView(UiKit.text(context, passage, 15, UiKit.textSecondary(context), gravity = Gravity.CENTER).apply {
                setLineSpacing(UiKit.dp(context, 3).toFloat(), 1.15f)
            })
        }
        addView(UiKit.text(context, viewModel.currentWord.english.uppercase(), 30, UiKit.textPrimary(context), true, Gravity.CENTER))
        addView(UiKit.text(context, "Choose the matching Vietnamese meaning", 13, UiKit.textMuted(context), gravity = Gravity.CENTER))
    })

    val choices = (viewModel.currentWord.distractors.take(3) + viewModel.currentWord.vietnamese)
        .shuffled(Random(viewModel.activeWordIndex))
    choices.forEach { answer ->
        val selected = viewModel.selectedAnswer == answer
        val isCorrectChoice = answer == viewModel.currentWord.vietnamese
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
            viewModel.selectReadingAnswer(answer)
            navigate("reading")
        }.apply {
            isEnabled = viewModel.selectedAnswer == null && !viewModel.isReadingLessonComplete
            UiKit.applyRippleSurface(this, bg, border, 18, if (selected) 2 else 1)
        })
    }

    page.addView(UiKit.text(
        context,
        "${viewModel.readingCorrectCount} correct · 8 needed to pass",
        12,
        UiKit.textMuted(context),
        gravity = Gravity.CENTER
    ))

    if (viewModel.feedback.isNotBlank()) {
        val isCorrect = viewModel.selectedAnswer == viewModel.currentWord.vietnamese
        page.addView(
            UiKit.pill(
                context,
                viewModel.feedback,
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
            viewModel.continueReadingLesson()
            navigate("reading")
        })
    }
    return UiKit.scrollContent(context, page)
}
