package com.example.englishapp.ui.screens

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.example.englishapp.R
import com.example.englishapp.model.ShopEgg
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

private data class EggVisualStyle(
    val primaryColorRes: Int,
    val gradientColors: IntArray
)

private fun eggStyleFor(eggType: String): EggVisualStyle = when (eggType.lowercase()) {
    "rare" -> EggVisualStyle(
        primaryColorRes = R.color.brand_gold_end,
        gradientColors = intArrayOf(0xFFFFE082.toInt(), 0xFFF5A623.toInt())
    )
    "epic" -> EggVisualStyle(
        primaryColorRes = R.color.zone_purple,
        gradientColors = intArrayOf(0xFFC39BD3.toInt(), 0xFF8B6CF6.toInt())
    )
    else -> EggVisualStyle(
        primaryColorRes = R.color.zone_green,
        gradientColors = intArrayOf(0xFF7BE495.toInt(), 0xFF2EC27E.toInt())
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

private fun rarityStyle(rarity: String): Pair<Int, Int> = when (rarity.lowercase()) {
    "rare" -> R.color.brand_gold_end to R.color.status_warning_bg
    "epic" -> R.color.zone_purple to R.color.zone_purple_soft
    "legendary" -> R.color.zone_orange to R.color.zone_orange_soft
    else -> R.color.zone_green to R.color.zone_green_soft
}

private fun createGraphicEggView(
    context: Context,
    gradientColors: IntArray,
    widthDp: Int = 46,
    heightDp: Int = 58,
    isGrayscale: Boolean = false
): View {
    val eggShape = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        if (isGrayscale) intArrayOf(0xFFD3DCE6.toInt(), 0xFF9FB1C3.toInt()) else gradientColors
    ).apply {
        shape = GradientDrawable.OVAL
        if (isGrayscale) {
            setStroke(UiKit.dp(context, 2), 0xFFB9C8D6.toInt(), UiKit.dp(context, 4).toFloat(), UiKit.dp(context, 3).toFloat())
        } else {
            setStroke(UiKit.dp(context, 2), Color.WHITE)
        }
    }

    val container = FrameLayout(context).apply {
        layoutParams = FrameLayout.LayoutParams(UiKit.dp(context, widthDp), UiKit.dp(context, heightDp)).apply {
            gravity = Gravity.CENTER
        }
        background = eggShape
        elevation = if (isGrayscale) 0f else UiKit.dp(context, 3).toFloat()
    }

    if (!isGrayscale) {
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
        container.addView(shineDot)
    }

    return container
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
            setColor(UiKit.color(context, R.color.zone_blue))
            setStroke(UiKit.dp(context, 1), Color.WHITE)
        }
        elevation = UiKit.dp(context, 4).toFloat()
        val size = UiKit.dp(context, 18)
        layoutParams = FrameLayout.LayoutParams(size, size).apply {
            gravity = Gravity.TOP or Gravity.END
        }
        isClickable = true
        isFocusable = true
        setOnClickListener { onClick() }
    }

private fun createEggCountBadge(context: Context, count: Int): TextView =
    TextView(context).apply {
        text = if (count > 9) "9+" else count.toString()
        textSize = 10f
        setTextColor(Color.WHITE)
        typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
        gravity = Gravity.CENTER
        val badgeColor = if (count > 0) UiKit.color(context, R.color.zone_orange_end) else UiKit.color(context, R.color.locked_text)
        background = GradientDrawable().apply {
            cornerRadius = UiKit.dp(context, 10).toFloat()
            setColor(badgeColor)
            setStroke(UiKit.dp(context, 1), Color.WHITE)
        }
        elevation = UiKit.dp(context, 3).toFloat()
        setPadding(UiKit.dp(context, 5), UiKit.dp(context, 1), UiKit.dp(context, 5), UiKit.dp(context, 1))
        layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            UiKit.dp(context, 18)
        ).apply {
            gravity = Gravity.TOP or Gravity.END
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
        UiKit.outlinedBackground(this, UiKit.surfaceCard(context), UiKit.cardBorder(context), 22)
        elevation = UiKit.dp(context, 8).toFloat()

        addView(UiKit.row(context, 8).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(UiKit.text(context, titleEmoji, 24))
            addView(UiKit.text(context, titleText, 17, UiKit.textPrimary(context), true))
        })

        addView(UiKit.divider(context))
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
        UiKit.gradientButton(
            context,
            "Đã hiểu ✨",
            UiKit.color(context, R.color.zone_blue),
            UiKit.color(context, R.color.zone_blue_end),
            Color.WHITE
        ) {
            dialog.dismiss()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, UiKit.dp(context, 44))
            textSize = 13f
        }
    )

    dialog.show()
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
}

