package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.example.englishapp.R
import com.example.englishapp.ui.CompletionPopup
import com.example.englishapp.ui.CompletionPopupAction
import com.example.englishapp.ui.CompletionPopupConfig
import com.example.englishapp.ui.RewardStat
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel
import kotlin.random.Random

private const val COOP_DARK_INK = 0xFF162B40.toInt()
private const val COOP_DARK_MUTED = 0xFF475569.toInt()
private const val COOP_LIGHT_CARD = 0xFFFFFFFF.toInt()
private const val COOP_LIGHT_BORDER = 0xFFCBD5E1.toInt()

// Persists local quiz index & assist mode across ScreenHostFragment re-renders
private var coopQuestionSeed = 0
private var coopAnsweringAssist = false

fun TrophiesScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    val room = viewModel.coopRoom

    if (room == null) {
        coopAnsweringAssist = false
        // ==========================================
        // 1. LOBBY (SẢNH CHỜ)
        // ==========================================
        page.addView(UiKit.column(context, 4).apply {
            addView(UiKit.text(context, "🐾 Giải Cứu Linh Thú", 24, UiKit.textPrimary(context), true))
            addView(
                UiKit.text(
                    context,
                    "Chế độ đồng đội 2 người · Trả lời từ vựng hạ Quái vật & nhận +150 Xu!",
                    13,
                    UiKit.textSecondary(context)
                )
            )
        })

        if (!viewModel.coopActionMessage.isNullOrBlank()) {
            page.addView(
                UiKit.card(context, UiKit.color(context, R.color.status_success_bg), 14).apply {
                    addView(
                        UiKit.text(
                            context,
                            viewModel.coopActionMessage.orEmpty(),
                            13,
                            UiKit.color(context, R.color.status_success_text),
                            true
                        )
                    )
                }
            )
        }

        if (!viewModel.coopError.isNullOrBlank()) {
            page.addView(
                UiKit.card(context, UiKit.color(context, R.color.status_error_bg), 14).apply {
                    addView(
                        UiKit.text(
                            context,
                            "⚠️ ${viewModel.coopError}",
                            13,
                            UiKit.color(context, R.color.status_error_text),
                            true
                        )
                    )
                }
            )
        }

        // Create Room Card
        page.addView(UiKit.card(context, COOP_LIGHT_CARD, 18).apply {
            UiKit.outlinedBackground(this, COOP_LIGHT_CARD, COOP_LIGHT_BORDER, 22, 1)
            addView(UiKit.text(context, "🐉 Nhiệm vụ Giải cứu", 18, COOP_DARK_INK, true))
            addView(
                UiKit.text(
                    context,
                    "Tạo phòng mới để nhận mã 4 chữ số, sau đó đọc mã cho bạn cùng chơi tham gia.",
                    13,
                    COOP_DARK_MUTED
                )
            )
            addView(
                UiKit.gradientButton(
                    context,
                    if (viewModel.isCoopLoading) "Đang tạo phòng..." else "➕  Tạo phòng Giải cứu",
                    UiKit.color(context, R.color.zone_purple),
                    UiKit.color(context, R.color.zone_purple_end),
                    Color.WHITE
                ) {
                    if (!viewModel.isCoopLoading) viewModel.createCoopRoom()
                }
            )
        })

        // Join Room Card
        page.addView(UiKit.card(context, COOP_LIGHT_CARD, 18).apply {
            UiKit.outlinedBackground(this, COOP_LIGHT_CARD, COOP_LIGHT_BORDER, 22, 1)
            addView(UiKit.text(context, "🔑 Tham gia phòng có sẵn", 17, COOP_DARK_INK, true))
            val codeInput = UiKit.input(context, "Nhập mã phòng 4 chữ số (VD: 4829)").apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                filters = arrayOf(InputFilter.LengthFilter(6))
                setTextColor(COOP_DARK_INK)
                setHintTextColor(0xFF94A3B8.toInt())
                UiKit.outlinedBackground(this, 0xFFF8FAFC.toInt(), COOP_LIGHT_BORDER, 14, 1)
            }
            addView(codeInput)
            addView(
                UiKit.gradientButton(
                    context,
                    if (viewModel.isCoopLoading) "Đang vào phòng..." else "🚀  Tham gia phòng",
                    UiKit.color(context, R.color.zone_blue),
                    UiKit.color(context, R.color.zone_blue_end),
                    Color.WHITE
                ) {
                    if (!viewModel.isCoopLoading) {
                        viewModel.joinCoopRoom(codeInput.text.toString())
                    }
                }
            )
        })

        return UiKit.scrollContent(context, page)
    }

    // ==========================================
    // 2. ACTIVE CO-OP BATTLE (CHIẾN ĐẤU ĐỒNG ĐỘI)
    // ==========================================
    page.addView(UiKit.row(context, 8).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(
            UiKit.pill(
                context,
                "🔑 Mã phòng: ${room.roomCode}",
                0xFFEDE9FE.toInt(),
                0xFF5B21B6.toInt()
            ).apply { textSize = 14f },
            LinearLayout.LayoutParams(0, -2, 1f)
        )
        addView(
            UiKit.button(context, "Rời phòng", 0xFFFEE2E2.toInt(), 0xFFB91C1C.toInt()) {
                viewModel.leaveCoopRoom()
            }.apply {
                textSize = 12f
                setPadding(UiKit.dp(context, 12), UiKit.dp(context, 8), UiKit.dp(context, 12), UiKit.dp(context, 8))
            }
        )
    })

    if (room.status == "waiting") {
        page.addView(UiKit.card(context, 0xFFFFF3D1.toInt(), 14).apply {
            UiKit.outlinedBackground(this, 0xFFFFF3D1.toInt(), 0xFFF59E0B.toInt(), 16, 1)
            addView(
                UiKit.text(
                    context,
                    "⏳ Đang chờ đồng đội nhập mã phòng: ${room.roomCode}",
                    15,
                    0xFF92400E.toInt(),
                    true,
                    Gravity.CENTER
                )
            )
            addView(
                UiKit.text(
                    context,
                    "Bạn có thể bắt đầu trả lời trước hoặc đợi bạn cùng vào!",
                    12,
                    COOP_DARK_MUTED,
                    false,
                    Gravity.CENTER
                )
            )
        })
    }

    // Boss & Team Status Card
    val hpFraction = (room.bossCurrentHp.toFloat() / room.bossMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
    page.addView(UiKit.card(context, COOP_LIGHT_CARD, 16).apply {
        UiKit.outlinedBackground(this, COOP_LIGHT_CARD, COOP_LIGHT_BORDER, 22, 1)
        addView(UiKit.text(context, "🐉  ⛓️  🐾", 40, gravity = Gravity.CENTER))
        addView(
            UiKit.text(
                context,
                "Quái Vật Canh Giữ Linh Thú",
                17,
                COOP_DARK_INK,
                true,
                Gravity.CENTER
            )
        )
        addView(
            UiKit.row(context, 8).apply {
                gravity = Gravity.CENTER_VERTICAL
                addView(
                    UiKit.text(
                        context,
                        "❤️ Máu Boss: ${room.bossCurrentHp} / ${room.bossMaxHp} HP",
                        13,
                        0xFFB91C1C.toInt(),
                        true
                    ),
                    LinearLayout.LayoutParams(0, -2, 1f)
                )
                addView(
                    UiKit.pill(
                        context,
                        "🔥 Combo x${room.comboCount}",
                        0xFFFFF3D1.toInt(),
                        0xFF92400E.toInt()
                    )
                )
            }
        )
        addView(
            UiKit.progressBar(
                context,
                hpFraction,
                0xFFEF4444.toInt(),
                0xFFFEE2E2.toInt(),
                12
            )
        )
        addView(UiKit.row(context, 8).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(
                UiKit.text(
                    context,
                    "🧑🏻‍🚀 ${room.hostName}  🤝  ${room.guestName ?: "Đang chờ..."}",
                    13,
                    COOP_DARK_INK,
                    true
                ),
                LinearLayout.LayoutParams(0, -2, 1f)
            )
            addView(
                UiKit.pill(
                    context,
                    "⭐ ${room.sharedScore} điểm",
                    0xFFE6F3FF.toInt(),
                    0xFF1D6EC4.toInt()
                )
            )
        })
    })

    // Teammate Assist Banner
    val assistWord = room.assistWord
    val hasIncomingAssist = assistWord != null && room.assistFromUserId != viewModel.user.id
    if (hasIncomingAssist && assistWord != null) {
        page.addView(UiKit.card(context, 0xFFFFF3D1.toInt(), 14).apply {
            UiKit.outlinedBackground(this, 0xFFFFF3D1.toInt(), 0xFFF59E0B.toInt(), 18, 2)
            addView(
                UiKit.text(
                    context,
                    "🆘 ${room.assistFromName ?: "Đồng đội"} đang nhờ giải cứu từ: \"${assistWord.wordEn}\"!",
                    14,
                    0xFF92400E.toInt(),
                    true,
                    Gravity.CENTER
                )
            )
            if (!coopAnsweringAssist) {
                addView(
                    UiKit.gradientButton(
                        context,
                        "⚡ Giải cứu câu của đồng đội (+35 Sát thương)",
                        UiKit.color(context, R.color.zone_orange),
                        UiKit.color(context, R.color.zone_orange_end),
                        Color.WHITE
                    ) {
                        coopAnsweringAssist = true
                        navigate("trophies")
                    }
                )
            }
        })
    } else if (coopAnsweringAssist && assistWord == null) {
        coopAnsweringAssist = false
    }

    if (!viewModel.coopActionMessage.isNullOrBlank()) {
        page.addView(
            UiKit.pill(
                context,
                viewModel.coopActionMessage.orEmpty(),
                UiKit.color(context, R.color.status_success_bg),
                UiKit.color(context, R.color.status_success_text)
            )
        )
    }

    if (!viewModel.coopError.isNullOrBlank()) {
        page.addView(
            UiKit.pill(
                context,
                "⚠️ ${viewModel.coopError}",
                UiKit.color(context, R.color.status_error_bg),
                UiKit.color(context, R.color.status_error_text)
            )
        )
    }

    // Quiz Card
    if (room.status != "victory") {
        val pool = viewModel.words
        val activeAssist = if (coopAnsweringAssist) assistWord else null
        val questionEn: String
        val correctVi: String
        val choices: List<String>

        if (activeAssist != null) {
            questionEn = activeAssist.wordEn
            correctVi = activeAssist.meaningVi
            choices = (activeAssist.distractors.take(3) + correctVi)
                .distinct()
                .shuffled(Random(coopQuestionSeed + 17))
        } else {
            val word = pool[coopQuestionSeed % pool.size]
            questionEn = word.english
            correctVi = word.vietnamese
            val extraDistractors = pool.asSequence()
                .map { it.vietnamese }
                .filter { it != correctVi }
                .distinct()
                .take(3)
                .toList()
            val rawChoices = (word.distractors + extraDistractors)
                .filter { it != correctVi }
                .distinct()
                .take(3) + correctVi
            choices = rawChoices.shuffled(Random(coopQuestionSeed + 7))
        }

        page.addView(UiKit.card(context, COOP_LIGHT_CARD, 18).apply {
            UiKit.outlinedBackground(this, COOP_LIGHT_CARD, COOP_LIGHT_BORDER, 22, 1)
            addView(
                UiKit.pill(
                    context,
                    if (activeAssist != null) "⚡ ĐANG GIẢI CỨU ĐỒNG ĐỘI (+35 HP)" else "⚔️ TRẢ LỜI ĐỂ TẤN CÔNG (+25 HP)",
                    if (activeAssist != null) 0xFFFFF3D1.toInt() else 0xFFE6F3FF.toInt(),
                    if (activeAssist != null) 0xFF92400E.toInt() else 0xFF1D6EC4.toInt()
                )
            )
            addView(UiKit.text(context, questionEn.uppercase(), 26, COOP_DARK_INK, true, Gravity.CENTER))
            addView(UiKit.text(context, "Chọn nghĩa tiếng Việt đúng:", 13, COOP_DARK_MUTED, false, Gravity.CENTER))

            choices.forEach { option ->
                addView(
                    UiKit.button(context, option, 0xFFF8FAFC.toInt(), COOP_DARK_INK) {
                        val isCorrect = option == correctVi
                        if (isCorrect) {
                            val wasAssist = coopAnsweringAssist
                            coopAnsweringAssist = false
                            coopQuestionSeed += 1
                            viewModel.attackCoopBoss(wasAssist)
                        } else {
                            coopAnsweringAssist = false
                            coopQuestionSeed += 1
                            navigate("trophies")
                        }
                    }.apply {
                        UiKit.applyRippleSurface(this, 0xFFF8FAFC.toInt(), COOP_LIGHT_BORDER, 16, 1)
                    }
                )
            }

            if (activeAssist == null) {
                addView(
                    UiKit.button(
                        context,
                        "🆘 Nhờ đồng đội giúp câu này",
                        0xFFFFF3D1.toInt(),
                        0xFF92400E.toInt()
                    ) {
                        viewModel.requestCoopAssist(questionEn)
                        coopQuestionSeed += 1
                    }.apply {
                        UiKit.applyRippleSurface(this, 0xFFFFF3D1.toInt(), 0xFFF59E0B.toInt(), 16, 1)
                    }
                )
            }
        })
    }

    val rootScroll = UiKit.scrollContent(context, page)

    // Auto-polling every 2 seconds while in Co-op room
    val pollHandler = Handler(Looper.getMainLooper())
    val pollRunnable = object : Runnable {
        override fun run() {
            if (viewModel.coopRoom != null && viewModel.coopRoom?.status != "victory") {
                viewModel.refreshCoopRoom()
                pollHandler.postDelayed(this, 2_000L)
            }
        }
    }
    rootScroll.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(v: View) {
            pollHandler.removeCallbacks(pollRunnable)
            if (room.status != "victory") {
                pollHandler.postDelayed(pollRunnable, 2_000L)
            }
        }

        override fun onViewDetachedFromWindow(v: View) {
            pollHandler.removeCallbacks(pollRunnable)
        }
    })

    // ==========================================
    // 3. VICTORY POPUP (CHIẾN THẮNG & NHẬN THƯỞNG)
    // ==========================================
    if (room.status == "victory") {
        CompletionPopup.attach(
            rootScroll,
            context,
            CompletionPopupConfig(
                key = "coop:victory:${room.roomCode}",
                badgeIcon = "🎉",
                title = "Giải cứu Linh thú thành công!",
                subtitle = "Phòng ${room.roomCode} · ${room.hostName} & ${room.guestName ?: "Đồng đội"}",
                accentStartColor = UiKit.color(context, R.color.zone_green),
                accentEndColor = UiKit.color(context, R.color.zone_green_end),
                rewards = listOf(
                    RewardStat(
                        "🪙",
                        "Xu thưởng",
                        "+150 Xu",
                        CompletionPopup.TILE_GOLD_BG,
                        CompletionPopup.TILE_GOLD_TEXT
                    ),
                    RewardStat(
                        "⚡",
                        "Kinh nghiệm",
                        "+100 XP",
                        CompletionPopup.TILE_PURPLE_BG,
                        CompletionPopup.TILE_PURPLE_TEXT
                    ),
                    RewardStat(
                        "⭐",
                        "Điểm Đồng Đội",
                        "${room.sharedScore} Điểm",
                        CompletionPopup.TILE_BLUE_BG,
                        CompletionPopup.TILE_BLUE_TEXT
                    )
                ),
                primaryAction = CompletionPopupAction(
                    label = "🎁 Nhận thưởng & Quay về",
                    startColor = UiKit.color(context, R.color.brand_gold),
                    endColor = UiKit.color(context, R.color.brand_gold_end),
                    textColor = UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.claimCoopReward()
                }
            )
        )
    }

    return rootScroll
}
