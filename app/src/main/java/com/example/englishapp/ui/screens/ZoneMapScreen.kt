package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun ZoneMapScreen(
    context: Context,
    viewModel: MainViewModel,
    zone: String,
    navigate: (String) -> Unit
): View {
    val route = when (zone.lowercase()) {
        "listening" -> "listening"
        "speaking" -> "speaking"
        "writing" -> "writing"
        else -> "reading"
    }
    val isListening = zone.equals("listening", ignoreCase = true)
    val isSpeaking = zone.equals("speaking", ignoreCase = true)
    val isReading = zone.equals("reading", ignoreCase = true)
    val isWriting = zone.equals("writing", ignoreCase = true)
    val hasLevelPath = isListening || isSpeaking || isReading || isWriting
    val icon = when (zone.lowercase()) {
        "speaking" -> "🎙️"
        "reading" -> "📖"
        "writing" -> "✏️"
        else -> "🔊"
    }
    val accentColor = when {
        isListening -> UiKit.color(context, R.color.zone_blue)
        isSpeaking -> UiKit.color(context, R.color.zone_green)
        isReading -> UiKit.color(context, R.color.zone_orange)
        else -> UiKit.color(context, R.color.zone_purple)
    }
    val accentEndColor = when {
        isListening -> UiKit.color(context, R.color.zone_blue_end)
        isSpeaking -> UiKit.color(context, R.color.zone_green_end)
        isReading -> UiKit.color(context, R.color.zone_orange_end)
        else -> UiKit.color(context, R.color.zone_purple_end)
    }

    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 12).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }
    page.addView(UiKit.topBar(context, "$icon  $zone Zone", "‹", { navigate("home") }))

    val subtitleText = when {
        isListening -> "50 listening adventures · Score 8/10 to unlock the next level."
        isSpeaking -> "50 speaking adventures · Practice 8/10 to unlock the next level."
        isReading -> "50 reading adventures · Score 8/10 to unlock the next level."
        isWriting -> "50 writing adventures · Spell 8/10 correctly to unlock the next level."
        else -> "Choose a level · ${viewModel.vocabularyMessage}"
    }

    if (hasLevelPath) {
        val completedCount = when {
            isListening -> viewModel.completedListeningLevels.size
            isSpeaking -> viewModel.completedSpeakingLevels.size
            isReading -> viewModel.completedReadingLevels.size
            else -> viewModel.completedWritingLevels.size
        }
        val unlockedLevel = when {
            isListening -> viewModel.unlockedListeningLevel
            isSpeaking -> viewModel.unlockedSpeakingLevel
            isReading -> viewModel.unlockedReadingLevel
            else -> viewModel.unlockedWritingLevel
        }
        val selected = when {
            isListening -> viewModel.selectedListeningLevel
            isSpeaking -> viewModel.selectedSpeakingLevel
            isReading -> viewModel.selectedReadingLevel
            else -> viewModel.selectedWritingLevel
        }
        val zoneLabel = when {
            isListening -> "Listening"
            isSpeaking -> "Speaking"
            isReading -> "Reading"
            else -> "Writing"
        }

        page.addView(UiKit.card(context, padding = 16).apply {
            addView(UiKit.text(context, "Follow the path!", 22, UiKit.textPrimary(context), true))
            addView(UiKit.text(context, subtitleText, 13, UiKit.textSecondary(context)))
            addView(UiKit.row(context, 8).apply {
                addView(
                    UiKit.pill(
                        context,
                        "⭐ $completedCount / 50 complete",
                        UiKit.color(context, R.color.status_success_bg),
                        UiKit.color(context, R.color.status_success_text)
                    )
                )
                addView(
                    UiKit.pill(
                        context,
                        "🔓 Level $unlockedLevel",
                        UiKit.color(context, R.color.status_warning_bg),
                        UiKit.color(context, R.color.status_warning_text)
                    )
                )
            })
            addView(UiKit.progressBar(context, completedCount / 50f, accentColor))
            addView(
                UiKit.gradientButton(
                    context,
                    "Start $zoneLabel Level $selected  ✨",
                    accentColor,
                    accentEndColor,
                    Color.WHITE
                ) {
                    val started = when {
                        isListening -> viewModel.startListeningLesson(selected)
                        isSpeaking -> viewModel.startSpeakingLesson(selected)
                        isReading -> viewModel.startReadingLesson(selected)
                        else -> viewModel.startWritingLesson(selected)
                    }
                    if (started) navigate(route)
                }
            )
        })
    } else {
        page.addView(UiKit.text(context, "Follow the path!", 24, UiKit.textPrimary(context), true))
        page.addView(UiKit.text(context, subtitleText, 14, UiKit.textSecondary(context)))
    }

    val levels: List<Int> = if (hasLevelPath) {
        (1..MainViewModel.WRITING_LEVEL_COUNT).toList()
    } else {
        viewModel.availableVocabularyLevels
    }

    val completedBg = UiKit.color(context, R.color.zone_green)
    val lockedBg = UiKit.color(context, R.color.locked_surface)
    val lockedFg = UiKit.color(context, R.color.locked_text)
    val unlockedIdleBg = UiKit.surfaceCard(context)
    val dotColor = UiKit.color(context, R.color.match_trail_idle)

    levels.forEachIndexed { index, level ->
        page.addView(UiKit.row(context).apply {
            gravity = Gravity.CENTER
            setPadding(
                UiKit.dp(context, if (index % 2 == 0) 24 else 92),
                UiKit.dp(context, 4),
                UiKit.dp(context, if (index % 2 == 0) 92 else 24),
                UiKit.dp(context, 4)
            )
            val isSelected = when {
                isListening -> level == viewModel.selectedListeningLevel
                isSpeaking -> level == viewModel.selectedSpeakingLevel
                isReading -> level == viewModel.selectedReadingLevel
                isWriting -> level == viewModel.selectedWritingLevel
                else -> level == viewModel.selectedVocabularyLevel
            }
            val isCompleted = when {
                isListening -> viewModel.isListeningLevelCompleted(level)
                isSpeaking -> viewModel.isSpeakingLevelCompleted(level)
                isReading -> viewModel.isReadingLevelCompleted(level)
                isWriting -> viewModel.isWritingLevelCompleted(level)
                else -> false
            }
            val isUnlocked = when {
                isListening -> viewModel.isListeningLevelUnlocked(level)
                isSpeaking -> viewModel.isSpeakingLevelUnlocked(level)
                isReading -> viewModel.isReadingLevelUnlocked(level)
                isWriting -> viewModel.isWritingLevelUnlocked(level)
                else -> true
            }
            val nodeText = when {
                isCompleted -> "⭐\n$level"
                isSelected && isUnlocked -> "▶\n$level"
                !isUnlocked -> "🔒\n$level"
                else -> "$level"
            }
            val nodeBg = when {
                isCompleted -> completedBg
                isSelected && isUnlocked -> accentColor
                !isUnlocked -> lockedBg
                else -> unlockedIdleBg
            }
            val nodeFg = when {
                isCompleted || (isSelected && isUnlocked) -> Color.WHITE
                !isUnlocked -> lockedFg
                else -> UiKit.textPrimary(context)
            }
            val nodeBorder = when {
                isCompleted -> completedBg
                isSelected && isUnlocked -> UiKit.color(context, R.color.brand_gold)
                !isUnlocked -> lockedBg
                else -> accentColor
            }

            addView(UiKit.button(context, nodeText, nodeBg, nodeFg) {
                if (isListening) {
                    viewModel.selectListeningLevel(level)
                } else if (isSpeaking) {
                    viewModel.selectSpeakingLevel(level)
                } else if (isReading) {
                    viewModel.selectReadingLevel(level)
                } else if (isWriting) {
                    viewModel.selectWritingLevel(level)
                } else {
                    viewModel.loadVocabulary(level)
                    navigate(route)
                }
            }.apply {
                isEnabled = isUnlocked || isCompleted
                alpha = if (isUnlocked || isCompleted) 1f else 0.78f
                textSize = if (hasLevelPath) 13f else 15f
                UiKit.applyRippleSurface(this, nodeBg, nodeBorder, 24, if (isSelected) 3 else 2)
            }, LinearLayout.LayoutParams(UiKit.dp(context, if (hasLevelPath) 78 else 72), UiKit.dp(context, if (hasLevelPath) 70 else 64)))
        })
        if (index < levels.lastIndex) {
            page.addView(UiKit.text(context, "•  •  •", 14, dotColor, true, Gravity.CENTER))
        }
    }

    if (hasLevelPath) {
        val selected = when {
            isListening -> viewModel.selectedListeningLevel
            isSpeaking -> viewModel.selectedSpeakingLevel
            isReading -> viewModel.selectedReadingLevel
            else -> viewModel.selectedWritingLevel
        }
        val isCompleted = when {
            isListening -> viewModel.isListeningLevelCompleted(selected)
            isSpeaking -> viewModel.isSpeakingLevelCompleted(selected)
            isReading -> viewModel.isReadingLevelCompleted(selected)
            else -> viewModel.isWritingLevelCompleted(selected)
        }
        if (isCompleted) {
            page.addView(
                UiKit.pill(
                    context,
                    "✓ Completed levels stay unlocked for replay",
                    UiKit.color(context, R.color.status_success_bg),
                    UiKit.color(context, R.color.status_success_text)
                )
            )
        }
    } else {
        page.addView(UiKit.gradientButton(
            context,
            "Start Lesson  ✨",
            UiKit.color(context, R.color.brand_gold),
            UiKit.color(context, R.color.brand_gold_end),
            UiKit.color(context, R.color.on_brand_gold)
        ) {
            viewModel.loadVocabulary(viewModel.selectedVocabularyLevel)
            navigate(route)
        })
    }
    return UiKit.scrollContent(context, page)
}
