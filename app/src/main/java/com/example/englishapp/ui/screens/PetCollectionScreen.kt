package com.example.englishapp.ui.screens

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.example.englishapp.R
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

private data class EggInfo(
    val typeId: String,
    val name: String,
    val price: Int,
    val primaryColorRes: Int,
    val gradientColors: IntArray,
    val rates: List<Pair<String, Int>>,
    val hatchTimeStr: String,
    val description: String
)

private data class PetCardItem(
    val id: String,
    val name: String,
    val title: String,
    val emoji: String,
    val rarity: String,
    val rarityColorRes: Int,
    val cardBgColorRes: Int,
    var unlocked: Boolean = false,
    var duplicateCount: Int = 0
)

private val SHOP_EGG_LIST = listOf(
    EggInfo(
        typeId = "common",
        name = "Trứng Thường",
        price = 50,
        primaryColorRes = R.color.zone_green,
        gradientColors = intArrayOf(0xFF7BE495.toInt(), 0xFF2EC27E.toInt()),
        rates = listOf("Common" to 70, "Rare" to 25, "Epic" to 4, "Legendary" to 1),
        hatchTimeStr = "5 phút",
        description = "Trứng cỏ mùa xuân tươi tắn, thích hợp cho các nhà thám hiểm mới."
    ),
    EggInfo(
        typeId = "rare",
        name = "Trứng Hiếm",
        price = 150,
        primaryColorRes = R.color.brand_gold_end,
        gradientColors = intArrayOf(0xFFFFE082.toInt(), 0xFFF5A623.toInt()),
        rates = listOf("Common" to 20, "Rare" to 55, "Epic" to 20, "Legendary" to 5),
        hatchTimeStr = "30 phút",
        description = "Trứng hoàng gia lấp lánh ánh kim, tỏa ra hào quang ấm áp."
    ),
    EggInfo(
        typeId = "epic",
        name = "Trứng Sử Thi",
        price = 400,
        primaryColorRes = R.color.zone_purple,
        gradientColors = intArrayOf(0xFFC39BD3.toInt(), 0xFF8B6CF6.toInt()),
        rates = listOf("Common" to 5, "Rare" to 20, "Epic" to 55, "Legendary" to 20),
        hatchTimeStr = "2 giờ",
        description = "Trứng ma thuật vũ trụ huyền bí, mang linh hồn rồng thần & kỳ lân."
    )
)

private fun createPetCatalog(): MutableList<PetCardItem> = mutableListOf(
    PetCardItem(
        id = "bunny",
        name = "Sunny Bunny",
        title = "Thỏ Mặt Trời",
        emoji = "🐰",
        rarity = "Common",
        rarityColorRes = R.color.zone_green,
        cardBgColorRes = R.color.zone_green_soft,
        unlocked = true,
        duplicateCount = 2
    ),
    PetCardItem(
        id = "milo_fox",
        name = "Milo Fox",
        title = "Cáo Tinh Anh",
        emoji = "🦊",
        rarity = "Common",
        rarityColorRes = R.color.zone_green,
        cardBgColorRes = R.color.zone_green_soft,
        unlocked = true,
        duplicateCount = 1
    ),
    PetCardItem(
        id = "cloud_cat",
        name = "Cloud Cat",
        title = "Miêu Bạch Vân",
        emoji = "🐱",
        rarity = "Common",
        rarityColorRes = R.color.zone_green,
        cardBgColorRes = R.color.zone_green_soft,
        unlocked = false,
        duplicateCount = 0
    ),
    PetCardItem(
        id = "golden_fox",
        name = "Golden Fox",
        title = "Hồ Ly Kim Quang",
        emoji = "🦊",
        rarity = "Rare",
        rarityColorRes = R.color.brand_gold_end,
        cardBgColorRes = R.color.status_warning_bg,
        unlocked = true,
        duplicateCount = 1
    ),
    PetCardItem(
        id = "moon_panda",
        name = "Moon Panda",
        title = "Nguyệt Dạ Hùng",
        emoji = "🐼",
        rarity = "Rare",
        rarityColorRes = R.color.brand_gold_end,
        cardBgColorRes = R.color.status_warning_bg,
        unlocked = false,
        duplicateCount = 0
    ),
    PetCardItem(
        id = "star_dragon",
        name = "Star Dragon",
        title = "Long Thần Tinh Tú",
        emoji = "🐲",
        rarity = "Epic",
        rarityColorRes = R.color.zone_purple,
        cardBgColorRes = R.color.zone_purple_soft,
        unlocked = false,
        duplicateCount = 0
    ),
    PetCardItem(
        id = "rainbow_unicorn",
        name = "Rainbow Unicorn",
        title = "Kỳ Lân Cầu Vồng",
        emoji = "🦄",
        rarity = "Legendary",
        rarityColorRes = R.color.zone_orange,
        cardBgColorRes = R.color.zone_orange_soft,
        unlocked = false,
        duplicateCount = 0
    )
)

