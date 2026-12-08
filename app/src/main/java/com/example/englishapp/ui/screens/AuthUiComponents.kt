package com.example.englishapp.ui.screens

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.englishapp.ui.UiKit

internal object AuthPalette {
    const val INK = 0xFF1A2E44.toInt()
    const val SUBTLE = 0xFF607890.toInt()
    const val HINT = 0xFF91A5B9.toInt()
    const val SURFACE = 0xFFFFFFFF.toInt()
    const val INPUT_BG = 0xFFF5F9FE.toInt()
    const val INPUT_BORDER = 0xFFD9E6F2.toInt()
    const val INPUT_FOCUS_BORDER = 0xFF44A6F4.toInt()
    const val CARD_BORDER = 0xFFE3EEF8.toInt()
    const val PRIMARY_START = 0xFFFFD24C.toInt()
    const val PRIMARY_END = 0xFFFF9B26.toInt()
    const val PRIMARY_TEXT = 0xFF1E2D3D.toInt()
    const val SECONDARY_BG = 0xFFEEF6FF.toInt()
    const val SECONDARY_BORDER = 0xFFCFE4FA.toInt()
    const val SECONDARY_TEXT = 0xFF2573C2.toInt()
    const val ACCENT_PURPLE = 0xFF7B5CE6.toInt()
    const val ACCENT_PURPLE_BG = 0xFFF2EEFF.toInt()
    const val ERROR_BG = 0xFFFFF1F2.toInt()
    const val ERROR_BORDER = 0xFFFECDD3.toInt()
    const val ERROR_TEXT = 0xFFBE123C.toInt()
    const val SUCCESS_TEXT = 0xFF1F9D68.toInt()
    const val DIVIDER = 0xFFE6EEF6.toInt()
}

internal class AuthInputHandle(
    val container: LinearLayout,
    val editText: EditText,
    val helperText: TextView
)

internal class AuthErrorBanner(
    val container: LinearLayout,
    private val messageView: TextView
) {
    fun show(message: String) {
        if (message.isBlank()) {
            hide()
            return
        }
        messageView.text = message
        container.visibility = View.VISIBLE
    }

    fun hide() {
        messageView.text = ""
        container.visibility = View.GONE
    }
}

private class AuthBackdropView(context: Context) : View(context) {
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sparklePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x88FFFFFF.toInt()
        style = Paint.Style.FILL
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bgPaint.shader = LinearGradient(
            0f, 0f, w * 0.4f, h.toFloat(),
            intArrayOf(0xFFE3F2FF.toInt(), 0xFFF4F8FF.toInt(), 0xFFFFFFFF.toInt()),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        circlePaint.color = 0x4566B8FF.toInt()
        canvas.drawCircle(w * 0.9f, h * 0.08f, w * 0.34f, circlePaint)

        circlePaint.color = 0x359774E5.toInt()
        canvas.drawCircle(w * 0.08f, h * 0.22f, w * 0.25f, circlePaint)

        circlePaint.color = 0x30FFD24C.toInt()
        canvas.drawCircle(w * 0.88f, h * 0.86f, w * 0.3f, circlePaint)

        circlePaint.color = 0x2843BE85.toInt()
        canvas.drawCircle(w * 0.12f, h * 0.92f, w * 0.22f, circlePaint)

        val dots = listOf(
            Triple(w * 0.18f, h * 0.10f, 5f),
            Triple(w * 0.78f, h * 0.17f, 4f),
            Triple(w * 0.30f, h * 0.05f, 3.5f),
            Triple(w * 0.65f, h * 0.07f, 5.5f)
        )
        dots.forEach { (dx, dy, r) ->
            canvas.drawCircle(dx, dy, UiKit.dp(context, r.toInt()).toFloat(), sparklePaint)
        }
    }
}

