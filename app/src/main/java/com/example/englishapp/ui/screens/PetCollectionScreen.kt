package com.example.englishapp.ui.screens

import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.englishapp.R
import com.example.englishapp.data.PetImageLoader
import com.example.englishapp.model.ActiveIncubator
import com.example.englishapp.model.Pet
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

private const val DARK_INK = 0xFF111827.toInt()
private const val DARK_BODY = 0xFF374151.toInt()
private const val CARD_WHITE = 0xFFFFFFFF.toInt()
private const val CARD_BORDER_LIGHT = 0xFFCBD5E1.toInt()
private const val TRACK_LIGHT = 0xFFE2E8F0.toInt()

private data class RaritySectionTheme(
    val key: String,
    val title: String,
    val icon: String,
    val cardBgColor: Int,
    val cardBorderColor: Int,
    val accentColor: Int
)

private val RARITY_SECTIONS = listOf(
    RaritySectionTheme(
        key = "common",
        title = "Phổ thông (Common)",
        icon = "🌿",
        cardBgColor = 0xFFE5E7EB.toInt(),
        cardBorderColor = 0xFF9CA3AF.toInt(),
        accentColor = 0xFF374151.toInt()
    ),
    RaritySectionTheme(
        key = "rare",
        title = "Hiếm (Rare)",
        icon = "💎",
        cardBgColor = 0xFFDBEAFE.toInt(),
        cardBorderColor = 0xFF60A5FA.toInt(),
        accentColor = 0xFF1D4ED8.toInt()
    ),
    RaritySectionTheme(
        key = "epic",
        title = "Sử thi (Epic)",
        icon = "🔮",
        cardBgColor = 0xFFEDE9FE.toInt(),
        cardBorderColor = 0xFFA78BFA.toInt(),
        accentColor = 0xFF6D28D9.toInt()
    ),
    RaritySectionTheme(
        key = "legendary",
        title = "Huyền thoại (Legendary)",
        icon = "👑",
        cardBgColor = 0xFFFEE2E2.toInt(),
        cardBorderColor = 0xFFF87171.toInt(),
        accentColor = 0xFFB91C1C.toInt()
    )
)

private fun rarityThemeFor(rarity: String): RaritySectionTheme =
    RARITY_SECTIONS.firstOrNull { it.key.equals(rarity, ignoreCase = true) } ?: RARITY_SECTIONS.first()

private data class EggVisualStyle(
    val buttonColor: Int,
    val gradientColors: IntArray
)

private fun eggStyleFor(eggType: String): EggVisualStyle = when (eggType.lowercase()) {
    "rare" -> EggVisualStyle(
        buttonColor = 0xFFD97706.toInt(),
        gradientColors = intArrayOf(0xFFFFE082.toInt(), 0xFFF5A623.toInt())
    )
    "epic" -> EggVisualStyle(
        buttonColor = 0xFF6D28D9.toInt(),
        gradientColors = intArrayOf(0xFFC39BD3.toInt(), 0xFF7C3AED.toInt())
    )
    else -> EggVisualStyle(
        buttonColor = 0xFF15803D.toInt(),
        gradientColors = intArrayOf(0xFF7BE495.toInt(), 0xFF16A34A.toInt())
    )
}

private fun formatDurationLabel(seconds: Int): String = when {
    seconds < 60 -> "${seconds} giây"
    seconds < 3600 -> "${seconds / 60} phút"
    else -> {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        if (m == 0) "$h giờ" else "$h giờ $m phút"
    }
}

private fun formatCountdown(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) String.format("%02d:%02d:%02d", h, m, sec) else String.format("%02d:%02d", m, sec)
}

private fun solidActionButton(
    context: Context,
    title: String,
    bgColor: Int,
    textColor: Int = Color.WHITE,
    textSizeSp: Float = 12f,
    onClick: () -> Unit
): TextView = UiKit.text(context, title, textSizeSp.toInt(), textColor, true, Gravity.CENTER).apply {
    textSize = textSizeSp
    val shape = GradientDrawable().apply {
        setColor(bgColor)
        cornerRadius = UiKit.dp(context, 12).toFloat()
    }
    background = RippleDrawable(ColorStateList.valueOf(0x33000000), shape, null)
    elevation = UiKit.dp(context, 2).toFloat()
    setPadding(UiKit.dp(context, 12), UiKit.dp(context, 9), UiKit.dp(context, 12), UiKit.dp(context, 9))
    isClickable = true
    isFocusable = true
    setOnClickListener { onClick() }
}

