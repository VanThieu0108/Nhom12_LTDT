package com.example.englishapp.ui.screens

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit

fun RegisterScreen(
    context: Context,
    register: (String, String, String, (String?) -> Unit) -> Unit,
    navigate: (String) -> Unit
): View = authScreenScaffold(context) { page ->
    var isSubmitting = false

    page.addView(
        UiKit.row(context).apply {
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            addView(
                authSecondaryButton(
                    context = context,
                    title = "‹  Back to Sign In",
                    bgColor = UiKit.surfaceCard(context),
                    borderColor = UiKit.cardBorder(context),
                    textColor = UiKit.textPrimary(context)
                ) { if (!isSubmitting) navigate("login") }.apply {
                    textSize = 13f
                    setPadding(UiKit.dp(context, 14), UiKit.dp(context, 8), UiKit.dp(context, 14), UiKit.dp(context, 8))
                    layoutParams = LinearLayout.LayoutParams(-2, UiKit.dp(context, 38))
                }
            )
        },
        LinearLayout.LayoutParams(-1, -2)
    )

    page.addView(
        authHeroHeader(
            context = context,
            badgeLabel = "✨ NEW EXPLORER PASS",
            title = "Join the Adventure!",
            subtitle = "Pick your explorer name and set a secret numeric PIN to save your progress."
        )
    )

    val card = authCard(context)
    val nameField = authInputField(
        context = context,
        label = "Explorer Name",
        hint = "Choose a fun explorer name",
        leadingIcon = "🧑🏻‍🚀",
        isPin = false,
        imeAction = EditorInfo.IME_ACTION_NEXT,
        helper = "At least 2 characters (letters, numbers, spaces).",
        focusColor = UiKit.color(context, R.color.zone_purple)
    )
    val pinField = authInputField(
        context = context,
        label = "Secret PIN",
        hint = "4–12 numbers",
        leadingIcon = "🔒",
        isPin = true,
        imeAction = EditorInfo.IME_ACTION_NEXT,
        helper = "Use 4 to 12 digits that are easy for you to remember.",
        focusColor = UiKit.color(context, R.color.zone_purple)
    )
    val confirmField = authInputField(
        context = context,
        label = "Confirm Secret PIN",
        hint = "Re-enter your PIN",
        leadingIcon = "🛡️",
        isPin = true,
        imeAction = EditorInfo.IME_ACTION_DONE,
        helper = "Re-enter your PIN to confirm.",
        focusColor = UiKit.color(context, R.color.zone_purple)
    )

    val matchWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        override fun afterTextChanged(s: Editable?) {
            val pin = pinField.editText.text.toString()
            val confirm = confirmField.editText.text.toString()
            when {
                confirm.isEmpty() -> {
                    confirmField.helperText.text = "Re-enter your PIN to confirm."
                    confirmField.helperText.setTextColor(UiKit.textSecondary(context))
                }
                pin == confirm && pin.length >= 4 -> {
                    confirmField.helperText.text = "✓ PINs match"
                    confirmField.helperText.setTextColor(UiKit.color(context, R.color.status_success_text))
                }
                pin != confirm -> {
                    confirmField.helperText.text = "PINs do not match yet"
                    confirmField.helperText.setTextColor(UiKit.color(context, R.color.status_error_text))
                }
                else -> {
                    confirmField.helperText.text = "PIN must be at least 4 digits"
                    confirmField.helperText.setTextColor(UiKit.textSecondary(context))
                }
            }
        }
    }
    pinField.editText.addTextChangedListener(matchWatcher)
    confirmField.editText.addTextChangedListener(matchWatcher)

    val errorBanner = authErrorBanner(context)
    lateinit var createBtn: TextView

    fun setSubmitting(loading: Boolean) {
        isSubmitting = loading
        createBtn.isEnabled = !loading
        createBtn.alpha = if (loading) 0.72f else 1f
        createBtn.text = if (loading) "Creating account..." else "Create Account  ✨"
    }

    fun submitRegister() {
        if (isSubmitting) return
        errorBanner.hide()
        setSubmitting(true)
        register(
            nameField.editText.text.toString(),
            pinField.editText.text.toString(),
            confirmField.editText.text.toString()
        ) { result ->
            setSubmitting(false)
            if (result == null) {
                navigate("home")
            } else {
                errorBanner.show(result)
            }
        }
    }

    confirmField.editText.setOnEditorActionListener { _, actionId, _ ->
        if (actionId == EditorInfo.IME_ACTION_DONE) {
            submitRegister()
            true
        } else {
            false
        }
    }

    createBtn = authPrimaryButton(context, "Create Account  ✨") { submitRegister() }

    card.addView(nameField.container)
    card.addView(pinField.container)
    card.addView(confirmField.container)
    card.addView(errorBanner.container)
    card.addView(createBtn)
    page.addView(card, LinearLayout.LayoutParams(-1, -2))

    page.addView(
        authFooterSwitch(
            context = context,
            prompt = "Already an explorer?",
            actionText = "Sign In →"
        ) {
            if (!isSubmitting) navigate("login")
        }
    )

    page.addView(
        UiKit.text(
            context,
            "🔒  Your PIN is stored safely on our server.",
            12,
            UiKit.textMuted(context),
            gravity = Gravity.CENTER
        ).apply {
            setPadding(0, UiKit.dp(context, 2), 0, UiKit.dp(context, 4))
        }
    )
}
