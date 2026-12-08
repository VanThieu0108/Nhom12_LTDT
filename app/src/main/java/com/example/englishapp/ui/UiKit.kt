package com.example.englishapp.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DimenRes
import androidx.core.content.ContextCompat
import com.example.englishapp.R

object UiKit {
    const val SKY = 0xFFF4F8FD.toInt()
    const val INK = 0xFF162B40.toInt()
    const val MUTED = 0xFF5E768E.toInt()
    const val BLUE = 0xFF3B9EFF.toInt()
    const val GREEN = 0xFF2EC27E.toInt()
    const val GOLD = 0xFFFFCA3A.toInt()
    const val PURPLE = 0xFF8B6CF6.toInt()
    const val ORANGE = 0xFFFF8B42.toInt()
    const val WHITE = Color.WHITE

    private const val UNSPECIFIED_COLOR = Int.MIN_VALUE

    fun color(context: Context, @ColorRes resId: Int): Int =
        ContextCompat.getColor(context, resId)

    fun dimen(context: Context, @DimenRes resId: Int): Int =
        context.resources.getDimensionPixelSize(resId)

    fun bgCanvas(context: Context): Int = color(context, R.color.bg_canvas)
    fun surfaceCard(context: Context): Int = color(context, R.color.surface_card)
    fun surfaceElevated(context: Context): Int = color(context, R.color.surface_elevated)
    fun surfaceInput(context: Context): Int = color(context, R.color.surface_input)
    fun cardBorder(context: Context): Int = color(context, R.color.card_border)
    fun dividerColor(context: Context): Int = color(context, R.color.surface_divider)
    fun textPrimary(context: Context): Int = color(context, R.color.text_primary)
    fun textSecondary(context: Context): Int = color(context, R.color.text_secondary)
    fun textMuted(context: Context): Int = color(context, R.color.text_muted)

    fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()