internal fun authScreenScaffold(
    context: Context,
    buildContent: (LinearLayout) -> Unit
): View {
    val root = FrameLayout(context)
    root.addView(AuthBackdropView(context), FrameLayout.LayoutParams(-1, -1))

    val outer = UiKit.column(context).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(UiKit.dp(context, 20), UiKit.dp(context, 20), UiKit.dp(context, 20), UiKit.dp(context, 28))
    }

    val contentColumn = UiKit.column(context, 16).apply {
        gravity = Gravity.CENTER_HORIZONTAL
    }
    buildContent(contentColumn)

    val maxWidthPx = UiKit.dp(context, 440)
    val screenWidth = context.resources.displayMetrics.widthPixels - UiKit.dp(context, 40)
    val columnWidth = minOf(maxWidthPx, screenWidth.coerceAtLeast(UiKit.dp(context, 260)))
    outer.addView(contentColumn, LinearLayout.LayoutParams(columnWidth, -2))

    val scroll = ScrollView(context).apply {
        isFillViewport = true
        clipToPadding = false
        setBackgroundColor(Color.TRANSPARENT)
        overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        addView(outer, FrameLayout.LayoutParams(-1, -2))
    }
    root.addView(scroll, FrameLayout.LayoutParams(-1, -1))

    contentColumn.alpha = 0f
    contentColumn.translationY = UiKit.dp(context, 16).toFloat()
    contentColumn.animate()
        .alpha(1f)
        .translationY(0f)
        .setDuration(280L)
        .setInterpolator(DecelerateInterpolator())
        .start()

    return root
}

internal fun authHeroHeader(
    context: Context,
    badgeLabel: String,
    title: String,
    subtitle: String,
    emoji: String = "🦉"
): LinearLayout = UiKit.column(context, 8).apply {
    gravity = Gravity.CENTER_HORIZONTAL
    setPadding(0, UiKit.dp(context, 6), 0, UiKit.dp(context, 4))

    val mascotRing = FrameLayout(context).apply {
        val ringSize = UiKit.dp(context, 84)
        layoutParams = LinearLayout.LayoutParams(ringSize, ringSize)
        background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0xFFFFF0B8.toInt(), 0xFFFFD86B.toInt())
        ).apply {
            shape = GradientDrawable.OVAL
            setStroke(UiKit.dp(context, 3), Color.WHITE)
        }
        elevation = UiKit.dp(context, 6).toFloat()
        applySoftShadow(this, 0x33FF9B26)
        addView(
            UiKit.text(context, emoji, 40, gravity = Gravity.CENTER),
            FrameLayout.LayoutParams(-1, -1)
        )
    }
    addView(mascotRing)

    addView(UiKit.pill(context, badgeLabel, AuthPalette.ACCENT_PURPLE_BG, AuthPalette.ACCENT_PURPLE).apply {
        textSize = 11f
        letterSpacing = 0.06f
        setPadding(UiKit.dp(context, 12), UiKit.dp(context, 5), UiKit.dp(context, 12), UiKit.dp(context, 5))
    })

    addView(UiKit.text(context, title, 26, AuthPalette.INK, true, Gravity.CENTER).apply {
        letterSpacing = -0.02f
    })

    addView(UiKit.text(context, subtitle, 14, AuthPalette.SUBTLE, false, Gravity.CENTER).apply {
        setLineSpacing(UiKit.dp(context, 2).toFloat(), 1.15f)
    })
}

internal fun authCard(context: Context): LinearLayout = UiKit.column(context, 14).apply {
    setPadding(UiKit.dp(context, 20), UiKit.dp(context, 22), UiKit.dp(context, 20), UiKit.dp(context, 22))
    background = GradientDrawable().apply {
        setColor(AuthPalette.SURFACE)
        cornerRadius = UiKit.dp(context, 28).toFloat()
        setStroke(UiKit.dp(context, 1), AuthPalette.CARD_BORDER)
    }
    elevation = UiKit.dp(context, 8).toFloat()
    applySoftShadow(this, 0x1F1A2E44)
}

