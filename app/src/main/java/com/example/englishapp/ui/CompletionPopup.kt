package com.example.englishapp.ui

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import java.util.WeakHashMap
import java.util.concurrent.atomic.AtomicLong

data class RewardStat(
    val icon: String,
    val label: String,
    val value: String,
    val bgColor: Int,
    val textColor: Int = CompletionPopup.DARK_INK
)

data class CompletionPopupAction(
    val label: String,
    val startColor: Int,
    val endColor: Int,
    val textColor: Int = Color.WHITE,
    val isSecondary: Boolean = false,
    val onClick: () -> Unit
)

data class CompletionPopupConfig(
    val key: String,
    val badgeIcon: String,
    val title: String,
    val subtitle: String,
    val accentStartColor: Int,
    val accentEndColor: Int,
    val rewards: List<RewardStat>,
    val note: String? = null,
    val primaryAction: CompletionPopupAction,
    val secondaryAction: CompletionPopupAction? = null
)

object CompletionPopup {
    const val DARK_INK = 0xFF162B40.toInt()
    const val DARK_MUTED = 0xFF4B6278.toInt()
    const val BRIGHT_CARD_BG = 0xFFFFFFFF.toInt()
    const val REWARD_PANEL_BG = 0xFFFFFCF3.toInt()
    const val REWARD_PANEL_BORDER = 0xFFF3D58D.toInt()

    const val TILE_GOLD_BG = 0xFFFFF3D1.toInt()
    const val TILE_GOLD_TEXT = 0xFF8A4B00.toInt()
    const val TILE_BLUE_BG = 0xFFE6F3FF.toInt()
    const val TILE_BLUE_TEXT = 0xFF155AA8.toInt()
    const val TILE_GREEN_BG = 0xFFE2F7EC.toInt()
    const val TILE_GREEN_TEXT = 0xFF146C43.toInt()
    const val TILE_PURPLE_BG = 0xFFF1ECFF.toInt()
    const val TILE_PURPLE_TEXT = 0xFF5336B8.toInt()

    private class ActiveRecord(
        val dialog: Dialog,
        val contentHost: LinearLayout,
        var ownerToken: Long,
        var currentKey: String
    )

    private val activePopups = WeakHashMap<Context, ActiveRecord>()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val tokenGenerator = AtomicLong(0L)

    fun attach(hostView: View, context: Context, config: CompletionPopupConfig) {
        val ownerToken = tokenGenerator.incrementAndGet()
        hostView.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                showOrUpdate(context, config, ownerToken)
            }