private fun solidBadge(
    context: Context,
    title: String,
    bgColor: Int,
    textColor: Int,
    borderColor: Int = Color.TRANSPARENT,
    textSizeSp: Float = 11f
): TextView = UiKit.text(context, title, textSizeSp.toInt(), textColor, true, Gravity.CENTER).apply {
    textSize = textSizeSp
    background = GradientDrawable().apply {
        setColor(bgColor)
        cornerRadius = UiKit.dp(context, 999).toFloat()
        if (borderColor != Color.TRANSPARENT) {
            setStroke(UiKit.dp(context, 1), borderColor)
        }
    }
    setPadding(UiKit.dp(context, 10), UiKit.dp(context, 4), UiKit.dp(context, 10), UiKit.dp(context, 4))
}

private fun lightCard(context: Context, paddingDp: Int = 12): LinearLayout =
    UiKit.column(context, 8).apply {
        setPadding(UiKit.dp(context, paddingDp), UiKit.dp(context, paddingDp), UiKit.dp(context, paddingDp), UiKit.dp(context, paddingDp))
        UiKit.outlinedBackground(this, CARD_WHITE, CARD_BORDER_LIGHT, 18, 1)
        elevation = UiKit.dp(context, 2).toFloat()
    }

private fun createGraphicEggView(
    context: Context,
    gradientColors: IntArray,
    widthDp: Int = 42,
    heightDp: Int = 52
): View {
    val eggShape = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        gradientColors
    ).apply {
        shape = GradientDrawable.OVAL
        setStroke(UiKit.dp(context, 2), Color.WHITE)
    }

    return FrameLayout(context).apply {
        layoutParams = FrameLayout.LayoutParams(UiKit.dp(context, widthDp), UiKit.dp(context, heightDp)).apply {
            gravity = Gravity.CENTER
        }
        background = eggShape
        elevation = UiKit.dp(context, 3).toFloat()

        val shineDot = View(context).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0x88FFFFFF.toInt())
            }
            val dotW = UiKit.dp(context, (widthDp * 0.32f).toInt())
            val dotH = UiKit.dp(context, (heightDp * 0.22f).toInt())
            layoutParams = FrameLayout.LayoutParams(dotW, dotH).apply {
                gravity = Gravity.TOP or Gravity.START
                setMargins(UiKit.dp(context, (widthDp * 0.2f).toInt()), UiKit.dp(context, (heightDp * 0.15f).toInt()), 0, 0)
            }
        }
        addView(shineDot)
    }
}

private fun createBubbleInfoButton(context: Context, onClick: () -> Unit): View =
    TextView(context).apply {
        text = "!"
        textSize = 10f
        setTextColor(Color.WHITE)
        typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(0xFF1D4ED8.toInt())
            setStroke(UiKit.dp(context, 1), Color.WHITE)
        }
        elevation = UiKit.dp(context, 4).toFloat()
        val size = UiKit.dp(context, 20)
        layoutParams = FrameLayout.LayoutParams(size, size).apply {
            gravity = Gravity.TOP or Gravity.END
        }
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

