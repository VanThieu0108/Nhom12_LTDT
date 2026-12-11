package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.CompletionPopup
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun WritingGameScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 13).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    if (!viewModel.isWritingLessonReady) {
        page.addView(UiKit.topBar(context, "Writing Quest", "‹", { navigate("map:Writing") }))
        page.addView(UiKit.card(context, padding = 22).apply {
            gravity = Gravity.CENTER
            addView(UiKit.text(context, "✏️", 38, gravity = Gravity.CENTER))
            addView(UiKit.text(context, viewModel.vocabularyMessage, 15, UiKit.textSecondary(context), true, Gravity.CENTER))
            addView(UiKit.gradientButton(
                context,
                "Retry Level ${viewModel.selectedWritingLevel}",
                UiKit.color(context, R.color.zone_purple),
                UiKit.color(context, R.color.zone_purple_end),
                Color.WHITE
            ) {
                viewModel.startWritingLesson()
                navigate("writing")
            }.apply { isEnabled = !viewModel.isVocabularyLoading })
        })
        return UiKit.scrollContent(context, page)
    }

    if (viewModel.isWritingLessonComplete) {
        val passed = viewModel.wasWritingAttemptPassed
        page.addView(UiKit.topBar(context, "Writing Quest", "‹", { navigate("map:Writing") }))
        page.addView(UiKit.card(
            context,
            if (passed) UiKit.color(context, R.color.status_success_bg) else UiKit.color(context, R.color.zone_purple_soft),
            24
        ).apply {
            gravity = Gravity.CENTER
            addView(UiKit.text(context, if (passed) "🌟" else "✏️", 44, gravity = Gravity.CENTER))
            addView(UiKit.text(
                context,
                if (passed) "Level ${viewModel.writingAttemptLevel} complete!" else "Let's practice again!",
                22,
                if (passed) UiKit.color(context, R.color.status_success_text) else UiKit.color(context, R.color.zone_purple_text),
                true,
                Gravity.CENTER
            ))
            addView(UiKit.text(
                context,
                "${viewModel.writingCorrectCount}/${MainViewModel.WRITING_QUESTIONS_PER_LEVEL} correct · 8 needed to pass",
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
                navigate("map:Writing")
            } else {
                viewModel.startWritingLesson()
                navigate("writing")
            }
        })
        val rootScroll = UiKit.scrollContent(context, page)
        val level = viewModel.writingAttemptLevel
        val reward = viewModel.lastCompletedProgressResult
            ?.takeIf { it.zone == "writing" && it.level == level }
        CompletionPopup.attachLessonCompletion(
            hostView = rootScroll,
            context = context,
            zoneKey = "writing",
            zoneTitle = "Writing",
            level = level,
            maxLevel = MainViewModel.WRITING_LEVEL_COUNT,
            unlockedLevel = viewModel.unlockedWritingLevel,
            correctCount = viewModel.writingCorrectCount,
            totalQuestions = MainViewModel.WRITING_QUESTIONS_PER_LEVEL,
            requiredCorrect = MainViewModel.WRITING_REQUIRED_CORRECT,
            passed = passed,
            pointsPerCorrect = 15,
            reward = reward,
            accentStartColor = UiKit.color(context, R.color.zone_purple),
            accentEndColor = UiKit.color(context, R.color.zone_purple_end),
            onContinueNext = {
                viewModel.selectWritingLevel(viewModel.unlockedWritingLevel)
                navigate("map:Writing")
            },
            onRetry = {
                viewModel.startWritingLesson(level)
                navigate("writing")
            },
            onBackToMap = { navigate("map:Writing") }
        )
        return rootScroll
    }

    page.addView(
        UiKit.topBar(
            context,
            "Writing · Level ${viewModel.selectedWritingLevel}",
            "‹",
            { navigate("map:Writing") },
            UiKit.pill(
                context,
                "⭐ ${viewModel.score}",
                UiKit.color(context, R.color.brand_gold_soft),
                UiKit.color(context, R.color.status_warning_text)
            )
        )
    )

    page.addView(UiKit.card(context, padding = 14).apply {
        addView(UiKit.row(context, 8).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.text(
                    context,
                    "Challenge ${viewModel.activeWordIndex + 1} / ${MainViewModel.WRITING_QUESTIONS_PER_LEVEL}",
                    14,
                    UiKit.textPrimary(context),
                    true
                ),
                LinearLayout.LayoutParams(0, -2, 1f)
            )
            addView(
                UiKit.pill(
                    context,
                    "❤️".repeat(viewModel.hearts.coerceAtLeast(0)) + " · ⭐ ${viewModel.writingCorrectCount}",
                    UiKit.color(context, R.color.zone_purple_soft),
                    UiKit.color(context, R.color.zone_purple_text)
                )
            )
        })
        val progress = (viewModel.activeWordIndex + 1).toFloat() / MainViewModel.WRITING_QUESTIONS_PER_LEVEL
        addView(UiKit.progressBar(context, progress, UiKit.color(context, R.color.zone_purple)))
        addView(UiKit.text(
            context,
            when (viewModel.selectedWritingLevel) {
                in 1..10 -> "Short, familiar words"
                in 11..20 -> "Build spelling confidence with longer words"
                in 21..30 -> "Practice more challenging spelling patterns"
                in 31..40 -> "Spell longer words and phrases"
                else -> "Write a complete short sentence"
            },
            12,
            UiKit.textSecondary(context)
        ))
    })

    page.addView(UiKit.card(context, padding = 20).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        addView(
            UiKit.pill(
                context,
                if (viewModel.selectedWritingLevel >= 41) "Write this sentence in English" else "Write this word in English",
                UiKit.color(context, R.color.zone_purple_soft),
                UiKit.color(context, R.color.zone_purple_text)
            )
        )
        addView(UiKit.text(context, viewModel.currentWord.vietnamese, 22, UiKit.textPrimary(context), true, Gravity.CENTER))
    })

    page.addView(UiKit.text(context, "Your answer", 13, UiKit.textSecondary(context), true))
    val target = viewModel.currentWord.english
    var selectedIndex = 0
    val answerSlots = buildString {
        target.forEach { character ->
            if (character.isLetter()) {
                append(viewModel.selectedLetters.getOrNull(selectedIndex)?.toString() ?: "＿")
                append("  ")
                selectedIndex += 1
            } else {
                append("   ")
            }
        }
    }.trimEnd()
    page.addView(UiKit.text(
        context,
        answerSlots,
        24,
        UiKit.color(context, R.color.zone_purple_text),
        true,
        Gravity.CENTER
    ).apply {
        setPadding(UiKit.dp(context, 12), UiKit.dp(context, 18), UiKit.dp(context, 12), UiKit.dp(context, 18))
        UiKit.outlinedBackground(
            this,
            UiKit.surfaceCard(context),
            UiKit.color(context, R.color.zone_purple),
            18,
            1
        )
    })

    val tileColumns = if (viewModel.currentWord.scrambledLetters.size > 9) 5 else 3
    val tileBg = UiKit.color(context, R.color.zone_purple_soft)
    val tileFg = UiKit.color(context, R.color.zone_purple_text)
    viewModel.currentWord.scrambledLetters.indices.chunked(tileColumns).forEach { tileIndices ->
        page.addView(UiKit.row(context, 8).apply {
            tileIndices.forEach { tileIndex ->
                val letter = viewModel.currentWord.scrambledLetters[tileIndex]
                addView(UiKit.button(context, letter.toString().uppercase(), tileBg, tileFg) {
                    viewModel.selectLetterAt(tileIndex)
                    navigate("writing")
                }.apply {
                    isEnabled = tileIndex !in viewModel.selectedLetterIndices &&
                        !viewModel.isWritingQuestionAnswered &&
                        viewModel.selectedLetters.length < target.count(Char::isLetter)
                    alpha = if (isEnabled) 1f else 0.42f
                }, LinearLayout.LayoutParams(0, UiKit.dp(context, 50), 1f))
            }
        })
    }

    page.addView(UiKit.row(context, 10).apply {
        addView(UiKit.button(context, "⌫ Undo", UiKit.surfaceCard(context), UiKit.textPrimary(context)) {
            viewModel.removeLastLetter()
            navigate("writing")
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 48), 1f))
        addView(UiKit.button(
            context,
            "Clear",
            UiKit.color(context, R.color.zone_purple_soft),
            UiKit.color(context, R.color.zone_purple_text)
        ) {
            viewModel.clearSpelling()
            navigate("writing")
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 48), 1f))
    })

    if (viewModel.feedback.isNotBlank()) {
        page.addView(
            UiKit.pill(
                context,
                viewModel.feedback,
                if (viewModel.spellingCorrect) UiKit.color(context, R.color.status_success_bg) else UiKit.color(context, R.color.zone_purple_soft),
                if (viewModel.spellingCorrect) UiKit.color(context, R.color.status_success_text) else UiKit.color(context, R.color.zone_purple_text)
            )
        )
    }

    if (viewModel.isWritingQuestionAnswered) {
        page.addView(UiKit.gradientButton(
            context,
            "Continue  →",
            UiKit.color(context, R.color.brand_gold),
            UiKit.color(context, R.color.brand_gold_end),
            UiKit.color(context, R.color.on_brand_gold)
        ) {
            viewModel.continueWritingLesson()
            navigate("writing")
        })
    } else {
        page.addView(UiKit.gradientButton(
            context,
            "Check Answer  ✓",
            UiKit.color(context, R.color.zone_purple),
            UiKit.color(context, R.color.zone_purple_end),
            Color.WHITE
        ) {
            viewModel.checkSpelling()
            navigate("writing")
        }.apply {
            isEnabled = viewModel.selectedLetters.length == target.count(Char::isLetter)
            alpha = if (isEnabled) 1f else 0.55f
        })
    }
    return UiKit.scrollContent(context, page)
}
