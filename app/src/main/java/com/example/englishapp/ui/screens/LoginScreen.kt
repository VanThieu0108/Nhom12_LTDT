package com.example.englishapp.ui.screens

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import android.widget.TextView
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.AuthViewModel

fun LoginScreen(
    context: Context,
    login: (String, String, (String?) -> Unit) -> Unit,
    navigate: (String) -> Unit
): View = authScreenScaffold(context) { page ->
    page.addView(
        authHeroHeader(
            context = context,
            badgeLabel = "✨ KIDS ENGLISH ADVENTURE",
            title = "Welcome Back!",
            subtitle = "Sign in with your Explorer Name & PIN to continue your island journey."
        )
    )

    val card = authCard(context)
    val nameField = authInputField(
        context = context,
        label = "Explorer Name",
        hint = "e.g. Mia Explorer",
        leadingIcon = "🧑🏻‍🚀",
        isPin = false,
        imeAction = EditorInfo.IME_ACTION_NEXT
    )
    val pinField = authInputField(
        context = context,
        label = "Secret PIN",
        hint = "Enter your 4–12 digit PIN",
        leadingIcon = "🔒",
        isPin = true,
        imeAction = EditorInfo.IME_ACTION_DONE
    )
    val errorBanner = authErrorBanner(context)

    var isSubmitting = false
    lateinit var submitBtn: TextView
    lateinit var guestBtn: TextView

    fun setSubmitting(loading: Boolean) {
        isSubmitting = loading
        submitBtn.isEnabled = !loading
        guestBtn.isEnabled = !loading
        submitBtn.alpha = if (loading) 0.72f else 1f
        submitBtn.text = if (loading) "Signing in..." else "Start Adventure!  🚀"
    }

    fun submitLogin() {
        if (isSubmitting) return
        errorBanner.hide()
        setSubmitting(true)
        login(nameField.editText.text.toString(), pinField.editText.text.toString()) { result ->
            setSubmitting(false)
            when (result) {
                null -> navigate("home")
                AuthViewModel.ACCOUNT_LOCKED_SIGNAL -> {
                    errorBanner.show("🔒 Tài khoản của bạn hiện đang bị khóa. Hãy liên hệ với Admin để mở khóa.")
                    showAccountLockedDialog(context)
                }
                else -> errorBanner.show(result)
            }
        }
    }

    pinField.editText.setOnEditorActionListener { _, actionId, _ ->
        if (actionId == EditorInfo.IME_ACTION_DONE) {
            submitLogin()
            true
        } else {
            false
        }
    }

    submitBtn = authPrimaryButton(context, "Start Adventure!  🚀") { submitLogin() }
    guestBtn = authSecondaryButton(context, "🧭  Explore as Guest") {
        if (!isSubmitting) navigate("home")
    }

    card.addView(nameField.container)
    card.addView(pinField.container)
    card.addView(errorBanner.container)
    card.addView(submitBtn)
    card.addView(authDividerWithLabel(context, "OR"))
    card.addView(guestBtn)
    page.addView(card, LinearLayout.LayoutParams(-1, -2))

    page.addView(
        authFooterSwitch(
            context = context,
            prompt = "New here?",
            actionText = "Create Explorer Account →"
        ) {
            if (!isSubmitting) navigate("register")
        }
    )

    page.addView(
        UiKit.text(
            context,
            "🌈  Learn a little every day. Grow a lot.",
            12,
            UiKit.textMuted(context),
            gravity = Gravity.CENTER
        ).apply {
            setPadding(0, UiKit.dp(context, 2), 0, UiKit.dp(context, 4))
        }
    )
}

private fun showAccountLockedDialog(context: Context) {
    val container = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(UiKit.dp(context, 24), UiKit.dp(context, 22), UiKit.dp(context, 24), UiKit.dp(context, 8))
    }
    container.addView(TextView(context).apply {
        text = "🔒"
        textSize = 40f
        setTextColor(Color.parseColor("#DC2626"))
        gravity = Gravity.CENTER
    })
    container.addView(TextView(context).apply {
        text = "Tài khoản đã bị khóa"
        textSize = 19f
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.parseColor("#B91C1C"))
        gravity = Gravity.CENTER
        setPadding(0, UiKit.dp(context, 10), 0, UiKit.dp(context, 8))
    })
    container.addView(TextView(context).apply {
        text = "Tài khoản của bạn hiện đang bị khóa. Hãy liên hệ với Admin để mở khóa."
        textSize = 14f
        setTextColor(Color.parseColor("#1F2937"))
        gravity = Gravity.CENTER
    })

    AlertDialog.Builder(context)
        .setView(container)
        .setPositiveButton("Đã hiểu", null)
        .show()
}
