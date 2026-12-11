package com.example.englishapp.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.example.englishapp.R
import com.example.englishapp.speech.SpeechScorer
import com.example.englishapp.ui.CompletionPopup
import com.example.englishapp.ui.UiKit
import com.example.englishapp.viewmodel.MainViewModel

private enum class SpeakingRecognitionState {
    READY,
    WAITING_PERMISSION,
    UNAVAILABLE,
    LISTENING,
    PROCESSING,
    LOW_SCORE,
    ERROR
}

fun SpeakingGameScreen(context: Context, viewModel: MainViewModel, navigate: (String) -> Unit): View {
    val padH = UiKit.dimen(context, R.dimen.space_lg)
    val page = UiKit.column(context, 14).apply {
        setPadding(padH, UiKit.dimen(context, R.dimen.space_md), padH, UiKit.dimen(context, R.dimen.space_xl))
    }

    page.addView(
        UiKit.topBar(
            context,
            "Speaking · Level ${viewModel.selectedSpeakingLevel}/${MainViewModel.SPEAKING_LEVEL_COUNT}",
            "‹ Map",
            { navigate("map:Speaking") },
            UiKit.pill(
                context,
                "❤️❤️❤️",
                UiKit.color(context, R.color.status_error_bg),
                UiKit.color(context, R.color.status_error_text)
            )
        )
    )

    when {
        viewModel.isVocabularyLoading -> {
            page.addView(UiKit.card(context, padding = 24).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, "🎙️", 40, gravity = Gravity.CENTER))
                addView(UiKit.text(context, "Loading speaking prompts...", 16, UiKit.textSecondary(context), true, Gravity.CENTER))
            }, LinearLayout.LayoutParams(-1, UiKit.dp(context, 200)))
        }

        !viewModel.isSpeakingLessonReady -> {
            page.addView(UiKit.card(context, padding = 22).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, "🔌", 38, gravity = Gravity.CENTER))
                addView(UiKit.text(context, viewModel.vocabularyMessage, 14, UiKit.textSecondary(context), true, Gravity.CENTER))
                addView(UiKit.gradientButton(
                    context,
                    "Retry",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.startSpeakingLesson()
                    navigate("speaking")
                })
                addView(UiKit.button(
                    context,
                    "Back to Speaking map",
                    UiKit.color(context, R.color.zone_purple_soft),
                    UiKit.color(context, R.color.zone_purple_text)
                ) {
                    navigate("map:Speaking")
                })
            }, LinearLayout.LayoutParams(-1, -2))
        }

        viewModel.isSpeakingLessonComplete -> {
            val passed = viewModel.wasSpeakingAttemptPassed
            page.addView(UiKit.card(
                context,
                if (passed) UiKit.color(context, R.color.status_success_bg) else UiKit.color(context, R.color.status_warning_bg),
                24
            ).apply {
                gravity = Gravity.CENTER
                addView(UiKit.text(context, if (passed) "🌟" else "💪", 44, gravity = Gravity.CENTER))
                addView(UiKit.text(
                    context,
                    if (passed) "Speaking level complete!" else "Keep practicing!",
                    21,
                    if (passed) UiKit.color(context, R.color.status_success_text) else UiKit.color(context, R.color.status_warning_text),
                    true,
                    Gravity.CENTER
                ))
                addView(UiKit.text(
                    context,
                    "${viewModel.speakingCorrectCount}/${MainViewModel.SPEAKING_QUESTIONS_PER_LEVEL} prompts practiced · 8 needed to pass",
                    14,
                    UiKit.textSecondary(context),
                    gravity = Gravity.CENTER
                ))
            })
            if (passed && viewModel.unlockedSpeakingLevel > viewModel.selectedSpeakingLevel) {
                page.addView(UiKit.gradientButton(
                    context,
                    "Next level ${viewModel.unlockedSpeakingLevel}  →",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.selectSpeakingLevel(viewModel.unlockedSpeakingLevel)
                    navigate("map:Speaking")
                })
            } else if (passed && viewModel.selectedSpeakingLevel == MainViewModel.SPEAKING_LEVEL_COUNT) {
                page.addView(UiKit.pill(
                    context,
                    "🎉 You completed all 50 Speaking levels!",
                    UiKit.color(context, R.color.status_success_bg),
                    UiKit.color(context, R.color.status_success_text)
                ))
            } else {
                page.addView(UiKit.gradientButton(
                    context,
                    "Try this level again",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.startSpeakingLesson()
                    navigate("speaking")
                })
            }
            page.addView(UiKit.button(
                context,
                "Back to Speaking map",
                UiKit.color(context, R.color.zone_purple_soft),
                UiKit.color(context, R.color.zone_purple_text)
            ) {
                navigate("map:Speaking")
            })
        }

        else -> {
            page.addView(UiKit.card(context, padding = 14).apply {
                addView(UiKit.row(context, 8).apply {
                    gravity = Gravity.CENTER_VERTICAL
                    addView(
                        UiKit.text(
                            context,
                            "Prompt ${viewModel.activeWordIndex + 1} / ${MainViewModel.SPEAKING_QUESTIONS_PER_LEVEL}",
                            14,
                            UiKit.textPrimary(context),
                            true
                        ),
                        LinearLayout.LayoutParams(0, -2, 1f)
                    )
                    addView(
                        UiKit.pill(
                            context,
                            "${viewModel.speakingCorrectCount} practiced",
                            UiKit.color(context, R.color.zone_green_soft),
                            UiKit.color(context, R.color.zone_green_text)
                        )
                    )
                })
                val progress = (viewModel.activeWordIndex + 1).toFloat() / MainViewModel.SPEAKING_QUESTIONS_PER_LEVEL
                addView(UiKit.progressBar(context, progress, UiKit.color(context, R.color.zone_green)))
                addView(UiKit.text(context, viewModel.speakingDifficultyDescription, 12, UiKit.textSecondary(context)))
            })

            page.addView(UiKit.card(context, padding = 22).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                addView(
                    UiKit.pill(
                        context,
                        "🗣️  Say this out loud",
                        UiKit.color(context, R.color.zone_green_soft),
                        UiKit.color(context, R.color.zone_green_text)
                    )
                )
                addView(UiKit.text(context, viewModel.currentWord.english, 24, UiKit.textPrimary(context), true, Gravity.CENTER))

                val pronunciation = viewModel.currentWord.phonetic
                if (!pronunciation.isNullOrBlank()) {
                    val target = viewModel.currentWord.pronunciationText
                        ?.takeIf(String::isNotBlank)
                        ?: viewModel.currentWord.english
                    addView(
                        UiKit.pill(
                            context,
                            "🔤 $target  /$pronunciation/",
                            UiKit.color(context, R.color.zone_purple_soft),
                            UiKit.color(context, R.color.zone_purple_text)
                        ).apply { textSize = 14f }
                    )
                } else {
                    addView(UiKit.text(context, "Phonetic not available for this word", 12, UiKit.textMuted(context), gravity = Gravity.CENTER))
                }
                addView(UiKit.divider(context))
                addView(UiKit.text(context, viewModel.currentWord.vietnamese, 15, UiKit.textSecondary(context), true, Gravity.CENTER))
            })

            if (viewModel.isSpeakingQuestionAnswered) {
                page.addView(UiKit.button(
                    context,
                    if (viewModel.isSpeakingQuestionSkipped) "⏭️  Prompt skipped" else "✅  Practice marked",
                    if (viewModel.isSpeakingQuestionSkipped)
                        UiKit.color(context, R.color.status_warning_bg)
                    else
                        UiKit.color(context, R.color.status_success_bg),
                    if (viewModel.isSpeakingQuestionSkipped)
                        UiKit.color(context, R.color.status_warning_text)
                    else
                        UiKit.color(context, R.color.status_success_text)
                ) {
                }.apply {
                    textSize = 17f
                    isEnabled = false
                    layoutParams = LinearLayout.LayoutParams(-1, UiKit.dp(context, 104))
                })
                page.addView(UiKit.text(
                    context,
                    if (viewModel.isSpeakingQuestionSkipped)
                        "This prompt was skipped and is not counted as practiced."
                    else
                        "Nice work! Continue when you're ready.",
                    13,
                    if (viewModel.isSpeakingQuestionSkipped)
                        UiKit.color(context, R.color.status_warning_text)
                    else
                        UiKit.color(context, R.color.status_success_text),
                    true,
                    Gravity.CENTER
                ))
            } else {
                lateinit var micStatusText: TextView
                lateinit var micBtn: TextView
                lateinit var skipBtn: TextView
                val pulseHandler = Handler(Looper.getMainLooper())
                var pulseRunnable: Runnable? = null
                var speechRecognizer: SpeechRecognizer? = null
                var recognitionState = SpeakingRecognitionState.READY

                fun stopPulse() {
                    pulseRunnable?.let(pulseHandler::removeCallbacks)
                    pulseRunnable = null
                    micBtn.alpha = 1f
                }

                fun destroyRecognizer() {
                    stopPulse()
                    speechRecognizer?.cancel()
                    speechRecognizer?.destroy()
                    speechRecognizer = null
                }

                fun setState(state: SpeakingRecognitionState, message: String) {
                    recognitionState = state
                    micStatusText.text = message
                    when (state) {
                        SpeakingRecognitionState.READY -> {
                            micStatusText.setTextColor(UiKit.textSecondary(context))
                            micBtn.text = "🎙️"
                            micBtn.isEnabled = true
                            micBtn.alpha = 1f
                            skipBtn.visibility = View.GONE
                        }
                        SpeakingRecognitionState.WAITING_PERMISSION -> {
                            micStatusText.setTextColor(UiKit.color(context, R.color.status_warning_text))
                            micBtn.text = "Cấp quyền microphone"
                            micBtn.isEnabled = true
                            micBtn.alpha = 1f
                            skipBtn.visibility = View.VISIBLE
                        }
                        SpeakingRecognitionState.UNAVAILABLE -> {
                            micStatusText.setTextColor(UiKit.color(context, R.color.status_error_text))
                            micBtn.text = "Nhận dạng giọng nói không khả dụng"
                            micBtn.isEnabled = false
                            micBtn.alpha = 0.72f
                            skipBtn.visibility = View.VISIBLE
                        }
                        SpeakingRecognitionState.LISTENING -> {
                            micStatusText.setTextColor(UiKit.color(context, R.color.status_success_text))
                            micBtn.text = "🔴  Đang nghe..."
                            micBtn.isEnabled = false
                            micBtn.alpha = 1f
                            skipBtn.visibility = View.GONE
                        }
                        SpeakingRecognitionState.PROCESSING -> {
                            micStatusText.setTextColor(UiKit.textSecondary(context))
                            micBtn.text = "Đang xử lý..."
                            micBtn.isEnabled = false
                            micBtn.alpha = 0.72f
                            skipBtn.visibility = View.GONE
                        }
                        SpeakingRecognitionState.LOW_SCORE,
                        SpeakingRecognitionState.ERROR -> {
                            micStatusText.setTextColor(UiKit.color(context, R.color.status_error_text))
                            micBtn.text = "Nói lại"
                            micBtn.isEnabled = true
                            micBtn.alpha = 1f
                            skipBtn.visibility = View.GONE
                        }
                    }
                }

                fun startListening() {
                    if (recognitionState == SpeakingRecognitionState.LISTENING ||
                        recognitionState == SpeakingRecognitionState.PROCESSING
                    ) return

                    val activity = context as? Activity
                    val permissionGranted = activity != null &&
                        activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (!permissionGranted) {
                        setState(
                            SpeakingRecognitionState.WAITING_PERMISSION,
                            "Cần quyền microphone để chấm phát âm."
                        )
                        activity?.requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 7001)
                        return
                    }
                    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                        setState(
                            SpeakingRecognitionState.UNAVAILABLE,
                            "Thiết bị này chưa có dịch vụ nhận dạng giọng nói. Bạn có thể bỏ qua câu này."
                        )
                        return
                    }

                    destroyRecognizer()
                    setState(SpeakingRecognitionState.PROCESSING, "Đang mở microphone...")
                    speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)

                    speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            setState(SpeakingRecognitionState.LISTENING, "🎙️ Đang nghe... Hãy nói câu mục tiêu.")
                            stopPulse()
                            var bright = true
                            val runnable = object : Runnable {
                                override fun run() {
                                    if (recognitionState != SpeakingRecognitionState.LISTENING) return
                                    micBtn.alpha = if (bright) 0.45f else 1f
                                    bright = !bright
                                    pulseHandler.postDelayed(this, 550)
                                }
                            }
                            pulseRunnable = runnable
                            pulseHandler.post(runnable)
                        }

                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {
                            stopPulse()
                            setState(SpeakingRecognitionState.PROCESSING, "Đang xử lý phát âm...")
                        }

                        override fun onError(error: Int) {
                            stopPulse()
                            val message = when (error) {
                                SpeechRecognizer.ERROR_NO_MATCH ->
                                    "Không nghe rõ câu nói. Hãy nói lại gần microphone."
                                SpeechRecognizer.ERROR_NETWORK ->
                                    "Lỗi mạng của dịch vụ nhận dạng. Hãy thử lại."
                                SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                                    "Dịch vụ đang bận. Hãy đợi một chút rồi thử lại."
                                SpeechRecognizer.ERROR_AUDIO ->
                                    "Không ghi âm được. Kiểm tra microphone và thử lại."
                                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                                    "Ứng dụng chưa có quyền microphone."
                                else ->
                                    "Không thể nhận dạng giọng nói lúc này. Hãy thử lại."
                            }
                            setState(SpeakingRecognitionState.ERROR, message)
                        }

                        override fun onResults(results: Bundle?) {
                            stopPulse()
                            setState(SpeakingRecognitionState.PROCESSING, "Đang chấm phát âm...")
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                            val confidenceScores = results?.getFloatArray("confidence_scores")
                            if (matches.isEmpty()) {
                                setState(SpeakingRecognitionState.ERROR, "Không nghe thấy lời nói. Hãy thử lại.")
                                return
                            }

                            val target = viewModel.currentWord.pronunciationText
                                ?.takeIf(String::isNotBlank)
                                ?: viewModel.currentWord.english
                            var bestScore: com.example.englishapp.speech.SpeechScore? = null
                            matches.forEachIndexed { index, recognized ->
                                val confidence = confidenceScores?.getOrNull(index)
                                val candidate = SpeechScorer.score(recognized, target, confidence)
                                if (bestScore == null || candidate.percentage > bestScore!!.percentage) {
                                    bestScore = candidate
                                }
                            }

                            val score = bestScore!!
                            if (score.percentage >= 70) {
                                viewModel.markSpeakingSuccess()
                                navigate("speaking")
                                return
                            }

                            val unmatched = if (score.unmatchedWords.isEmpty()) {
                                ""
                            } else {
                                "\nTừ chưa khớp: ${score.unmatchedWords.joinToString(", ")}"
                            }
                            val confidenceText = score.confidence?.let {
                                "\nĐộ tin cậy: ${(it * 100).toInt().coerceIn(0, 100)}%"
                            }.orEmpty()
                            micStatusText.text =
                                "Bạn nói: ${score.recognizedText}\nĐộ giống: ${score.percentage}%$confidenceText$unmatched"
                            micStatusText.setTextColor(UiKit.color(context, R.color.status_error_text))
                            micBtn.text = "Nói lại"
                            micBtn.isEnabled = true
                            micBtn.alpha = 1f
                            recognitionState = SpeakingRecognitionState.LOW_SCORE
                        }

                        override fun onPartialResults(partialResults: Bundle?) {}
                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })

                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-US")
                        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                    }
                    speechRecognizer?.startListening(intent)
                }

                micBtn = UiKit.gradientButton(
                    context,
                    "🎙️",
                    UiKit.color(context, R.color.zone_green),
                    UiKit.color(context, R.color.zone_green_end),
                    Color.WHITE,
                    24
                ) {
                    startListening()
                }.apply {
                    textSize = 40f
                    layoutParams = LinearLayout.LayoutParams(-1, UiKit.dp(context, 112))
                }
                page.addView(micBtn)

                micStatusText = UiKit.text(
                    context,
                    "Say the prompt aloud, then tap the microphone.",
                    13,
                    UiKit.textSecondary(context),
                    true,
                    Gravity.CENTER
                )
                page.addView(micStatusText)

                skipBtn = UiKit.button(
                    context,
                    "Bỏ qua câu này",
                    UiKit.color(context, R.color.status_warning_bg),
                    UiKit.color(context, R.color.status_warning_text)
                ) {
                    destroyRecognizer()
                    viewModel.markSpeakingSkipped()
                    navigate("speaking")
                }.apply {
                    visibility = View.GONE
                }
                page.addView(skipBtn)

                val permissionGranted = (context as? Activity)?.checkSelfPermission(
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (!permissionGranted) {
                    setState(
                        SpeakingRecognitionState.WAITING_PERMISSION,
                        "Cần quyền microphone để chấm phát âm."
                    )
                } else if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                    setState(
                        SpeakingRecognitionState.UNAVAILABLE,
                        "Thiết bị này chưa có dịch vụ nhận dạng giọng nói. Bạn có thể bỏ qua câu này."
                    )
                } else {
                    setState(SpeakingRecognitionState.READY, "Say the prompt aloud, then tap the microphone.")
                }

                page.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                    override fun onViewAttachedToWindow(v: View) = Unit
                    override fun onViewDetachedFromWindow(v: View) {
                        destroyRecognizer()
                        pulseHandler.removeCallbacksAndMessages(null)
                        v.removeOnAttachStateChangeListener(this)
                    }
                })
            }

            if (viewModel.isSpeakingQuestionAnswered) {
                page.addView(UiKit.gradientButton(
                    context,
                    "Continue  →",
                    UiKit.color(context, R.color.brand_gold),
                    UiKit.color(context, R.color.brand_gold_end),
                    UiKit.color(context, R.color.on_brand_gold)
                ) {
                    viewModel.continueSpeakingLesson()
                    navigate("speaking")
                })
            }

            page.addView(UiKit.text(context, viewModel.vocabularyMessage, 11, UiKit.textMuted(context), gravity = Gravity.CENTER))
        }
    }
    val rootScroll = UiKit.scrollContent(context, page)
    if (viewModel.isSpeakingLessonReady && viewModel.isSpeakingLessonComplete) {
        val level = viewModel.selectedSpeakingLevel
        val reward = viewModel.lastCompletedProgressResult
            ?.takeIf { it.zone == "speaking" && it.level == level }
        CompletionPopup.attachLessonCompletion(
            hostView = rootScroll,
            context = context,
            zoneKey = "speaking",
            zoneTitle = "Speaking",
            level = level,
            maxLevel = MainViewModel.SPEAKING_LEVEL_COUNT,
            unlockedLevel = viewModel.unlockedSpeakingLevel,
            correctCount = viewModel.speakingCorrectCount,
            totalQuestions = MainViewModel.SPEAKING_QUESTIONS_PER_LEVEL,
            requiredCorrect = MainViewModel.SPEAKING_REQUIRED_CORRECT,
            passed = viewModel.wasSpeakingAttemptPassed,
            pointsPerCorrect = 10,
            reward = reward,
            accentStartColor = UiKit.color(context, R.color.zone_green),
            accentEndColor = UiKit.color(context, R.color.zone_green_end),
            onContinueNext = {
                viewModel.selectSpeakingLevel(viewModel.unlockedSpeakingLevel)
                navigate("map:Speaking")
            },
            onRetry = {
                viewModel.startSpeakingLesson()
                navigate("speaking")
            },
            onBackToMap = { navigate("map:Speaking") }
        )
    }
    return rootScroll
}
