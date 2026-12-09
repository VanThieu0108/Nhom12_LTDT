package com.example.englishapp.ui.screens

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

private data class ArcadeGameItem(
    val gameType: String,
    val icon: String,
    val title: String,
    val description: String,
    val difficulty: String,
    val route: String,
    val startColorRes: Int,
    val endColorRes: Int
)

fun ArcadeScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    viewModel.ensureMinigameRecordsLoaded()

    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(UiKit.topBar(context, "Minigame Arcade", "‹", { navigate("home") }))

    page.addView(UiKit.card(context, padding = 16).apply {
        addView(
            UiKit.pill(
                context,
                "🎮  PLAY & PRACTICE",
                UiKit.color(context, R.color.zone_purple_soft),
                UiKit.color(context, R.color.zone_purple_text)
            )
        )
        addView(UiKit.text(context, "Pick a game and play!", 22, UiKit.textPrimary(context), true))
        addView(UiKit.text(context, "Sharpen your vocabulary speed, memory, and spelling.", 13, UiKit.textSecondary(context)))
    })

    val games = listOf(
        ArcadeGameItem(
            gameType = "word_match",
            icon = "🧩",
            title = "Word Match",
            description = "Connect 8 English–Vietnamese pairs across 50 stages",
            difficulty = "Easy",
            route = "match-levels",
            startColorRes = R.color.zone_blue,
            endColorRes = R.color.zone_blue_end
        ),
        ArcadeGameItem(
            gameType = "runner",
            icon = "🏃",
            title = "Vocabulary Run",
            description = "Dash into the matching English word gate",
            difficulty = "Medium",
            route = "runner",
            startColorRes = R.color.zone_green,
            endColorRes = R.color.zone_green_end
        ),
        ArcadeGameItem(
            gameType = "meteor",
            icon = "☄️",
            title = "Meteor Spelling",
            description = "Type letters fast to save the island",
            difficulty = "Hard",
            route = "meteor",
            startColorRes = R.color.zone_purple,
            endColorRes = R.color.zone_purple_end
        )
    )

    games.forEach { game ->
        val record = viewModel.minigameRecords[game.gameType]
        val card = UiKit.row(context, 12).apply {
            gravity = Gravity.CENTER_VERTICAL
            setPadding(UiKit.dp(context, 16), UiKit.dp(context, 18), UiKit.dp(context, 16), UiKit.dp(context, 18))
            val shape = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(UiKit.color(context, game.startColorRes), UiKit.color(context, game.endColorRes))
            ).apply {
                cornerRadius = UiKit.dimen(context, R.dimen.radius_xl).toFloat()
                setStroke(UiKit.dimen(context, R.dimen.stroke_thin), 0x28FFFFFF)
            }
            background = RippleDrawable(ColorStateList.valueOf(0x28FFFFFF), shape, null)
            elevation = UiKit.dimen(context, R.dimen.elevation_card).toFloat()

            addView(UiKit.text(context, game.icon, 32, gravity = Gravity.CENTER).apply {
                UiKit.background(this, 0x33FFFFFF, 16)
                val box = UiKit.dp(context, 54)
                layoutParams = LinearLayout.LayoutParams(box, box)
            })
            addView(UiKit.column(context, 4).apply {
                addView(UiKit.row(context, 8).apply {
                    gravity = Gravity.CENTER_VERTICAL
                    addView(UiKit.text(context, game.title, 17, Color.WHITE, true))
                    addView(UiKit.pill(context, game.difficulty, 0x38FFFFFF, Color.WHITE).apply {
                        textSize = 10f
                        setPadding(UiKit.dp(context, 8), UiKit.dp(context, 3), UiKit.dp(context, 8), UiKit.dp(context, 3))
                    })
                })
                addView(UiKit.text(context, game.description, 12, 0xECFFFFFF.toInt()))
                if (record != null) {
                    val statLine = if (game.gameType == "runner") {
                        "🏆 Best: ${record.bestScore} pts · ${record.bestDistance} m (${record.plays} plays)"
                    } else {
                        "🏆 Best: ${record.bestScore} pts (${record.plays} plays)"
                    }
                    addView(UiKit.text(context, statLine, 11, Color.WHITE, true))
                }
            }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(UiKit.text(context, "›", 26, Color.WHITE, true))
            isClickable = true
            isFocusable = true
            setOnClickListener { navigate(game.route) }
        }
        page.addView(card)
    }

    return UiKit.scrollContent(context, page)
}
