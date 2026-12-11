package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun ProfileScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.text(context, "Profile & Stats", 24, UiKit.textPrimary(context), true),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        addView(
            UiKit.button(context, "⚙️", UiKit.surfaceCard(context), UiKit.textPrimary(context)) {
                navigate("login")
            }.apply {
                textSize = 16f
                setPadding(UiKit.dp(context, 10), UiKit.dp(context, 8), UiKit.dp(context, 10), UiKit.dp(context, 8))
            }
        )
    })

    page.addView(UiKit.row(context, 12).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16))
        background = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(UiKit.color(context, R.color.brand_gold), UiKit.color(context, R.color.zone_orange))
        ).apply {
            cornerRadius = UiKit.dimen(context, R.dimen.radius_xl).toFloat()
            setStroke(UiKit.dimen(context, R.dimen.stroke_thin), 0x33FFFFFF)
        }
        elevation = UiKit.dimen(context, R.dimen.elevation_hero).toFloat()
        UiKit.applySoftShadow(this, 0x33FF8B42)

        addView(UiKit.text(context, "🧑🏻‍🚀", 38, gravity = Gravity.CENTER).apply {
            UiKit.background(this, Color.WHITE, 20)
            val avatarSize = UiKit.dp(context, 64)
            layoutParams = LinearLayout.LayoutParams(avatarSize, avatarSize)
        })
        addView(UiKit.column(context, 4).apply {
            addView(UiKit.text(context, viewModel.user.explorerName, 20, Color.WHITE, true))
            addView(UiKit.text(context, "🥈 Silver Rank  •  Level ${viewModel.user.level}", 13, Color.WHITE, true))
            addView(UiKit.pill(context, "✨ +10% Gold from matches", 0x33FFFFFF, Color.WHITE).apply {
                textSize = 11f
                setPadding(UiKit.dp(context, 10), UiKit.dp(context, 4), UiKit.dp(context, 10), UiKit.dp(context, 4))
            })
        }, LinearLayout.LayoutParams(0, -2, 1f))
    })

    page.addView(UiKit.card(context, padding = 14).apply {
        val xpProgress = ((viewModel.user.experience % 100) / 100f).coerceAtLeast(0.25f)
        addView(UiKit.row(context, 8).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(UiKit.text(context, "Level ${viewModel.user.level} Progress", 13, UiKit.textPrimary(context), true), LinearLayout.LayoutParams(0, -2, 1f))
            addView(UiKit.text(context, "${viewModel.user.experience} XP", 12, UiKit.color(context, R.color.zone_green_text), true))
        })
        addView(UiKit.progressBar(context, xpProgress, UiKit.color(context, R.color.zone_green)))
    })

    page.addView(UiKit.text(context, "My Learning Journey", 18, UiKit.textPrimary(context), true))
    val stats = listOf(
        Triple("📚", "Words Learned", viewModel.user.wordsLearned.toString()),
        Triple("🎯", "Perfect Scores", viewModel.user.perfectScores.toString()),
        Triple("🔥", "Current Streak", "${viewModel.user.streakDays} days"),
        Triple("🪙", "Gold Earned", viewModel.user.coins.toString())
    )
    stats.chunked(2).forEach { pair ->
        page.addView(UiKit.row(context, 10).apply {
            pair.forEach { stat ->
                addView(UiKit.card(context, padding = 10).apply {
                    gravity = Gravity.CENTER
                    addView(UiKit.text(context, stat.first, 24, gravity = Gravity.CENTER))
                    addView(UiKit.text(context, stat.third, 20, UiKit.textPrimary(context), true, Gravity.CENTER))
                    addView(UiKit.text(
                        context,
                        stat.second,
                        11,
                        UiKit.textSecondary(context),
                        false,
                        Gravity.CENTER
                    ).apply {
                        textAlignment = View.TEXT_ALIGNMENT_CENTER
                        maxLines = 2
                    })
                }, LinearLayout.LayoutParams(0, UiKit.dp(context, 128), 1f))
            }
        })
    }

    page.addView(
        UiKit.button(
            context,
            "Account & Sign Out",
            UiKit.color(context, R.color.status_error_bg),
            UiKit.color(context, R.color.status_error_text)
        ) {
            navigate("login")
        }
    )

    return UiKit.scrollContent(context, page)
}