    fun column(context: Context, gap: Int = 0): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        if (gap > 0) {
            dividerDrawable = GradientDrawable().apply { setSize(1, dp(context, gap)); setColor(Color.TRANSPARENT) }
            showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
        }
    }

    fun row(context: Context, gap: Int = 0): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        if (gap > 0) {
            dividerDrawable = GradientDrawable().apply { setSize(dp(context, gap), 1); setColor(Color.TRANSPARENT) }
            showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
        }
    }

    fun text(
        context: Context,
        value: String,
        size: Int = 16,
        color: Int = UNSPECIFIED_COLOR,
        bold: Boolean = false,
        gravity: Int = Gravity.START or Gravity.CENTER_VERTICAL
    ): TextView = TextView(context).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(if (color == UNSPECIFIED_COLOR) textPrimary(context) else color)
        this.gravity = gravity
        typeface = Typeface.create("sans-serif-rounded", if (bold) Typeface.BOLD else Typeface.NORMAL)
        includeFontPadding = true
    }

    fun button(
        context: Context,
        title: String,
        color: Int = UNSPECIFIED_COLOR,
        textColor: Int = UNSPECIFIED_COLOR,
        onClick: () -> Unit
    ): TextView {
        val bg = if (color == UNSPECIFIED_COLOR) surfaceCard(context) else color
        val fg = if (textColor == UNSPECIFIED_COLOR) textPrimary(context) else textColor
        val stroke = if (color == UNSPECIFIED_COLOR || color == WHITE) cardBorder(context) else 0x22FFFFFF
        return text(context, title, 15, fg, true, Gravity.CENTER).apply {
            applyRippleSurface(this, bg, stroke, 18)
            elevation = dp(context, 2).toFloat()
            val padH = dimen(context, R.dimen.space_md)
            val padV = dimen(context, R.dimen.space_md)
            setPadding(padH, padV, padH, padV)
            isClickable = true
            isFocusable = true
            setOnClickListener { onClick() }
        }
    }

    fun gradientButton(
        context: Context,
        title: String,
        startColor: Int,
        endColor: Int,
        textColor: Int = WHITE,
        radiusDp: Int = 18,
        onClick: () -> Unit
    ): TextView = text(context, title, 15, textColor, true, Gravity.CENTER).apply {
        val shape = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(startColor, endColor)
        ).apply {
            cornerRadius = dp(context, radiusDp).toFloat()
            setStroke(dimen(context, R.dimen.stroke_thin), 0x28FFFFFF)
        }
        background = RippleDrawable(ColorStateList.valueOf(0x26000000), shape, null)
        elevation = dimen(context, R.dimen.elevation_card).toFloat()
        val padH = dimen(context, R.dimen.space_lg)
        val padV = dimen(context, R.dimen.space_md)
        setPadding(padH, padV, padH, padV)
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

    fun pill(context: Context, title: String, color: Int, textColor: Int = UNSPECIFIED_COLOR): TextView =
        text(context, title, 12, textColor, true, Gravity.CENTER).apply {
            background(this, color, 999)
            setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6))
        }

    fun card(context: Context, color: Int = UNSPECIFIED_COLOR, padding: Int = 16): LinearLayout =
        column(context, 8).apply {
            val bg = if (color == UNSPECIFIED_COLOR) surfaceCard(context) else color
            val border = if (color == UNSPECIFIED_COLOR || color == WHITE) cardBorder(context) else 0x1A000000
            setPadding(dp(context, padding), dp(context, padding), dp(context, padding), dp(context, padding))
            outlinedBackground(this, bg, border, 22)
            elevation = dimen(context, R.dimen.elevation_card).toFloat()
            applySoftShadow(this, 0x1A162B40)
        }

    fun spacer(context: Context, height: Int): View =
        View(context).apply { layoutParams = LinearLayout.LayoutParams(1, dp(context, height)) }

    fun divider(context: Context): View = View(context).apply {
        setBackgroundColor(dividerColor(context))
        layoutParams = LinearLayout.LayoutParams(-1, dimen(context, R.dimen.stroke_thin))
    }

    fun progressBar(
        context: Context,
        fraction: Float,
        fillColor: Int,
        trackColor: Int = surfaceElevated(context),
        heightDp: Int = 10
    ): LinearLayout {
        val clamped = fraction.coerceIn(0.02f, 1f)
        return LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            background(this, trackColor, 999)
            val heightPx = dp(context, heightDp)
            addView(
                View(context).apply { background(this, fillColor, 999) },
                LinearLayout.LayoutParams(0, heightPx, clamped)
            )
            if (clamped < 1f) {
                addView(
                    View(context),
                    LinearLayout.LayoutParams(0, heightPx, (1f - clamped).coerceAtLeast(0.001f))
                )
            }
        }
    }

    fun topBar(
        context: Context,
        title: String,
        backLabel: String = "‹",
        onBack: () -> Unit,
        trailing: View? = null
    ): LinearLayout = row(context, 10).apply {
        gravity = Gravity.CENTER_VERTICAL
        val backWidth = if (backLabel.length <= 2) dp(context, 44) else -2
        addView(
            button(context, backLabel, surfaceCard(context), textPrimary(context), onBack).apply {
                textSize = if (backLabel.length <= 2) 19f else 13f
                setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 8))
            },
            LinearLayout.LayoutParams(backWidth, dp(context, 42))
        )
        addView(
            text(context, title, 18, textPrimary(context), true, Gravity.CENTER),
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        if (trailing != null) {
            addView(trailing)
        } else {
            addView(View(context), LinearLayout.LayoutParams(dp(context, 44), 1))
        }
    }

    fun input(context: Context, hint: String, password: Boolean = false): EditText =
        EditText(context).apply {
            this.hint = hint
            textSize = 15f
            setTextColor(textPrimary(context))
            setHintTextColor(textMuted(context))
            typeface = Typeface.create("sans-serif-rounded", Typeface.NORMAL)
            inputType = if (password) {
                InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            } else {
                InputType.TYPE_CLASS_TEXT
            }
            setSingleLine(true)
            setPadding(dp(context, 14), dp(context, 9), dp(context, 14), dp(context, 9))
            outlinedBackground(this, surfaceInput(context), color(context, R.color.input_border), 16)
            layoutParams = LinearLayout.LayoutParams(-1, dp(context, 52))
        }

    fun background(view: View, color: Int, radius: Int) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(view.context, radius).toFloat()
        }
    }

    fun outlinedBackground(view: View, color: Int, borderColor: Int, radius: Int, strokeDp: Int = 1) {
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(view.context, radius).toFloat()
            setStroke(dp(view.context, strokeDp), borderColor)
        }
    }

    fun applyRippleSurface(
        view: View,
        color: Int,
        borderColor: Int,
        radius: Int,
        strokeDp: Int = 1
    ) {
        val shape = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(view.context, radius).toFloat()
            if (borderColor != Color.TRANSPARENT) {
                setStroke(dp(view.context, strokeDp), borderColor)
            }
        }
        view.background = RippleDrawable(ColorStateList.valueOf(0x22000000), shape, null)
    }

    fun gradient(view: View, colors: IntArray, radius: Int) {
        view.background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, colors).apply {
            cornerRadius = dp(view.context, radius).toFloat()
        }
    }

    fun applySoftShadow(view: View, shadowColor: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            view.outlineSpotShadowColor = shadowColor
            view.outlineAmbientShadowColor = shadowColor
        }
    }

    fun scrollContent(context: Context, content: LinearLayout): ScrollView =
        ScrollView(context).apply {
            clipToPadding = false
            isFillViewport = true
            setBackgroundColor(bgCanvas(context))
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            setPadding(0, 0, 0, 0)
            addView(content)
        }
}
