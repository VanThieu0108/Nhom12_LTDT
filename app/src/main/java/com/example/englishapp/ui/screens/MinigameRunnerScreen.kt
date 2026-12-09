package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun MinigameRunnerScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 12).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(
        UiKit.topBar(
            context,
            "🏁 Vocabulary Run",
            "‹ Quit",
            {
                viewModel.saveRunnerProgressOnExit()
                navigate("arcade")
            },
            UiKit.pill(
                context,
                "${viewModel.runnerDistance} m",
                UiKit.color(context, R.color.zone_green_soft),
                UiKit.color(context, R.color.zone_green_text)
            )
        )
    )

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.pill(
                context,
                "🏆 Best: ${viewModel.runnerBestDistance} m",
                UiKit.color(context, R.color.brand_gold_soft),
                UiKit.color(context, R.color.status_warning_text)
            ),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        addView(
            UiKit.pill(
                context,
                "❤️".repeat(viewModel.hearts.coerceAtLeast(0)).ifEmpty { "💔" },
                UiKit.color(context, R.color.status_error_bg),
                UiKit.color(context, R.color.status_error_text)
            )
        )
    })

    page.addView(UiKit.card(context, padding = 18).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        addView(UiKit.text(context, "Find the English word for", 13, UiKit.textSecondary(context), true, Gravity.CENTER))
        addView(UiKit.text(
            context,
            "🍎  ${viewModel.currentWord.vietnamese.uppercase()}",
            26,
            UiKit.textPrimary(context),
            true,
            Gravity.CENTER
        ))
    })

    val runnerOptions = viewModel.words.asSequence()
        .filter { it.english != viewModel.currentWord.english }
        .map { it.english.uppercase() }
        .distinct()
        .take(2)
        .toList()
        .let { (it + viewModel.currentWord.english.uppercase()).shuffled(kotlin.random.Random(viewModel.activeWordIndex)) }
    val laneLabels = listOf(
        runnerOptions.getOrElse(0) { viewModel.currentWord.english.uppercase() },
        viewModel.currentWord.english.uppercase(),
        runnerOptions.getOrElse(1) { viewModel.currentWord.english.uppercase() }
    )

    page.addView(UiKit.row(context, 8).apply {
        laneLabels.forEachIndexed { lane, label ->
            val activeLane = lane == viewModel.runnerLane
            val bg = if (activeLane) UiKit.color(context, R.color.brand_gold_soft) else UiKit.surfaceCard(context)
            val border = if (activeLane) UiKit.color(context, R.color.brand_gold) else UiKit.cardBorder(context)
            addView(UiKit.card(context, bg, 10).apply {
                gravity = Gravity.CENTER
                UiKit.outlinedBackground(this, bg, border, 18, if (activeLane) 2 else 1)
                addView(UiKit.text(context, "🚧", 24, gravity = Gravity.CENTER))
                addView(UiKit.text(context, label, 12, UiKit.textPrimary(context), true, Gravity.CENTER))
            }, LinearLayout.LayoutParams(0, UiKit.dp(context, 92), 1f))
        }
    })

    page.addView(UiKit.column(context, 4).apply {
        gravity = Gravity.CENTER
        setPadding(0, UiKit.dp(context, 12), 0, UiKit.dp(context, 12))
        UiKit.gradient(
            this,
            intArrayOf(UiKit.color(context, R.color.zone_green_soft), UiKit.color(context, R.color.status_success_bg)),
            24
        )
        addView(UiKit.text(context, "🌲      🌿       🌳       🌿      🌲", 22, UiKit.color(context, R.color.zone_green), gravity = Gravity.CENTER))
        addView(UiKit.text(context, "━━━━━━ 🛣️ ━━━━━━", 22, UiKit.textPrimary(context), true, Gravity.CENTER))
        addView(UiKit.text(context, "           🏃🏻‍♂️", 40))
        addView(UiKit.text(context, "🌳      🍃       🌲       🍃      🌳", 22, UiKit.color(context, R.color.zone_green), gravity = Gravity.CENTER))
    })

    page.addView(UiKit.text(context, "Choose a lane", 13, UiKit.textSecondary(context), true, Gravity.CENTER))
    page.addView(UiKit.row(context, 10).apply {
        addView(UiKit.gradientButton(
            context,
            "⬅ Left",
            UiKit.color(context, R.color.zone_blue),
            UiKit.color(context, R.color.zone_blue_end),
            Color.WHITE
        ) {
            viewModel.moveRunner(0)
            navigate("runner")
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 56), 1f))
        addView(UiKit.gradientButton(
            context,
            "⬆ Middle",
            UiKit.color(context, R.color.zone_green),
            UiKit.color(context, R.color.zone_green_end),
            Color.WHITE
        ) {
            viewModel.moveRunner(1)
            if (viewModel.runnerDistance >= 150) viewModel.completeGame("Vocabulary Run")
            navigate("runner")
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 56), 1f))
        addView(UiKit.gradientButton(
            context,
            "Right ➡",
            UiKit.color(context, R.color.zone_orange),
            UiKit.color(context, R.color.zone_orange_end),
            Color.WHITE
        ) {
            viewModel.moveRunner(2)
            navigate("runner")
        }, LinearLayout.LayoutParams(0, UiKit.dp(context, 56), 1f))
    })

    if (viewModel.feedback.isNotBlank()) {
        page.addView(
            UiKit.pill(
                context,
                viewModel.feedback,
                UiKit.color(context, R.color.status_success_bg),
                UiKit.color(context, R.color.status_success_text)
            )
        )
    }
    page.addView(UiKit.text(context, viewModel.vocabularyMessage, 11, UiKit.textMuted(context), gravity = Gravity.CENTER))
    return UiKit.scrollContent(context, page)
}
