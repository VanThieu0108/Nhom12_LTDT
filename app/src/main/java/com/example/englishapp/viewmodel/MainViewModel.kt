package com.example.englishapp.viewmodel

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.englishapp.data.ApiClient
import com.example.englishapp.data.ArenaRepository
import com.example.englishapp.data.CoopRepository
import com.example.englishapp.data.MinigameRepository
import com.example.englishapp.data.PetImageLoader
import com.example.englishapp.data.PetRepository
import com.example.englishapp.data.UserProgressRepository
import com.example.englishapp.data.VocabularyRepository
import com.example.englishapp.model.ActiveIncubator
import com.example.englishapp.model.BuyEggResult
import com.example.englishapp.model.GameScore
import com.example.englishapp.model.HatchPetResult
import com.example.englishapp.model.LeaderboardPlayer
import com.example.englishapp.model.MinigameRecord
import com.example.englishapp.model.Pet
import com.example.englishapp.model.QuickMatchResult
import com.example.englishapp.model.ShopEgg
import com.example.englishapp.model.User
import com.example.englishapp.model.Word
import org.json.JSONObject
import org.json.JSONArray
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

class MainViewModel : ViewModel() {
    var user = User("Smart Explorer")
        private set
    var selectedAnswer: String? = null
        private set
    var selectedLetters = ""
        private set
    var selectedLetterIndices: List<Int> = emptyList()
        private set
    var spellingCorrect = false
        private set
    var matchSelection: String? = null
        private set
    var matchedWords = mutableSetOf<String>()
        private set
    var score = 0
        private set
    var hearts = 3
        private set
    var runnerLane = 1
        private set
    var runnerDistance = 0
        private set
    var runnerBestDistance = 0
        private set
    var runnerReachedMilestones: Set<Int> = emptySet()
        private set
    var runnerStreak = 0
        private set
    var runnerExtraTimeNextRound = 0
        private set
    var runnerScoreMultiplierAnswers = 0
        private set
    var runnerRoundTimeLimit = RUNNER_ANSWER_SECONDS
        private set
    var runnerRewardMessage = ""
        private set
    var activeRunnerIndex = 0
        private set
    var runnerSecondsRemaining = 10
        private set
    var runnerRoundResolved = false
        private set
    var runnerLastAnswerCorrect: Boolean? = null
        private set
    private val runnerFallbackPool = listOf(
        Word("Apple", "Quả táo", emptyList(), emptyList()),
        Word("Cat", "Con mèo", emptyList(), emptyList()),
        Word("Dog", "Con chó", emptyList(), emptyList()),
        Word("Sun", "Mặt trời", emptyList(), emptyList()),
        Word("Book", "Quyển sách", emptyList(), emptyList()),
        Word("Fish", "Con cá", emptyList(), emptyList()),
        Word("Milk", "Sữa", emptyList(), emptyList()),
        Word("Star", "Ngôi sao", emptyList(), emptyList()),
        Word("Bird", "Con chim", emptyList(), emptyList()),
        Word("Tree", "Cây", emptyList(), emptyList()),
        Word("Water", "Nước", emptyList(), emptyList()),
        Word("Chair", "Cái ghế", emptyList(), emptyList()),
        Word("Car", "Xe hơi", emptyList(), emptyList()),
        Word("Flower", "Bông hoa", emptyList(), emptyList()),
        Word("School", "Trường học", emptyList(), emptyList()),
        Word("Pencil", "Cây bút chì", emptyList(), emptyList())
    )
    private var runnerPool: List<Word> = runnerFallbackPool
    private var runnerRoundOptions: List<String> = listOf("Cat", "Dog", "Apple")
    private var runnerRoundId = 0
    private var runnerUsedWordIndices = mutableSetOf(0)
    val runnerBiomeIndex: Int
        get() = (runnerDistance / RUNNER_BIOME_DISTANCE) % RUNNER_BIOMES.size
    val runnerBiomeName: String
        get() = RUNNER_BIOMES[runnerBiomeIndex].first
    val runnerBiomeEmoji: String
        get() = RUNNER_BIOMES[runnerBiomeIndex].second
    val runnerBiomeColor: Int
        get() = RUNNER_BIOMES[runnerBiomeIndex].third
    val runnerCurrentWord: Word
        get() = runnerPool.getOrNull(activeRunnerIndex) ?: runnerFallbackPool.first()
    val runnerOptions: List<String> get() = runnerRoundOptions
    val runnerCorrectLane: Int
        get() = runnerOptions.indexOf(runnerCurrentWord.english)
    val isRunnerGameOver: Boolean
        get() = hearts <= 0
    val runnerDifficulty: Int
        get() = 1 + runnerDistance / RUNNER_DIFFICULTY_DISTANCE
    val runnerNextMilestone: Int
        get() = (runnerDistance / RUNNER_MILESTONE_DISTANCE + 1) * RUNNER_MILESTONE_DISTANCE
    var meteorInput = ""
        private set
    var meteorStage = 1
        private set
    var meteorSecondsRemaining = METEOR_STAGE_SECONDS
        private set
    var meteorRoundResolved = false
        private set
    var meteorRoundWon = false
        private set
    var meteorCracks = 0
        private set
    var meteorShots = 0
        private set
    var meteorShotAnimationVersion = 0
        private set
    var meteorShieldRescueVersion = 0
        private set
    var meteorRunScore = 0
        private set
    var meteorLastWavePoints = 0
        private set
    var meteorLastWaveCoins = 0
        private set
    var meteorRewardMessage = ""
        private set
    var meteorShieldCharges = 0
        private set
    var meteorHintCharges = 0
        private set
    private var meteorNextWaveBonusSeconds = 0
    private var meteorHintedLetters = mutableSetOf<Char>()
    val meteorHintedCharacters: Set<Char>
        get() = meteorHintedLetters.toSet()
    var meteorVocabularyExhausted = false
        private set
    private var meteorRoundId = 0
    private var meteorGameStarted = false
    private var meteorRevealedLetters = mutableSetOf<Char>()
    private var meteorUsedWords = mutableSetOf<String>()
    private var meteorPool: List<Word> = listOf(
        Word("Apple", "Quả táo", emptyList(), emptyList()),
        Word("Cat", "Con mèo", emptyList(), emptyList()),
        Word("Dog", "Con chó", emptyList(), emptyList()),
        Word("Sun", "Mặt trời", emptyList(), emptyList()),
        Word("Book", "Quyển sách", emptyList(), emptyList()),
        Word("Fish", "Con cá", emptyList(), emptyList()),
        Word("Milk", "Sữa", emptyList(), emptyList()),
        Word("Star", "Ngôi sao", emptyList(), emptyList())
    )
    var meteorCurrentWord = meteorPool.first()
        private set
    val meteorTarget: String
        get() = meteorCurrentWord.english.lowercase()
    val meteorDifficulty: Int
        get() = 1 + (meteorStage - 1) / METEOR_WORD_LENGTH_STAGE_INTERVAL
    val meteorRevealedCharacters: Set<Char>
        get() = meteorRevealedLetters.toSet()
    val meteorCrackLevel: Int
        get() = if (meteorTarget.isEmpty()) 0 else
            ((meteorRevealedLetters.size * METEOR_CRACK_LEVELS + meteorTarget.toSet().size - 1) /
                meteorTarget.toSet().size)
                .coerceIn(0, METEOR_CRACK_LEVELS)
    var activeWordIndex = 0
        private set
    var feedback = ""
        private set
    var lastGameScore: GameScore? = null
        private set
    var lastCompletedProgressResult: com.example.englishapp.model.CompleteProgressResult? = null
        private set
    val currentWord get() = words[activeWordIndex]
    var availableVocabularyLevels = listOf(1)
        private set
    var selectedVocabularyLevel = 1
        private set
    var selectedListeningLevel = 1
        private set
    var unlockedListeningLevel = 1
        private set
    var completedListeningLevels: Set<Int> = emptySet()
        private set
    var listeningQuestionCount = 0
        private set
    var listeningCorrectCount = 0
        private set
    val listeningOptionDistractorCount: Int
        get() = listeningDistractorCount(selectedListeningLevel)
    var isListeningLessonReady = false
        private set
    var isListeningLessonComplete = false
        private set
    var wasListeningAttemptPassed = false
        private set
    var selectedSpeakingLevel = 1
        private set
    var selectedReadingLevel = 1
        private set
    var unlockedReadingLevel = 1
        private set
    var completedReadingLevels: Set<Int> = emptySet()
        private set
    var selectedWritingLevel = 1
        private set
    var writingAttemptLevel = 1
        private set
    var unlockedWritingLevel = 1
        private set
    var completedWritingLevels: Set<Int> = emptySet()
        private set
    var writingQuestionCount = 0
        private set
    var writingCorrectCount = 0
        private set
    var isWritingLessonReady = false
        private set
    var isWritingLessonComplete = false
        private set
    var wasWritingAttemptPassed = false
        private set
    var isWritingQuestionAnswered = false
        private set
    var readingQuestionCount = 0
        private set
    var readingCorrectCount = 0
        private set
    var isReadingLessonReady = false
        private set
    var isReadingLessonComplete = false
        private set
    var wasReadingAttemptPassed = false
        private set
    var unlockedSpeakingLevel = 1
        private set
    var completedSpeakingLevels: Set<Int> = emptySet()
        private set
    var speakingQuestionCount = 0
        private set
    var speakingCorrectCount = 0
        private set
    var isSpeakingLessonReady = false
        private set
    var isSpeakingLessonComplete = false
        private set
    var wasSpeakingAttemptPassed = false
        private set
    var isSpeakingQuestionAnswered = false
        private set
    var isSpeakingQuestionSkipped = false
        private set
    val speakingDifficultyDescription: String
        get() = when (selectedSpeakingLevel) {
            in 1..10 -> "Short, familiar words and clear sounds"
            in 11..20 -> "Longer words and careful syllable practice"
            in 21..30 -> "More challenging sounds and word stress"
            in 31..40 -> "Short phrases spoken smoothly"
            else -> "Longer sentence prompts and clear pronunciation"
        }
    var isVocabularyLoading = false
        private set
    var vocabularyMessage = "Using sample vocabulary until the backend connects."
        private set
    var vocabularyVersion = 0
        private set
    var onVocabularyChanged: (() -> Unit)? = null
    private var vocabularyRequestId = 0
    private var listeningPreferences: SharedPreferences? = null
    private var speakingPreferences: SharedPreferences? = null
    private var readingPreferences: SharedPreferences? = null
    private var writingPreferences: SharedPreferences? = null
    var matchGameLevel = 1
        private set
    var unlockedMatchLevel = 1
        private set
    var completedMatchLevels: Set<Int> = emptySet()
        private set
    var matchPairs: List<Word> = emptyList()
        private set
    var matchRightOrder: List<Int> = emptyList()
        private set
    var matchWrongSelections: Set<String> = emptySet()
        private set
    var isMatchLoading = false
        private set
    var matchStagePassed = false
        private set
    private var matchStageLoadedFor: Int? = null
    private var matchStageRequestId = 0
    private var matchPreferences: SharedPreferences? = null

    private var offlineMatchWords = listOf(
        Word("Apple", "Quả táo", emptyList(), emptyList()),
        Word("Cat", "Con mèo", emptyList(), emptyList()),
        Word("Dog", "Con chó", emptyList(), emptyList()),
        Word("Sun", "Mặt trời", emptyList(), emptyList()),
        Word("Book", "Quyển sách", emptyList(), emptyList()),
        Word("Fish", "Con cá", emptyList(), emptyList()),
        Word("Milk", "Sữa", emptyList(), emptyList()),
        Word("Star", "Ngôi sao", emptyList(), emptyList())
    )