private object PetWorldState {
    var coins: Int = 350
    val eggInventoryCounts = mutableMapOf(
        "common" to 3,
        "rare" to 1,
        "epic" to 0
    )
    var activeEggTypeId: String? = "common"
    var activeEggTimeRemaining: String = "03:45"

    val catalog: MutableList<PetCardItem> = createPetCatalog()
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
        if (isGrayscale) intArrayOf(0xFFD3DCE6.toInt(), 0xFF9FB1C3.toInt())
        else gradientColors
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
    if (viewModel.user.coins > 0 && PetWorldState.coins < viewModel.user.coins) {
        PetWorldState.coins = viewModel.user.coins
    }

    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val mainPage = UiKit.column(context, 0).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dp(context, 32))
    }

    fun renderUi() {
        mainPage.removeAllViews()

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
                    "🪙 ${PetWorldState.coins}",
                    UiKit.color(context, R.color.brand_gold_soft),
                    UiKit.color(context, R.color.status_warning_text)
                ).apply { textSize = 14f }
            )
        }
        mainPage.addView(header)
        mainPage.addView(UiKit.spacer(context, 14))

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
            SHOP_EGG_LIST.forEach { egg ->
                val eggPrimary = UiKit.color(context, egg.primaryColorRes)
                val card = UiKit.card(context, padding = 8).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    setPadding(UiKit.dp(context, 6), UiKit.dp(context, 10), UiKit.dp(context, 6), UiKit.dp(context, 8))

                    val eggFrame = FrameLayout(context).apply {
                        layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 54), UiKit.dp(context, 64))
                        addView(createGraphicEggView(context, egg.gradientColors, widthDp = 42, heightDp = 52))
                        addView(createBubbleInfoButton(context) {
                            showHarmonyDialog(context, "🥚", egg.name) {
                                addView(UiKit.text(context, egg.description, 13, UiKit.textSecondary(context)))
                                addView(UiKit.spacer(context, 6))
                                addView(UiKit.text(context, "📊 Tỷ lệ nở ra thú cưng:", 13, UiKit.textPrimary(context), true))
                                addView(UiKit.spacer(context, 4))

                                egg.rates.forEach { (rarity, pct) ->
                                    val rColor = when (rarity) {
                                        "Common" -> UiKit.color(context, R.color.zone_green)
                                        "Rare" -> UiKit.color(context, R.color.brand_gold_end)
                                        "Epic" -> UiKit.color(context, R.color.zone_purple)
                                        else -> UiKit.color(context, R.color.zone_orange)
                                    }
                                    addView(UiKit.row(context, 6).apply {
                                        gravity = Gravity.CENTER_VERTICAL
                                        addView(UiKit.pill(context, rarity, rColor, Color.WHITE).apply {
                                            layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 84), LinearLayout.LayoutParams.WRAP_CONTENT)
                                        })
                                        addView(UiKit.text(context, "$pct%", 13, UiKit.textPrimary(context), true))
                                    })
                                    addView(UiKit.spacer(context, 3))
                                }

                                addView(UiKit.spacer(context, 4))
                                addView(UiKit.text(context, "⏱ Thời gian ấp nở: ${egg.hatchTimeStr}", 12, UiKit.textSecondary(context)))
                            }
                        })
                    }
                    addView(eggFrame)
                    addView(UiKit.text(context, egg.name, 12, UiKit.textPrimary(context), true, Gravity.CENTER))
                    addView(UiKit.text(context, "🪙 ${egg.price}", 12, UiKit.textSecondary(context), true, Gravity.CENTER))

                    addView(UiKit.button(context, "Mua", eggPrimary, Color.WHITE) {
                        if (PetWorldState.coins >= egg.price) {
                            PetWorldState.coins -= egg.price
                            val currentCount = PetWorldState.eggInventoryCounts[egg.typeId] ?: 0
                            PetWorldState.eggInventoryCounts[egg.typeId] = currentCount + 1

                            showHarmonyDialog(context, "🎉", "Mua Thành Công!") {
                                addView(UiKit.text(context, "Đã thêm 1 ${egg.name} vào kho đồ của bạn!", 13, UiKit.textPrimary(context)))
                                addView(UiKit.text(context, "Bạn có thể vào khu vực Kho Đồ bên dưới để đưa vào lồng ấp.", 12, UiKit.textSecondary(context)))
                            }
                            renderUi()
                        } else {
                            showHarmonyDialog(context, "😅", "Chưa Đủ Xu!") {
                                addView(UiKit.text(context, "Bạn cần ${egg.price} 🪙 nhưng hiện tại chỉ có ${PetWorldState.coins} 🪙.", 13, UiKit.textPrimary(context)))
                                addView(UiKit.text(context, "Hãy luyện tập từ vựng hoặc chơi minigame để nhận thêm xu nhé!", 12, UiKit.textSecondary(context)))
                            }
                        }
                    }.apply {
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
            val totalOwnedEggs = PetWorldState.eggInventoryCounts.values.sum()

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
            SHOP_EGG_LIST.forEach { egg ->
                val count = PetWorldState.eggInventoryCounts[egg.typeId] ?: 0
                val cardBg = if (count > 0) UiKit.surfaceCard(context) else UiKit.surfaceElevated(context)

                val invCard = UiKit.card(context, cardBg, 8).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    setPadding(UiKit.dp(context, 6), UiKit.dp(context, 10), UiKit.dp(context, 6), UiKit.dp(context, 8))

                    val eggFrame = FrameLayout(context).apply {
                        layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 54), UiKit.dp(context, 64))
                        addView(
                            createGraphicEggView(
                                context,
                                egg.gradientColors,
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
                                if (PetWorldState.activeEggTypeId != null) {
                                    showHarmonyDialog(context, "⚠️", "Lồng Đang Bận!") {
                                        addView(UiKit.text(context, "Hiện tại chỗ ấp đang có 1 quả trứng đang ấp dở.", 13, UiKit.textPrimary(context)))
                                        addView(UiKit.text(context, "Hãy chờ hoặc ấp nở quả trứng hiện tại trước khi ấp quả mới nhé!", 12, UiKit.textSecondary(context)))
                                    }
                                } else {
                                    PetWorldState.eggInventoryCounts[egg.typeId] = count - 1
                                    PetWorldState.activeEggTypeId = egg.typeId
                                    PetWorldState.activeEggTimeRemaining = when (egg.typeId) {
                                        "common" -> "05:00"
                                        "rare" -> "30:00"
                                        else -> "02:00:00"
                                    }
                                    showHarmonyDialog(context, "🥚", "Đã Đặt Vào Chỗ Ấp!") {
                                        addView(UiKit.text(context, "Đã đưa 1 ${egg.name} vào lồng ấp duy nhất.", 13, UiKit.textPrimary(context)))
                                    }
                                    renderUi()
                                }
                            }.apply {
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

                            listOf(
                                Triple("Trứng Thường", "5 phút", UiKit.color(context, R.color.zone_green)),
                                Triple("Trứng Hiếm", "30 phút", UiKit.color(context, R.color.brand_gold_end)),
                                Triple("Trứng Sử Thi", "2 giờ", UiKit.color(context, R.color.zone_purple))
                            ).forEach { (tName, tTime, tColor) ->
                                addView(UiKit.row(context, 6).apply {
                                    gravity = Gravity.CENTER_VERTICAL
                                    addView(UiKit.pill(context, tName, tColor, Color.WHITE).apply {
                                        layoutParams = LinearLayout.LayoutParams(UiKit.dp(context, 108), LinearLayout.LayoutParams.WRAP_CONTENT)
                                    })
                                    addView(UiKit.text(context, "⏳  $tTime", 13, UiKit.textPrimary(context), true))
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

                val activeTypeId = PetWorldState.activeEggTypeId
                if (activeTypeId == null) {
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
                    val currentEgg = SHOP_EGG_LIST.firstOrNull { it.typeId == activeTypeId } ?: SHOP_EGG_LIST[0]
                    addView(createGraphicEggView(context, currentEgg.gradientColors, widthDp = 54, heightDp = 68))
                    addView(UiKit.text(context, "Đang ấp: ${currentEgg.name}", 15, UiKit.textPrimary(context), true, Gravity.CENTER))
                    addView(
                        UiKit.pill(
                            context,
                            "⏱ Còn lại: ${PetWorldState.activeEggTimeRemaining}",
                            UiKit.color(context, R.color.status_warning_bg),
                            UiKit.color(context, R.color.status_warning_text)
                        )
                    )
                    addView(
                        UiKit.gradientButton(
                            context,
                            "Ấp Nở Ngay ✨",
                            UiKit.color(context, R.color.zone_green),
                            UiKit.color(context, R.color.zone_green_end),
                            Color.WHITE
                        ) {
                            val candidates = PetWorldState.catalog
                            val hatchedPet = when (activeTypeId) {
                                "epic" -> candidates.firstOrNull { it.rarity == "Epic" || it.rarity == "Legendary" } ?: candidates.random()
                                "rare" -> candidates.firstOrNull { it.rarity == "Rare" } ?: candidates.random()
                                else -> candidates.firstOrNull { it.rarity == "Common" } ?: candidates.first()
                            }

                            hatchedPet.unlocked = true
                            hatchedPet.duplicateCount += 1
                            PetWorldState.activeEggTypeId = null

                            showHarmonyDialog(context, "🎊", "Trứng Đã Nở!") {
                                addView(UiKit.column(context, 6).apply {
                                    gravity = Gravity.CENTER
                                    addView(UiKit.text(context, hatchedPet.emoji, 48, gravity = Gravity.CENTER))
                                    addView(UiKit.text(context, "${hatchedPet.name} (${hatchedPet.title})", 15, UiKit.textPrimary(context), true, Gravity.CENTER))
                                    addView(UiKit.pill(context, hatchedPet.rarity, UiKit.color(context, hatchedPet.rarityColorRes), Color.WHITE))
                                    addView(UiKit.spacer(context, 4))
                                    val note = if (hatchedPet.duplicateCount > 1) {
                                        "Bạn đã sở hữu thêm 1 bạn ${hatchedPet.title} (Tổng: ${hatchedPet.duplicateCount})!"
                                    } else {
                                        "Linh thú mới toanh đã được mở khóa trong bộ sưu tập!"
                                    }
                                    addView(UiKit.text(context, note, 12, UiKit.textSecondary(context), false, Gravity.CENTER))
                                })
                            }
                            renderUi()
                        }.apply {
                            textSize = 13f
                            setPadding(UiKit.dp(context, 24), UiKit.dp(context, 10), UiKit.dp(context, 24), UiKit.dp(context, 10))
                        }
                    )
                }
            }
            addView(incubatorCard)
        }
        mainPage.addView(incubatorSection)

        mainPage.addView(UiKit.spacer(context, 14))
        mainPage.addView(UiKit.divider(context))
        mainPage.addView(UiKit.spacer(context, 14))

        val collectionSection = UiKit.column(context, 8).apply {
            val unlockedCount = PetWorldState.catalog.count { it.unlocked }
            val totalCount = PetWorldState.catalog.size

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
            PetWorldState.catalog.chunked(4).forEach { rowPets ->
                petsGrid.addView(UiKit.row(context, 6).apply {
                    rowPets.forEach { pet ->
                        val rarityColor = UiKit.color(context, pet.rarityColorRes)
                        val petBg = UiKit.color(context, pet.cardBgColorRes)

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
                                addView(UiKit.pill(context, pet.rarity, rarityColor, Color.WHITE).apply {
                                    textSize = 8f
                                    setPadding(UiKit.dp(context, 5), UiKit.dp(context, 1), UiKit.dp(context, 5), UiKit.dp(context, 1))
                                })
                                if (pet.duplicateCount > 1) {
                                    addView(UiKit.pill(context, "×${pet.duplicateCount}", UiKit.textPrimary(context), UiKit.surfaceCard(context)).apply {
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
    }

    renderUi()
    return UiKit.scrollContent(context, mainPage)
}