            override fun onViewDetachedFromWindow(v: View) {
                mainHandler.post {
                    val active = activePopups[context]
                    if (active != null && active.ownerToken == ownerToken) {
                        dismissFor(context)
                    }
                }
            }
        })
        if (hostView.isAttachedToWindow) {
            showOrUpdate(context, config, ownerToken)
        }
    }

    fun show(context: Context, config: CompletionPopupConfig) {
        showOrUpdate(context, config, tokenGenerator.incrementAndGet())
    }

    fun dismissFor(context: Context) {
        val record = activePopups.remove(context) ?: return
        safeDismiss(record.dialog)
    }

    fun attachLessonCompletion(
        hostView: View,
        context: Context,
        zoneKey: String,
        zoneTitle: String,
        level: Int,
        maxLevel: Int,
        unlockedLevel: Int,
        correctCount: Int,
        totalQuestions: Int,
        requiredCorrect: Int,
        passed: Boolean,
        pointsPerCorrect: Int,
        reward: com.example.englishapp.model.CompleteProgressResult?,
        accentStartColor: Int,
        accentEndColor: Int,
        onContinueNext: () -> Unit,
        onRetry: () -> Unit,
        onBackToMap: () -> Unit
    ) {
        val xpOrPointsStat = if (reward != null) {
            RewardStat("⚡", "Kinh nghiệm", "+${reward.xpEarned} XP", TILE_PURPLE_BG, TILE_PURPLE_TEXT)
        } else {
            RewardStat("⭐", "Điểm đạt được", "+${correctCount * pointsPerCorrect} Điểm", TILE_PURPLE_BG, TILE_PURPLE_TEXT)
        }

        val config = if (passed) {
            val coinsEarned = reward?.coinsEarned ?: (correctCount * 5)
            val noteText = when {
                unlockedLevel > level -> "🔓 Đã mở khóa Level $unlockedLevel!"
                level >= maxLevel -> "🎉 Hoàn thành toàn bộ $maxLevel Level $zoneTitle!"
                else -> null
            }
            val hasNext = unlockedLevel > level
            CompletionPopupConfig(
                key = "lesson:$zoneKey:$level:passed:${reward != null}",
                badgeIcon = if (correctCount >= totalQuestions) "🏆" else "🌟",
                title = if (correctCount >= totalQuestions) "Hoàn thành xuất sắc!" else "Chúc mừng qua màn!",
                subtitle = "$zoneTitle · Level $level/$maxLevel",
                accentStartColor = accentStartColor,
                accentEndColor = accentEndColor,
                rewards = listOf(
                    RewardStat("🪙", "Xu thưởng", "+$coinsEarned Xu", TILE_GOLD_BG, TILE_GOLD_TEXT),
                    xpOrPointsStat,
                    RewardStat("✅", "Trả lời đúng", "$correctCount/$totalQuestions câu", TILE_GREEN_BG, TILE_GREEN_TEXT)
                ),
                note = noteText,
                primaryAction = CompletionPopupAction(
                    label = if (hasNext) "Tiếp tục Level $unlockedLevel  →" else "Tiếp tục  →",
                    startColor = UiKit.color(context, com.example.englishapp.R.color.brand_gold),
                    endColor = UiKit.color(context, com.example.englishapp.R.color.brand_gold_end),
                    textColor = UiKit.color(context, com.example.englishapp.R.color.on_brand_gold),
                    onClick = if (hasNext) onContinueNext else onBackToMap
                ),
                secondaryAction = CompletionPopupAction(
                    label = if (hasNext) "Quay về" else "Chơi lại 🔁",
                    startColor = accentStartColor,
                    endColor = accentEndColor,
                    isSecondary = true,
                    onClick = if (hasNext) onBackToMap else onRetry
                )
            )
        } else {
            CompletionPopupConfig(
                key = "lesson:$zoneKey:$level:retry",
                badgeIcon = "💪",
                title = "Cố gắng lên!",
                subtitle = "$zoneTitle · Level $level/$maxLevel (Cần $requiredCorrect/$totalQuestions câu đúng)",
                accentStartColor = accentStartColor,
                accentEndColor = accentEndColor,
                rewards = listOf(
                    RewardStat("✅", "Trả lời đúng", "$correctCount/$totalQuestions câu", TILE_BLUE_BG, TILE_BLUE_TEXT),
                    xpOrPointsStat
                ),
                primaryAction = CompletionPopupAction(
                    label = "Thử lại 🔁",
                    startColor = UiKit.color(context, com.example.englishapp.R.color.brand_gold),
                    endColor = UiKit.color(context, com.example.englishapp.R.color.brand_gold_end),
                    textColor = UiKit.color(context, com.example.englishapp.R.color.on_brand_gold),
                    onClick = onRetry
                ),
                secondaryAction = CompletionPopupAction(
                    label = "Quay về",
                    startColor = accentStartColor,
                    endColor = accentEndColor,
                    isSecondary = true,
                    onClick = onBackToMap
                )
            )
        }
        attach(hostView, context, config)
    }

    private fun showOrUpdate(context: Context, config: CompletionPopupConfig, ownerToken: Long) {
        if (context is Activity && (context.isFinishing || context.isDestroyed)) return

        val existing = activePopups[context]
        if (existing != null && existing.dialog.isShowing) {
            existing.ownerToken = ownerToken
            existing.currentKey = config.key
            bindContent(context, existing.contentHost, existing.dialog, config)
            return
        } else if (existing != null) {
            activePopups.remove(context)
        }

        val contentHost = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(
                UiKit.dp(context, 20),
                UiKit.dp(context, 22),
                UiKit.dp(context, 20),
                UiKit.dp(context, 20)
            )
            UiKit.outlinedBackground(this, BRIGHT_CARD_BG, 0xFFDCE6F2.toInt(), 26, 1)
            elevation = UiKit.dp(context, 12).toFloat()
        }

        val scrollWrapper = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            addView(
                contentHost,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        val rootFrame = FrameLayout(context).apply {
            setPadding(UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16), UiKit.dp(context, 16))
            addView(
                scrollWrapper,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                )
            )
        }

        val dialog = Dialog(context).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(rootFrame)
            setCanceledOnTouchOutside(false)
            setCancelable(false)
            window?.apply {
                setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                setDimAmount(0.62f)
                val maxWidth = UiKit.dp(context, 390)
                val targetWidth = (context.resources.displayMetrics.widthPixels * 0.92f).toInt()
                    .coerceAtMost(maxWidth)
                setLayout(targetWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            }
        }

        bindContent(context, contentHost, dialog, config)
        activePopups[context] = ActiveRecord(dialog, contentHost, ownerToken, config.key)
        dialog.show()

        contentHost.scaleX = 0.88f
        contentHost.scaleY = 0.88f
        contentHost.alpha = 0f
        contentHost.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(220L)
            .setInterpolator(OvershootInterpolator(1.1f))
            .start()
    }

    private fun bindContent(
        context: Context,
        container: LinearLayout,
        dialog: Dialog,
        config: CompletionPopupConfig
    ) {
        container.removeAllViews()

        // Badge circle
        val badge = UiKit.text(context, config.badgeIcon, 34, DARK_INK, true, Gravity.CENTER).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(config.accentStartColor, config.accentEndColor)
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(UiKit.dp(context, 3), 0x66FFFFFF)
            }
            elevation = UiKit.dp(context, 4).toFloat()
        }
        val badgeSize = UiKit.dp(context, 70)
        container.addView(badge, LinearLayout.LayoutParams(badgeSize, badgeSize))

        container.addView(UiKit.spacer(context, 12))

        // Title & subtitle
        container.addView(
            UiKit.text(context, config.title, 21, DARK_INK, true, Gravity.CENTER).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }
        )
        if (config.subtitle.isNotBlank()) {
            container.addView(UiKit.spacer(context, 4))
            container.addView(
                UiKit.text(context, config.subtitle, 13, DARK_MUTED, false, Gravity.CENTER).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }
            )
        }

        // Bright reward card
        if (config.rewards.isNotEmpty() || !config.note.isNullOrBlank()) {
            container.addView(UiKit.spacer(context, 14))
            val rewardCard = UiKit.column(context, 10).apply {
                setPadding(
                    UiKit.dp(context, 14),
                    UiKit.dp(context, 14),
                    UiKit.dp(context, 14),
                    UiKit.dp(context, 14)
                )
                UiKit.outlinedBackground(this, REWARD_PANEL_BG, REWARD_PANEL_BORDER, 18, 1)
                addView(
                    UiKit.text(
                        context,
                        "🎁 PHẦN THƯỞNG & KẾT QUẢ",
                        11,
                        TILE_GOLD_TEXT,
                        true,
                        Gravity.CENTER
                    ).apply {
                        letterSpacing = 0.04f
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    }
                )

                config.rewards.chunked(2).forEach { rowItems ->
                    val row = UiKit.row(context, 8)
                    rowItems.forEach { stat ->
                        val tile = UiKit.column(context, 2).apply {
                            gravity = Gravity.CENTER
                            setPadding(
                                UiKit.dp(context, 10),
                                UiKit.dp(context, 10),
                                UiKit.dp(context, 10),
                                UiKit.dp(context, 10)
                            )
                            UiKit.outlinedBackground(this, stat.bgColor, 0x22162B40, 14, 1)
                            addView(
                                UiKit.text(
                                    context,
                                    "${stat.icon} ${stat.value}",
                                    16,
                                    stat.textColor,
                                    true,
                                    Gravity.CENTER
                                )
                            )
                            addView(
                                UiKit.text(
                                    context,
                                    stat.label,
                                    11,
                                    DARK_MUTED,
                                    true,
                                    Gravity.CENTER
                                )
                            )
                        }
                        row.addView(tile, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                    }
                    addView(row, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
                }

                if (!config.note.isNullOrBlank()) {
                    addView(
                        UiKit.text(context, config.note, 12, DARK_INK, true, Gravity.CENTER).apply {
                            setPadding(
                                UiKit.dp(context, 10),
                                UiKit.dp(context, 8),
                                UiKit.dp(context, 10),
                                UiKit.dp(context, 8)
                            )
                            UiKit.outlinedBackground(this, 0xFFF1F5F9.toInt(), 0xFFDCE6F2.toInt(), 12, 1)
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                        }
                    )
                }
            }
            container.addView(
                rewardCard,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        container.addView(UiKit.spacer(context, 16))

        // Primary Action
        val primary = config.primaryAction
        val primaryBtn = UiKit.gradientButton(
            context,
            primary.label,
            primary.startColor,
            primary.endColor,
            primary.textColor
        ) {
            if (activePopups[context]?.dialog === dialog) {
                activePopups.remove(context)
            }
            safeDismiss(dialog)
            primary.onClick()
        }.apply {
            minimumHeight = UiKit.dp(context, 48)
        }
        container.addView(
            primaryBtn,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        // Secondary Action
        val secondary = config.secondaryAction
        if (secondary != null) {
            container.addView(UiKit.spacer(context, 8))
            val secondaryBtn = UiKit.button(
                context,
                secondary.label,
                0xFFF1F5F9.toInt(),
                DARK_INK
            ) {
                if (activePopups[context]?.dialog === dialog) {
                    activePopups.remove(context)
                }
                safeDismiss(dialog)
                secondary.onClick()
            }.apply {
                minimumHeight = UiKit.dp(context, 46)
                UiKit.applyRippleSurface(this, 0xFFF1F5F9.toInt(), 0xFFCBD5E1.toInt(), 18, 1)
            }
            container.addView(
                secondaryBtn,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }
    }

    private fun safeDismiss(dialog: Dialog) {
        try {
            if (dialog.isShowing) dialog.dismiss()
        } catch (_: IllegalArgumentException) {
            // Window may already be detached during configuration change or finish.
        }
    }
}
