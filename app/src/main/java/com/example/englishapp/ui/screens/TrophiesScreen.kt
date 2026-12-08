package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun TrophiesScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(UiKit.column(context, 2).apply {
        addView(UiKit.text(context, "Adventure Leaderboard 🏆", 24, UiKit.textPrimary(context), true).apply {
            letterSpacing = -0.02f
        })
        addView(UiKit.text(context, "Practice, play, and climb the ranks!", 13, UiKit.textSecondary(context)))
    })

    page.addView(UiKit.row(context, 10).apply {
        gravity = Gravity.BOTTOM
        val podium = listOf(
            Triple("🥈", "Mia", "2nd"),
            Triple("👑", "Leo", "1st"),
            Triple("🥉", "Ava", "3rd")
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
        podium.forEachIndexed { index, entry ->
            addView(UiKit.card(context, podiumBg[index], 10).apply {
                gravity = Gravity.CENTER
                UiKit.outlinedBackground(this, podiumBg[index], podiumBorder[index], 20, if (index == 1) 2 else 1)
                addView(UiKit.text(context, entry.first, 30, gravity = Gravity.CENTER))
                addView(UiKit.text(context, entry.second, 15, UiKit.textPrimary(context), true, Gravity.CENTER))
                addView(UiKit.text(context, entry.third, 11, UiKit.textSecondary(context), true, Gravity.CENTER))
            }, LinearLayout.LayoutParams(0, UiKit.dp(context, if (index == 1) 148 else 124), 1f))
        }
    })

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
                addView(UiKit.text(context, "⭐ ${viewModel.score} points  •  Silver Rank", 13, UiKit.textSecondary(context)))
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
            viewModel.awardBattleCoins()
            navigate("battle")
        }
    )

    page.addView(UiKit.text(context, "Top Explorers", 16, UiKit.textPrimary(context), true))
    listOf(
        "Mia" to "980 pts",
        "Leo" to "850 pts",
        "Ava" to "720 pts",
        viewModel.user.explorerName to "${viewModel.score} pts"
    ).forEachIndexed { index, (name, pts) ->
        page.addView(UiKit.card(context, padding = 12).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.pill(
                    context,
                    "${index + 1}",
                    if (index == 0) UiKit.color(context, R.color.brand_gold_soft) else UiKit.surfaceElevated(context),
                    if (index == 0) UiKit.color(context, R.color.status_warning_text) else UiKit.textPrimary(context)
                )
            )
            addView(UiKit.text(context, name, 15, UiKit.textPrimary(context), true), LinearLayout.LayoutParams(0, -2, 1f))
            addView(UiKit.text(context, pts, 13, UiKit.textSecondary(context), true))
            addView(UiKit.text(context, "🏅", 18))
        })
    }

    return UiKit.scrollContent(context, page)
}
