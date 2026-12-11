package com.example.englishapp.ui.screens

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import com.example.englishapp.R
import com.example.englishapp.model.LeaderboardCategory
import com.example.englishapp.model.LeaderboardPlayer
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel
import java.text.NumberFormat
import java.util.Locale

private val PASTEL_AVATAR_COLORS = listOf(
    Color.parseColor("#DBEAFE") to Color.parseColor("#1D4ED8"),
    Color.parseColor("#FCE7F3") to Color.parseColor("#BE185D"),
    Color.parseColor("#DCFCE7") to Color.parseColor("#15803D"),
    Color.parseColor("#FEF3C7") to Color.parseColor("#B45309"),
    Color.parseColor("#EDE9FE") to Color.parseColor("#6D28D9"),
    Color.parseColor("#FFEDD5") to Color.parseColor("#C2410C")
)

fun TrophiesScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    viewModel.ensureLeaderboardLoaded()

    val category = viewModel.selectedLeaderboardCategory
    val players = viewModel.leaderboardPlayers
    val currentUserId = viewModel.currentUserLeaderboardRank?.id ?: viewModel.user.id
    val padH = UiKit.dimen(context, R.dimen.space_lg)

    val root = FrameLayout(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        setBackgroundColor(Color.parseColor("#F8FAFC"))
    }

    val mainColumn = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
    }

    // Header
    val header = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(padH, UiKit.dp(context, 14), padH, UiKit.dp(context, 10))
        setBackgroundColor(Color.WHITE)
    }
    header.addView(LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        addView(TextView(context).apply {
            text = "Bảng Xếp Hạng 🏆"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#111827"))
            letterSpacing = -0.02f
        })
        addView(TextView(context).apply {
            text = "Đua top cùng cộng đồng học tập"
            textSize = 13f
            setTextColor(Color.parseColor("#4B5563"))
        })
    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

    val syncBtn = TextView(context).apply {
        text = if (viewModel.isLeaderboardLoading) "Đang tải..." else "↻ Làm mới"
        textSize = 12f
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.parseColor("#1D4ED8"))
        setPadding(UiKit.dp(context, 12), UiKit.dp(context, 7), UiKit.dp(context, 12), UiKit.dp(context, 7))
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#EFF6FF"))
            cornerRadius = UiKit.dp(context, 999).toFloat()
            setStroke(UiKit.dp(context, 1), Color.parseColor("#BFDBFE"))
        }
        setOnClickListener {
            if (!viewModel.isLeaderboardLoading) viewModel.loadLeaderboard(category)
        }
    }
    header.addView(syncBtn)
    mainColumn.addView(header)

    // 5 Category Tabs (Horizontal Scrollable Pill Chips)
    val tabScroll = HorizontalScrollView(context).apply {
        isHorizontalScrollBarEnabled = false
        setBackgroundColor(Color.WHITE)
        setPadding(padH, UiKit.dp(context, 4), padH, UiKit.dp(context, 12))
    }
    val tabRow = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    LeaderboardCategory.values().forEachIndexed { idx, item ->
        val isSelected = item == category
        val chip = TextView(context).apply {
            text = "${item.icon}  ${item.label}"
            textSize = 13f
            setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
            setTextColor(if (isSelected) Color.WHITE else Color.parseColor("#1F2937"))
            setPadding(UiKit.dp(context, 14), UiKit.dp(context, 8), UiKit.dp(context, 14), UiKit.dp(context, 8))
            background = GradientDrawable().apply {
                setColor(if (isSelected) Color.parseColor("#2563EB") else Color.parseColor("#F1F5F9"))
                cornerRadius = UiKit.dp(context, 999).toFloat()
                if (!isSelected) {
                    setStroke(UiKit.dp(context, 1), Color.parseColor("#CBD5E1"))
                }
            }
            setOnClickListener { viewModel.selectLeaderboardCategory(item) }
        }
        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            if (idx < LeaderboardCategory.values().size - 1) {
                marginEnd = UiKit.dp(context, 8)
            }
        }
        tabRow.addView(chip, lp)
    }
    tabScroll.addView(tabRow)
    mainColumn.addView(tabScroll)

    // Divider
    mainColumn.addView(View(context).apply {
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, UiKit.dp(context, 1))
        setBackgroundColor(Color.parseColor("#E2E8F0"))
    })

    // Scrollable Content Area
    val scrollView = ScrollView(context).apply {
        isVerticalScrollBarEnabled = false
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )
    }
    val contentColumn = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padH, UiKit.dp(context, 14), padH, UiKit.dp(context, 92))
    }

    if (viewModel.isLeaderboardLoading && players.isEmpty()) {
        contentColumn.addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, UiKit.dp(context, 48), 0, UiKit.dp(context, 48))
            addView(ProgressBar(context))
            addView(TextView(context).apply {
                text = "Đang tải bảng xếp hạng..."
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#374151"))
                gravity = Gravity.CENTER
                setPadding(0, UiKit.dp(context, 12), 0, 0)
            })
        })
    } else if (!viewModel.leaderboardError.isNullOrBlank()) {
        contentColumn.addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 18), UiKit.dp(context, 22), UiKit.dp(context, 18), UiKit.dp(context, 22))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FEF2F2"))
                cornerRadius = UiKit.dp(context, 16).toFloat()
                setStroke(UiKit.dp(context, 1), Color.parseColor("#FECACA"))
            }
            addView(TextView(context).apply {
                text = "Không thể tải bảng xếp hạng"
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#991B1B"))
                gravity = Gravity.CENTER
            })
            addView(TextView(context).apply {
                text = viewModel.leaderboardError.orEmpty()
                textSize = 13f
                setTextColor(Color.parseColor("#B91C1C"))
                gravity = Gravity.CENTER
                setPadding(0, UiKit.dp(context, 6), 0, UiKit.dp(context, 14))
            })
            addView(TextView(context).apply {
                text = "Thử lại"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(UiKit.dp(context, 20), UiKit.dp(context, 9), UiKit.dp(context, 20), UiKit.dp(context, 9))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#DC2626"))
                    cornerRadius = UiKit.dp(context, 999).toFloat()
                }
                setOnClickListener {
                    if (!viewModel.isLeaderboardLoading) viewModel.loadLeaderboard(category)
                }
            })
        })
    } else if (players.isEmpty()) {
        contentColumn.addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(UiKit.dp(context, 20), UiKit.dp(context, 36), UiKit.dp(context, 20), UiKit.dp(context, 36))
            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = UiKit.dp(context, 16).toFloat()
                setStroke(UiKit.dp(context, 1), Color.parseColor("#E2E8F0"))
            }
            addView(TextView(context).apply {
                text = category.icon
                textSize = 36f
                gravity = Gravity.CENTER
            })
            addView(TextView(context).apply {
                text = "Chưa có dữ liệu xếp hạng"
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#111827"))
                gravity = Gravity.CENTER
                setPadding(0, UiKit.dp(context, 8), 0, UiKit.dp(context, 4))
            })
            addView(TextView(context).apply {
                text = "Hãy học tập và tích lũy ${category.label.lowercase()} để trở thành người dẫn đầu!"
                textSize = 13f
                setTextColor(Color.parseColor("#4B5563"))
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, UiKit.dp(context, 14))
            })
            addView(TextView(context).apply {
                text = "Thử lại"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
                setPadding(UiKit.dp(context, 20), UiKit.dp(context, 9), UiKit.dp(context, 20), UiKit.dp(context, 9))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#2563EB"))
                    cornerRadius = UiKit.dp(context, 999).toFloat()
                }
                setOnClickListener {
                    if (!viewModel.isLeaderboardLoading) viewModel.loadLeaderboard(category)
                }
            })
        })
    } else {
        // Top 3 Podium Card
        val first = players.getOrNull(0)
        val second = players.getOrNull(1)
        val third = players.getOrNull(2)

        val podiumContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(UiKit.dp(context, 12), UiKit.dp(context, 16), UiKit.dp(context, 12), UiKit.dp(context, 16))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.parseColor("#EEF2FF"),
                    Color.parseColor("#FFFBEB")
                )
            ).apply {
                cornerRadius = UiKit.dp(context, 20).toFloat()
                setStroke(UiKit.dp(context, 1), Color.parseColor("#E2E8F0"))
            }
            elevation = UiKit.dp(context, 2).toFloat()
        }

        val podiumRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
        }

        podiumRow.addView(
            buildPodiumSlot(
                context = context,
                player = second,
                rank = 2,
                category = category,
                borderColor = Color.parseColor("#94A3B8"),
                badgeBg = Color.parseColor("#F1F5F9"),
                badgeText = Color.parseColor("#334155"),
                isFirst = false
            ),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = UiKit.dp(context, 6)
            }
        )

        podiumRow.addView(
            buildPodiumSlot(
                context = context,
                player = first,
                rank = 1,
                category = category,
                borderColor = Color.parseColor("#F59E0B"),
                badgeBg = Color.parseColor("#FEF3C7"),
                badgeText = Color.parseColor("#92400E"),
                isFirst = true
            ),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.12f).apply {
                marginEnd = UiKit.dp(context, 6)
            }
        )

        podiumRow.addView(
            buildPodiumSlot(
                context = context,
                player = third,
                rank = 3,
                category = category,
                borderColor = Color.parseColor("#D97706"),
                badgeBg = Color.parseColor("#FFEDD5"),
                badgeText = Color.parseColor("#9A3412"),
                isFirst = false
            ),
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )

        podiumContainer.addView(podiumRow)
        contentColumn.addView(podiumContainer, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = UiKit.dp(context, 16)
        })

        // Rank 4-10 List
        val restPlayers = players.drop(3).take(7)
        if (restPlayers.isNotEmpty()) {
            contentColumn.addView(TextView(context).apply {
                text = "Bảng xếp hạng chi tiết"
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#374151"))
                setPadding(UiKit.dp(context, 4), 0, 0, UiKit.dp(context, 8))
            })

            restPlayers.forEach { player ->
                val isCurrentUser = currentUserId.isNotBlank() && player.id == currentUserId
                contentColumn.addView(
                    buildRankRowCard(context, player, category, isCurrentUser),
                    LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = UiKit.dp(context, 10)
                    }
                )
            }
        }
    }

    scrollView.addView(contentColumn)
    mainColumn.addView(scrollView)
    root.addView(mainColumn)

    // My Rank Sticky Footer
    val stickyFooter = buildStickyFooter(context, viewModel, category)
    val footerLp = FrameLayout.LayoutParams(
        FrameLayout.LayoutParams.MATCH_PARENT,
        FrameLayout.LayoutParams.WRAP_CONTENT,
        Gravity.BOTTOM
    ).apply {
        setMargins(padH, 0, padH, UiKit.dp(context, 12))
    }
    root.addView(stickyFooter, footerLp)

    return root
}

