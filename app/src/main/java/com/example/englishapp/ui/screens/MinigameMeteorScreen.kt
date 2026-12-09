package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

fun MinigameMeteorScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val spaceBg = UiKit.color(context, R.color.meteor_space_bg)
    val cardBg = UiKit.color(context, R.color.meteor_card_bg)
    val keyBg = UiKit.color(context, R.color.meteor_key_bg)
    val mutedText = UiKit.color(context, R.color.meteor_text_muted)
    val gold = UiKit.color(context, R.color.brand_gold)

    val padH = UiKit.dimen(context, R.dimen.space_md)
    val page = UiKit.column(context, 12).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
        setBackgroundColor(spaceBg)
    }

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(UiKit.button(context, "‹ Quit", cardBg, Color.WHITE) {
            viewModel.saveMeteorProgressOnExit()
            navigate("arcade")
        }.apply {
            UiKit.applyRippleSurface(this, cardBg, 0x33FFFFFF, 14)
        })
        addView(UiKit.text(context, "☄️ Meteor Spelling", 18, Color.WHITE, true, Gravity.CENTER), LinearLayout.LayoutParams(0, -2, 1f))
        addView(UiKit.pill(context, "⭐ ${viewModel.score}", cardBg, gold))
    })

    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(UiKit.pill(context, "Wave 1", cardBg, Color.WHITE))
        addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        addView(UiKit.pill(context, "💚".repeat(viewModel.hearts.coerceAtLeast(0)).ifEmpty { "💔" }, cardBg, Color.WHITE))
    })

    page.addView(UiKit.text(context, "✦       ·        ✨       ·       ✦", 20, 0xFFAAA9FF.toInt(), gravity = Gravity.CENTER))
    page.addView(UiKit.text(context, "🔥☄️🔥", 48, gravity = Gravity.CENTER))

    page.addView(UiKit.card(context, cardBg, 18).apply {
        UiKit.outlinedBackground(this, cardBg, 0x33AAA9FF, 22, 1)
        addView(UiKit.text(context, "Translate:  ${viewModel.currentWord.vietnamese}", 16, Color.WHITE, true, Gravity.CENTER))
        val targetDisplay = viewModel.meteorTarget.mapIndexed { index, letter ->
            if (index < viewModel.meteorInput.length) letter.uppercaseChar() else '_'
        }.joinToString("  ")
        addView(UiKit.text(context, targetDisplay, 24, gold, true, Gravity.CENTER))
        if (viewModel.meteorInput.isNotEmpty()) {
            addView(UiKit.pill(context, viewModel.meteorInput.uppercase(), spaceBg, Color.WHITE))
        }
    })

    page.addView(UiKit.text(context, "Tap letters to destroy the meteor!", 13, mutedText, true, Gravity.CENTER))

    listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM").forEach { letters ->
        page.addView(UiKit.row(context, 4).apply {
            letters.forEach { letter ->
                addView(UiKit.button(context, letter.toString(), keyBg, Color.WHITE) {
                    viewModel.submitMeteorLetter(letter)
                    navigate("meteor")
                }.apply {
                    textSize = 14f
                    setPadding(0, 0, 0, 0)
                    UiKit.applyRippleSurface(this, keyBg, 0x22FFFFFF, 10)
                }, LinearLayout.LayoutParams(0, UiKit.dp(context, 44), 1f))
            }
        })
    }

    if (viewModel.feedback.isNotBlank()) {
        page.addView(UiKit.pill(context, viewModel.feedback, cardBg, gold))
    }
    page.addView(UiKit.text(context, viewModel.vocabularyMessage, 11, mutedText, gravity = Gravity.CENTER))

    return UiKit.scrollContent(context, page).apply {
        setBackgroundColor(spaceBg)
    }
}
