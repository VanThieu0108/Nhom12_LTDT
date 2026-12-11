package com.example.englishapp.ui.screens

import android.animation.ObjectAnimator
import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.CompletionPopup
import com.example.englishapp.ui.CompletionPopupAction
import com.example.englishapp.ui.CompletionPopupConfig
import com.example.englishapp.ui.RewardStat
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun MinigameMatchScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    viewModel.ensureMatchStageLoaded()
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 12).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(
        UiKit.topBar(
            context,
            "Word Match",
            "‹ Levels",
            { navigate("match-levels") },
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
                    "${viewModel.matchedWords.size} / ${MainViewModel.MATCH_PAIR_COUNT} pairs matched",
                    14,
                    UiKit.textPrimary(context),
                    true
                ),
                LinearLayout.LayoutParams(0, -2, 1f)
            )
            addView(
                UiKit.pill(
                    context,
                    "LEVEL ${viewModel.matchGameLevel} / ${MainViewModel.MATCH_LEVEL_COUNT}",
                    UiKit.color(context, R.color.zone_purple_soft),
                    UiKit.color(context, R.color.zone_purple_text)
                )
            )
        })
        addView(
            UiKit.progressBar(
                context,
                viewModel.matchedWords.size.toFloat() / MainViewModel.MATCH_PAIR_COUNT,
                UiKit.color(context, R.color.zone_green)
            )
        )
        addView(UiKit.text(context, "Connect all 8 English–Vietnamese pairs", 12, UiKit.textSecondary(context)))
    })

    when {
        viewModel.isMatchLoading -> {
            page.addView(UiKit.card(context, padding = 24).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, "✨", 38, gravity = Gravity.CENTER))
                addView(UiKit.text(context, "Loading 8 word pairs...", 16, UiKit.textSecondary(context), true, Gravity.CENTER))
            }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 230)))
        }

        viewModel.matchPairs.size == MainViewModel.MATCH_PAIR_COUNT -> addMatchBoard(context, page, viewModel, navigate)

        else -> {
            page.addView(UiKit.card(context, padding = 20).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, "We couldn't load this level.", 16, UiKit.textPrimary(context), true, Gravity.CENTER))
                addView(UiKit.text(context, viewModel.vocabularyMessage, 12, UiKit.textSecondary(context), gravity = Gravity.CENTER))
                addView(UiKit.gradientButton(
                    context,
                    "Try again",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.loadMatchStage()
                    navigate("match")
                })
            }, LinearLayout.LayoutParams(-1, -2))
        }
    }

    if (viewModel.feedback.isNotBlank()) {
        val isWrong = viewModel.matchWrongSelections.isNotEmpty()
        page.addView(
            UiKit.pill(
                context,
                viewModel.feedback,
                if (isWrong) UiKit.color(context, R.color.status_error_bg) else UiKit.color(context, R.color.status_success_bg),
                if (isWrong) UiKit.color(context, R.color.status_error_text) else UiKit.color(context, R.color.status_success_text)
            )
        )
    }
    page.addView(UiKit.text(context, viewModel.vocabularyMessage, 11, UiKit.textMuted(context), gravity = Gravity.CENTER))

    if (viewModel.matchStagePassed) {
        page.addView(UiKit.card(context, UiKit.color(context, R.color.status_success_bg), 18).apply {
            gravity = Gravity.CENTER
            addView(UiKit.text(context, "🎉", 36, gravity = Gravity.CENTER))
            addView(UiKit.text(context, "Amazing! All 8 pairs matched!", 17, UiKit.color(context, R.color.status_success_text), true, Gravity.CENTER))
            addView(UiKit.text(context, "You earned 80 stars!", 13, UiKit.textSecondary(context), gravity = Gravity.CENTER))
        })
        page.addView(UiKit.gradientButton(
            context,
            if (viewModel.matchGameLevel < MainViewModel.MATCH_LEVEL_COUNT) "Choose next level  →" else "🎊  All 50 levels complete!",
            UiKit.color(context, R.color.brand_gold),
            UiKit.color(context, R.color.brand_gold_end),
            UiKit.color(context, R.color.on_brand_gold)
        ) { navigate("match-levels") })
        page.addView(UiKit.button(
            context,
            "Replay this level",
            UiKit.color(context, R.color.zone_purple_soft),
            UiKit.color(context, R.color.zone_purple_text)
        ) {
            viewModel.replayMatchStage()
            navigate("match")
        })
    }
    val rootScroll = UiKit.scrollContent(context, page)
    if (viewModel.matchStagePassed) {
        val reward = viewModel.lastCompletedProgressResult
            ?.takeIf { it.zone == "match" && it.level == viewModel.matchGameLevel }
        val coinsEarned = reward?.coinsEarned ?: (MainViewModel.MATCH_PAIR_COUNT * 3)
        val xpOrPointsValue = if (reward != null) {
            "+${reward.xpEarned} XP"
        } else {
            "+${MainViewModel.MATCH_PAIR_COUNT * 10} Điểm"
        }
        val xpOrPointsLabel = if (reward != null) "Kinh nghiệm" else "Điểm thưởng"
        val allDone = viewModel.matchGameLevel >= MainViewModel.MATCH_LEVEL_COUNT

        CompletionPopup.attach(
            rootScroll,
            context,
            CompletionPopupConfig(
                key = "match:${viewModel.matchGameLevel}:passed",
                badgeIcon = if (allDone) "🏆" else "🎉",
                title = if (allDone) "Hoàn thành xuất sắc!" else "Chúc mừng qua màn!",
                subtitle = "Word Match · Level ${viewModel.matchGameLevel} / ${MainViewModel.MATCH_LEVEL_COUNT}",
                accentStartColor = UiKit.color(context, R.color.zone_blue),
                accentEndColor = UiKit.color(context, R.color.zone_blue_end),
                rewards = listOf(
                    RewardStat(
                        "🪙",
                        "Xu thưởng",
                        "+$coinsEarned Xu",
                        CompletionPopup.TILE_GOLD_BG,
                        CompletionPopup.TILE_GOLD_TEXT
                    ),
                    RewardStat(
                        "⚡",
                        xpOrPointsLabel,
                        xpOrPointsValue,
                        CompletionPopup.TILE_PURPLE_BG,
                        CompletionPopup.TILE_PURPLE_TEXT
                    ),
                    RewardStat(
                        "🧩",
                        "Ghép cặp đúng",
                        "${MainViewModel.MATCH_PAIR_COUNT}/${MainViewModel.MATCH_PAIR_COUNT} cặp",
                        CompletionPopup.TILE_GREEN_BG,
                        CompletionPopup.TILE_GREEN_TEXT
                    )
                ),
                note = if (allDone) {
                    "🎊 Bạn đã hoàn thành tất cả 50 màn Word Match!"
                } else {
                    "⭐ Đã mở khóa Level ${viewModel.unlockedMatchLevel}!"
                },
                primaryAction = CompletionPopupAction(
                    label = if (!allDone) "Chơi tiếp  →" else "Quay về bản đồ",
                    startColor = UiKit.color(context, R.color.brand_gold),
                    endColor = UiKit.color(context, R.color.brand_gold_end),
                    textColor = UiKit.color(context, R.color.on_brand_gold)
                ) {
                    navigate("match-levels")
                },
                secondaryAction = CompletionPopupAction(
                    label = "Chơi lại màn này",
                    startColor = UiKit.color(context, R.color.zone_purple),
                    endColor = UiKit.color(context, R.color.zone_purple_end),
                    isSecondary = true
                ) {
                    viewModel.replayMatchStage()
                    navigate("match")
                }
            )
        )
    }
    return rootScroll
}

