package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import com.example.englishapp.R
import com.example.englishapp.ui.CompletionPopup
import com.example.englishapp.ui.CompletionPopupAction
import com.example.englishapp.ui.CompletionPopupConfig
import com.example.englishapp.ui.RewardStat
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun BattleScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 16).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(UiKit.topBar(context, "1v1 Battle", "‹", { navigate("trophies") }))

    page.addView(
        UiKit.pill(
            context,
            "⚔️  ARENA QUICK MATCH",
            UiKit.color(context, R.color.zone_purple_soft),
            UiKit.color(context, R.color.zone_purple_text)
        )
    )

    val match = viewModel.latestBattleResult
    when {
        viewModel.isBattleLoading -> {
            page.addView(UiKit.text(context, "Finding a worthy explorer...", 22, UiKit.textPrimary(context), true, Gravity.CENTER))
            page.addView(UiKit.card(context, UiKit.color(context, R.color.zone_purple_soft), 24).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, "⚔️", 44, gravity = Gravity.CENTER))
                addView(UiKit.text(context, "Running 1v1 Quick Match on server...", 14, UiKit.textSecondary(context), true, Gravity.CENTER))
            })
        }

        !viewModel.battleError.isNullOrBlank() -> {
            page.addView(UiKit.text(context, "Could not start match", 22, UiKit.textPrimary(context), true, Gravity.CENTER))
            page.addView(UiKit.card(context, UiKit.color(context, R.color.status_error_bg), 18).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, viewModel.battleError.orEmpty(), 14, UiKit.color(context, R.color.status_error_text), true, Gravity.CENTER))
            })
            page.addView(
                UiKit.gradientButton(
                    context,
                    "⚔️  Try Again",
                    UiKit.color(context, R.color.zone_purple),
                    UiKit.color(context, R.color.zone_purple_end),
                    Color.WHITE
                ) {
                    viewModel.triggerQuickMatch()
                }
            )
        }

        match != null -> {
            val headline = when (match.result) {
                "win" -> "🏆 Victory, ${match.playerName}!"
                "draw" -> "🤝 Close Draw!"
                else -> "💪 Great Effort, ${match.playerName}!"
            }
            page.addView(UiKit.text(context, headline, 22, UiKit.textPrimary(context), true, Gravity.CENTER))

            page.addView(UiKit.card(context, UiKit.color(context, R.color.zone_purple_soft), 22).apply {
                gravity = Gravity.CENTER
                UiKit.outlinedBackground(
                    this,
                    UiKit.color(context, R.color.zone_purple_soft),
                    UiKit.color(context, R.color.zone_purple),
                    24,
                    1
                )
                val opponentAvatar = if (match.opponentIsBot) "🐲" else "🦸"
                addView(UiKit.text(context, "🧑🏻‍🚀  VS  $opponentAvatar", 38, gravity = Gravity.CENTER))
                addView(
                    UiKit.text(
                        context,
                        "${match.playerName} (${match.playerScore} pts)  —  ${match.opponentName} (${match.opponentScore} pts)",
                        14,
                        UiKit.textPrimary(context),
                        true,
                        Gravity.CENTER
                    )
                )
                addView(
                    UiKit.pill(
                        context,
                        "🪙 +${match.coinsReward} coins  •  🏆 +${match.trophyReward} trophies  •  ⚡ +${match.experienceReward} XP",
                        UiKit.color(context, R.color.brand_gold_soft),
                        UiKit.color(context, R.color.status_warning_text)
                    )
                )
                addView(
                    UiKit.text(
                        context,
                        "Total coins: ${viewModel.user.coins}  •  Trophies: ${viewModel.user.trophyPoints}",
                        13,
                        UiKit.textSecondary(context),
                        true,
                        Gravity.CENTER
                    )
                )
            })

            if (match.questions.isNotEmpty()) {
                page.addView(UiKit.card(context, padding = 14).apply {
                    addView(UiKit.text(context, "📚 Battle Challenge Words", 15, UiKit.textPrimary(context), true))
                    match.questions.forEach { q ->
                        addView(
                            UiKit.text(
                                context,
                                "• ${q.wordEn} ${q.phonetic.orEmpty()} — ${q.meaningVi}",
                                13,
                                UiKit.textSecondary(context)
                            )
                        )
                    }
                })
            }

            page.addView(
                UiKit.gradientButton(
                    context,
                    "⚔️  Play Another Match",
                    UiKit.color(context, R.color.zone_purple),
                    UiKit.color(context, R.color.zone_purple_end),
                    Color.WHITE
                ) {
                    viewModel.triggerQuickMatch()
                }
            )
        }

        else -> {
            page.addView(UiKit.text(context, "Ready for 1v1 Battle!", 22, UiKit.textPrimary(context), true, Gravity.CENTER))
            page.addView(
                UiKit.gradientButton(
                    context,
                    "⚔️  Start Quick Match",
                    UiKit.color(context, R.color.zone_purple),
                    UiKit.color(context, R.color.zone_purple_end),
                    Color.WHITE
                ) {
                    viewModel.triggerQuickMatch()
                }
            )
        }
    }

    page.addView(
        UiKit.gradientButton(
            context,
            "Back to Trophies",
            UiKit.color(context, R.color.brand_gold),
            UiKit.color(context, R.color.brand_gold_end),
            UiKit.color(context, R.color.on_brand_gold)
        ) {
            navigate("trophies")
        }
    )
    val rootScroll = UiKit.scrollContent(context, page)
    if (!viewModel.isBattleLoading && viewModel.battleError.isNullOrBlank() && match != null) {
        val badgeIcon = when (match.result) {
            "win" -> "🏆"
            "draw" -> "🤝"
            else -> "⚔️"
        }
        val title = when (match.result) {
            "win" -> "Chiến thắng rực rỡ!"
            "draw" -> "Trận đấu bất phân thắng bại!"
            else -> "Hoàn thành trận đấu!"
        }
        CompletionPopup.attach(
            rootScroll,
            context,
            CompletionPopupConfig(
                key = "battle:${match.matchId}",
                badgeIcon = badgeIcon,
                title = title,
                subtitle = "${match.playerName} (${match.playerScore} điểm)  —  ${match.opponentName} (${match.opponentScore} điểm)",
                accentStartColor = UiKit.color(context, R.color.zone_purple),
                accentEndColor = UiKit.color(context, R.color.zone_purple_end),
                rewards = listOf(
                    RewardStat(
                        "🪙",
                        "Xu thưởng",
                        "+${match.coinsReward} Xu",
                        CompletionPopup.TILE_GOLD_BG,
                        CompletionPopup.TILE_GOLD_TEXT
                    ),
                    RewardStat(
                        "⚡",
                        "Kinh nghiệm",
                        "+${match.experienceReward} XP",
                        CompletionPopup.TILE_PURPLE_BG,
                        CompletionPopup.TILE_PURPLE_TEXT
                    ),
                    RewardStat(
                        "🏆",
                        "Điểm cúp",
                        "+${match.trophyReward} Cúp",
                        CompletionPopup.TILE_BLUE_BG,
                        CompletionPopup.TILE_BLUE_TEXT
                    )
                ),
                note = "Tổng xu: ${viewModel.user.coins} 🪙  ·  Tổng cúp: ${viewModel.user.trophyPoints} 🏆",
                primaryAction = CompletionPopupAction(
                    label = "Chơi tiếp trận mới ⚔️",
                    startColor = UiKit.color(context, R.color.zone_purple),
                    endColor = UiKit.color(context, R.color.zone_purple_end),
                    textColor = Color.WHITE
                ) {
                    viewModel.triggerQuickMatch()
                },
                secondaryAction = CompletionPopupAction(
                    label = "Quay về",
                    startColor = UiKit.color(context, R.color.brand_gold),
                    endColor = UiKit.color(context, R.color.brand_gold_end),
                    isSecondary = true
                ) {
                    navigate("trophies")
                }
            )
        )
    }
    return rootScroll
}