fun PetCollectionScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    viewModel.ensurePetStateLoaded()

    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val mainPage = UiKit.column(context, 0).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dp(context, 32))
    }

    var countdownLabel: TextView? = null
    var hatchBtn: TextView? = null
    val timerHandler = Handler(Looper.getMainLooper())
    val timerRunnable = object : Runnable {
        override fun run() {
            val inc = viewModel.activeIncubator
            if (inc != null && countdownLabel != null) {
                val rem = inc.currentRemainingSeconds(SystemClock.elapsedRealtime())
                countdownLabel?.text = if (rem > 0) "⏱ Còn lại: ${formatCountdown(rem)}" else "✨ Trứng đã sẵn sàng nở!"
                hatchBtn?.text = if (rem > 0) "Ấp Nở (${formatCountdown(rem)})" else "Ấp Nở Ngay ✨"
                if (rem > 0) {
                    timerHandler.postDelayed(this, 1_000L)
                }
            }
        }
    }

    mainPage.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View) {
            timerHandler.removeCallbacks(timerRunnable)
            if (viewModel.activeIncubator != null) {
                timerHandler.postDelayed(timerRunnable, 1_000L)
            }
        }

        override fun onViewDetachedFromWindow(v: View) {
            timerHandler.removeCallbacks(timerRunnable)
        }
    })

    val header = UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.column(context, 2).apply {
                addView(UiKit.text(context, "🐣 Thế Giới Thú Cưng", 22, UiKit.textPrimary(context), true))
                addView(UiKit.text(context, "Ấp trứng thần thoại & sưu tầm linh thú", 12, UiKit.textSecondary(context)))
            },
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        addView(
            UiKit.pill(
                context,
                "🪙 ${viewModel.user.coins}",
                UiKit.color(context, R.color.brand_gold_soft),
                UiKit.color(context, R.color.status_warning_text)
            ).apply { textSize = 14f }
        )
    }
    mainPage.addView(header)

    if (viewModel.isPetLoading || !viewModel.petErrorMessage.isNullOrBlank()) {
        mainPage.addView(UiKit.spacer(context, 8))
        mainPage.addView(UiKit.card(context, padding = 10).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val msg = if (viewModel.isPetLoading) "Đang đồng bộ kho trứng & thú cưng..." else viewModel.petErrorMessage.orEmpty()
            addView(UiKit.text(context, msg, 12, UiKit.textSecondary(context)), LinearLayout.LayoutParams(0, -2, 1f))
            if (!viewModel.isPetLoading) {
                addView(UiKit.button(context, "↻ Thử lại", UiKit.color(context, R.color.zone_blue_soft), UiKit.color(context, R.color.zone_blue_text)) {
                    viewModel.loadPetState()
                }.apply {
                    textSize = 11f
                    setPadding(UiKit.dp(context, 10), UiKit.dp(context, 5), UiKit.dp(context, 10), UiKit.dp(context, 5))
                })
            }
        })
    }

    mainPage.addView(UiKit.spacer(context, 14))

    val shopEggs: List<ShopEgg> = viewModel.shopEggs
    val shopSection = UiKit.column(context, 8).apply {
        addView(UiKit.row(context, 6).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.text(context, "🏪 Cửa Hàng Trứng", 17, UiKit.textPrimary(context), true),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                UiKit.pill(
                    context,
                    "Độ hiếm tăng dần ✨",
                    UiKit.color(context, R.color.zone_blue_soft),
                    UiKit.color(context, R.color.zone_blue_text)
                ).apply { textSize = 10f }
            )
        })

        val shopCardsRow = UiKit.row(context, 8)
        shopEggs.forEach { egg ->
            val style = eggStyleFor(egg.eggType)
            val eggPrimary = UiKit.color(context, style.primaryColorRes)
            val card = UiKit.card(context, padding = 8).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(UiKit.dp(context, 6), UiKit.dp(context, 10), UiKit.dp(context, 6), UiKit.dp(context, 8))

                val eggFrame = FrameLayout(context).apply {
                    layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 54), UiKit.dp(context, 64))
                    addView(createGraphicEggView(context, style.gradientColors, widthDp = 42, heightDp = 52))
                    addView(createBubbleInfoButton(context) {
                        showHarmonyDialog(context, "🥚", egg.name) {
                            addView(UiKit.text(context, egg.description, 13, UiKit.textSecondary(context)))
                            addView(UiKit.spacer(context, 6))
                            addView(UiKit.text(context, "📊 Tỷ lệ nở ra thú cưng:", 13, UiKit.textPrimary(context), true))
                            addView(UiKit.spacer(context, 4))

                            listOf("common", "rare", "epic", "legendary").forEach { rarityKey ->
                                val pct = egg.dropRates[rarityKey] ?: return@forEach
                                val label = rarityKey.replaceFirstChar { it.uppercaseChar() }
                                val rColor = when (rarityKey) {
                                    "common" -> UiKit.color(context, R.color.zone_green)
                                    "rare" -> UiKit.color(context, R.color.brand_gold_end)
                                    "epic" -> UiKit.color(context, R.color.zone_purple)
                                    else -> UiKit.color(context, R.color.zone_orange)
                                }
                                addView(UiKit.row(context, 6).apply {
                                    gravity = Gravity.CENTER_VERTICAL
                                    addView(UiKit.pill(context, label, rColor, Color.WHITE).apply {
                                        layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 84), LinearLayout.LayoutParams.WRAP_CONTENT)
                                    })
                                    addView(UiKit.text(context, "$pct%", 13, UiKit.textPrimary(context), true))
                                })
                                addView(UiKit.spacer(context, 3))
                            }

                            addView(UiKit.spacer(context, 4))
                            addView(UiKit.text(context, "⏱ Thời gian ấp nở: ${formatDurationLabel(egg.hatchDurationSeconds)}", 12, UiKit.textSecondary(context)))
                        }
                    })
                }
                addView(eggFrame)
                addView(UiKit.text(context, egg.name, 12, UiKit.textPrimary(context), true, Gravity.CENTER))
                addView(UiKit.text(context, "🪙 ${egg.price}", 12, UiKit.textSecondary(context), true, Gravity.CENTER))

                addView(UiKit.button(context, "Mua", eggPrimary, Color.WHITE) {
                    if (viewModel.user.coins < egg.price) {
                        showHarmonyDialog(context, "😅", "Chưa Đủ Xu!") {
                            addView(UiKit.text(context, "Bạn cần ${egg.price} 🪙 nhưng hiện tại chỉ có ${viewModel.user.coins} 🪙.", 13, UiKit.textPrimary(context)))
                            addView(UiKit.text(context, "Hãy luyện tập từ vựng hoặc chơi minigame để nhận thêm xu nhé!", 12, UiKit.textSecondary(context)))
                        }
                    } else {
                        viewModel.buyEgg(egg.eggType) { res ->
                            res.onSuccess {
                                showHarmonyDialog(context, "🎉", "Mua Thành Công!") {
                                    addView(UiKit.text(context, "Đã thêm 1 ${egg.name} vào kho đồ của bạn!", 13, UiKit.textPrimary(context)))
                                    addView(UiKit.text(context, "Số dư còn lại: ${it.coins} 🪙", 12, UiKit.textSecondary(context)))
                                }
                            }.onFailure { err ->
                                showHarmonyDialog(context, "⚠️", "Không Thể Mua Trứng") {
                                    addView(UiKit.text(context, err.message ?: "Đã có lỗi xảy ra.", 13, UiKit.textPrimary(context)))
                                }
                            }
                        }
                    }
                }.apply {
                    isEnabled = !viewModel.petActionInProgress
                    textSize = 11f
                    setPadding(0, UiKit.dp(context, 6), 0, UiKit.dp(context, 6))
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                })
            }
            shopCardsRow.addView(card, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        addView(shopCardsRow)
    }
    mainPage.addView(shopSection)

    mainPage.addView(UiKit.spacer(context, 14))
    mainPage.addView(UiKit.divider(context))
    mainPage.addView(UiKit.spacer(context, 14))

    val inventorySection = UiKit.column(context, 8).apply {
        val totalOwnedEggs = viewModel.eggInventory.values.sum()

        addView(UiKit.row(context, 6).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.text(context, "🎒 Kho Đồ Trứng", 17, UiKit.textPrimary(context), true),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                UiKit.pill(
                    context,
                    "Tổng: $totalOwnedEggs quả",
                    UiKit.color(context, R.color.status_warning_bg),
                    UiKit.color(context, R.color.status_warning_text)
                ).apply { textSize = 10f }
            )
        })

        val invCardsRow = UiKit.row(context, 8)
        shopEggs.forEach { egg ->
            val style = eggStyleFor(egg.eggType)
            val count = viewModel.eggInventory[egg.eggType] ?: 0
            val cardBg = if (count > 0) UiKit.surfaceCard(context) else UiKit.surfaceElevated(context)

            val invCard = UiKit.card(context, cardBg, 8).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(UiKit.dp(context, 6), UiKit.dp(context, 10), UiKit.dp(context, 6), UiKit.dp(context, 8))

                val eggFrame = FrameLayout(context).apply {
                    layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 54), UiKit.dp(context, 64))
                    addView(
                        createGraphicEggView(
                            context,
                            style.gradientColors,
                            widthDp = 42,
                            heightDp = 52,
                            isGrayscale = (count == 0)
                        )
                    )
                    addView(createEggCountBadge(context, count))
                }
                addView(eggFrame)
                addView(
                    UiKit.text(
                        context,
                        egg.name,
                        12,
                        if (count > 0) UiKit.textPrimary(context) else UiKit.textMuted(context),
                        true,
                        Gravity.CENTER
                    )
                )

                if (count > 0) {
                    addView(
                        UiKit.button(
                            context,
                            "Đem Ấp",
                            UiKit.color(context, R.color.zone_blue),
                            Color.WHITE
                        ) {
                            if (viewModel.activeIncubator != null) {
                                showHarmonyDialog(context, "⚠️", "Lồng Đang Bận!") {
                                    addView(UiKit.text(context, "Hiện tại chỗ ấp đang có 1 quả trứng đang ấp dở.", 13, UiKit.textPrimary(context)))
                                    addView(UiKit.text(context, "Hãy chờ nở quả trứng hiện tại trước khi ấp quả mới nhé!", 12, UiKit.textSecondary(context)))
                                }
                            } else {
                                viewModel.startIncubator(egg.eggType) { res ->
                                    res.onSuccess {
                                        showHarmonyDialog(context, "🥚", "Đã Đặt Vào Chỗ Ấp!") {
                                            addView(UiKit.text(context, "Đã đưa 1 ${egg.name} vào lồng ấp.", 13, UiKit.textPrimary(context)))
                                        }
                                    }.onFailure { err ->
                                        showHarmonyDialog(context, "⚠️", "Không Thể Bắt Đầu Ấp") {
                                            addView(UiKit.text(context, err.message ?: "Đã có lỗi xảy ra.", 13, UiKit.textPrimary(context)))
                                        }
                                    }
                                }
                            }
                        }.apply {
                            isEnabled = !viewModel.petActionInProgress
                            textSize = 10f
                            setPadding(0, UiKit.dp(context, 6), 0, UiKit.dp(context, 6))
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                        }
                    )
                } else {
                    addView(UiKit.text(context, "Đã hết", 11, UiKit.textMuted(context), false, Gravity.CENTER).apply {
                        setPadding(0, UiKit.dp(context, 4), 0, UiKit.dp(context, 4))
                    })
                }
            }
            invCardsRow.addView(invCard, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        }
        addView(invCardsRow)
    }
    mainPage.addView(inventorySection)

    mainPage.addView(UiKit.spacer(context, 14))
    mainPage.addView(UiKit.divider(context))
    mainPage.addView(UiKit.spacer(context, 14))

    val incubatorSection = UiKit.column(context, 8).apply {
        addView(UiKit.row(context, 6).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(UiKit.text(context, "🥚 Chỗ Ấp Trứng", 17, UiKit.textPrimary(context), true))

            addView(TextView(context).apply {
                text = "!"
                textSize = 11f
                setTextColor(Color.WHITE)
                typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
                gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(UiKit.color(context, R.color.zone_blue))
                }
                val sz = UiKit.dp(context, 20)
                layoutParams = LinearLayout.LayoutParams(sz, sz)
                isClickable = true
                setOnClickListener {
                    showHarmonyDialog(context, "⏱", "Thời Gian Ấp Trứng") {
                        addView(UiKit.text(context, "Thời gian cần thiết để mỗi loại trứng nở:", 13, UiKit.textSecondary(context)))
                        addView(UiKit.spacer(context, 6))

                        shopEggs.forEach { egg ->
                            val tColor = UiKit.color(context, eggStyleFor(egg.eggType).primaryColorRes)
                            addView(UiKit.row(context, 6).apply {
                                gravity = Gravity.CENTER_VERTICAL
                                addView(UiKit.pill(context, egg.name, tColor, Color.WHITE).apply {
                                    layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 108), LinearLayout.LayoutParams.WRAP_CONTENT)
                                })
                                addView(UiKit.text(context, "⏳  ${formatDurationLabel(egg.hatchDurationSeconds)}", 13, UiKit.textPrimary(context), true))
                            })
                            addView(UiKit.spacer(context, 4))
                        }
                    }
                }
            })
            addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        })

        val incubatorCard = UiKit.card(context, padding = 18).apply {
            gravity = Gravity.CENTER

            val active = viewModel.activeIncubator
            if (active == null) {
                addView(
                    createGraphicEggView(
                        context,
                        intArrayOf(0xFFD3DCE6.toInt(), 0xFF9FB1C3.toInt()),
                        widthDp = 50,
                        heightDp = 64,
                        isGrayscale = true
                    )
                )
                addView(UiKit.text(context, "Ôi chỗ ấp trống rồi!", 15, UiKit.textPrimary(context), true, Gravity.CENTER))
                addView(UiKit.text(context, "Hãy chọn 1 quả trứng từ Kho Đồ ở trên rồi bấm \"Đem Ấp\" nhé ✨", 12, UiKit.textSecondary(context), false, Gravity.CENTER))
            } else {
                val currentEgg = shopEggs.firstOrNull { it.eggType == active.eggType } ?: shopEggs.first()
                val style = eggStyleFor(active.eggType)
                val remaining = active.currentRemainingSeconds(SystemClock.elapsedRealtime())

                addView(createGraphicEggView(context, style.gradientColors, widthDp = 54, heightDp = 68))
                addView(UiKit.text(context, "Đang ấp: ${currentEgg.name}", 15, UiKit.textPrimary(context), true, Gravity.CENTER))

                val pillLabel = if (remaining > 0) "⏱ Còn lại: ${formatCountdown(remaining)}" else "✨ Trứng đã sẵn sàng nở!"
                countdownLabel = UiKit.pill(
                    context,
                    pillLabel,
                    if (remaining > 0) UiKit.color(context, R.color.status_warning_bg) else UiKit.color(context, R.color.status_success_bg),
                    if (remaining > 0) UiKit.color(context, R.color.status_warning_text) else UiKit.color(context, R.color.status_success_text)
                )
                addView(countdownLabel)

                hatchBtn = UiKit.gradientButton(
                    context,
                    if (remaining > 0) "Ấp Nở (${formatCountdown(remaining)})" else "Ấp Nở Ngay ✨",
                    UiKit.color(context, R.color.zone_green),
                    UiKit.color(context, R.color.zone_green_end),
                    Color.WHITE
                ) {
                    viewModel.hatchIncubator { res ->
                        res.onSuccess { hatched ->
                            val pet = hatched.pet
                            val (rColorRes, _) = rarityStyle(pet.rarity)
                            showHarmonyDialog(context, "🎊", "Trứng Đã Nở!") {
                                addView(UiKit.column(context, 6).apply {
                                    gravity = Gravity.CENTER
                                    addView(UiKit.text(context, pet.emoji, 48, gravity = Gravity.CENTER))
                                    addView(UiKit.text(context, "${pet.name} (${pet.title})", 15, UiKit.textPrimary(context), true, Gravity.CENTER))
                                    addView(UiKit.pill(context, pet.rarity.replaceFirstChar { it.uppercaseChar() }, UiKit.color(context, rColorRes), Color.WHITE))
                                    addView(UiKit.spacer(context, 4))
                                    val note = if (hatched.newlyUnlocked) {
                                        "Linh thú mới toanh đã được mở khóa trong bộ sưu tập!"
                                    } else {
                                        "Bạn đã sở hữu thêm 1 bạn ${pet.title} (Tổng: ${pet.quantity})!"
                                    }
                                    addView(UiKit.text(context, note, 12, UiKit.textSecondary(context), false, Gravity.CENTER))
                                })
                            }
                        }.onFailure { err ->
                            showHarmonyDialog(context, "⏳", "Trứng Chưa Nở") {
                                addView(UiKit.text(context, err.message ?: "Trứng vẫn đang trong quá trình ấp.", 13, UiKit.textPrimary(context)))
                            }
                            viewModel.loadPetState()
                        }
                    }
                }.apply {
                    isEnabled = !viewModel.petActionInProgress
                    textSize = 13f
                    setPadding(UiKit.dp(context, 24), UiKit.dp(context, 10), UiKit.dp(context, 24), UiKit.dp(context, 10))
                }
                addView(hatchBtn)
            }
        }
        addView(incubatorCard)
    }
    mainPage.addView(incubatorSection)

    mainPage.addView(UiKit.spacer(context, 14))
    mainPage.addView(UiKit.divider(context))
    mainPage.addView(UiKit.spacer(context, 14))

    val collectionSection = UiKit.column(context, 8).apply {
        val unlockedCount = viewModel.pets.count { it.unlocked }
        val totalCount = viewModel.pets.size

        addView(UiKit.row(context, 6).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.text(context, "🏆 Bộ Sưu Tập Linh Thú", 17, UiKit.textPrimary(context), true),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            addView(
                UiKit.pill(
                    context,
                    "$unlockedCount/$totalCount đã mở",
                    UiKit.color(context, R.color.zone_purple_soft),
                    UiKit.color(context, R.color.zone_purple_text)
                ).apply { textSize = 10f }
            )
        })

        val petsGrid = UiKit.column(context, 8)
        viewModel.pets.chunked(4).forEach { rowPets ->
            petsGrid.addView(UiKit.row(context, 6).apply {
                rowPets.forEach { pet ->
                    val (rarityColorRes, cardBgColorRes) = rarityStyle(pet.rarity)
                    val rarityColor = UiKit.color(context, rarityColorRes)
                    val petBg = UiKit.color(context, cardBgColorRes)
                    val rarityLabel = pet.rarity.replaceFirstChar { it.uppercaseChar() }

                    addView(UiKit.column(context, 4).apply {
                        gravity = Gravity.CENTER_HORIZONTAL
                        setPadding(UiKit.dp(context, 4), UiKit.dp(context, 8), UiKit.dp(context, 4), UiKit.dp(context, 8))

                        if (pet.unlocked) {
                            UiKit.outlinedBackground(this, petBg, rarityColor, 16, 2)
                            elevation = UiKit.dp(context, 2).toFloat()

                            val avatarCircle = FrameLayout(context).apply {
                                val haloSize = UiKit.dp(context, 38)
                                layoutParams = LinearLayout.LayoutParams(haloSize, haloSize)
                                background = GradientDrawable().apply {
                                    shape = GradientDrawable.OVAL
                                    setColor(UiKit.surfaceCard(context))
                                    setStroke(UiKit.dp(context, 1), rarityColor)
                                }
                                addView(UiKit.text(context, pet.emoji, 22, gravity = Gravity.CENTER).apply {
                                    layoutParams = FrameLayout.LayoutParams(
                                        FrameLayout.LayoutParams.MATCH_PARENT,
                                        FrameLayout.LayoutParams.MATCH_PARENT
                                    )
                                })
                            }
                            addView(avatarCircle)
                            addView(UiKit.text(context, pet.title, 10, UiKit.textPrimary(context), true, Gravity.CENTER))
                            addView(UiKit.pill(context, rarityLabel, rarityColor, Color.WHITE).apply {
                                textSize = 8f
                                setPadding(UiKit.dp(context, 5), UiKit.dp(context, 1), UiKit.dp(context, 5), UiKit.dp(context, 1))
                            })
                            if (pet.quantity > 1) {
                                addView(UiKit.pill(context, "×${pet.quantity}", UiKit.textPrimary(context), UiKit.surfaceCard(context)).apply {
                                    textSize = 8.5f
                                    setPadding(UiKit.dp(context, 6), 0, UiKit.dp(context, 6), 0)
                                })
                            } else {
                                addView(UiKit.spacer(context, 4))
                            }
                        } else {
                            val lockedBg = UiKit.color(context, R.color.locked_surface)
                            val lockedBorder = UiKit.cardBorder(context)
                            val lockedFg = UiKit.color(context, R.color.locked_text)
                            background = GradientDrawable().apply {
                                cornerRadius = UiKit.dp(context, 16).toFloat()
                                setColor(lockedBg)
                                setStroke(UiKit.dp(context, 1), lockedBorder, UiKit.dp(context, 4).toFloat(), UiKit.dp(context, 2).toFloat())
                            }
                            val shadowCircle = FrameLayout(context).apply {
                                val haloSize = UiKit.dp(context, 38)
                                layoutParams = LinearLayout.LayoutParams(haloSize, haloSize)
                                background = GradientDrawable().apply {
                                    shape = GradientDrawable.OVAL
                                    setColor(UiKit.surfaceElevated(context))
                                }
                                addView(UiKit.text(context, "?", 18, lockedFg, true, Gravity.CENTER).apply {
                                    layoutParams = FrameLayout.LayoutParams(
                                        FrameLayout.LayoutParams.MATCH_PARENT,
                                        FrameLayout.LayoutParams.MATCH_PARENT
                                    )
                                })
                            }
                            addView(shadowCircle)
                            addView(UiKit.text(context, "???", 10, lockedFg, true, Gravity.CENTER))
                            addView(UiKit.pill(context, "Chưa có", UiKit.surfaceCard(context), lockedFg).apply {
                                textSize = 8f
                                setPadding(UiKit.dp(context, 5), UiKit.dp(context, 1), UiKit.dp(context, 5), UiKit.dp(context, 1))
                            })
                            addView(UiKit.spacer(context, 4))
                        }
                    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
                }
                repeat(4 - rowPets.size) {
                    addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
                }
            })
        }
        addView(petsGrid)
    }
    mainPage.addView(collectionSection)

    return UiKit.scrollContent(context, mainPage)
}
