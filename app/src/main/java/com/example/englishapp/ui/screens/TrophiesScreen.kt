package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.model.LeaderboardPlayer
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun TrophiesScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    viewModel.ensureLeaderboardLoaded()

    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(UiKit.column(context, 2).apply {
            addView(UiKit.text(context, "Adventure Leaderboard 🏆", 22, UiKit.textPrimary(context), true).apply {
                letterSpacing = -0.02f
            })
            addView(UiKit.text(context, "Practice, play, and climb the ranks!", 13, UiKit.textSecondary(context)))
        }, LinearLayout.LayoutParams(0, -2, 1f))
        addView(
            UiKit.button(
                context,
                if (viewModel.isLeaderboardLoading) "..." else "↻ Sync",
                UiKit.color(context, R.color.zone_blue_soft),
                UiKit.color(context, R.color.zone_blue_text)
            ) {
                if (!viewModel.isLeaderboardLoading) viewModel.loadLeaderboard()
            }.apply {
                textSize = 12f
                setPadding(UiKit.dp(context, 12), UiKit.dp(context, 7), UiKit.dp(context, 12), UiKit.dp(context, 7))
            }
        )
    })

    val players = viewModel.leaderboardPlayers
    if (players.isNotEmpty()) {
        val first = players.getOrNull(0)
        val second = players.getOrNull(1)
        val third = players.getOrNull(2)

        val podiumSlots: List<Triple<String, LeaderboardPlayer?, String>> = listOf(
            Triple("🥈", second, "2nd"),
            Triple("👑", first, "1st"),
            Triple("🥉", third, "3rd")
        )
        val podiumBg = listOf(
            UiKit.color(context, R.color.zone_blue_soft),
            UiKit.color(context, R.color.brand_gold_soft),
            UiKit.color(context, R.color.zone_orange_soft)
        )
        val podiumBorder = listOf(
            UiKit.color(context, R.color.zone_blue_border),
            UiKit.color(context, R.color.brand_gold),
            UiKit.color(context, R.color.zone_orange)
        )

        page.addView(UiKit.row(context, 10).apply {
            gravity = Gravity.BOTTOM
            podiumSlots.forEachIndexed { index, (medal, player, place) ->
                addView(UiKit.card(context, podiumBg[index], 10).apply {
                    gravity = Gravity.CENTER
                    UiKit.outlinedBackground(this, podiumBg[index], podiumBorder[index], 20, if (index == 1) 2 else 1)
                    addView(UiKit.text(context, medal, 30, gravity = Gravity.CENTER))
                    addView(UiKit.text(context, player?.explorerName ?: "—", 14, UiKit.textPrimary(context), true, Gravity.CENTER))
                    addView(
                        UiKit.text(
                            context,
                            if (player != null) "$place · ${player.trophyPoints} pts" else place,
                            11,
                            UiKit.textSecondary(context),
                            true,
                            Gravity.CENTER
                        )
                    )
                }, LinearLayout.LayoutParams(0, UiKit.dp(context, if (index == 1) 152 else 128), 1f))
            }
        })
    } else if (viewModel.isLeaderboardLoading) {
        page.addView(UiKit.card(context, padding = 18).apply {
            gravity = Gravity.CENTER
            addView(UiKit.text(context, "🏆", 32, gravity = Gravity.CENTER))
            addView(UiKit.text(context, "Loading leaderboard...", 14, UiKit.textSecondary(context), true, Gravity.CENTER))
        })
    } else if (!viewModel.leaderboardError.isNullOrBlank()) {
        page.addView(UiKit.card(context, UiKit.color(context, R.color.status_error_bg), 14).apply {
            addView(UiKit.text(context, viewModel.leaderboardError.orEmpty(), 13, UiKit.color(context, R.color.status_error_text)))
        })
    }

    page.addView(UiKit.card(context, UiKit.color(context, R.color.brand_gold_soft), 14).apply {
        UiKit.outlinedBackground(this, UiKit.color(context, R.color.brand_gold_soft), UiKit.color(context, R.color.brand_gold), 20, 1)
        addView(UiKit.row(context, 10).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.pill(
                    context,
                    "#${viewModel.user.rank}",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.on_brand_gold)
                )
            )
            addView(UiKit.column(context, 2).apply {
                addView(UiKit.text(context, viewModel.user.explorerName, 17, UiKit.textPrimary(context), true))
                addView(UiKit.text(context, "🏆 ${viewModel.user.trophyPoints} pts  •  Level ${viewModel.user.level}", 13, UiKit.textSecondary(context)))
            }, LinearLayout.LayoutParams(0, -2, 1f))
        })
    })

    page.addView(
        UiKit.gradientButton(
            context,
            "⚔️  1v1 BATTLES MATCH",
            UiKit.color(context, R.color.zone_purple),
            UiKit.color(context, R.color.zone_purple_end),
            Color.WHITE
        ) {
            viewModel.triggerQuickMatch()
            navigate("battle")
        }
    )

    page.addView(UiKit.text(context, "Top Explorers", 16, UiKit.textPrimary(context), true))
    if (players.isEmpty() && !viewModel.isLeaderboardLoading) {
        page.addView(UiKit.card(context, padding = 14).apply {
            addView(UiKit.text(context, "No explorers ranked yet. Play lessons or battles to climb!", 13, UiKit.textSecondary(context)))
        })
    } else {
        players.forEach { player ->
            val isMe = player.explorerName.equals(viewModel.user.explorerName, ignoreCase = true)
            page.addView(UiKit.card(context, if (isMe) UiKit.color(context, R.color.brand_gold_soft) else UiKit.surfaceCard(context), 12).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(
                    UiKit.pill(
                        context,
                        "${player.rank}",
                        if (player.rank == 1) UiKit.color(context, R.color.brand_gold_soft) else UiKit.surfaceElevated(context),
                        if (player.rank == 1) UiKit.color(context, R.color.status_warning_text) else UiKit.textPrimary(context)
                    )
                )
                addView(UiKit.column(context, 1).apply {
                    addView(UiKit.text(context, player.explorerName, 15, UiKit.textPrimary(context), true))
                    addView(UiKit.text(context, "Lv.${player.level} · 🔥 ${player.streakDays}d · 📚 ${player.wordsLearned}", 11, UiKit.textSecondary(context)))
                }, LinearLayout.LayoutParams(0, -2, 1f))
                addView(UiKit.text(context, "${player.trophyPoints} pts", 13, UiKit.textSecondary(context), true))
                addView(UiKit.text(context, if (player.rank <= 3) "🏅" else "⭐", 18))
            })
        }
    }

    return UiKit.scrollContent(context, page)
}