    var words = listOf(
        Word("Apple", "Quả táo", listOf("Con mèo", "Mặt trời", "Con chó"), listOf('P', 'A', 'L', 'P', 'E')),
        Word("Cat", "Con mèo", listOf("Quả táo", "Mặt trời", "Con chó"), listOf('T', 'C', 'A')),
        Word("Dog", "Con chó", listOf("Quả táo", "Con mèo", "Mặt trời"), listOf('G', 'O', 'D')),
        Word("Sun", "Mặt trời", listOf("Quả táo", "Con mèo", "Con chó"), listOf('N', 'U', 'S'))
    )
        private set

    var pets: List<Pet> = listOf(
        Pet("bunny", "Bunny", "🐰", "Common", true),
        Pet("fox", "Golden Fox", "🦊", "Rare", true),
        Pet("cat", "Golden Cat", "🐱", "Legendary", false),
        Pet("dragon", "Green Dragon", "🐲", "Epic", false),
        Pet("panda", "Panda", "🐼", "Rare", false),
        Pet("unicorn", "Unicorn", "🦄", "Legendary", false)
    )
        private set

    var shopEggs: List<ShopEgg> = listOf(
        ShopEgg("common", "Trứng Thường", 50, 300, mapOf("common" to 70, "rare" to 25, "epic" to 4, "legendary" to 1), "Trứng cỏ mùa xuân tươi tắn, thích hợp cho các nhà thám hiểm mới."),
        ShopEgg("rare", "Trứng Hiếm", 150, 1800, mapOf("common" to 20, "rare" to 55, "epic" to 20, "legendary" to 5), "Trứng hoàng gia lấp lánh ánh kim, tỏa ra hào quang ấm áp."),
        ShopEgg("epic", "Trứng Sử Thi", 400, 7200, mapOf("common" to 5, "rare" to 20, "epic" to 55, "legendary" to 20), "Trứng ma thuật vũ trụ huyền bí, mang linh hồn rồng thần & kỳ lân.")
    )
        private set
    var activeIncubators: List<ActiveIncubator> = emptyList()
        private set
    var isPetLoading = false
        private set
    var hasLoadedPetState = false
        private set
    var petActionInProgress = false
        private set
    var petErrorMessage: String? = null
        private set
    private var lastPetSyncWallMs = 0L

    var minigameRecords: Map<String, MinigameRecord> = emptyMap()
        private set
    var isMinigameRecordsLoading = false
        private set
    var hasLoadedMinigameRecords = false
        private set
    private var lastSubmittedRunnerDistance = 0
    private var lastSubmittedRunnerScore = 0
    private var lastSubmittedMeteorScore = 0

    var leaderboardPlayers: List<LeaderboardPlayer> = emptyList()
        private set
    var isLeaderboardLoading = false
        private set
    var hasLoadedLeaderboard = false
        private set
    var leaderboardError: String? = null
        private set

    var latestBattleResult: QuickMatchResult? = null
        private set
    var isBattleLoading = false
        private set
    var battleError: String? = null
        private set

    var coopRoom: com.example.englishapp.model.CoopRoom? = null
        private set
    var isCoopLoading = false
        private set
    var coopError: String? = null
        private set
    var coopActionMessage: String? = null
        private set

    fun updateExplorerName(name: String) {
        if (name.isNotBlank()) user = user.copy(explorerName = name)
    }

    fun initializeListeningProgress(context: Context) {
        listeningPreferences = context.applicationContext.getSharedPreferences(
            LISTENING_PREFERENCES,
            Context.MODE_PRIVATE
        )
        val saved = listeningPreferences ?: return
        completedListeningLevels = saved.getString(KEY_LISTENING_COMPLETED, "")
            .orEmpty()
            .split(',')
            .mapNotNull(String::toIntOrNull)
            .filter { it in 1..LISTENING_LEVEL_COUNT }
            .toSet()
        unlockedListeningLevel = nextSequentialListeningLevel(completedListeningLevels)
        selectedListeningLevel = unlockedListeningLevel
    }

    fun initializeSpeakingProgress(context: Context) {
        speakingPreferences = context.applicationContext.getSharedPreferences(
            SPEAKING_PREFERENCES,
            Context.MODE_PRIVATE
        )
        val saved = speakingPreferences ?: return
        completedSpeakingLevels = saved.getString(KEY_SPEAKING_COMPLETED, "")
            .orEmpty()
            .split(',')
            .mapNotNull(String::toIntOrNull)
            .filter { it in 1..SPEAKING_LEVEL_COUNT }
            .toSet()
        unlockedSpeakingLevel = nextSequentialSpeakingLevel(completedSpeakingLevels)
        selectedSpeakingLevel = unlockedSpeakingLevel
    }

    fun isSpeakingLevelUnlocked(level: Int): Boolean = level in 1..unlockedSpeakingLevel

    fun isSpeakingLevelCompleted(level: Int): Boolean = level in completedSpeakingLevels

    fun selectSpeakingLevel(level: Int): Boolean {
        if (!isSpeakingLevelUnlocked(level)) return false
        selectedSpeakingLevel = level
        notifyVocabularyChanged()
        return true
    }

    fun startSpeakingLesson(level: Int = selectedSpeakingLevel): Boolean {
        if (!isSpeakingLevelUnlocked(level)) return false
        selectedSpeakingLevel = level
        val requestId = ++vocabularyRequestId
        isVocabularyLoading = true
        isSpeakingLessonReady = false
        isSpeakingLessonComplete = false
        wasSpeakingAttemptPassed = false
        isSpeakingQuestionAnswered = false
        isSpeakingQuestionSkipped = false
        speakingQuestionCount = 0
        speakingCorrectCount = 0
        activeWordIndex = 0
        feedback = ""
        lastCompletedProgressResult = null
        vocabularyMessage = "Loading Speaking level $level..."
        notifyVocabularyChanged()

        VocabularyRepository.loadSpeakingLesson(level) { result ->
            Handler(Looper.getMainLooper()).post {
                if (requestId != vocabularyRequestId) return@post
                isVocabularyLoading = false
                result.onSuccess { vocabulary ->
                    words = vocabulary.shuffled().mapIndexed { index, item ->
                        val prompt = speakingPrompt(level, item.wordEn)
                        Word(
                            english = prompt.first,
                            vietnamese = prompt.second(item.meaningVi),
                            distractors = emptyList(),
                            scrambledLetters = item.wordEn.toList().shuffled(Random(index + level)),
                            phonetic = item.phonetic?.trim()?.takeIf(String::isNotEmpty),
                            pronunciationText = item.wordEn
                        )
                    }
                    isSpeakingLessonReady = words.size == SPEAKING_QUESTIONS_PER_LEVEL
                    vocabularyMessage = if (isSpeakingLessonReady) {
                        "Speaking level $level · ${words.size} prompts"
                    } else {
                        "Level $level needs 10 unique speaking prompts."
                    }
                    activeWordIndex = 0
                }.onFailure { error ->
                    Log.w(TAG, "Failed to load Speaking level $level", error)
                    isSpeakingLessonReady = false
                    vocabularyMessage = "Couldn't load Speaking level $level. Check the backend and retry."
                }
                notifyVocabularyChanged()
            }
        }
        return true
    }

    private fun speakingPrompt(level: Int, vocabulary: String): Pair<String, (String) -> String> =
        when (level) {
            in 1..30 -> vocabulary to { meaning -> meaning }
            in 31..40 -> "Could you say $vocabulary slowly and clearly?" to
                { meaning -> "Bạn có thể nói “$meaning” chậm và rõ ràng không?" }
            else -> "Today, I am practicing how to pronounce $vocabulary clearly." to
                { meaning -> "Hôm nay, tôi đang luyện cách phát âm “$meaning” thật rõ ràng." }
        }

    fun continueSpeakingLesson() {
        if (!isSpeakingLessonReady || !isSpeakingQuestionAnswered || isSpeakingLessonComplete) return
        if (activeWordIndex < words.lastIndex) {
            activeWordIndex += 1
            isSpeakingQuestionAnswered = false
            isSpeakingQuestionSkipped = false
            feedback = ""
            notifyVocabularyChanged()
            return
        }

        isSpeakingLessonComplete = true
        val passed = speakingCorrectCount >= SPEAKING_REQUIRED_CORRECT
        wasSpeakingAttemptPassed = passed
        if (passed) {
            completedSpeakingLevels = completedSpeakingLevels + selectedSpeakingLevel
            unlockedSpeakingLevel = nextSequentialSpeakingLevel(completedSpeakingLevels)
            speakingPreferences?.edit()
                ?.putString(KEY_SPEAKING_COMPLETED, completedSpeakingLevels.sorted().joinToString(","))
                ?.apply()
            feedback = "Level complete! $speakingCorrectCount/$SPEAKING_QUESTIONS_PER_LEVEL pronounced ⭐"
        } else {
            feedback = "$speakingCorrectCount/$SPEAKING_QUESTIONS_PER_LEVEL completed. Try this level again!"
        }
        submitProgressComplete("speaking", selectedSpeakingLevel, speakingCorrectCount, SPEAKING_QUESTIONS_PER_LEVEL)
        notifyVocabularyChanged()
    }

    private fun nextSequentialSpeakingLevel(completed: Set<Int>): Int {
        var next = 1
        while (next < SPEAKING_LEVEL_COUNT && next in completed) next += 1
        return next
    }

    fun initializeReadingProgress(context: Context) {
        readingPreferences = context.applicationContext.getSharedPreferences(
            READING_PREFERENCES,
            Context.MODE_PRIVATE
        )
        val saved = readingPreferences ?: return
        completedReadingLevels = saved.getString(KEY_READING_COMPLETED, "")
            .orEmpty()
            .split(',')
            .mapNotNull(String::toIntOrNull)
            .filter { it in 1..READING_LEVEL_COUNT }
            .toSet()
        unlockedReadingLevel = nextSequentialReadingLevel(completedReadingLevels)
        selectedReadingLevel = unlockedReadingLevel
    }

    fun isReadingLevelUnlocked(level: Int): Boolean = level in 1..unlockedReadingLevel

    fun isReadingLevelCompleted(level: Int): Boolean = level in completedReadingLevels

    fun selectReadingLevel(level: Int): Boolean {
        if (!isReadingLevelUnlocked(level)) return false
        selectedReadingLevel = level
        notifyVocabularyChanged()
        return true
    }