private fun addMatchBoard(
    context: Context,
    page: LinearLayout,
    viewModel: MainViewModel,
    navigate: (String) -> Unit
) {
    page.addView(UiKit.row(context, 6).apply {
        addView(
            UiKit.pill(context, "🇬🇧 ENGLISH", UiKit.color(context, R.color.zone_blue_soft), UiKit.color(context, R.color.zone_blue_text)),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        addView(View(context), LinearLayout.LayoutParams(UiKit.dp(context, MatchConnectorView.CENTER_GAP_DP), 1))
        addView(
            UiKit.pill(context, "🇻🇳 MEANING", UiKit.color(context, R.color.zone_orange_soft), UiKit.color(context, R.color.zone_orange_text)),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
    })

    val boardHeight = UiKit.dp(
        context,
        MainViewModel.MATCH_PAIR_COUNT * (MatchConnectorView.ROW_HEIGHT_DP + MatchConnectorView.ROW_GAP_DP)
    )
    val board = FrameLayout(context)
    board.addView(
        MatchConnectorView(
            context = context,
            rightOrder = viewModel.matchRightOrder,
            matchedIndices = viewModel.matchMatchedIndices(),
            wrongKeys = viewModel.matchWrongSelections
        ),
        FrameLayout.LayoutParams(-1, -1)
    )

    val englishBase = UiKit.color(context, R.color.zone_blue_soft)
    val englishBorder = UiKit.color(context, R.color.zone_blue_border)
    val englishText = UiKit.color(context, R.color.zone_blue_text)
    val vietBase = UiKit.color(context, R.color.zone_orange_soft)
    val vietBorder = UiKit.color(context, R.color.zone_orange)
    val vietText = UiKit.color(context, R.color.zone_orange_text)

    val columns = UiKit.row(context, MatchConnectorView.CENTER_GAP_DP).apply {
        gravity = Gravity.TOP
        val left = UiKit.column(context, MatchConnectorView.ROW_GAP_DP)
        val right = UiKit.column(context, MatchConnectorView.ROW_GAP_DP)

        viewModel.matchPairs.forEachIndexed { index, pair ->
            val englishKey = viewModel.matchCardKeyForUi(index, true)
            left.addView(
                matchCard(
                    context,
                    pair.english,
                    englishBase,
                    englishBorder,
                    englishText,
                    englishKey == viewModel.matchSelection,
                    pair.english in viewModel.matchedWords,
                    englishKey in viewModel.matchWrongSelections
                ) {
                    viewModel.selectMatchCard(index, true)
                    navigate("match")
                },
                LinearLayout.LayoutParams(-1, UiKit.dp(context, MatchConnectorView.ROW_HEIGHT_DP))
            )
        }
        viewModel.matchRightOrder.forEach { pairIndex ->
            val pair = viewModel.matchPairs[pairIndex]
            val vietnameseKey = viewModel.matchCardKeyForUi(pairIndex, false)
            right.addView(
                matchCard(
                    context,
                    pair.vietnamese,
                    vietBase,
                    vietBorder,
                    vietText,
                    vietnameseKey == viewModel.matchSelection,
                    pair.english in viewModel.matchedWords,
                    vietnameseKey in viewModel.matchWrongSelections
                ) {
                    viewModel.selectMatchCard(pairIndex, false)
                    navigate("match")
                },
                LinearLayout.LayoutParams(-1, UiKit.dp(context, MatchConnectorView.ROW_HEIGHT_DP))
            )
        }
        addView(left, LinearLayout.LayoutParams(0, -2, 1f))
        addView(right, LinearLayout.LayoutParams(0, -2, 1f))
    }
    board.addView(columns, FrameLayout.LayoutParams(-1, -1))
    page.addView(board, LinearLayout.LayoutParams(-1, boardHeight))
}

private fun matchCard(
    context: Context,
    label: String,
    baseColor: Int,
    baseBorder: Int,
    baseTextColor: Int,
    selected: Boolean,
    matched: Boolean,
    wrong: Boolean,
    onClick: () -> Unit
): View {
    val bg = when {
        wrong -> UiKit.color(context, R.color.status_error_bg)
        matched -> UiKit.color(context, R.color.status_success_bg)
        selected -> UiKit.color(context, R.color.brand_gold_soft)
        else -> baseColor
    }
    val fg = when {
        wrong -> UiKit.color(context, R.color.status_error_text)
        matched -> UiKit.color(context, R.color.status_success_text)
        selected -> UiKit.color(context, R.color.status_warning_text)
        else -> baseTextColor
    }
    val border = when {
        wrong -> UiKit.color(context, R.color.status_error_border)
        matched -> UiKit.color(context, R.color.zone_green)
        selected -> UiKit.color(context, R.color.brand_gold)
        else -> baseBorder
    }
    return UiKit.button(context, label, bg, fg, onClick).apply {
        textSize = 13f
        setPadding(UiKit.dp(context, 6), UiKit.dp(context, 4), UiKit.dp(context, 6), UiKit.dp(context, 4))
        UiKit.applyRippleSurface(this, bg, border, 16, if (selected || wrong) 2 else 1)
        isEnabled = !matched && !wrong
        alpha = if (matched) 0.92f else 1f
        if (wrong) {
            ObjectAnimator.ofFloat(this, View.ALPHA, 1f, 0.35f, 1f).apply {
                duration = 180L
                repeatCount = 2
                start()
            }
        }
    }
}
