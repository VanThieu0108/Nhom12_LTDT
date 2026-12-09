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

private data class StudyZoneStyle(
    val name: String,
    val icon: String,
    val startColorRes: Int,
    val endColorRes: Int,
    val completed: Int,
    val total: Int
)

fun HomeScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    val onGold = UiKit.color(context, R.color.on_brand_gold)
    val header = UiKit.row(context, 10).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(UiKit.dp(context, 14), UiKit.dp(context, 12), UiKit.dp(context, 14), UiKit.dp(context, 12))
        background = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(UiKit.color(context, R.color.brand_gold), UiKit.color(context, R.color.brand_gold_end))
        ).apply {
            cornerRadius = UiKit.dimen(context, R.dimen.radius_xl).toFloat()
            setStroke(UiKit.dimen(context, R.dimen.stroke_thin), 0x33FFFFFF)
        }
        elevation = UiKit.dimen(context, R.dimen.elevation_hero).toFloat()
        UiKit.applySoftShadow(this, 0x33FF9624)

        addView(UiKit.text(context, "🧑🏻‍🚀", 28, gravity = Gravity.CENTER).apply {
            UiKit.background(this, Color.WHITE, 999)
            val size = UiKit.dp(context, 46)
            layoutParams = LinearLayout.LayoutParams(size, size)
        })
        addView(UiKit.column(context, 2).apply {
            addView(UiKit.text(context, "Hi, ${viewModel.user.explorerName}!", 16, onGold, true))
            addView(UiKit.text(context, "🥈 SILVER RANK", 11, 0xCC1C2B3A.toInt(), true))
        }, LinearLayout.LayoutParams(0, -2, 1f))
        addView(UiKit.pill(context, "⚡ ${viewModel.user.stamina}/5", 0xEEFFF8E6.toInt(), onGold))
        addView(UiKit.pill(context, "🪙 ${viewModel.user.coins}", 0xFFFFFFFF.toInt(), onGold))
    }
    page.addView(header)

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(UiKit.column(context, 2).apply {
            addView(UiKit.text(context, "Study Island", 26, UiKit.textPrimary(context), true).apply {
                letterSpacing = -0.02f
            })
            addView(UiKit.text(context, "Your next big adventure starts here!", 13, UiKit.textSecondary(context)))
        }, LinearLayout.LayoutParams(0, -2, 1f))
        addView(
            UiKit.pill(
                context,
                "🔥 ${viewModel.user.streakDays} DAY STREAK",
                UiKit.color(context, R.color.zone_orange_soft),
                UiKit.color(context, R.color.zone_orange_text)
            )
        )
    })

    page.addView(UiKit.card(context, padding = 12).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.text(context, viewModel.vocabularyMessage, 12, UiKit.textSecondary(context)),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        addView(
            UiKit.button(
                context,
                if (viewModel.isVocabularyLoading) "Syncing..." else "↻ Sync",
                UiKit.color(context, R.color.zone_blue_soft),
                UiKit.color(context, R.color.zone_blue_text)
            ) {
                if (!viewModel.isVocabularyLoading) viewModel.loadVocabulary()
            }.apply {
                textSize = 12f
                setPadding(UiKit.dp(context, 12), UiKit.dp(context, 7), UiKit.dp(context, 12), UiKit.dp(context, 7))
            }
        )
    })

    val zones = listOf(
        StudyZoneStyle("Listening", "🔊", R.color.zone_blue, R.color.zone_blue_end, viewModel.completedListeningLevels.size, MainViewModel.LISTENING_LEVEL_COUNT),
        StudyZoneStyle("Speaking", "🎙️", R.color.zone_green, R.color.zone_green_end, viewModel.completedSpeakingLevels.size, MainViewModel.SPEAKING_LEVEL_COUNT),
        StudyZoneStyle("Reading", "📖", R.color.zone_orange, R.color.zone_orange_end, viewModel.completedReadingLevels.size, MainViewModel.READING_LEVEL_COUNT),
        StudyZoneStyle("Writing", "✏️", R.color.zone_purple, R.color.zone_purple_end, viewModel.completedWritingLevels.size, MainViewModel.WRITING_LEVEL_COUNT)
    )
    zones.chunked(2).forEach { pair ->
        val zoneRow = UiKit.row(context, 12).apply {
            pair.forEach { zone ->
                val zoneCard = UiKit.column(context, 6).apply {
                    setPadding(UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 12))
                    val shape = GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        intArrayOf(UiKit.color(context, zone.startColorRes), UiKit.color(context, zone.endColorRes))
                    ).apply {
                        cornerRadius = UiKit.dimen(context, R.dimen.radius_xl).toFloat()
                        setStroke(UiKit.dimen(context, R.dimen.stroke_thin), 0x28FFFFFF)
                    }
                    background = RippleDrawable(ColorStateList.valueOf(0x28FFFFFF), shape, null)
                    elevation = UiKit.dimen(context, R.dimen.elevation_card).toFloat()

                    addView(UiKit.row(context).apply {
                        gravity = Gravity.CENTER_VERTICAL
                        addView(UiKit.text(context, zone.icon, 28))
                        addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
                        addView(UiKit.text(context, "›", 22, 0xDDFFFFFF.toInt(), true))
                    })
                    addView(UiKit.text(context, zone.name, 17, Color.WHITE, true))
                    addView(UiKit.text(context, "${zone.completed} / ${zone.total} levels", 12, 0xE6FFFFFF.toInt()))
                    addView(
                        UiKit.progressBar(
                            context,
                            zone.completed.toFloat() / zone.total.coerceAtLeast(1),
                            Color.WHITE,
                            0x44FFFFFF,
                            6
                        )
                    )
                    isClickable = true
                    isFocusable = true
                    setOnClickListener { navigate("map:${zone.name}") }
                }
                addView(zoneCard, LinearLayout.LayoutParams(0, -2, 1f))
            }
        }
        page.addView(zoneRow, LinearLayout.LayoutParams(-1, -2))
    }

    page.addView(UiKit.column(context, 12).apply {
        setPadding(UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16))
        val arcadeShape = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(0xFFDF5AB7.toInt(), 0xFF7B5CE6.toInt())
        ).apply {
            cornerRadius = UiKit.dimen(context, R.dimen.radius_xl).toFloat()
            setStroke(UiKit.dimen(context, R.dimen.stroke_thin), 0x28FFFFFF)
        }
        background = RippleDrawable(ColorStateList.valueOf(0x24FFFFFF), arcadeShape, null)
        elevation = UiKit.dimen(context, R.dimen.elevation_hero).toFloat()
        UiKit.applySoftShadow(this, 0x337B5CE6)

        addView(UiKit.row(context, 10).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(UiKit.text(context, "🎮", 34).apply {
                UiKit.background(this, 0x33FFFFFF, 14)
                setPadding(UiKit.dp(context, 8), UiKit.dp(context, 6), UiKit.dp(context, 8), UiKit.dp(context, 6))
            })
            addView(UiKit.column(context, 2).apply {
                addView(UiKit.text(context, "Minigame Arcade", 18, Color.WHITE, true))
                addView(UiKit.text(context, "Play quick games, practice & earn coins!", 12, 0xF0F6EFFF.toInt()))
            }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(UiKit.text(context, "›", 26, Color.WHITE, true))
        })
        addView(UiKit.row(context, 8).apply {
            listOf("🧩 Match", "🏃 Run", "☄️ Meteor").forEachIndexed { index, label ->
                addView(UiKit.button(context, label, 0x3DFFFFFF, Color.WHITE) {
                    navigate(listOf("match-levels", "runner", "meteor")[index])
                }.apply {
                    textSize = 13f
                    elevation = 0f
                    setPadding(UiKit.dp(context, 6), UiKit.dp(context, 8), UiKit.dp(context, 6), UiKit.dp(context, 8))
                }, LinearLayout.LayoutParams(0, UiKit.dp(context, 40), 1f))
            }
        })
        isClickable = true
        isFocusable = true
        setOnClickListener { navigate("arcade") }
    })

    return UiKit.scrollContent(context, page)
}