    fun startReadingLesson(level: Int = selectedReadingLevel): Boolean {
        if (!isReadingLevelUnlocked(level)) return false
        selectedReadingLevel = level
        val requestId = ++vocabularyRequestId
        isVocabularyLoading = true
        isReadingLessonReady = false
        isReadingLessonComplete = false
        wasReadingAttemptPassed = false
        readingQuestionCount = 0
        readingCorrectCount = 0
        activeWordIndex = 0
        selectedAnswer = null
        feedback = ""
        lastCompletedProgressResult = null
        vocabularyMessage = "Loading Reading level $level..."
        notifyVocabularyChanged()

        VocabularyRepository.loadReadingLesson(level) { result ->
            Handler(Looper.getMainLooper()).post {
                if (requestId != vocabularyRequestId) return@post
                isVocabularyLoading = false
                result.onSuccess { vocabulary ->
                    val questionWords = vocabulary.take(READING_QUESTIONS_PER_LEVEL).shuffled()
                    words = questionWords.mapIndexed { index, item ->
                        val distractors = vocabulary.asSequence()
                            .filter { it.wordEn != item.wordEn && it.meaningVi != item.meaningVi }
                            .map { it.meaningVi }
                            .distinct()
                            .toList()
                            .shuffled()
                            .take(READING_MAX_DISTRACTORS)
                        val passage = readingPassage(level, item.wordEn)
                        Word(
                            english = item.wordEn,
                            vietnamese = item.meaningVi,
                            distractors = distractors,
                            scrambledLetters = item.wordEn.toList().shuffled(Random(index + level)),
                            phonetic = item.phonetic?.trim()?.takeIf(String::isNotEmpty),
                            pronunciationText = item.wordEn,
                            readingPassage = passage
                        )
                    }
                    isReadingLessonReady = words.size == READING_QUESTIONS_PER_LEVEL &&
                        words.all { it.distractors.size >= READING_MIN_DISTRACTORS }
                    vocabularyMessage = if (isReadingLessonReady) {
                        "Reading level $level · ${words.size} questions"
                    } else {
                        "Reading level $level needs 10 words and enough unique meanings for answer choices."
                    }
                }.onFailure { error ->
                    Log.w(TAG, "Failed to load Reading level $level", error)
                    isReadingLessonReady = false
                    vocabularyMessage = "Couldn't load Reading level $level. Check the backend and retry."
                }
                notifyVocabularyChanged()
            }
        }
        return true
    }

    private fun readingPassage(level: Int, vocabulary: String): String? = when (level) {
        in 1..15 -> null
        in 16..30 -> "Read the phrase carefully: “$vocabulary”."
        in 31..40 -> "Mia found the word “$vocabulary” in her book. She read the whole line slowly and looked for clues in the sentence."
        else -> "During the island's reading challenge, Mia came across the word “$vocabulary”. She reread the paragraph, noticed how the word was used, and then chose the meaning that best matched it."
    }

    fun continueReadingLesson() {
        if (!isReadingLessonReady || selectedAnswer == null || isReadingLessonComplete) return
        if (activeWordIndex < words.lastIndex) {
            activeWordIndex += 1
            selectedAnswer = null
            feedback = ""
            notifyVocabularyChanged()
            return
        }

        isReadingLessonComplete = true
        val passed = readingCorrectCount >= READING_REQUIRED_CORRECT
        wasReadingAttemptPassed = passed
        if (passed) {
            completedReadingLevels = completedReadingLevels + selectedReadingLevel
            unlockedReadingLevel = nextSequentialReadingLevel(completedReadingLevels)
            readingPreferences?.edit()
                ?.putString(KEY_READING_COMPLETED, completedReadingLevels.sorted().joinToString(","))
                ?.apply()
            feedback = "Level complete! $readingCorrectCount/$READING_QUESTIONS_PER_LEVEL correct ⭐"
        } else {
            feedback = "You got $readingCorrectCount/$READING_QUESTIONS_PER_LEVEL. Try this level again!"
        }
        submitProgressComplete("reading", selectedReadingLevel, readingCorrectCount, READING_QUESTIONS_PER_LEVEL)
        notifyVocabularyChanged()
    }

    private fun nextSequentialReadingLevel(completed: Set<Int>): Int {
        var next = 1
        while (next < READING_LEVEL_COUNT && next in completed) next += 1
        return next
    }

    fun initializeWritingProgress(context: Context) {
        writingPreferences = context.applicationContext.getSharedPreferences(
            WRITING_PREFERENCES,
            Context.MODE_PRIVATE
        )
        val saved = writingPreferences ?: return
        completedWritingLevels = saved.getString(KEY_WRITING_COMPLETED, "")
            .orEmpty()
            .split(',')
            .mapNotNull(String::toIntOrNull)
            .filter { it in 1..WRITING_LEVEL_COUNT }
            .toSet()
        unlockedWritingLevel = nextSequentialWritingLevel(completedWritingLevels)
        selectedWritingLevel = unlockedWritingLevel
    }

    fun isWritingLevelUnlocked(level: Int): Boolean = level in 1..unlockedWritingLevel

    fun isWritingLevelCompleted(level: Int): Boolean = level in completedWritingLevels

    fun selectWritingLevel(level: Int): Boolean {
        if (!isWritingLevelUnlocked(level)) return false
        selectedWritingLevel = level
        writingAttemptLevel = level
        notifyVocabularyChanged()
        return true
    }

    fun startWritingLesson(level: Int = selectedWritingLevel): Boolean {
        if (!isWritingLevelUnlocked(level)) return false
        selectedWritingLevel = level
        writingAttemptLevel = level
        val requestId = ++vocabularyRequestId
        isVocabularyLoading = true
        isWritingLessonReady = false
        isWritingLessonComplete = false
        wasWritingAttemptPassed = false
        isWritingQuestionAnswered = false
        writingQuestionCount = 0
        writingCorrectCount = 0
        activeWordIndex = 0
        selectedAnswer = null
        selectedLetters = ""
        selectedLetterIndices = emptyList()
        spellingCorrect = false
        feedback = ""
        lastCompletedProgressResult = null
        vocabularyMessage = "Loading Writing level $level..."
        notifyVocabularyChanged()

        VocabularyRepository.loadWritingLesson(level) { result ->
            Handler(Looper.getMainLooper()).post {
                if (requestId != vocabularyRequestId) return@post
                isVocabularyLoading = false
                result.onSuccess { vocabulary ->
                    words = vocabulary.shuffled().mapIndexed { index, item ->
                        val baseWord = item.wordEn.substringAfterLast(' ').substringAfterLast('-')
                        val target = if (level >= 41) "I can read $baseWord" else item.wordEn
                        val hint = if (level >= 41) {
                            "Tôi có thể đọc ${item.meaningVi}"
                        } else {
                            item.meaningVi
                        }
                        Word(
                            english = target,
                            vietnamese = hint,
                            distractors = emptyList(),
                            scrambledLetters = target.filter(Char::isLetter)
                                .toList()
                                .shuffled(Random(index + level)),
                            phonetic = item.phonetic?.trim()?.takeIf(String::isNotEmpty),
                            pronunciationText = target
                        )
                    }
                    isWritingLessonReady = words.size == WRITING_QUESTIONS_PER_LEVEL
                    vocabularyMessage = if (isWritingLessonReady) {
                        "Writing level $level · ${words.size} spelling challenges"
                    } else {
                        "Writing level $level needs 10 unique words or phrases."
                    }
                }.onFailure { error ->
                    Log.w(TAG, "Failed to load Writing level $level", error)
                    isWritingLessonReady = false
                    vocabularyMessage = "Couldn't load Writing level $level. Check the backend and retry."
                }
                notifyVocabularyChanged()
            }
        }
        return true
    }

    fun continueWritingLesson() {
        if (!isWritingLessonReady || !isWritingQuestionAnswered || isWritingLessonComplete) return
        if (activeWordIndex < words.lastIndex) {
            activeWordIndex += 1
            selectedLetters = ""
            selectedLetterIndices = emptyList()
            spellingCorrect = false
            isWritingQuestionAnswered = false
            feedback = ""
            notifyVocabularyChanged()
            return
        }

        isWritingLessonComplete = true
        val passed = writingCorrectCount >= WRITING_REQUIRED_CORRECT
        wasWritingAttemptPassed = passed
        if (passed) {
            completedWritingLevels = completedWritingLevels + selectedWritingLevel
            unlockedWritingLevel = nextSequentialWritingLevel(completedWritingLevels)
            selectedWritingLevel = unlockedWritingLevel
            writingPreferences?.edit()
                ?.putString(KEY_WRITING_COMPLETED, completedWritingLevels.sorted().joinToString(","))
                ?.apply()
            feedback = "Level complete! $writingCorrectCount/$WRITING_QUESTIONS_PER_LEVEL correct ⭐"
        } else {
            feedback = "You got $writingCorrectCount/$WRITING_QUESTIONS_PER_LEVEL. Try this level again!"
        }
        submitProgressComplete("writing", writingAttemptLevel, writingCorrectCount, WRITING_QUESTIONS_PER_LEVEL)
        notifyVocabularyChanged()
    }

    private fun nextSequentialWritingLevel(completed: Set<Int>): Int {
        var next = 1
        while (next < WRITING_LEVEL_COUNT && next in completed) next += 1
        return next
    }

    fun isListeningLevelUnlocked(level: Int): Boolean = level in 1..unlockedListeningLevel

    fun isListeningLevelCompleted(level: Int): Boolean = level in completedListeningLevels

    fun selectListeningLevel(level: Int): Boolean {
        if (!isListeningLevelUnlocked(level)) return false
        selectedListeningLevel = level
        notifyVocabularyChanged()
        return true
    }

    fun startListeningLesson(level: Int = selectedListeningLevel): Boolean {
        if (!isListeningLevelUnlocked(level)) return false
        selectedListeningLevel = level
        val requestId = ++vocabularyRequestId
        isVocabularyLoading = true
        isListeningLessonReady = false
        isListeningLessonComplete = false
        wasListeningAttemptPassed = false
        listeningQuestionCount = 0
        listeningCorrectCount = 0
        activeWordIndex = 0
        selectedAnswer = null
        feedback = ""
        lastCompletedProgressResult = null
        vocabularyMessage = "Loading Listening level $level..."
        notifyVocabularyChanged()

        VocabularyRepository.loadListeningLesson(level) { result ->
            Handler(Looper.getMainLooper()).post {
                if (requestId != vocabularyRequestId) return@post
                isVocabularyLoading = false
                result.onSuccess { vocabulary ->
                    val questionWords = vocabulary.take(LISTENING_QUESTIONS_PER_LEVEL).shuffled()
                    words = questionWords.mapIndexed { index, item ->
                        Word(
                            english = item.wordEn,
                            vietnamese = item.meaningVi,
                            distractors = vocabulary.asSequence()
                                .filter { it.wordEn != item.wordEn }
                                .map { it.wordEn }
                                .distinct()
                                .toList()
                                .shuffled()
                                .take(listeningDistractorCount(level)),
                            scrambledLetters = item.wordEn.toList().shuffled(Random(index + level))
                        )
                    }
                    isListeningLessonReady = words.size == LISTENING_QUESTIONS_PER_LEVEL
                    vocabularyMessage = if (isListeningLessonReady) {
                        "Listening level $level · ${words.size} questions"
                    } else {
                        "Level $level needs 10 unique listening questions."
                    }
                    selectedAnswer = null
                    activeWordIndex = 0
                }.onFailure { error ->
                    Log.w(TAG, "Failed to load Listening level $level", error)
                    isListeningLessonReady = false
                    vocabularyMessage = "Couldn't load Listening level $level. Check the backend and retry."
                }
                notifyVocabularyChanged()
            }
        }
        return true
    }