private fun createPortraitPetImageFrame(
    context: Context,
    pet: Pet,
    heightDp: Int,
    borderColor: Int,
    grayscale: Boolean,
    widthDp: Int? = null
): FrameLayout {
    val widthPx = if (widthDp != null) UiKit.dp(context, widthDp) else LinearLayout.LayoutParams.MATCH_PARENT
    val heightPx = UiKit.dp(context, heightDp)
    return FrameLayout(context).apply {
        layoutParams = LinearLayout.LayoutParams(widthPx, heightPx)
        background = GradientDrawable().apply {
            cornerRadius = UiKit.dp(context, 14).toFloat()
            setColor(if (grayscale) 0xFFD1D5DB.toInt() else CARD_WHITE)
            setStroke(UiKit.dp(context, 1), borderColor)
        }
        clipToOutline = true

        val imageView = ImageView(context).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            if (grayscale) {
                val matrix = ColorMatrix().apply { setSaturation(0f) }
                colorFilter = ColorMatrixColorFilter(matrix)
                alpha = 0.45f
            } else {
                clearColorFilter()
                alpha = 1f
            }
        }

        val emojiView = UiKit.text(
            context,
            pet.emoji.ifBlank { "🐾" },
            (heightDp * 0.34f).toInt().coerceIn(32, 64),
            if (grayscale) 0xFF4B5563.toInt() else DARK_INK,
            gravity = Gravity.CENTER
        ).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            alpha = if (grayscale) 0.4f else 1f
        }

        addView(imageView)
        addView(emojiView)
        PetImageLoader.bind(pet.imageData, imageView, emojiView)
    }
}

private fun showHarmonyDialog(
    context: Context,
    titleEmoji: String,
    titleText: String,
    buildContent: LinearLayout.() -> Unit
) {
    val cardContent = UiKit.column(context, 8).apply {
        setPadding(UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 16))
        UiKit.outlinedBackground(this, CARD_WHITE, CARD_BORDER_LIGHT, 22, 1)
        elevation = UiKit.dp(context, 8).toFloat()

        addView(UiKit.row(context, 8).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(UiKit.text(context, titleEmoji, 24))
            addView(UiKit.text(context, titleText, 17, DARK_INK, true))
        })

        addView(View(context).apply {
            setBackgroundColor(0xFFE2E8F0.toInt())
            layoutParams = LinearLayout.LayoutParams(-1, UiKit.dp(context, 1))
        })
        buildContent()
    }

    val dialogContainer = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18), UiKit.dp(context, 18))
        addView(cardContent)
    }

    val dialog = AlertDialog.Builder(context).setView(dialogContainer).create()

    cardContent.addView(UiKit.spacer(context, 8))
    cardContent.addView(
        solidActionButton(context, "Đã hiểu ✨", 0xFF2563EB.toInt(), Color.WHITE, 13f) {
            dialog.dismiss()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, UiKit.dp(context, 44))
        }
    )

    dialog.show()
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
}

private data class IncubatorRowRefs(
    val incubator: ActiveIncubator,
    val countdownLabel: TextView,
    val progressBar: LinearLayout,
    val hatchButton: TextView
)