private fun buildPodiumSlot(
    context: Context,
    player: LeaderboardPlayer?,
    rank: Int,
    category: LeaderboardCategory,
    borderColor: Int,
    badgeBg: Int,
    badgeText: Int,
    isFirst: Boolean
): LinearLayout {
    val slot = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(
            UiKit.dp(context, 8),
            UiKit.dp(context, if (isFirst) 12 else 10),
            UiKit.dp(context, 8),
            UiKit.dp(context, 10)
        )
        background = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = UiKit.dp(context, 16).toFloat()
            setStroke(UiKit.dp(context, if (isFirst) 2 else 1), borderColor)
        }
        elevation = UiKit.dp(context, if (isFirst) 4 else 2).toFloat()
    }

    if (isFirst) {
        slot.addView(TextView(context).apply {
            text = "👑"
            textSize = 20f
            gravity = Gravity.CENTER
        })
    } else {
        slot.addView(TextView(context).apply {
            text = if (rank == 2) "🥈" else "🥉"
            textSize = 18f
            gravity = Gravity.CENTER
        })
    }

    val avatarSize = UiKit.dp(context, if (isFirst) 52 else 42)
    val initial = player?.explorerName?.trim()?.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val (bgPastel, fgPastel) = PASTEL_AVATAR_COLORS[(rank - 1) % PASTEL_AVATAR_COLORS.size]

    slot.addView(TextView(context).apply {
        text = initial
        textSize = if (isFirst) 18f else 15f
        setTypeface(null, Typeface.BOLD)
        setTextColor(fgPastel)
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(bgPastel)
            setStroke(UiKit.dp(context, 2), borderColor)
        }
    }, LinearLayout.LayoutParams(avatarSize, avatarSize).apply {
        topMargin = UiKit.dp(context, 4)
        bottomMargin = UiKit.dp(context, 6)
    })

    slot.addView(TextView(context).apply {
        text = player?.explorerName ?: "Chưa có"
        textSize = 13f
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.parseColor("#111827"))
        gravity = Gravity.CENTER
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    })

    slot.addView(TextView(context).apply {
        text = if (player != null) "${formatNumber(player.value)} ${category.unit}" else "—"
        textSize = 11f
        setTypeface(null, Typeface.BOLD)
        setTextColor(badgeText)
        gravity = Gravity.CENTER
        maxLines = 1
        setPadding(UiKit.dp(context, 8), UiKit.dp(context, 3), UiKit.dp(context, 8), UiKit.dp(context, 3))
        background = GradientDrawable().apply {
            setColor(badgeBg)
            cornerRadius = UiKit.dp(context, 999).toFloat()
        }
    }, LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply {
        topMargin = UiKit.dp(context, 6)
    })

    return slot
}