    fun continueListeningLesson() {
        if (!isListeningLessonReady || selectedAnswer == null || isListeningLessonComplete) return
        if (activeWordIndex < words.lastIndex) {
            activeWordIndex += 1
            selectedAnswer = null
            feedback = ""
            notifyVocabularyChanged()
            return
        }

        isListeningLessonComplete = true
        val passed = listeningCorrectCount >= LISTENING_REQUIRED_CORRECT
        wasListeningAttemptPassed = passed
        if (passed) {
            completedListeningLevels = completedListeningLevels + selectedListeningLevel
            unlockedListeningLevel = nextSequentialListeningLevel(completedListeningLevels)
            listeningPreferences?.edit()
                ?.putString(KEY_LISTENING_COMPLETED, completedListeningLevels.sorted().joinToString(","))
                ?.apply()
            feedback = "Level complete! ${listeningCorrectCount}/${LISTENING_QUESTIONS_PER_LEVEL} correct ⭐"
        } else {
            feedback = "You got ${listeningCorrectCount}/${LISTENING_QUESTIONS_PER_LEVEL}. Try this level again!"
        }
        submitProgressComplete("listening", selectedListeningLevel, listeningCorrectCount, LISTENING_QUESTIONS_PER_LEVEL)
        notifyVocabularyChanged()
    }

    private fun nextSequentialListeningLevel(completed: Set<Int>): Int {
        var next = 1
        while (next < LISTENING_LEVEL_COUNT && next in completed) next += 1
        return next
    }

    private fun listeningDistractorCount(level: Int): Int =
        (3 + (level - 1) / 10).coerceIn(3, LISTENING_MAX_DISTRACTORS)

    fun loadVocabulary(level: Int = selectedVocabularyLevel) {
        selectedVocabularyLevel = level
        val requestId = ++vocabularyRequestId
        isVocabularyLoading = true
        vocabularyMessage = "Loading level $level vocabulary..."
        notifyVocabularyChanged()
        VocabularyRepository.loadLevel(level) { result ->
            Handler(Looper.getMainLooper()).post {
                if (requestId != vocabularyRequestId) return@post
                isVocabularyLoading = false
                result.onSuccess { (levels, remoteWords) ->
                    availableVocabularyLevels = levels
                    selectedVocabularyLevel = level
                    words = remoteWords.mapIndexed { index, item ->
                        val distractors = remoteWords.asSequence()
                            .filter { it.wordEn != item.wordEn && it.meaningVi != item.meaningVi }
                            .map { it.meaningVi }
                            .distinct()
                            .take(3)
                            .toList()
                        Word(
                            english = item.wordEn,
                            vietnamese = item.meaningVi,
                            distractors = distractors,
                            scrambledLetters = item.wordEn.toList().shuffled(Random(index + level))
                        )
                    }
                    val remoteMeteorPool = words
                        .filter { it.english.length in 3..12 && it.english.all(Char::isLetter) }
                        .distinctBy { it.english.lowercase() }
                    if (remoteMeteorPool.isNotEmpty()) {
                        meteorPool = remoteMeteorPool
                        meteorUsedWords.clear()
                        val currentIsRemote = meteorPool.any {
                            it.english.equals(meteorCurrentWord.english, ignoreCase = true)
                        }
                        if (meteorStage == 1 || !currentIsRemote) {
                            meteorCurrentWord = meteorPool.firstOrNull { it.english.equals("Apple", true) }
                                ?: meteorPool.first()
                        }
                    }
                    runnerPool = (words + runnerFallbackPool)
                        .distinctBy { it.english.lowercase() }
                    runnerUsedWordIndices.clear()
                    activeRunnerIndex = Random.nextInt(runnerPool.size)
                    prepareRunnerRound()
                    activeWordIndex = 0
                    selectedAnswer = null
                    selectedLetters = ""
                    selectedLetterIndices = emptyList()
                    spellingCorrect = false
                    matchedWords = mutableSetOf()
                    vocabularyMessage = "Connected · ${words.size} words · Level $level"
                }.onFailure { error ->
                    Log.w(TAG, "Failed to load vocabulary for level $level", error)
                    vocabularyMessage = "Offline sample words · backend unavailable"
                }
                notifyVocabularyChanged()
            }
        }
    }

    private fun notifyVocabularyChanged() {
        vocabularyVersion += 1
        onVocabularyChanged?.invoke()
    }

    fun initializeMatchProgress(context: Context) {
        matchPreferences = context.applicationContext.getSharedPreferences(MATCH_PREFERENCES, Context.MODE_PRIVATE)
        loadBundledMatchWords(context.applicationContext)
        val saved = matchPreferences ?: return
        val legacyLevel = saved.getInt(KEY_MATCH_LEVEL, 1).coerceIn(1, MATCH_LEVEL_COUNT)
        completedMatchLevels = saved.getString(KEY_COMPLETED_MATCH_LEVELS, "")
            .orEmpty()
            .split(',')
            .mapNotNull(String::toIntOrNull)
            .filter { it in 1..MATCH_LEVEL_COUNT }
            .toSet()
            .ifEmpty {
                if (legacyLevel > 1) (1 until legacyLevel).toSet() else emptySet()
            }
        unlockedMatchLevel = (completedMatchLevels.maxOrNull()?.plus(1) ?: 1)
            .coerceIn(1, MATCH_LEVEL_COUNT)
        matchGameLevel = unlockedMatchLevel
    }

