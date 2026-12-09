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
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit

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
        color = 0x55FFFFFF
        style = Paint.Style.FILL
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        bgPaint.shader = LinearGradient(
            0f, 0f, w * 0.4f, h.toFloat(),
            intArrayOf(
                UiKit.color(context, R.color.auth_grad_top),
                UiKit.color(context, R.color.auth_grad_mid),
                UiKit.color(context, R.color.auth_grad_bottom)
            ),
            floatArrayOf(0f, 0.52f, 1f),
            Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawRect(0f, 0f, w, h, bgPaint)

        circlePaint.color = 0x333B9EFF
        canvas.drawCircle(w * 0.9f, h * 0.08f, w * 0.34f, circlePaint)

        circlePaint.color = 0x2B8B6CF6
        canvas.drawCircle(w * 0.08f, h * 0.22f, w * 0.25f, circlePaint)

        circlePaint.color = 0x26FFCA3A
        canvas.drawCircle(w * 0.88f, h * 0.86f, w * 0.3f, circlePaint)

        circlePaint.color = 0x222EC27E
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

    val padH = UiKit.dimen(context, R.dimen.space_xl)
    val padB = UiKit.dimen(context, R.dimen.space_2xl)
    val outer = UiKit.column(context).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(padH, padH, padH, padB)
    }

    val contentColumn = UiKit.column(context, 16).apply {
        gravity = Gravity.CENTER_HORIZONTAL
    }
    buildContent(contentColumn)

    val maxWidthPx = UiKit.dp(context, 440)
    val screenWidth = context.resources.displayMetrics.widthPixels - padH * 2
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
        .setDuration(260L)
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
    setPadding(0, UiKit.dimen(context, R.dimen.space_xs), 0, UiKit.dimen(context, R.dimen.space_xs))

    val mascotRing = FrameLayout(context).apply {
        val ringSize = UiKit.dp(context, 84)
        layoutParams = LinearLayout.LayoutParams(ringSize, ringSize)
        background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(0xFFFFF0B8.toInt(), UiKit.color(context, R.color.brand_gold))
        ).apply {
            shape = GradientDrawable.OVAL
            setStroke(UiKit.dp(context, 3), UiKit.surfaceCard(context))
        }
        elevation = UiKit.dimen(context, R.dimen.elevation_hero).toFloat()
        UiKit.applySoftShadow(this, 0x33FF9624)
        addView(
            UiKit.text(context, emoji, 40, gravity = Gravity.CENTER),
            FrameLayout.LayoutParams(-1, -1)
        )
    }
    addView(mascotRing)

    addView(
        UiKit.pill(
            context,
            badgeLabel,
            UiKit.color(context, R.color.zone_purple_soft),
            UiKit.color(context, R.color.zone_purple_text)
        ).apply {
            textSize = 11f
            letterSpacing = 0.06f
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 5), UiKit.dp(context, 12), UiKit.dp(context, 5))
        }
    )

    addView(UiKit.text(context, title, 26, UiKit.textPrimary(context), true, Gravity.CENTER).apply {
        letterSpacing = -0.02f
    })

    addView(UiKit.text(context, subtitle, 14, UiKit.textSecondary(context), false, Gravity.CENTER).apply {
        setLineSpacing(UiKit.dp(context, 2).toFloat(), 1.15f)
    })
}