private fun buildRankRowCard(
    context: Context,
    player: LeaderboardPlayer,
    category: LeaderboardCategory,
    isCurrentUser: Boolean
): LinearLayout {
    val row = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(UiKit.dp(context, 14), UiKit.dp(context, 12), UiKit.dp(context, 14), UiKit.dp(context, 12))
        background = GradientDrawable().apply {
            setColor(if (isCurrentUser) Color.parseColor("#EFF6FF") else Color.WHITE)
            cornerRadius = UiKit.dp(context, 16).toFloat()
            setStroke(
                UiKit.dp(context, if (isCurrentUser) 2 else 1),
                if (isCurrentUser) Color.parseColor("#2563EB") else Color.parseColor("#E2E8F0")
            )
        }
        elevation = UiKit.dp(context, 2).toFloat()
    }

    // Rank number
    row.addView(TextView(context).apply {
        text = "#${player.rank}"
        textSize = 15f
        setTypeface(null, Typeface.BOLD)
        setTextColor(if (isCurrentUser) Color.parseColor("#1D4ED8") else Color.parseColor("#374151"))
        gravity = Gravity.CENTER
    }, LinearLayout.LayoutParams(UiKit.dp(context, 38), LinearLayout.LayoutParams.WRAP_CONTENT))

    // Pastel Avatar
    val initial = player.explorerName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"
    val (bgPastel, fgPastel) = PASTEL_AVATAR_COLORS[player.rank % PASTEL_AVATAR_COLORS.size]
    val avatarSize = UiKit.dp(context, 40)
    row.addView(TextView(context).apply {
        text = initial
        textSize = 15f
        setTypeface(null, Typeface.BOLD)
        setTextColor(fgPastel)
        gravity = Gravity.CENTER
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(bgPastel)
        }
    }, LinearLayout.LayoutParams(avatarSize, avatarSize).apply {
        marginStart = UiKit.dp(context, 6)
        marginEnd = UiKit.dp(context, 12)
    })

    // Name + "Bạn" badge
    val nameContainer = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    nameContainer.addView(TextView(context).apply {
        text = player.explorerName
        textSize = 15f
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.parseColor("#111827"))
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

    if (isCurrentUser) {
        nameContainer.addView(TextView(context).apply {
            text = "Bạn"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(UiKit.dp(context, 8), UiKit.dp(context, 2), UiKit.dp(context, 8), UiKit.dp(context, 2))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#2563EB"))
                cornerRadius = UiKit.dp(context, 999).toFloat()
            }
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            marginStart = UiKit.dp(context, 6)
            marginEnd = UiKit.dp(context, 6)
        })
    }

    row.addView(nameContainer, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

    // Value + icon
    row.addView(TextView(context).apply {
        text = "${formatNumber(player.value)} ${category.icon}"
        textSize = 14f
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.parseColor("#111827"))
        gravity = Gravity.END
        maxLines = 1
    }, LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply {
        marginStart = UiKit.dp(context, 8)
    })

    return row
}

private fun buildStickyFooter(
    context: Context,
    viewModel: MainViewModel,
    category: LeaderboardCategory
): LinearLayout {
    val myRankInfo = viewModel.currentUserLeaderboardRank
    val footer = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(UiKit.dp(context, 16), UiKit.dp(context, 12), UiKit.dp(context, 16), UiKit.dp(context, 12))
        background = GradientDrawable().apply {
            setColor(Color.parseColor("#1E293B"))
            cornerRadius = UiKit.dp(context, 16).toFloat()
        }
        elevation = UiKit.dp(context, 6).toFloat()
    }

    footer.addView(TextView(context).apply {
        text = if (myRankInfo != null) {
            "Hạng của bạn: #${myRankInfo.rank} • ${formatNumber(myRankInfo.value)} ${category.unit}"
        } else {
            "Đăng nhập để xem thứ hạng của bạn"
        }
        textSize = 14f
        setTypeface(null, Typeface.BOLD)
        setTextColor(Color.WHITE)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
    }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

    footer.addView(TextView(context).apply {
        text = category.icon
        textSize = 18f
    })

    return footer
}

private fun formatNumber(value: Int): String {
    return NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN")).format(value)
}
