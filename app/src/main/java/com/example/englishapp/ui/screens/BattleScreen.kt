package com.example.englishapp.ui.screens

import android.content.Context
import android.view.Gravity
import android.view.View
import com.example.englishapp.R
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
            "⚔️  ARENA RESULT",
            UiKit.color(context, R.color.zone_purple_soft),
            UiKit.color(context, R.color.zone_purple_text)
        )
    )
    page.addView(UiKit.text(context, "Great effort, Explorer!", 24, UiKit.textPrimary(context), true, Gravity.CENTER))

    page.addView(UiKit.card(context, UiKit.color(context, R.color.zone_purple_soft), 24).apply {
        gravity = Gravity.CENTER
        UiKit.outlinedBackground(
            this,
            UiKit.color(context, R.color.zone_purple_soft),
            UiKit.color(context, R.color.zone_purple),
            24,
            1
        )
        addView(UiKit.text(context, "🧑🏻‍🚀   VS   🐲", 40, gravity = Gravity.CENTER))
        addView(
            UiKit.pill(
                context,
                "🪙  +10 battle coins earned!",
                UiKit.color(context, R.color.brand_gold_soft),
                UiKit.color(context, R.color.status_warning_text)
            )
        )
        addView(UiKit.text(context, "Total coins: ${viewModel.user.coins}", 14, UiKit.textSecondary(context), true, Gravity.CENTER))
    })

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
    return UiKit.scrollContent(context, page)
}