private fun updateUiKitProgressBar(bar: LinearLayout, fraction: Float) {
    val clamped = fraction.coerceIn(0.02f, 1f)
    val fillView = bar.getChildAt(0) ?: return
    (fillView.layoutParams as? LinearLayout.LayoutParams)?.let { lp ->
        lp.weight = clamped
        fillView.layoutParams = lp
    }
    val emptyView = bar.getChildAt(1)
    if (emptyView != null) {
        (emptyView.layoutParams as? LinearLayout.LayoutParams)?.let { lp ->
            lp.weight = if (clamped >= 1f) 0f else (1f - clamped).coerceAtLeast(0.001f)
            emptyView.layoutParams = lp
        }
    }
}
private var hasSyncedPetsThisSession = false
fun PetCollectionScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    if (!hasSyncedPetsThisSession && !viewModel.isPetLoading) {
        hasSyncedPetsThisSession = true
        viewModel.refreshPetStateOnOpen()
    }
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val mainPage = UiKit.column(context, 0).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dp(context, 32))
    }

    val rowRefs = mutableListOf<IncubatorRowRefs>()
    val timerHandler = Handler(Looper.getMainLooper())
    val timerRunnable = object : Runnable {
        override fun run() {
            if (rowRefs.isEmpty()) return
            val nowMs = SystemClock.elapsedRealtime()
            var anyCounting = false
            rowRefs.forEach { ref ->
                val rem = ref.incubator.currentRemainingSeconds(nowMs)
                updateUiKitProgressBar(ref.progressBar, ref.incubator.progressFraction(nowMs))
                if (rem > 0) {
                    anyCounting = true
                    ref.countdownLabel.text = "⏱ Còn lại: ${formatCountdown(rem)}"
                    ref.hatchButton.text = "⚡ Ấp nhanh (${formatCountdown(rem)})"
                } else {
                    ref.countdownLabel.text = "✨ Trứng đã sẵn sàng nở!"
                    ref.countdownLabel.setTextColor(0xFF166534.toInt())
                    ref.countdownLabel.background = GradientDrawable().apply {
                        setColor(0xFFDCFCE7.toInt())
                        cornerRadius = UiKit.dp(context, 999).toFloat()
                    }
                    ref.hatchButton.text = "🐣 Nở trứng ngay ✨"
                    ref.hatchButton.background = RippleDrawable(
                        ColorStateList.valueOf(0x33000000),
                        GradientDrawable().apply {
                            setColor(0xFF15803D.toInt())
                            cornerRadius = UiKit.dp(context, 12).toFloat()
                        },
                        null
                    )
                }
            }
            if (anyCounting) {
                timerHandler.postDelayed(this, 1_000L)
            }
        }
    }

    mainPage.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View) {
            timerHandler.removeCallbacks(timerRunnable)
            if (rowRefs.isNotEmpty()) {
                timerHandler.postDelayed(timerRunnable, 1_000L)
            }
        }

        override fun onViewDetachedFromWindow(v: View) {
            timerHandler.removeCallbacks(timerRunnable)
        }
    })

    // Header + Sync button + Coins badge
    val header = UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.column(context, 2).apply {
                addView(UiKit.text(context, "🐣 Thế Giới Linh Thú", 22, UiKit.textPrimary(context), true))
                addView(UiKit.text(context, "Mua trứng, ấp nở & sưu tầm linh thú", 12, UiKit.textSecondary(context)))
            },
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        addView(
            solidActionButton(context, "↻", 0xFF1D4ED8.toInt(), Color.WHITE, 14f) {
                viewModel.loadPetState()
            }.apply {
                setPadding(UiKit.dp(context, 11), UiKit.dp(context, 6), UiKit.dp(context, 11), UiKit.dp(context, 6))
            }
        )
        addView(
            solidBadge(
                context,
                "🪙 ${viewModel.user.coins}",
                0xFFFEF3C7.toInt(),
                0xFF78350F.toInt(),
                0xFFF59E0B.toInt(),
                14f
            )
        )
    }
    mainPage.addView(header)

    if (viewModel.isPetLoading || !viewModel.petErrorMessage.isNullOrBlank()) {
        mainPage.addView(UiKit.spacer(context, 8))
        mainPage.addView(lightCard(context, 10).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val msg = if (viewModel.isPetLoading) "Đang tải dữ liệu & hình ảnh mới nhất..." else viewModel.petErrorMessage.orEmpty()
            addView(UiKit.text(context, msg, 12, DARK_BODY, true), LinearLayout.LayoutParams(0, -2, 1f))
            if (!viewModel.isPetLoading) {
                addView(solidActionButton(context, "↻ Thử lại", 0xFF2563EB.toInt(), Color.WHITE, 11f) {
                    viewModel.loadPetState()
                })
            }
        })
    }

    mainPage.addView(UiKit.spacer(context, 14))

    // =====================================================
    // KHU VỰC 1: CỬA HÀNG TRỨNG (SHOP)
    // =====================================================
    val shopSection = UiKit.column(context, 8).apply {
        addView(UiKit.row(context, 6).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.text(context, "🏪 Cửa Hàng Trứng", 17, UiKit.textPrimary(context), true),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                solidBadge(
                    context,
                    "Mua & đưa vào ấp",
                    0xFFDBEAFE.toInt(),
                    0xFF1E40AF.toInt(),
                    0xFF93C5FD.toInt(),
                    10.5f
                )
            )
        })

        val shopCardsRow = UiKit.row(context, 8)
        viewModel.shopEggs.forEach { egg ->
            val style = eggStyleFor(egg.eggType)
            val card = lightCard(context, 8).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(UiKit.dp(context, 6), UiKit.dp(context, 10), UiKit.dp(context, 6), UiKit.dp(context, 10))

                val eggFrame = FrameLayout(context).apply {
                    layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 54), UiKit.dp(context, 64))
                    addView(createGraphicEggView(context, style.gradientColors, widthDp = 42, heightDp = 52))
                    addView(createBubbleInfoButton(context) {
                        showHarmonyDialog(context, "🥚", egg.name) {
                            addView(UiKit.text(context, egg.description, 13, DARK_BODY))
                            addView(UiKit.spacer(context, 6))
                            addView(UiKit.text(context, "📊 Tỷ lệ nở ra linh thú:", 13, DARK_INK, true))
                            addView(UiKit.spacer(context, 4))

                            listOf("common", "rare", "epic", "legendary").forEach { rarityKey ->
                                val pct = egg.dropRates[rarityKey] ?: return@forEach
                                val theme = rarityThemeFor(rarityKey)
                                addView(UiKit.row(context, 6).apply {
                                    gravity = Gravity.CENTER_VERTICAL
                                    addView(
                                        solidBadge(context, theme.title.substringBefore(" "), theme.accentColor, Color.WHITE, textSizeSp = 11f).apply {
                                            layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 96), LinearLayout.LayoutParams.WRAP_CONTENT)
                                        }
                                    )
                                    addView(UiKit.text(context, "$pct%", 13, DARK_INK, true))
                                })
                                addView(UiKit.spacer(context, 3))
                            }

                            addView(UiKit.spacer(context, 4))
                            addView(UiKit.text(context, "⏱ Thời gian ấp: ${formatDurationLabel(egg.hatchDurationSeconds)}", 12, DARK_BODY, true))
                        }
                    })
                }
                addView(eggFrame)
                addView(UiKit.text(context, egg.name, 12, DARK_INK, true, Gravity.CENTER))
                addView(UiKit.text(context, "🪙 ${egg.price}", 12, DARK_BODY, true, Gravity.CENTER))

                addView(
                    solidActionButton(context, "Mua & Ấp", style.buttonColor, Color.WHITE, 11.5f) {
                        if (viewModel.user.coins < egg.price) {
                            showHarmonyDialog(context, "😅", "Chưa Đủ Xu!") {
                                addView(UiKit.text(context, "Bạn cần ${egg.price} 🪙 nhưng hiện tại chỉ có ${viewModel.user.coins} 🪙.", 13, DARK_INK, true))
                                addView(UiKit.text(context, "Hãy luyện tập từ vựng hoặc chơi minigame để kiếm thêm xu nhé!", 12, DARK_BODY))
                            }
                        } else {
                            viewModel.buyEggIntoIncubator(egg.eggType) { res ->
                                res.onSuccess { bought ->
                                    showHarmonyDialog(context, "🥚", "Đã Chuyển Vào Khu Ấp Trứng!") {
                                        addView(UiKit.text(context, "Đã mua 1 ${egg.name} và bắt đầu ấp ngay bên dưới!", 13, DARK_INK, true))
                                        addView(UiKit.text(context, "Số dư còn lại: ${bought.coins} 🪙", 12, DARK_BODY, true))
                                    }
                                }.onFailure { err ->
                                    showHarmonyDialog(context, "⚠️", "Không Thể Mua Trứng") {
                                        addView(UiKit.text(context, err.message ?: "Đã có lỗi xảy ra.", 13, DARK_INK))
                                    }
                                }
                            }
                        }
                    }.apply {
                        isEnabled = !viewModel.petActionInProgress
                        setPadding(0, UiKit.dp(context, 8), 0, UiKit.dp(context, 8))
                        layoutParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                    }
                )
            }
            shopCardsRow.addView(card, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        addView(shopCardsRow)
    }
    mainPage.addView(shopSection)

    mainPage.addView(UiKit.spacer(context, 14))
    mainPage.addView(UiKit.divider(context))
    mainPage.addView(UiKit.spacer(context, 14))

    // =====================================================
    // KHU VỰC 2: KHU ẤP TRỨNG (INCUBATOR)
    // =====================================================
    val incubatorSection = UiKit.column(context, 8).apply {
        addView(UiKit.row(context, 6).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.text(context, "🥚 Khu Ấp Trứng", 17, UiKit.textPrimary(context), true),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                solidBadge(
                    context,
                    "${viewModel.activeIncubators.size} đang ấp",
                    0xFFFEF3C7.toInt(),
                    0xFF92400E.toInt(),
                    0xFFF59E0B.toInt(),
                    10.5f
                )
            )
        })

        val activeList = viewModel.activeIncubators
        if (activeList.isEmpty()) {
            addView(lightCard(context, 18).apply {
                gravity = Gravity.CENTER
                addView(
                    createGraphicEggView(
                        context,
                        intArrayOf(0xFFD3DCE6.toInt(), 0xFF9FB1C3.toInt()),
                        widthDp = 46,
                        heightDp = 58
                    )
                )
                addView(UiKit.text(context, "Chưa có trứng nào đang ấp", 15, DARK_INK, true, Gravity.CENTER))
                addView(UiKit.text(context, "Chọn 1 quả trứng ở Cửa hàng phía trên để bắt đầu ấp ngay nhé ✨", 12, DARK_BODY, false, Gravity.CENTER))
            })
        } else {
            val nowMs = SystemClock.elapsedRealtime()
            activeList.forEach { inc ->
                val eggMeta = viewModel.shopEggs.firstOrNull { it.eggType == inc.eggType }
                val eggName = eggMeta?.name ?: inc.eggType
                val style = eggStyleFor(inc.eggType)
                val remaining = inc.currentRemainingSeconds(nowMs)
                val ready = remaining == 0

                val incCard = lightCard(context, 14).apply {
                    addView(UiKit.row(context, 12).apply {
                        gravity = Gravity.CENTER_VERTICAL
                        addView(createGraphicEggView(context, style.gradientColors, widthDp = 44, heightDp = 56))
                        addView(UiKit.column(context, 6).apply {
                            addView(UiKit.text(context, "Đang ấp: $eggName", 15, DARK_INK, true))
                            val countdownTv = solidBadge(
                                context,
                                if (ready) "✨ Trứng đã sẵn sàng nở!" else "⏱ Còn lại: ${formatCountdown(remaining)}",
                                if (ready) 0xFFDCFCE7.toInt() else 0xFFFEF3C7.toInt(),
                                if (ready) 0xFF166534.toInt() else 0xFF92400E.toInt(),
                                textSizeSp = 11.5f
                            )
                            addView(countdownTv)
                            val progressView = UiKit.progressBar(
                                context,
                                inc.progressFraction(nowMs),
                                style.buttonColor,
                                TRACK_LIGHT
                            )
                            addView(progressView)

                            val hatchBtn = solidActionButton(
                                context,
                                if (ready) "🐣 Nở trứng ngay ✨" else "⚡ Ấp nhanh (${formatCountdown(remaining)})",
                                if (ready) 0xFF15803D.toInt() else 0xFFD97706.toInt(),
                                Color.WHITE,
                                12.5f
                            ) {
                                val isInstant = inc.currentRemainingSeconds(SystemClock.elapsedRealtime()) > 0
                                viewModel.hatchIncubator(inc.id, instant = isInstant) { res ->
                                    res.onSuccess { hatched ->
                                        val pet = hatched.pet
                                        val theme = rarityThemeFor(pet.rarity)
                                        showHarmonyDialog(context, "🎊", "Chúc Mừng! Trứng Đã Nở!") {
                                            addView(UiKit.column(context, 8).apply {
                                                gravity = Gravity.CENTER
                                                addView(
                                                    createPortraitPetImageFrame(
                                                        context,
                                                        pet,
                                                        heightDp = 180,
                                                        borderColor = theme.cardBorderColor,
                                                        grayscale = false,
                                                        widthDp = 135
                                                    )
                                                )
                                                addView(UiKit.text(context, pet.name, 17, DARK_INK, true, Gravity.CENTER))
                                                addView(solidBadge(context, theme.title, theme.accentColor, Color.WHITE))
                                                if (pet.description.isNotBlank()) {
                                                    addView(UiKit.text(context, pet.description, 12, DARK_BODY, false, Gravity.CENTER))
                                                }
                                                val note = if (hatched.newlyUnlocked) {
                                                    "🎉 Linh thú mới đã được mở khóa trong Bộ sưu tập!"
                                                } else {
                                                    "✨ Bạn vừa nhận thêm 1 ${pet.name} (Tổng: ×${pet.quantity})!"
                                                }
                                                addView(UiKit.text(context, note, 12, DARK_INK, true, Gravity.CENTER))
                                            })
                                        }
                                    }.onFailure { err ->
                                        showHarmonyDialog(context, "⏳", "Không Thể Nở Trứng") {
                                            addView(UiKit.text(context, err.message ?: "Đã có lỗi xảy ra.", 13, DARK_INK))
                                        }
                                        viewModel.loadPetState()
                                    }
                                }
                            }.apply {
                                isEnabled = !viewModel.petActionInProgress
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                )
                            }
                            addView(hatchBtn)

                            rowRefs.add(IncubatorRowRefs(inc, countdownTv, progressView, hatchBtn))
                        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                    })
                }
                addView(incCard)
            }
        }
    }
    mainPage.addView(incubatorSection)

    mainPage.addView(UiKit.spacer(context, 14))
    mainPage.addView(UiKit.divider(context))
    mainPage.addView(UiKit.spacer(context, 14))

    // =====================================================
    // KHU VỰC 3: BỘ SƯU TẬP LINH THÚ (4 KHU VỰC THEO ĐỘ HIẾM)
    // =====================================================
    val unlockedCount = viewModel.pets.count { it.isUnlocked }
    val totalCount = viewModel.pets.size

    mainPage.addView(UiKit.row(context, 6).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.text(context, "🏆 Bộ Sưu Tập Linh Thú", 18, UiKit.textPrimary(context), true),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        addView(
            solidBadge(
                context,
                "$unlockedCount/$totalCount đã sở hữu",
                0xFFEDE9FE.toInt(),
                0xFF5B21B6.toInt(),
                0xFFA78BFA.toInt(),
                11f
            )
        )
    })

    RARITY_SECTIONS.forEach { section ->
        val sectionPets = viewModel.pets.filter { it.rarity.equals(section.key, ignoreCase = true) }
        val sectionUnlocked = sectionPets.count { it.isUnlocked }

        mainPage.addView(UiKit.spacer(context, 14))
        mainPage.addView(UiKit.row(context, 6).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.text(context, "${section.icon} ${section.title}", 16, UiKit.textPrimary(context), true),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                solidBadge(
                    context,
                    "$sectionUnlocked/${sectionPets.size}",
                    section.cardBgColor,
                    DARK_INK,
                    section.cardBorderColor,
                    10.5f
                )
            )
        })
        mainPage.addView(UiKit.spacer(context, 8))

        if (sectionPets.isEmpty()) {
            mainPage.addView(UiKit.column(context, 4).apply {
                setPadding(UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14), UiKit.dp(context, 14))
                UiKit.outlinedBackground(this, section.cardBgColor, section.cardBorderColor, 16, 1)
                addView(UiKit.text(context, "Chưa có linh thú trong nhóm ${section.title}.", 12, DARK_INK, true))
            })
        } else {
            val petsGrid = UiKit.column(context, 10)
            sectionPets.chunked(2).forEach { rowPets ->
                petsGrid.addView(UiKit.row(context, 10).apply {
                    rowPets.forEach { pet ->
                        addView(UiKit.column(context, 8).apply {
                            gravity = Gravity.CENTER_HORIZONTAL
                            setPadding(UiKit.dp(context, 10), UiKit.dp(context, 10), UiKit.dp(context, 10), UiKit.dp(context, 10))
                            UiKit.outlinedBackground(
                                this,
                                section.cardBgColor,
                                section.cardBorderColor,
                                18,
                                if (pet.isUnlocked) 2 else 1
                            )
                            elevation = if (pet.isUnlocked) UiKit.dp(context, 3).toFloat() else 0f
                            isClickable = true
                            isFocusable = true

                            // Portrait 3:4 tall image frame (196dp high) - NO text overlaid
                            addView(
                                createPortraitPetImageFrame(
                                    context = context,
                                    pet = pet,
                                    heightDp = 196,
                                    borderColor = section.cardBorderColor,
                                    grayscale = !pet.isUnlocked
                                )
                            )

                            // Dedicated high-contrast footer below portrait image
                            val footerBox = UiKit.column(context, 4).apply {
                                gravity = Gravity.CENTER_HORIZONTAL
                                setPadding(UiKit.dp(context, 8), UiKit.dp(context, 8), UiKit.dp(context, 8), UiKit.dp(context, 8))
                                UiKit.outlinedBackground(this, CARD_WHITE, section.cardBorderColor, 12, 1)
                                layoutParams = LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                                )
                            }

                            if (pet.isUnlocked) {
                                footerBox.addView(UiKit.text(context, pet.name, 14, DARK_INK, true, Gravity.CENTER))
                                footerBox.addView(UiKit.row(context, 6).apply {
                                    gravity = Gravity.CENTER
                                    addView(
                                        solidBadge(
                                            context,
                                            section.key.replaceFirstChar { it.uppercaseChar() },
                                            section.accentColor,
                                            Color.WHITE,
                                            textSizeSp = 9.5f
                                        )
                                    )
                                    if (pet.quantity > 1) {
                                        addView(
                                            solidBadge(
                                                context,
                                                "×${pet.quantity}",
                                                DARK_INK,
                                                Color.WHITE,
                                                textSizeSp = 9.5f
                                            )
                                        )
                                    }
                                })
                                setOnClickListener {
                                    showHarmonyDialog(context, pet.emoji.ifBlank { "🐾" }, pet.name) {
                                        addView(UiKit.column(context, 8).apply {
                                            gravity = Gravity.CENTER
                                            addView(
                                                createPortraitPetImageFrame(
                                                    context,
                                                    pet,
                                                    heightDp = 210,
                                                    borderColor = section.cardBorderColor,
                                                    grayscale = false,
                                                    widthDp = 158
                                                )
                                            )
                                            addView(solidBadge(context, section.title, section.accentColor, Color.WHITE))
                                            if (pet.description.isNotBlank()) {
                                                addView(UiKit.text(context, pet.description, 13, DARK_BODY, false, Gravity.CENTER))
                                            }
                                            addView(UiKit.text(context, "Đang sở hữu: ×${pet.quantity.coerceAtLeast(1)}", 12, DARK_INK, true))
                                        })
                                    }
                                }
                            } else {
                                footerBox.addView(UiKit.text(context, "???", 14, DARK_INK, true, Gravity.CENTER))
                                footerBox.addView(
                                    solidBadge(
                                        context,
                                        "Chưa sở hữu",
                                        0xFFE5E7EB.toInt(),
                                        DARK_BODY,
                                        0xFF9CA3AF.toInt(),
                                        9.5f
                                    )
                                )
                                setOnClickListener {
                                    showHarmonyDialog(context, "🔒", "Linh Thú Bí Ẩn") {
                                        addView(UiKit.column(context, 8).apply {
                                            gravity = Gravity.CENTER
                                            addView(
                                                createPortraitPetImageFrame(
                                                    context,
                                                    pet,
                                                    heightDp = 190,
                                                    borderColor = section.cardBorderColor,
                                                    grayscale = true,
                                                    widthDp = 142
                                                )
                                            )
                                            addView(UiKit.text(context, "Độ hiếm: ${section.title}", 13, DARK_INK, true))
                                            addView(UiKit.text(context, "Hãy mua trứng ở Cửa hàng và ấp nở để mở khóa linh thú này!", 12, DARK_BODY, false, Gravity.CENTER))
                                        })
                                    }
                                }
                            }

                            addView(footerBox)
                        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                    }
                    if (rowPets.size == 1) {
                        addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
                    }
                })
            }
            mainPage.addView(petsGrid)
        }
    }

    return UiKit.scrollContent(context, mainPage)
}