internal fun authInputField(
    context: Context,
    label: String,
    hint: String,
    leadingIcon: String,
    isPin: Boolean = false,
    maxLength: Int = if (isPin) 12 else 32,
    imeAction: Int = EditorInfo.IME_ACTION_NEXT,
    helper: String = "",
    focusColor: Int = AuthPalette.INPUT_FOCUS_BORDER
): AuthInputHandle {
    val wrapper = UiKit.column(context, 5)

    wrapper.addView(UiKit.text(context, label, 13, AuthPalette.INK, true).apply {
        setPadding(UiKit.dp(context, 2), 0, 0, 0)
    })

    fun fieldDrawable(focused: Boolean): GradientDrawable = GradientDrawable().apply {
        setColor(if (focused) Color.WHITE else AuthPalette.INPUT_BG)
        cornerRadius = UiKit.dp(context, 16).toFloat()
        setStroke(
            UiKit.dp(context, if (focused) 2 else 1),
            if (focused) focusColor else AuthPalette.INPUT_BORDER
        )
    }

    var pinVisible = false
    val inputRow = UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        background = fieldDrawable(false)
        setPadding(UiKit.dp(context, 12), UiKit.dp(context, 4), UiKit.dp(context, 10), UiKit.dp(context, 4))
    }

    val iconBadge = UiKit.text(context, leadingIcon, 16, gravity = Gravity.CENTER).apply {
        val badgeSize = UiKit.dp(context, 32)
        layoutParams = LinearLayout.LayoutParams(badgeSize, badgeSize)
        UiKit.background(this, 0xFFEAF3FC.toInt(), 10)
    }
    inputRow.addView(iconBadge)

    val roundedTypeface = Typeface.create("sans-serif-rounded", Typeface.NORMAL)
    val editText = EditText(context).apply {
        this.hint = hint
        textSize = 15f
        setTextColor(AuthPalette.INK)
        setHintTextColor(AuthPalette.HINT)
        typeface = roundedTypeface
        background = null
        setSingleLine(true)
        filters = arrayOf(InputFilter.LengthFilter(maxLength))
        imeOptions = imeAction
        inputType = if (isPin) {
            InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }
        setPadding(UiKit.dp(context, 2), UiKit.dp(context, 10), UiKit.dp(context, 4), UiKit.dp(context, 10))
        setOnFocusChangeListener { _, hasFocus ->
            inputRow.background = fieldDrawable(hasFocus)
        }
    }
    inputRow.addView(editText, LinearLayout.LayoutParams(0, UiKit.dp(context, 46), 1f))

    if (isPin) {
        val toggleBtn = UiKit.text(context, "Show", 12, AuthPalette.SECONDARY_TEXT, true, Gravity.CENTER).apply {
            UiKit.background(this, 0xFFE8F2FC.toInt(), 10)
            setPadding(UiKit.dp(context, 10), UiKit.dp(context, 6), UiKit.dp(context, 10), UiKit.dp(context, 6))
            isClickable = true
            isFocusable = true
            setOnClickListener {
                pinVisible = !pinVisible
                val cursor = editText.selectionStart.coerceAtLeast(0)
                editText.inputType = if (pinVisible) {
                    InputType.TYPE_CLASS_NUMBER
                } else {
                    InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
                }
                editText.typeface = roundedTypeface
                editText.setSelection(minOf(cursor, editText.text?.length ?: 0))
                text = if (pinVisible) "Hide" else "Show"
            }
        }
        inputRow.addView(toggleBtn)
    }

    wrapper.addView(inputRow, LinearLayout.LayoutParams(-1, -2))

    val helperView = UiKit.text(context, helper, 11, AuthPalette.SUBTLE).apply {
        setPadding(UiKit.dp(context, 4), 0, 0, 0)
        visibility = if (helper.isBlank()) View.GONE else View.VISIBLE
    }
    wrapper.addView(helperView)

    return AuthInputHandle(wrapper, editText, helperView)
}