    private fun loadBundledMatchWords(context: Context) {
        try {
            val json = context.assets.open("match_vocabulary.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val rows = JSONArray(json)
            val bundledWords = (0 until rows.length()).map { index ->
                val row = rows.getJSONObject(index)
                Word(
                    english = row.getString("wordEn"),
                    vietnamese = row.getString("meaningVi"),
                    distractors = emptyList(),
                    scrambledLetters = emptyList()
                )
            }
            check(bundledWords.size >= MATCH_LEVEL_COUNT * MATCH_PAIR_COUNT) {
                "Bundled dictionary needs at least ${MATCH_LEVEL_COUNT * MATCH_PAIR_COUNT} unique words."
            }
            offlineMatchWords = bundledWords
            meteorPool = bundledWords
                .filter { it.english.length in 3..12 && it.english.all(Char::isLetter) }
                .distinctBy { it.english.lowercase() }
            if (meteorPool.isNotEmpty()) {
                meteorCurrentWord = meteorPool.firstOrNull { it.english.equals("Apple", true) }
                    ?: meteorPool.first()
            }
        } catch (error: IOException) {
            Log.e(TAG, "Could not read bundled Match vocabulary.", error)
        } catch (error: org.json.JSONException) {
            Log.e(TAG, "Bundled Match vocabulary is invalid.", error)
        } catch (error: IllegalStateException) {
            Log.e(TAG, "Bundled Match vocabulary does not contain 50 complete stages.", error)
        }
    }

    fun isMatchLevelUnlocked(level: Int): Boolean = level in 1..unlockedMatchLevel

    fun isMatchLevelCompleted(level: Int): Boolean = level in completedMatchLevels

    fun selectMatchLevel(context: Context, level: Int): Boolean {
        if (!isMatchLevelUnlocked(level)) return false
        matchGameLevel = level
        matchPairs = emptyList()
        matchStageLoadedFor = null
        loadMatchStage()
        return true
    }

    fun ensureMatchStageLoaded() {
        if (matchPairs.size == MATCH_PAIR_COUNT || isMatchLoading) return
        if (matchStageLoadedFor == matchGameLevel) return
        loadMatchStage()
    }

    fun loadMatchStage() {
        val requestId = ++matchStageRequestId
        val gameLevel = matchGameLevel.coerceIn(1, MATCH_LEVEL_COUNT)
        matchStageLoadedFor = null
        isMatchLoading = true
        matchStagePassed = false
        lastCompletedProgressResult = null
        matchSelection = null
        matchWrongSelections = emptySet()
        matchedWords = mutableSetOf()
        matchPairs = emptyList()

        val levelOffset = (gameLevel - 1) * MATCH_PAIR_COUNT
        VocabularyRepository.loadMatchStage(levelOffset) { result ->
            Handler(Looper.getMainLooper()).post {
                if (requestId != matchStageRequestId) return@post
                isMatchLoading = false
                val stageWords = result.fold(
                    onSuccess = { vocabulary ->
                        vocabulary.map { word ->
                            Word(word.wordEn, word.meaningVi, emptyList(), emptyList())
                        }
                    },
                    onFailure = { error ->
                        Log.w(TAG, "Failed to load Match level $gameLevel", error)
                        val localOffset = (gameLevel - 1) * MATCH_PAIR_COUNT
                        offlineMatchWords.drop(localOffset).take(MATCH_PAIR_COUNT)
                    }
                )
                matchPairs = stageWords.shuffled().take(MATCH_PAIR_COUNT)
                matchRightOrder = (0 until MATCH_PAIR_COUNT)
                    .shuffled()
                matchStageLoadedFor = gameLevel
                vocabularyMessage = if (result.isSuccess) {
                    "8 pairs · level $gameLevel"
                } else if (stageWords.size == MATCH_PAIR_COUNT) {
                    "Offline dictionary · level $gameLevel"
                } else {
                    "Vocabulary unavailable · check your connection"
                }
                notifyVocabularyChanged()
            }
        }
    }

    fun selectMatchCard(pairIndex: Int, isEnglish: Boolean): Boolean {
        if (isMatchLoading || matchStagePassed || pairIndex !in matchPairs.indices) return false
        val english = matchPairs[pairIndex].english
        if (english in matchedWords || matchWrongSelections.isNotEmpty()) return false
        val key = matchCardKey(pairIndex, isEnglish)
        val current = matchSelection
        if (current == null) {
            matchSelection = key
            notifyVocabularyChanged()
            return false
        }
        if (current == key) {
            matchSelection = null
            notifyVocabularyChanged()
            return false
        }

        val selected = parseMatchCardKey(current) ?: run {
            matchSelection = null
            notifyVocabularyChanged()
            return false
        }
        val isCorrect = selected.first == pairIndex && selected.second != isEnglish
        matchSelection = null
        if (isCorrect) {
            matchedWords.add(english)
            score += 10
            user = user.copy(coins = user.coins + 3, wordsLearned = user.wordsLearned + 1)
            feedback = "Perfect match! +3 coins ⭐"
            matchStagePassed = matchedWords.size == MATCH_PAIR_COUNT
            if (matchStagePassed) {
                completedMatchLevels = completedMatchLevels + matchGameLevel
                unlockedMatchLevel = (completedMatchLevels.maxOrNull()?.plus(1) ?: 1)
                    .coerceAtMost(MATCH_LEVEL_COUNT)
                persistMatchProgress()
                submitProgressComplete("match", matchGameLevel, MATCH_PAIR_COUNT, MATCH_PAIR_COUNT)
                submitMinigameScore(
                    gameType = "word_match",
                    points = MATCH_PAIR_COUNT * 10,
                    distance = 0,
                    metadata = JSONObject().put("level", matchGameLevel)
                )
            }
            notifyVocabularyChanged()
            return true
        }

        matchWrongSelections = setOf(
            matchCardKey(selected.first, selected.second),
            key
        )
        feedback = "Not quite! Try another pair."
        val requestId = matchStageRequestId
        Handler(Looper.getMainLooper()).postDelayed({
            if (requestId != matchStageRequestId || matchWrongSelections.isEmpty()) return@postDelayed
            matchWrongSelections = emptySet()
            feedback = ""
            notifyVocabularyChanged()
        }, MATCH_WRONG_FLASH_MILLIS)
        return false
    }

    private fun persistMatchProgress() {
        matchPreferences?.edit()
            ?.putString(KEY_COMPLETED_MATCH_LEVELS, completedMatchLevels.sorted().joinToString(","))
            ?.putInt(KEY_MATCH_LEVEL, unlockedMatchLevel)
            ?.apply()
    }

    fun replayMatchStage() {
        if (matchStagePassed) loadMatchStage()
    }

    fun matchMatchedIndices(): Set<Int> =
        matchPairs.indices.filterTo(mutableSetOf()) { index ->
            matchPairs[index].english in matchedWords
        }

    fun matchCardKeyForUi(index: Int, isEnglish: Boolean) = matchCardKey(index, isEnglish)

    private fun matchCardKey(index: Int, isEnglish: Boolean) =
        "$index:${if (isEnglish) "en" else "vi"}"

    private fun parseMatchCardKey(key: String): Pair<Int, Boolean>? {
        val parts = key.split(':', limit = 2)
        val index = parts.firstOrNull()?.toIntOrNull() ?: return null
        val language = parts.getOrNull(1) ?: return null
        if (language != "en" && language != "vi") return null
        return index to (language == "en")
    }

    fun selectAnswer(answer: String): Boolean {
        if (selectedAnswer != null) return selectedAnswer == answer
        selectedAnswer = answer
        return recordAnswer(answer == currentWord.vietnamese)
    }

    fun selectReadingAnswer(answer: String): Boolean {
        if (!isReadingLessonReady || isReadingLessonComplete || selectedAnswer != null) return false
        selectedAnswer = answer
        return recordAnswer(answer == currentWord.vietnamese, countReadingQuestion = true)
    }

    fun selectListeningAnswer(answer: String): Boolean {
        if (selectedAnswer != null) return selectedAnswer == answer
        selectedAnswer = answer
        return recordAnswer(answer == currentWord.english, countListeningQuestion = true)
    }

    private fun recordAnswer(
        correct: Boolean,
        countListeningQuestion: Boolean = false,
        countReadingQuestion: Boolean = false
    ): Boolean {
        if (correct) {
            score += 10
            user = user.copy(coins = user.coins + 5, wordsLearned = user.wordsLearned + 1)
            feedback = "Correct! +5 coins ⭐"
        } else {
            hearts = (hearts - 1).coerceAtLeast(0)
            feedback = "Almost! Try the next word."
        }
        if (countListeningQuestion && isListeningLessonReady && !isListeningLessonComplete) {
            listeningQuestionCount += 1
            if (correct) listeningCorrectCount += 1
        }
        if (countReadingQuestion && isReadingLessonReady && !isReadingLessonComplete) {
            readingQuestionCount += 1
            if (correct) readingCorrectCount += 1
        }
        return correct
    }

    fun nextQuestion() {
        activeWordIndex = (activeWordIndex + 1) % words.size
        selectedAnswer = null
        selectedLetters = ""
        selectedLetterIndices = emptyList()
        feedback = ""
        spellingCorrect = false
        if (hearts == 0) hearts = 3
    }

    fun markSpeakingSuccess() {
        if (!isSpeakingLessonReady || isSpeakingLessonComplete || isSpeakingQuestionAnswered) return
        isSpeakingQuestionAnswered = true
        isSpeakingQuestionSkipped = false
        speakingQuestionCount += 1
        speakingCorrectCount += 1
        selectedAnswer = null
        score += 10
        user = user.copy(coins = user.coins + 5)
        feedback = "Speaking practice recorded!"
    }

    fun markSpeakingSkipped() {
        if (!isSpeakingLessonReady || isSpeakingLessonComplete || isSpeakingQuestionAnswered) return
        isSpeakingQuestionAnswered = true
        isSpeakingQuestionSkipped = true
        speakingQuestionCount += 1
        selectedAnswer = null
        feedback = "This prompt was skipped and was not counted as practiced."
        notifyVocabularyChanged()
    }

    fun selectLetter(letter: Char) {
        val index = currentWord.scrambledLetters.indices.firstOrNull {
            it !in selectedLetterIndices && currentWord.scrambledLetters[it].equals(letter, ignoreCase = true)
        } ?: return
        selectLetterAt(index)
    }

    fun selectLetterAt(index: Int) {
        if (index !in currentWord.scrambledLetters.indices ||
            index in selectedLetterIndices ||
            (isWritingLessonReady && (isWritingQuestionAnswered || isWritingLessonComplete)) ||
            selectedLetters.length >= currentWord.english.count(Char::isLetter)
        ) return
        selectedLetterIndices = selectedLetterIndices + index
        selectedLetters = selectedLetterIndices.map { currentWord.scrambledLetters[it] }.joinToString("")
        spellingCorrect = false
        feedback = ""
    }

    fun removeLastLetter() {
        if (selectedLetterIndices.isNotEmpty() &&
            (!isWritingLessonReady || (!isWritingQuestionAnswered && !isWritingLessonComplete))
        ) {
            selectedLetterIndices = selectedLetterIndices.dropLast(1)
            selectedLetters = selectedLetterIndices.map { currentWord.scrambledLetters[it] }.joinToString("")
            spellingCorrect = false
        }
    }

    fun checkSpelling(): Boolean {
        if (isWritingLessonReady) {
            if (isWritingQuestionAnswered || isWritingLessonComplete ||
                selectedLetters.length != currentWord.english.count(Char::isLetter)
            ) return false
            val correct = selectedLetters.equals(
                currentWord.english.filter(Char::isLetter),
                ignoreCase = true
            )
            spellingCorrect = correct
            isWritingQuestionAnswered = true
            writingQuestionCount += 1
            if (correct) {
                writingCorrectCount += 1
                score += 15
                user = user.copy(coins = user.coins + 5, wordsLearned = user.wordsLearned + 1)
                feedback = "Amazing spelling! +5 coins"
            } else {
                feedback = "Not quite. Keep practicing!"
            }
            return correct
        }

        val correct = selectedLetters.equals(currentWord.english, ignoreCase = true)
        spellingCorrect = correct
        if (correct) {
            score += 15
            user = user.copy(coins = user.coins + 5, wordsLearned = user.wordsLearned + 1)
            feedback = "Amazing spelling! +5 coins"
        } else {
            feedback = "Not quite. Tap a letter to try again."
        }
        return correct
    }

    fun clearSpelling() {
        if (isWritingLessonReady && (isWritingQuestionAnswered || isWritingLessonComplete)) return
        selectedLetters = ""
        selectedLetterIndices = emptyList()
        feedback = ""
        spellingCorrect = false
    }

    fun chooseMatch(word: String): Boolean {
        if (matchedWords.contains(word)) return false
        if (matchSelection == null) {
            matchSelection = word
            return false
        }
        val first = matchSelection
        matchSelection = null
        val firstIndex = words.indexOfFirst { it.english == first || it.vietnamese == first }
        val secondIndex = words.indexOfFirst { it.english == word || it.vietnamese == word }
        val firstIsEnglish = firstIndex >= 0 && words[firstIndex].english == first
        val secondIsEnglish = secondIndex >= 0 && words[secondIndex].english == word
        val paired = firstIndex >= 0 && secondIndex >= 0 && firstIndex == secondIndex &&
            firstIsEnglish != secondIsEnglish
        if (paired) {
            matchedWords.add(words[firstIndex].english)
            score += 10
            user = user.copy(coins = user.coins + 3)
            feedback = "Perfect match! +3 coins"
        } else {
            feedback = "Those don't match. Try again!"
        }
        return paired
    }

    fun resetMatch() {
        matchedWords = mutableSetOf()
        matchSelection = null
        feedback = ""
        if (lastGameScore?.gameName == "Word Match") lastGameScore = null
    }

    private fun prepareRunnerRound() {
        runnerRoundId += 1
        val roundId = runnerRoundId
        runnerRoundResolved = false
        runnerLastAnswerCorrect = null
        val baseTime = (RUNNER_ANSWER_SECONDS - runnerDistance / RUNNER_DIFFICULTY_DISTANCE)
            .coerceAtLeast(RUNNER_MIN_ANSWER_SECONDS)
        runnerRoundTimeLimit = baseTime + runnerExtraTimeNextRound
        runnerSecondsRemaining = runnerRoundTimeLimit
        runnerExtraTimeNextRound = 0
        runnerRewardMessage = ""
        runnerLane = 1

        val answer = runnerCurrentWord.english
        val distractorCandidates = runnerPool.asSequence()
            .map { it.english }
            .filter { it != answer }
            .distinct()
            .toList()
        val similarCandidates = when {
            runnerDifficulty >= RUNNER_LOOKALIKE_WORDS_DIFFICULTY -> {
                val sameFirstLetter = distractorCandidates.filter {
                    it.firstOrNull()?.equals(answer.first(), ignoreCase = true) == true
                }
                if (sameFirstLetter.size >= 2) sameFirstLetter else distractorCandidates
            }
            runnerDifficulty >= RUNNER_SIMILAR_WORDS_DIFFICULTY -> distractorCandidates
            else -> emptyList()
        }
        val distractors = if (similarCandidates.isNotEmpty()) {
            similarCandidates
                .sortedBy { kotlin.math.abs(it.length - answer.length) }
                .take(2)
                .let { closest ->
                    if (closest.size == 2) closest else (closest + distractorCandidates).distinct().take(2)
                }
        } else {
            distractorCandidates.shuffled(Random(activeRunnerIndex + runnerDistance)).take(2)
        }
        runnerRoundOptions = (distractors + answer)
            .shuffled(Random(activeRunnerIndex * 31 + runnerDistance + 7))
        runnerUsedWordIndices.add(activeRunnerIndex)
        notifyVocabularyChanged()
        prepareRunnerCountdown(roundId)
    }

    private fun prepareRunnerCountdown(roundId: Int) {
        Handler(Looper.getMainLooper()).postDelayed({
            if (roundId != runnerRoundId || runnerRoundResolved || isRunnerGameOver) return@postDelayed
            runnerSecondsRemaining -= 1
            if (runnerSecondsRemaining <= 0) {
                runnerRoundId += 1
                runnerRoundResolved = true
                runnerLastAnswerCorrect = false
                hearts = (hearts - 1).coerceAtLeast(0)
                runnerStreak = 0
                runnerDistance += RUNNER_DISTANCE_PER_ROUND
                runnerBestDistance = maxOf(runnerBestDistance, runnerDistance)
                runnerSecondsRemaining = 0
                feedback = "Hết giờ! Không trả lời được — mất 1 mạng."
                if (isRunnerGameOver) completeGame("Vocabulary Run")
                notifyVocabularyChanged()
            } else {
                prepareRunnerCountdown(roundId)
            }
        }, 1_000)
    }

    fun moveRunner(lane: Int) {
        if (runnerRoundResolved || isRunnerGameOver || lane !in 0..2) return
        runnerRoundId += 1
        runnerSecondsRemaining = 0
        runnerLane = lane.coerceIn(0, 2)
        runnerDistance += RUNNER_DISTANCE_PER_ROUND
        runnerBestDistance = maxOf(runnerBestDistance, runnerDistance)
        val correct = runnerLane == runnerCorrectLane
        runnerLastAnswerCorrect = correct
        runnerRoundResolved = true
        if (correct) {
            runnerStreak += 1
            val multiplier = if (runnerScoreMultiplierAnswers > 0) 2 else 1
            score += 10 * multiplier
            if (runnerScoreMultiplierAnswers > 0) runnerScoreMultiplierAnswers -= 1
            user = user.copy(coins = user.coins + 2)
            feedback = "Correct gate! +${10 * multiplier} points${if (multiplier > 1) " · x2 bonus" else ""}"
            runnerRewardMessage = when (Random.nextInt(2)) {
                0 -> {
                    runnerExtraTimeNextRound += RUNNER_EXTRA_TIME_REWARD_SECONDS
                    "⏱️ Bonus! +${RUNNER_EXTRA_TIME_REWARD_SECONDS}s on your next question!"
                }
                else -> {
                    runnerScoreMultiplierAnswers = RUNNER_MULTIPLIER_ANSWER_COUNT
                    "✨ Bonus! Double points on your next $RUNNER_MULTIPLIER_ANSWER_COUNT correct answers!"
                }
            }
            if (runnerStreak % RUNNER_STREAK_REWARD_INTERVAL == 0) {
                val streakReward = 5
                user = user.copy(coins = user.coins + streakReward)
                feedback = "🔥 ${runnerStreak} in a row! +$streakReward bonus coins!"
            }
            val milestone = ((runnerDistance / RUNNER_MILESTONE_DISTANCE) * RUNNER_MILESTONE_DISTANCE)
                .takeIf { it > 0 && it !in runnerReachedMilestones }
            if (milestone != null) {
                runnerReachedMilestones = runnerReachedMilestones + milestone
                val reward = RUNNER_MILESTONE_BASE_REWARD + milestone / RUNNER_MILESTONE_DISTANCE
                user = user.copy(coins = user.coins + reward)
                feedback = "$feedback  ·  Milestone $milestone m! +$reward coins 🎉"
            }
        } else {
            runnerStreak = 0
            runnerScoreMultiplierAnswers = 0
            runnerExtraTimeNextRound = 0
            hearts = (hearts - 1).coerceAtLeast(0)
            feedback = "Wrong lane! The answer was ${runnerOptions[runnerCorrectLane]}."
        }
        if (isRunnerGameOver) completeGame("Vocabulary Run")
    }

    fun continueRunner() {
        if (!runnerRoundResolved || isRunnerGameOver) return
        val unusedIndices = runnerPool.indices.filter { it !in runnerUsedWordIndices }
        if (unusedIndices.isEmpty()) {
            runnerUsedWordIndices.clear()
            runnerUsedWordIndices.add(activeRunnerIndex)
        }
        val availableIndices = runnerPool.indices.filter { it !in runnerUsedWordIndices }
        activeRunnerIndex = availableIndices.randomOrNull() ?: activeRunnerIndex
        runnerRoundResolved = false
        runnerLastAnswerCorrect = null
        feedback = ""
        prepareRunnerRound()
    }

    fun resetRunnerGame() {
        runnerDistance = 0
        runnerLane = 1
        runnerReachedMilestones = emptySet()
        runnerStreak = 0
        runnerExtraTimeNextRound = 0
        runnerScoreMultiplierAnswers = 0
        runnerRewardMessage = ""
        runnerUsedWordIndices = mutableSetOf()
        runnerPool = (runnerFallbackPool + words).distinctBy { it.english.lowercase() }
        activeRunnerIndex = Random.nextInt(runnerPool.size)
        runnerRoundResolved = false
        runnerLastAnswerCorrect = null
        activeWordIndex = 0
        hearts = 3
        feedback = ""
        if (lastGameScore?.gameName == "Vocabulary Run") lastGameScore = null
        prepareRunnerRound()
    }

    val isMeteorGameOver: Boolean
        get() = hearts <= 0 || meteorVocabularyExhausted

    fun ensureMeteorGameStarted() {
        if (meteorGameStarted) return
        hearts = 3
        meteorGameStarted = true
        startMeteorStageTimer()
    }

    private fun startMeteorStageTimer() {
        meteorRoundId += 1
        val roundId = meteorRoundId
        meteorSecondsRemaining = METEOR_STAGE_SECONDS + meteorNextWaveBonusSeconds
        meteorNextWaveBonusSeconds = 0
        meteorRoundResolved = false
        meteorRoundWon = false
        meteorInput = ""
        meteorRevealedLetters = mutableSetOf()
        meteorHintedLetters = mutableSetOf()
        meteorHintCharges = maxOf(meteorHintCharges, 1)
        meteorCracks = 0
        meteorLastWavePoints = 0
        meteorLastWaveCoins = 0
        meteorUsedWords.add(meteorCurrentWord.english.lowercase())
        feedback = ""
        notifyVocabularyChanged()
        scheduleMeteorTimerTick(roundId)
    }

    private fun scheduleMeteorTimerTick(roundId: Int) {
        Handler(Looper.getMainLooper()).postDelayed({
            if (roundId != meteorRoundId || meteorRoundResolved) return@postDelayed
            meteorSecondsRemaining -= 1
            if (meteorSecondsRemaining <= 0) {
                resolveMeteorTimeout()
            } else {
                scheduleMeteorTimerTick(roundId)
            }
        }, 1_000)
    }

    internal fun resolveMeteorTimeout() {
        if (meteorRoundResolved) return
        meteorSecondsRemaining = 0
        meteorRoundId += 1
        meteorRoundResolved = true
        meteorRoundWon = false
        if (meteorShieldCharges > 0) {
            meteorShieldCharges -= 1
            meteorShieldRescueVersion = METEOR_SHOT_ANIMATION_IDS.incrementAndGet()
            feedback = "Time's up, but your shield stopped the meteor! Continue to the next wave."
        } else {
            hearts = 0
            feedback = "Time's up! The meteor hit Earth. GAME OVER!"
            completeGame("Meteor Spelling")
        }
        notifyVocabularyChanged()
    }

    fun useMeteorHint(): Boolean {
        if (!meteorGameStarted || meteorRoundResolved || isMeteorGameOver || meteorHintCharges <= 0) {
            return false
        }
        val nextLetter = meteorTarget.firstOrNull { it !in meteorRevealedLetters } ?: return false
        meteorHintCharges -= 1
        meteorHintedLetters.add(nextLetter)
        feedback = "Hint activated! The next letter is glowing on the keyboard."
        notifyVocabularyChanged()
        return true
    }

    fun submitMeteorLetter(letter: Char): Boolean {
        if (!meteorGameStarted || meteorRoundResolved || isMeteorGameOver) return false
        meteorShots += 1
        val selected = letter.lowercaseChar()
        val expected = meteorTarget.firstOrNull { it !in meteorRevealedLetters }
        if (selected != expected) {
            if (meteorShieldCharges > 0) {
                meteorShieldCharges -= 1
                feedback = "Energy shield blocked the hit! Try another letter."
            } else {
                hearts = (hearts - 1).coerceAtLeast(0)
                feedback = "Miss! Aim for ${expected?.uppercaseChar() ?: ' '}. Your ship took a hit."
            }
            if (isMeteorGameOver) {
                meteorRoundId += 1
                meteorRoundResolved = true
                meteorRoundWon = false
                completeGame("Meteor Spelling")
            }
            notifyVocabularyChanged()
            return false
        }

        meteorRevealedLetters.add(selected)
        meteorShotAnimationVersion = METEOR_SHOT_ANIMATION_IDS.incrementAndGet()
        meteorHintedLetters.remove(selected)
        meteorInput += selected
        meteorCracks = meteorRevealedLetters.size
        feedback = "Direct hit! The meteor is cracking!"
        if (meteorRevealedLetters.size == meteorTarget.toSet().size) {
            meteorRoundId += 1
            meteorRoundResolved = true
            meteorRoundWon = true
            val points = 20 * meteorDifficulty
            var waveCoins = 10 + meteorDifficulty
            score += points
            meteorRunScore += points
            user = user.copy(coins = user.coins + waveCoins)
            feedback = "Meteor destroyed! +$points points · +${10 + meteorDifficulty} coins 💥"
            meteorRewardMessage = when (Random.nextInt(3)) {
                0 -> {
                    meteorShieldCharges += 1
                    "🛡 Energy shield earned! It blocks one wrong guess or timeout."
                }
                1 -> {
                    meteorHintCharges += 1
                    "💡 Bonus hint earned! Reveal the next answer letter on the keyboard."
                }
                else -> {
                    when (Random.nextInt(3)) {
                        0 -> {
                            meteorNextWaveBonusSeconds += 5
                            "⏱ Star boost! +5 seconds on the next wave."
                        }
                        1 -> {
                            val previousHearts = hearts
                            hearts = (hearts + 1).coerceAtMost(3)
                            if (hearts > previousHearts) "💚 Repair kit! +1 heart."
                            else {
                                user = user.copy(coins = user.coins + 15)
                                waveCoins += 15
                                "💚 Repair kit converted to +15 coins (hearts are full)."
                            }
                        }
                        else -> {
                            user = user.copy(coins = user.coins + 25)
                            waveCoins += 25
                            "✨ Star cache! Bonus +25 coins."
                        }
                    }
                }
            }
            feedback += " · $meteorRewardMessage"
            if (meteorStage % METEOR_STAGE_MILESTONE_INTERVAL == 0) {
                user = user.copy(coins = user.coins + METEOR_STAGE_BONUS_COINS)
                waveCoins += METEOR_STAGE_BONUS_COINS
                feedback += " · Wave milestone bonus +$METEOR_STAGE_BONUS_COINS coins!"
            }
            meteorLastWavePoints = points
            meteorLastWaveCoins = waveCoins
        }
        notifyVocabularyChanged()
        return meteorRoundWon
    }

    fun continueMeteorStage() {
        if (!meteorRoundResolved || isMeteorGameOver) return
        meteorShieldRescueVersion = 0
        if (!selectNextMeteorWord()) {
            notifyVocabularyChanged()
            return
        }
        startMeteorStageTimer()
    }

    internal fun selectNextMeteorWord(): Boolean {
        val unusedWords = meteorPool.filter { it.english.lowercase() !in meteorUsedWords }
        if (unusedWords.isEmpty()) {
            meteorVocabularyExhausted = true
            meteorRoundResolved = true
            meteorRoundWon = false
            feedback = "Amazing run! You used every unique word available. Start a new run to play again."
            completeGame("Meteor Spelling")
            return false
        }
        var nextStage = meteorStage + 1
        var maxLength: Int
        var candidates: List<Word>
        do {
            maxLength = (METEOR_START_WORD_LENGTH +
                (nextStage - 1) / METEOR_WORD_LENGTH_STAGE_INTERVAL)
                .coerceAtMost(METEOR_MAX_WORD_LENGTH)
            candidates = unusedWords.filter { it.english.length <= maxLength }
            if (candidates.isEmpty()) nextStage += 1
        } while (candidates.isEmpty())
        val preferred = candidates.filter { it.english.length == maxLength }
        meteorStage = nextStage
        meteorCurrentWord = (preferred.ifEmpty { candidates }).random()
        meteorUsedWords.add(meteorCurrentWord.english.lowercase())
        return true
    }

    fun resetMeteorGame() {
        meteorRoundId += 1
        meteorStage = 1
        meteorSecondsRemaining = METEOR_STAGE_SECONDS
        meteorRoundResolved = false
        meteorRoundWon = false
        meteorCracks = 0
        meteorShots = 0
        meteorShotAnimationVersion = 0
        meteorShieldRescueVersion = 0
        meteorRunScore = 0
        meteorLastWavePoints = 0
        meteorLastWaveCoins = 0
        meteorRewardMessage = ""
        meteorShieldCharges = 0
        meteorHintCharges = 0
        meteorNextWaveBonusSeconds = 0
        meteorHintedLetters = mutableSetOf()
        meteorVocabularyExhausted = false
        meteorInput = ""
        meteorRevealedLetters = mutableSetOf()
        selectMeteorReplayWord()
        hearts = 3
        feedback = ""
        lastGameScore = null
        meteorGameStarted = true
        startMeteorStageTimer()
    }

    internal fun selectMeteorReplayWord() {
        val unusedWords = meteorPool.filter { it.english.lowercase() !in meteorUsedWords }
        val replayWords = unusedWords.ifEmpty {
            meteorUsedWords.clear()
            meteorPool
        }
        meteorCurrentWord = replayWords.random()
    }

    fun clearFeedback() {
        feedback = ""
    }

    fun completeGame(name: String) {
        lastGameScore?.let {
            if (it.gameName == name && it.completed) return
        }
        lastGameScore = GameScore(name, score, true)
        user = user.copy(experience = user.experience + 20)
        if (name == "Vocabulary Run" && ApiClient.hasToken()) {
            lastSubmittedRunnerDistance = runnerDistance
            submitMinigameScore("runner", score, runnerDistance)
        }
    }

    fun hatchEgg(): Pet? {
        val lockedPet = pets.firstOrNull { !it.unlocked } ?: return null
        pets = pets.map { if (it.id == lockedPet.id) it.copy(unlocked = true) else it }
        user = user.copy(coins = (user.coins + 5))
        feedback = "${lockedPet.name} hatched!"
        return lockedPet
    }

    fun awardBattleCoins() {
        user = user.copy(coins = user.coins + 10)
        score += 10
    }

    fun syncCloudData() {
        if (!ApiClient.hasToken()) return
        UserProgressRepository.fetchMe { result ->
            Handler(Looper.getMainLooper()).post {
                result.onSuccess { remoteUser ->
                    user = remoteUser
                    notifyVocabularyChanged()
                }.onFailure { error ->
                    Log.w(TAG, "Failed to fetch /api/v1/users/me", error)
                }
            }
        }
        UserProgressRepository.fetchProgress { result ->
            Handler(Looper.getMainLooper()).post {
                result.onSuccess { snapshot ->
                    snapshot.user?.let { user = it }
                    snapshot.zones["listening"]?.let { z ->
                        completedListeningLevels = z.completedLevels
                        unlockedListeningLevel = z.unlockedLevel.coerceIn(1, LISTENING_LEVEL_COUNT)
                        selectedListeningLevel = unlockedListeningLevel
                        listeningPreferences?.edit()
                            ?.putString(KEY_LISTENING_COMPLETED, completedListeningLevels.sorted().joinToString(","))
                            ?.apply()
                    }
                    snapshot.zones["speaking"]?.let { z ->
                        completedSpeakingLevels = z.completedLevels
                        unlockedSpeakingLevel = z.unlockedLevel.coerceIn(1, SPEAKING_LEVEL_COUNT)
                        selectedSpeakingLevel = unlockedSpeakingLevel
                        speakingPreferences?.edit()
                            ?.putString(KEY_SPEAKING_COMPLETED, completedSpeakingLevels.sorted().joinToString(","))
                            ?.apply()
                    }
                    snapshot.zones["reading"]?.let { z ->
                        completedReadingLevels = z.completedLevels
                        unlockedReadingLevel = z.unlockedLevel.coerceIn(1, READING_LEVEL_COUNT)
                        selectedReadingLevel = unlockedReadingLevel
                        readingPreferences?.edit()
                            ?.putString(KEY_READING_COMPLETED, completedReadingLevels.sorted().joinToString(","))
                            ?.apply()
                    }
                    snapshot.zones["writing"]?.let { z ->
                        completedWritingLevels = z.completedLevels
                        unlockedWritingLevel = z.unlockedLevel.coerceIn(1, WRITING_LEVEL_COUNT)
                        selectedWritingLevel = unlockedWritingLevel
                        writingPreferences?.edit()
                            ?.putString(KEY_WRITING_COMPLETED, completedWritingLevels.sorted().joinToString(","))
                            ?.apply()
                    }
                    snapshot.zones["match"]?.let { z ->
                        completedMatchLevels = z.completedLevels
                        unlockedMatchLevel = z.unlockedLevel.coerceIn(1, MATCH_LEVEL_COUNT)
                        matchGameLevel = unlockedMatchLevel
                        persistMatchProgress()
                    }
                    notifyVocabularyChanged()
                }.onFailure { error ->
                    Log.w(TAG, "Failed to fetch /api/v1/progress", error)
                }
            }
        }
        loadMinigameRecords()
        loadPetState()
        loadLeaderboard()
    }

    fun resetCloudSession() {
        hasLoadedPetState = false
        hasLoadedMinigameRecords = false
        hasLoadedLeaderboard = false
        latestBattleResult = null
        lastCompletedProgressResult = null
        battleError = null
        coopRoom = null
        coopError = null
        coopActionMessage = null
        leaderboardError = null
        petErrorMessage = null
        activeIncubators = emptyList()
        minigameRecords = emptyMap()
        leaderboardPlayers = emptyList()
        lastSubmittedRunnerDistance = 0
        lastSubmittedRunnerScore = 0
        lastSubmittedMeteorScore = 0
        user = User("Smart Explorer")
    }

    private fun submitProgressComplete(
        zone: String,
        level: Int,
        correctCount: Int,
        totalQuestions: Int
    ) {
        if (!ApiClient.hasToken()) return
        UserProgressRepository.completeProgress(zone, level, correctCount, totalQuestions) { result ->
            Handler(Looper.getMainLooper()).post {
                result.onSuccess { res ->
                    lastCompletedProgressResult = res
                    res.user?.let { user = it }
                    when (res.zone) {
                        "listening" -> if (res.passed) {
                            completedListeningLevels = completedListeningLevels + res.level
                            unlockedListeningLevel = res.unlockedLevel.coerceIn(1, LISTENING_LEVEL_COUNT)
                            listeningPreferences?.edit()
                                ?.putString(KEY_LISTENING_COMPLETED, completedListeningLevels.sorted().joinToString(","))
                                ?.apply()
                        }
                        "speaking" -> if (res.passed) {
                            completedSpeakingLevels = completedSpeakingLevels + res.level
                            unlockedSpeakingLevel = res.unlockedLevel.coerceIn(1, SPEAKING_LEVEL_COUNT)
                            speakingPreferences?.edit()
                                ?.putString(KEY_SPEAKING_COMPLETED, completedSpeakingLevels.sorted().joinToString(","))
                                ?.apply()
                        }
                        "reading" -> if (res.passed) {
                            completedReadingLevels = completedReadingLevels + res.level
                            unlockedReadingLevel = res.unlockedLevel.coerceIn(1, READING_LEVEL_COUNT)
                            readingPreferences?.edit()
                                ?.putString(KEY_READING_COMPLETED, completedReadingLevels.sorted().joinToString(","))
                                ?.apply()
                        }
                        "writing" -> if (res.passed) {
                            completedWritingLevels = completedWritingLevels + res.level
                            unlockedWritingLevel = res.unlockedLevel.coerceIn(1, WRITING_LEVEL_COUNT)
                            selectedWritingLevel = unlockedWritingLevel
                            writingPreferences?.edit()
                                ?.putString(KEY_WRITING_COMPLETED, completedWritingLevels.sorted().joinToString(","))
                                ?.apply()
                        }
                        "match" -> if (res.passed) {
                            completedMatchLevels = completedMatchLevels + res.level
                            unlockedMatchLevel = res.unlockedLevel.coerceIn(1, MATCH_LEVEL_COUNT)
                            persistMatchProgress()
                        }
                    }
                    notifyVocabularyChanged()
                }.onFailure { error ->
                    Log.w(TAG, "Failed to sync progress for $zone level $level", error)
                }
            }
        }
    }

    fun ensureMinigameRecordsLoaded() {
        if (!ApiClient.hasToken() || hasLoadedMinigameRecords || isMinigameRecordsLoading) return
        loadMinigameRecords()
    }

    fun loadMinigameRecords() {
        if (!ApiClient.hasToken()) return
        isMinigameRecordsLoading = true
        MinigameRepository.fetchRecords { result ->
            Handler(Looper.getMainLooper()).post {
                isMinigameRecordsLoading = false
                result.onSuccess { records ->
                    hasLoadedMinigameRecords = true
                    minigameRecords = records
                    records["runner"]?.let {
                        runnerBestDistance = maxOf(runnerBestDistance, it.bestDistance)
                    }
                    notifyVocabularyChanged()
                }.onFailure { error ->
                    Log.w(TAG, "Failed to fetch minigame records", error)
                }
            }
        }
    }

    fun submitMinigameScore(
        gameType: String,
        points: Int,
        distance: Int = 0,
        metadata: JSONObject = JSONObject()
    ) {
        if (!ApiClient.hasToken()) return
        MinigameRepository.submitScore(gameType, points, distance, metadata) { result ->
            Handler(Looper.getMainLooper()).post {
                result.onSuccess {
                    loadMinigameRecords()
                }.onFailure { error ->
                    Log.w(TAG, "Failed to submit $gameType score", error)
                }
            }
        }
    }

    fun saveRunnerProgressOnExit(scoreOverride: Int? = null, distanceOverride: Int? = null) {
        if (!ApiClient.hasToken()) return
        val finalScore = scoreOverride ?: score
        val finalDistance = distanceOverride ?: runnerDistance
        if (scoreOverride != null) {
            if (finalScore == lastSubmittedRunnerScore && finalDistance == lastSubmittedRunnerDistance) return
            lastSubmittedRunnerScore = finalScore
            lastSubmittedRunnerDistance = finalDistance
            submitMinigameScore("runner", finalScore, finalDistance)
        } else if (finalDistance > 0 && finalDistance != lastSubmittedRunnerDistance) {
            lastSubmittedRunnerDistance = finalDistance
            submitMinigameScore("runner", finalScore, finalDistance)
        }
    }

    fun saveMeteorProgressOnExit() {
        if (!ApiClient.hasToken()) return
        if (score > 0 && score != lastSubmittedMeteorScore) {
            lastSubmittedMeteorScore = score
            submitMinigameScore("meteor", score, 0)
        }
    }

    fun ensurePetStateLoaded() {
        refreshPetStateOnOpen()
    }

    fun refreshPetStateOnOpen(force: Boolean = false) {
        if (!ApiClient.hasToken() || isPetLoading) return
        val now = System.currentTimeMillis()
        if (!force && hasLoadedPetState && (now - lastPetSyncWallMs) < 1_500L) return
        lastPetSyncWallMs = now
        loadPetState()
    }

    fun loadPetState() {
        if (!ApiClient.hasToken()) return
        isPetLoading = true
        petErrorMessage = null
        lastPetSyncWallMs = System.currentTimeMillis()
        PetImageLoader.invalidate()
        PetRepository.fetchState { result ->
            Handler(Looper.getMainLooper()).post {
                isPetLoading = false
                result.onSuccess { state ->
                    hasLoadedPetState = true
                    user = user.copy(coins = state.coins)
                    if (state.shopEggs.isNotEmpty()) shopEggs = state.shopEggs
                    activeIncubators = state.activeIncubators
                    pets = state.catalog
                }.onFailure { error ->
                    petErrorMessage = error.message
                    Log.w(TAG, "Failed to fetch /api/v1/pets/state", error)
                }
                notifyVocabularyChanged()
            }
        }
    }

    fun buyEggIntoIncubator(eggType: String, onFinished: (Result<BuyEggResult>) -> Unit) {
        if (!ApiClient.hasToken()) {
            onFinished(Result.failure(IllegalStateException("Vui lòng đăng nhập để mua trứng.")))
            return
        }
        if (petActionInProgress) return
        petActionInProgress = true
        PetRepository.buyEggIntoIncubator(eggType) { result ->
            Handler(Looper.getMainLooper()).post {
                petActionInProgress = false
                result.onSuccess { bought ->
                    user = user.copy(coins = bought.coins)
                    activeIncubators = bought.activeIncubators
                    notifyVocabularyChanged()
                }
                onFinished(result)
            }
        }
    }

    fun hatchIncubator(
        incubatorId: String,
        instant: Boolean = false,
        onFinished: (Result<HatchPetResult>) -> Unit
    ) {
        if (!ApiClient.hasToken()) {
            onFinished(Result.failure(IllegalStateException("Vui lòng đăng nhập để nở trứng.")))
            return
        }
        if (petActionInProgress) return
        petActionInProgress = true
        PetRepository.hatchIncubator(incubatorId, instant) { result ->
            Handler(Looper.getMainLooper()).post {
                petActionInProgress = false
                result.onSuccess { hatched ->
                    activeIncubators = hatched.activeIncubators
                    pets = pets.map { existing ->
                        if (existing.id == hatched.pet.id || existing.name == hatched.pet.name) {
                            hatched.pet
                        } else {
                            existing
                        }
                    }
                    loadPetState()
                }
                onFinished(result)
            }
        }
    }

    fun ensureLeaderboardLoaded() {
        if (hasLoadedLeaderboard || isLeaderboardLoading) return
        loadLeaderboard()
    }

    fun loadLeaderboard() {
        isLeaderboardLoading = true
        leaderboardError = null
        ArenaRepository.fetchLeaderboard(20) { result ->
            Handler(Looper.getMainLooper()).post {
                isLeaderboardLoading = false
                result.onSuccess { snapshot ->
                    hasLoadedLeaderboard = true
                    leaderboardPlayers = snapshot.players
                    user = user.copy(
                        rank = snapshot.myRank ?: user.rank,
                        trophyPoints = snapshot.myTrophyPoints ?: user.trophyPoints
                    )
                }.onFailure { error ->
                    leaderboardError = error.message
                    Log.w(TAG, "Failed to fetch leaderboard", error)
                }
                notifyVocabularyChanged()
            }
        }
    }

    fun triggerQuickMatch() {
        if (!ApiClient.hasToken()) {
            battleError = "Vui lòng đăng nhập để tham gia 1v1 Battle."
            notifyVocabularyChanged()
            return
        }
        if (isBattleLoading) return
        isBattleLoading = true
        battleError = null
        latestBattleResult = null
        notifyVocabularyChanged()
        ArenaRepository.quickMatch { result ->
            Handler(Looper.getMainLooper()).post {
                isBattleLoading = false
                result.onSuccess { match ->
                    latestBattleResult = match
                    match.user?.let { user = it }
                    loadLeaderboard()
                }.onFailure { error ->
                    battleError = error.message ?: "Không thể ghép trận lúc này."
                }
                notifyVocabularyChanged()
            }
        }
    }

    fun createCoopRoom() {
        if (!ApiClient.hasToken()) {
            coopError = "Vui lòng đăng nhập để tạo phòng Giải cứu."
            notifyVocabularyChanged()
            return
        }
        if (isCoopLoading) return
        isCoopLoading = true
        coopError = null
        coopActionMessage = null
        notifyVocabularyChanged()
        CoopRepository.createRoom { result ->
            Handler(Looper.getMainLooper()).post {
                isCoopLoading = false
                result.onSuccess { room ->
                    coopRoom = room
                    coopActionMessage = "Đã tạo phòng ${room.roomCode}! Hãy gửi mã cho bạn cùng chơi."
                }.onFailure { error ->
                    coopError = error.message ?: "Không thể tạo phòng lúc này."
                }
                notifyVocabularyChanged()
            }
        }
    }

    fun joinCoopRoom(roomCode: String) {
        if (!ApiClient.hasToken()) {
            coopError = "Vui lòng đăng nhập để tham gia phòng."
            notifyVocabularyChanged()
            return
        }
        val cleaned = roomCode.trim()
        if (cleaned.length < 4) {
            coopError = "Vui lòng nhập mã phòng 4 chữ số."
            notifyVocabularyChanged()
            return
        }
        if (isCoopLoading) return
        isCoopLoading = true
        coopError = null
        coopActionMessage = null
        notifyVocabularyChanged()
        CoopRepository.joinRoom(cleaned) { result ->
            Handler(Looper.getMainLooper()).post {
                isCoopLoading = false
                result.onSuccess { room ->
                    coopRoom = room
                    coopActionMessage = "Đã vào phòng ${room.roomCode}! Cùng chiến đấu nào!"
                }.onFailure { error ->
                    coopError = error.message ?: "Không thể tham gia phòng."
                }
                notifyVocabularyChanged()
            }
        }
    }

    fun refreshCoopRoom() {
        val code = coopRoom?.roomCode ?: return
        if (!ApiClient.hasToken()) return
        CoopRepository.getRoom(code) { result ->
            Handler(Looper.getMainLooper()).post {
                result.onSuccess { room ->
                    if (room != coopRoom) {
                        coopRoom = room
                        notifyVocabularyChanged()
                    }
                }
            }
        }
    }

    fun attackCoopBoss(isAssistAnswer: Boolean) {
        val code = coopRoom?.roomCode ?: return
        if (!ApiClient.hasToken()) return
        CoopRepository.attackBoss(code, isAssistAnswer) { result ->
            Handler(Looper.getMainLooper()).post {
                result.onSuccess { attack ->
                    coopRoom = attack.room
                    coopError = null
                    coopActionMessage = if (isAssistAnswer) {
                        "⚡ Giải cứu thành công! Gây ${attack.damage} sát thương (+${attack.scoreAdded} điểm)!"
                    } else {
                        "⚔️ Chính xác! Gây ${attack.damage} sát thương (+${attack.scoreAdded} điểm)!"
                    }
                }.onFailure { error ->
                    coopError = error.message
                }
                notifyVocabularyChanged()
            }
        }
    }

    fun requestCoopAssist(wordEn: String) {
        val code = coopRoom?.roomCode ?: return
        if (!ApiClient.hasToken()) return
        CoopRepository.requestAssist(code, wordEn) { result ->
            Handler(Looper.getMainLooper()).post {
                result.onSuccess { room ->
                    coopRoom = room
                    coopError = null
                    coopActionMessage = "🆘 Đã gửi câu hỏi \"$wordEn\" nhờ đồng đội giải cứu!"
                }.onFailure { error ->
                    coopError = error.message
                }
                notifyVocabularyChanged()
            }
        }
    }

    fun claimCoopReward(onFinished: () -> Unit = {}) {
        val code = coopRoom?.roomCode ?: return
        if (!ApiClient.hasToken() || isCoopLoading) return
        isCoopLoading = true
        coopError = null
        CoopRepository.claimReward(code) { result ->
            Handler(Looper.getMainLooper()).post {
                isCoopLoading = false
                result.onSuccess { claim ->
                    claim.user?.let { user = it }
                    coopRoom = null
                    coopActionMessage = "🎁 Đã nhận +${claim.coinsEarned} Xu và +${claim.xpEarned} XP!"
                    onFinished()
                }.onFailure { error ->
                    coopError = error.message ?: "Không thể nhận thưởng."
                }
                notifyVocabularyChanged()
            }
        }
    }

    fun leaveCoopRoom() {
        coopRoom = null
        coopError = null
        coopActionMessage = null
        notifyVocabularyChanged()
    }

    companion object {
        private val METEOR_SHOT_ANIMATION_IDS = AtomicInteger()
        private const val TAG = "MainViewModel"
        const val READING_LEVEL_COUNT = 50
        const val READING_QUESTIONS_PER_LEVEL = 10
        const val READING_REQUIRED_CORRECT = 8
        private const val READING_MIN_DISTRACTORS = 3
        private const val READING_MAX_DISTRACTORS = 7
        private const val READING_PREFERENCES = "kids_english_reading_progress"
        private const val KEY_READING_COMPLETED = "completed_levels"
        const val WRITING_LEVEL_COUNT = 50
        const val WRITING_QUESTIONS_PER_LEVEL = 10
        const val WRITING_REQUIRED_CORRECT = 8
        private const val WRITING_PREFERENCES = "kids_english_writing_progress"
        private const val KEY_WRITING_COMPLETED = "completed_levels"
        const val SPEAKING_LEVEL_COUNT = 50
        const val SPEAKING_QUESTIONS_PER_LEVEL = 10
        const val SPEAKING_REQUIRED_CORRECT = 8
        private const val SPEAKING_PREFERENCES = "kids_english_speaking_progress"
        private const val KEY_SPEAKING_COMPLETED = "completed_levels"
        const val LISTENING_LEVEL_COUNT = 50
        const val LISTENING_QUESTIONS_PER_LEVEL = 10
        const val LISTENING_REQUIRED_CORRECT = 8
        private const val LISTENING_MAX_DISTRACTORS = 7
        private const val LISTENING_PREFERENCES = "kids_english_listening_progress"
        private const val KEY_LISTENING_COMPLETED = "completed_levels"
        const val MATCH_LEVEL_COUNT = 50
        const val MATCH_PAIR_COUNT = 8
        const val MATCH_WRONG_FLASH_MILLIS = 650L
        private const val MATCH_PREFERENCES = "kids_english_match_progress"
        private const val KEY_MATCH_LEVEL = "match_game_level"
        private const val KEY_COMPLETED_MATCH_LEVELS = "completed_match_levels"
        private const val RUNNER_ANSWER_SECONDS = 10
        private const val RUNNER_MIN_ANSWER_SECONDS = 4
        private const val RUNNER_EXTRA_TIME_REWARD_SECONDS = 3
        private const val RUNNER_MULTIPLIER_ANSWER_COUNT = 3
        private const val RUNNER_MILESTONE_DISTANCE = 100
        private const val RUNNER_MILESTONE_BASE_REWARD = 5
        private const val RUNNER_DISTANCE_PER_ROUND = 25
        private const val RUNNER_DIFFICULTY_DISTANCE = 100
        private const val RUNNER_SIMILAR_WORDS_DIFFICULTY = 3
        private const val RUNNER_LOOKALIKE_WORDS_DIFFICULTY = 7
        private const val RUNNER_BIOME_DISTANCE = 75
        private const val RUNNER_STREAK_REWARD_INTERVAL = 3
        private const val METEOR_STAGE_SECONDS = 15
        private const val METEOR_START_WORD_LENGTH = 3
        private const val METEOR_MAX_WORD_LENGTH = 12
        private const val METEOR_WORD_LENGTH_STAGE_INTERVAL = 3
        private const val METEOR_CRACK_LEVELS = 3
        private const val METEOR_STAGE_MILESTONE_INTERVAL = 5
        private const val METEOR_STAGE_BONUS_COINS = 15
        private val RUNNER_BIOMES = listOf(
            Triple("Forest Trail", "🌲", 0xFFB8DCB0.toInt()),
            Triple("Sunny Beach", "🏖️", 0xFFFFE6A6.toInt()),
            Triple("Starry Space", "🌌", 0xFFBEB5F2.toInt()),
            Triple("Candy Canyon", "🍭", 0xFFF9B5D0.toInt())
        )
    }
}