internal fun authCard(context: Context): LinearLayout = UiKit.column(context, 14).apply {
    val pad = UiKit.dimen(context, R.dimen.space_xl)
    setPadding(pad, UiKit.dimen(context, R.dimen.space_2xl), pad, UiKit.dimen(context, R.dimen.space_2xl))
    background = GradientDrawable().apply {
        setColor(UiKit.surfaceCard(context))
        cornerRadius = UiKit.dimen(context, R.dimen.radius_2xl).toFloat()
        setStroke(UiKit.dimen(context, R.dimen.stroke_thin), UiKit.cardBorder(context))
    }
    elevation = UiKit.dimen(context, R.dimen.elevation_hero).toFloat()
    UiKit.applySoftShadow(this, 0x1F162B40)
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
    focusColor: Int = UiKit.color(context, R.color.zone_blue)
): AuthInputHandle {
    val wrapper = UiKit.column(context, 5)

    wrapper.addView(UiKit.text(context, label, 13, UiKit.textPrimary(context), true).apply {
        setPadding(UiKit.dp(context, 2), 0, 0, 0)
    })

    fun fieldDrawable(focused: Boolean): GradientDrawable = GradientDrawable().apply {
        setColor(if (focused) UiKit.surfaceCard(context) else UiKit.surfaceInput(context))
        cornerRadius = UiKit.dimen(context, R.dimen.radius_md).toFloat()
        setStroke(
            if (focused) UiKit.dimen(context, R.dimen.stroke_focus) else UiKit.dimen(context, R.dimen.stroke_thin),
            if (focused) focusColor else UiKit.color(context, R.color.input_border)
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
        UiKit.background(this, UiKit.surfaceElevated(context), 10)
    }
    inputRow.addView(iconBadge)

    val roundedTypeface = Typeface.create("sans-serif-rounded", Typeface.NORMAL)
    val editText = EditText(context).apply {
        this.hint = hint
        textSize = 15f
        setTextColor(UiKit.textPrimary(context))
        setHintTextColor(UiKit.textMuted(context))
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
    inputRow.addView(editText, LinearLayout.LayoutParams(0, UiKit.dimen(context, R.dimen.input_height), 1f))

    if (isPin) {
        val toggleBtn = UiKit.text(
            context,
            "Show",
            12,
            UiKit.color(context, R.color.zone_blue_text),
            true,
            Gravity.CENTER
        ).apply {
            UiKit.background(this, UiKit.color(context, R.color.zone_blue_soft), 10)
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

    val helperView = UiKit.text(context, helper, 11, UiKit.textSecondary(context)).apply {
        setPadding(UiKit.dp(context, 4), 0, 0, 0)
        visibility = if (helper.isBlank()) View.GONE else View.VISIBLE
    }
    wrapper.addView(helperView)

    return AuthInputHandle(wrapper, editText, helperView)
}

internal fun authErrorBanner(context: Context): AuthErrorBanner {
    val textView = UiKit.text(context, "", 12, UiKit.color(context, R.color.status_error_text), true).apply {
        setLineSpacing(UiKit.dp(context, 1).toFloat(), 1.15f)
    }
    val banner = UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        visibility = View.GONE
        setPadding(UiKit.dp(context, 12), UiKit.dp(context, 10), UiKit.dp(context, 12), UiKit.dp(context, 10))
        background = GradientDrawable().apply {
            setColor(UiKit.color(context, R.color.status_error_bg))
            cornerRadius = UiKit.dimen(context, R.dimen.radius_sm).toFloat()
            setStroke(UiKit.dimen(context, R.dimen.stroke_thin), UiKit.color(context, R.color.status_error_border))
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
): TextView = UiKit.text(
    context,
    title,
    16,
    UiKit.color(context, R.color.on_brand_gold),
    true,
    Gravity.CENTER
).apply {
    val shape = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        intArrayOf(UiKit.color(context, R.color.brand_gold), UiKit.color(context, R.color.brand_gold_end))
    ).apply {
        cornerRadius = UiKit.dimen(context, R.dimen.radius_md).toFloat()
        setStroke(UiKit.dimen(context, R.dimen.stroke_thin), 0x33FFFFFF)
    }
    background = RippleDrawable(ColorStateList.valueOf(0x24000000), shape, null)
    elevation = UiKit.dimen(context, R.dimen.elevation_card).toFloat()
    UiKit.applySoftShadow(this, 0x44FF9624)
    layoutParams = LinearLayout.LayoutParams(-1, UiKit.dimen(context, R.dimen.button_height_lg))
    isClickable = true
    isFocusable = true
    setOnClickListener { onClick() }
}

internal fun authSecondaryButton(
    context: Context,
    title: String,
    bgColor: Int = UiKit.color(context, R.color.zone_blue_soft),
    borderColor: Int = UiKit.color(context, R.color.zone_blue_border),
    textColor: Int = UiKit.color(context, R.color.zone_blue_text),
    onClick: () -> Unit
): TextView = UiKit.text(context, title, 15, textColor, true, Gravity.CENTER).apply {
    val shape = GradientDrawable().apply {
        setColor(bgColor)
        cornerRadius = UiKit.dimen(context, R.dimen.radius_md).toFloat()
        setStroke(UiKit.dimen(context, R.dimen.stroke_thin), borderColor)
    }
    background = RippleDrawable(ColorStateList.valueOf(0x182573C2), shape, null)
    layoutParams = LinearLayout.LayoutParams(-1, UiKit.dimen(context, R.dimen.button_height_md))
    isClickable = true
    isFocusable = true
    setOnClickListener { onClick() }
}

internal fun authDividerWithLabel(context: Context, label: String): LinearLayout =
    UiKit.row(context, 10).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, UiKit.dp(context, 2), 0, UiKit.dp(context, 2))
        addView(View(context).apply { setBackgroundColor(UiKit.dividerColor(context)) }, LinearLayout.LayoutParams(0, UiKit.dimen(context, R.dimen.stroke_thin), 1f))
        addView(UiKit.text(context, label, 12, UiKit.textMuted(context), true))
        addView(View(context).apply { setBackgroundColor(UiKit.dividerColor(context)) }, LinearLayout.LayoutParams(0, UiKit.dimen(context, R.dimen.stroke_thin), 1f))
    }

internal fun authFooterSwitch(
    context: Context,
    prompt: String,
    actionText: String,
    onClick: () -> Unit
): LinearLayout = UiKit.row(context, 6).apply {
    gravity = Gravity.CENTER
    setPadding(UiKit.dp(context, 8), UiKit.dp(context, 6), UiKit.dp(context, 8), UiKit.dp(context, 6))
    addView(UiKit.text(context, prompt, 14, UiKit.textSecondary(context)))
    addView(UiKit.text(context, actionText, 14, UiKit.color(context, R.color.zone_purple_text), true).apply {
        isClickable = true
        isFocusable = true
        setPadding(UiKit.dp(context, 4), UiKit.dp(context, 4), UiKit.dp(context, 4), UiKit.dp(context, 4))
        setOnClickListener { onClick() }
    })
}