internal fun authErrorBanner(context: Context): AuthErrorBanner {
    val textView = UiKit.text(context, "", 12, AuthPalette.ERROR_TEXT, true).apply {
        setLineSpacing(UiKit.dp(context, 1).toFloat(), 1.15f)
    }
    val banner = UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        visibility = View.GONE
        setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
        background = GradientDrawable().apply {
            setColor(AuthPalette.ERROR_BG)
            cornerRadius = UiKit.dp(context, 14).toFloat()
            setStroke(UiKit.dp(context, 1), AuthPalette.ERROR_BORDER)
        }
        addView(UiKit.text(context, "⚠️", 14))
        addView(textView, LinearLayout.LayoutParams(0, -2, 1f))
    }
    return AuthErrorBanner(banner, textView)
}

internal fun authPrimaryButton(
    context: Context,
    title: String,
    onClick: () -> Unit
): TextView = UiKit.text(context, title, 16, AuthPalette.PRIMARY_TEXT, true, Gravity.CENTER).apply {
    val shape = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        intArrayOf(AuthPalette.PRIMARY_START, AuthPalette.PRIMARY_END)
    ).apply {
        cornerRadius = UiKit.dp(context, 18).toFloat()
        setStroke(UiKit.dp(context, 1), 0x33FFFFFF)
    }
    background = RippleDrawable(ColorStateList.valueOf(0x24000000), shape, null)
    elevation = UiKit.dp(context, 5).toFloat()
    applySoftShadow(this, 0x44FF9B26)
    layoutParams = LinearLayout.LayoutParams(-1, UiKit.dp(context, 52))
    isClickable = true
    isFocusable = true
    setOnClickListener { onClick() }
}

internal fun authSecondaryButton(
    context: Context,
    title: String,
    bgColor: Int = AuthPalette.SECONDARY_BG,
    borderColor: Int = AuthPalette.SECONDARY_BORDER,
    textColor: Int = AuthPalette.SECONDARY_TEXT,
    onClick: () -> Unit
): TextView = UiKit.text(context, title, 15, textColor, true, Gravity.CENTER).apply {
    val shape = GradientDrawable().apply {
        setColor(bgColor)
        cornerRadius = UiKit.dp(context, 16).toFloat()
        setStroke(UiKit.dp(context, 1), borderColor)
    }
    background = RippleDrawable(ColorStateList.valueOf(0x182573C2), shape, null)
    layoutParams = LinearLayout.LayoutParams(-1, UiKit.dp(context, 48))
    isClickable = true
    isFocusable = true
    setOnClickListener { onClick() }
}

internal fun authDividerWithLabel(context: Context, label: String): LinearLayout =
    UiKit.row(context, 10).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, UiKit.dp(context, 2), 0, UiKit.dp(context, 2))
        addView(View(context).apply { setBackgroundColor(AuthPalette.DIVIDER) }, LinearLayout.LayoutParams(0, UiKit.dp(context, 1), 1f))
        addView(UiKit.text(context, label, 12, AuthPalette.HINT, true))
        addView(View(context).apply { setBackgroundColor(AuthPalette.DIVIDER) }, LinearLayout.LayoutParams(0, UiKit.dp(context, 1), 1f))
    }

internal fun authFooterSwitch(
    context: Context,
    prompt: String,
    actionText: String,
    onClick: () -> Unit
): LinearLayout = UiKit.row(context, 6).apply {
    gravity = Gravity.CENTER
    setPadding(UiKit.dp(context, 8), UiKit.dp(context, 6), UiKit.dp(context, 8), UiKit.dp(context, 6))
    addView(UiKit.text(context, prompt, 14, AuthPalette.SUBTLE))
    addView(UiKit.text(context, actionText, 14, AuthPalette.ACCENT_PURPLE, true).apply {
        isClickable = true
        isFocusable = true
        setPadding(UiKit.dp(context, 4), UiKit.dp(context, 4), UiKit.dp(context, 4), UiKit.dp(context, 4))
        setOnClickListener { onClick() }
    })
}

private fun applySoftShadow(view: View, shadowColor: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        view.outlineSpotShadowColor = shadowColor
        view.outlineAmbientShadowColor = shadowColor
    }
}
