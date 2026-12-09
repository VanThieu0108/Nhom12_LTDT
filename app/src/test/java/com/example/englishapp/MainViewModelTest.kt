package com.example.englishapp

import com.example.englishapp.viewmodel.MainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MainViewModelTest {
    @Test
    fun readingAnswerRewardsCoinsAndKeepsLives() {
        val viewModel = MainViewModel()

        assertTrue(viewModel.selectAnswer("Quả táo"))

        assertEquals(10, viewModel.score)
        assertEquals(155, viewModel.user.coins)
        assertEquals(3, viewModel.hearts)
    }

    @Test
    fun incorrectReadingAnswerConsumesOneHeart() {
        val viewModel = MainViewModel()

        assertFalse(viewModel.selectAnswer("Con mèo"))

        assertEquals(2, viewModel.hearts)
        assertEquals(0, viewModel.score)
    }

    @Test
    fun listeningAnswerUsesTheEnglishWordAndAwardsPoints() {
        val viewModel = MainViewModel()

        assertTrue(viewModel.selectListeningAnswer("Apple"))

        assertEquals(10, viewModel.score)
        assertEquals(155, viewModel.user.coins)
        assertEquals(3, viewModel.hearts)
    }

    @Test
    fun correctWordPairDisappearsFromMatchSet() {
        val viewModel = MainViewModel()

        assertFalse(viewModel.chooseMatch("Apple"))
        assertTrue(viewModel.chooseMatch("Quả táo"))

        assertTrue(viewModel.matchedWords.contains("Apple"))
        assertEquals(10, viewModel.score)
    }

    @Test
    fun spellingAcceptsScrambledLettersInCorrectOrder() {
        val viewModel = MainViewModel()
        "APPLE".forEach(viewModel::selectLetter)

        assertTrue(viewModel.checkSpelling())
        assertTrue(viewModel.spellingCorrect)
        assertEquals(15, viewModel.score)
    }

    @Test
    fun meteorIsDestroyedAfterCorrectSpelling() {
        val viewModel = MainViewModel()
        MainViewModel::class.java.getDeclaredField("meteorGameStarted").apply {
            isAccessible = true
            setBoolean(viewModel, true)
        }
        var destroyed = false
        viewModel.meteorTarget.toSet().forEach { letter ->
            destroyed = viewModel.submitMeteorLetter(letter)
        }

        assertTrue(destroyed)
        assertTrue(viewModel.meteorRoundWon)
        assertEquals(3, viewModel.meteorCrackLevel)
        assertEquals(20, viewModel.score)
        assertEquals(3, viewModel.hearts)
    }

    @Test
    fun meteorRevealsAllMatchingLettersWithOneShot() {
        val viewModel = MainViewModel()
        MainViewModel::class.java.getDeclaredField("meteorGameStarted").apply {
            isAccessible = true
            setBoolean(viewModel, true)
        }

        assertFalse(viewModel.submitMeteorLetter('a'))
        assertFalse(viewModel.submitMeteorLetter('p'))

        assertTrue('p' in viewModel.meteorRevealedCharacters)
        assertEquals(2, viewModel.meteorTarget.count {
            it == 'p' && it in viewModel.meteorRevealedCharacters
        })
        assertEquals(3, viewModel.hearts)
    }

    @Test
    fun meteorStageUsesFifteenSecondTimerAndIncreasingDifficulty() {
        val viewModel = MainViewModel()

        assertEquals(15, viewModel.meteorSecondsRemaining)
        MainViewModel::class.java.getDeclaredField("meteorStage").apply {
            isAccessible = true
            setInt(viewModel, 7)
        }
        assertEquals(3, viewModel.meteorDifficulty)
    }

    @Test
    fun meteorShieldBlocksOneWrongGuess() {
        val viewModel = MainViewModel()
        MainViewModel::class.java.getDeclaredField("meteorGameStarted").apply {
            isAccessible = true
            setBoolean(viewModel, true)
        }
        MainViewModel::class.java.getDeclaredField("meteorShieldCharges").apply {
            isAccessible = true
            setInt(viewModel, 1)
        }

        assertFalse(viewModel.submitMeteorLetter('z'))

        assertEquals(3, viewModel.hearts)
        assertEquals(0, viewModel.meteorShieldCharges)
        assertTrue(viewModel.feedback.contains("Energy shield"))
    }

    @Test
    fun meteorTimeoutEndsRunAndTriggersEarthImpactState() {
        val viewModel = MainViewModel()
        MainViewModel::class.java.getDeclaredField("meteorGameStarted").apply {
            isAccessible = true
            setBoolean(viewModel, true)
        }

        viewModel.resolveMeteorTimeout()

        assertTrue(viewModel.isMeteorGameOver)
        assertTrue(viewModel.meteorRoundResolved)
        assertEquals(0, viewModel.hearts)
        assertEquals(0, viewModel.meteorSecondsRemaining)
        assertTrue(viewModel.feedback.contains("hit Earth"))
        assertEquals("Meteor Spelling", viewModel.lastGameScore?.gameName)
    }

    @Test
    fun meteorHintHighlightsNextLetterAndConsumesOneCharge() {
        val viewModel = MainViewModel()
        MainViewModel::class.java.getDeclaredField("meteorGameStarted").apply {
            isAccessible = true
            setBoolean(viewModel, true)
        }
        MainViewModel::class.java.getDeclaredField("meteorHintCharges").apply {
            isAccessible = true
            setInt(viewModel, 1)
        }
        val expected = viewModel.meteorTarget.first()

        assertTrue(viewModel.useMeteorHint())

        assertEquals(0, viewModel.meteorHintCharges)
        assertTrue(expected in viewModel.meteorHintedCharacters)
    }

    @Test
    fun meteorBulletsFireOnNewWaveAndCorrectLetterOnly() {
        val viewModel = MainViewModel()
        MainViewModel::class.java.getDeclaredField("meteorGameStarted").apply {
            isAccessible = true
            setBoolean(viewModel, true)
        }
        val initialAnimation = viewModel.meteorShotAnimationVersion

        assertFalse(viewModel.submitMeteorLetter('z'))
        assertEquals(initialAnimation, viewModel.meteorShotAnimationVersion)

        val correctLetter = viewModel.meteorTarget.first()
        viewModel.submitMeteorLetter(correctLetter)

        assertTrue(viewModel.meteorShotAnimationVersion > initialAnimation)
    }

    @Test
    fun meteorShieldPreventsTimeoutGameOver() {
        val viewModel = MainViewModel()
        MainViewModel::class.java.getDeclaredField("meteorShieldCharges").apply {
            isAccessible = true
            setInt(viewModel, 1)
        }

        viewModel.resolveMeteorTimeout()

        assertEquals(3, viewModel.hearts)
        assertEquals(0, viewModel.meteorShieldCharges)
        assertFalse(viewModel.isMeteorGameOver)
        assertTrue(viewModel.meteorRoundResolved)
        assertTrue(viewModel.meteorShieldRescueVersion > 0)
        assertTrue(viewModel.feedback.contains("shield stopped"))
    }

    @Test
    fun meteorReplaySelectsAnUnusedRandomWord() {
        val viewModel = MainViewModel()
        val previousWord = viewModel.meteorTarget
        MainViewModel::class.java.getDeclaredField("meteorUsedWords").apply {
            isAccessible = true
            set(viewModel, mutableSetOf(previousWord))
        }

        viewModel.selectMeteorReplayWord()

        assertNotEquals(previousWord, viewModel.meteorTarget)
    }

    @Test
    fun meteorEndlessStagesDoNotRepeatUsedWords() {
        val viewModel = MainViewModel()
        MainViewModel::class.java.getDeclaredField("meteorGameStarted").apply {
            isAccessible = true
            setBoolean(viewModel, true)
        }
        MainViewModel::class.java.getDeclaredField("meteorUsedWords").apply {
            isAccessible = true
            set(viewModel, mutableSetOf(viewModel.meteorTarget))
        }
        viewModel.meteorTarget.toSet().forEach(viewModel::submitMeteorLetter)
        val completedWord = viewModel.meteorTarget

        assertTrue(viewModel.selectNextMeteorWord())

        assertEquals(2, viewModel.meteorStage)
        assertNotEquals(completedWord, viewModel.meteorTarget)
        assertEquals(15, viewModel.meteorSecondsRemaining)
    }

    @Test
    fun meteorRunEndsClearlyWhenAllUniqueWordsAreUsed() {
        val viewModel = MainViewModel()
        MainViewModel::class.java.getDeclaredField("meteorGameStarted").apply {
            isAccessible = true
            setBoolean(viewModel, true)
        }
        MainViewModel::class.java.getDeclaredField("meteorPool").apply {
            isAccessible = true
            set(viewModel, listOf(viewModel.meteorCurrentWord))
        }
        MainViewModel::class.java.getDeclaredField("meteorUsedWords").apply {
            isAccessible = true
            set(viewModel, mutableSetOf(viewModel.meteorTarget))
        }
        viewModel.meteorTarget.toSet().forEach(viewModel::submitMeteorLetter)

        assertFalse(viewModel.selectNextMeteorWord())

        assertTrue(viewModel.meteorVocabularyExhausted)
        assertTrue(viewModel.isMeteorGameOver)
        assertTrue(viewModel.feedback.contains("every unique word"))
    }

    @Test
    fun runnerShowsThreeUniqueChoicesAndKeepsThemStableAfterSelection() {
        val viewModel = MainViewModel()
        val choices = viewModel.runnerOptions

        assertEquals(3, choices.size)
        assertEquals(3, choices.distinct().size)
        assertEquals(viewModel.runnerCurrentWord.english, choices[viewModel.runnerCorrectLane])

        viewModel.moveRunner(viewModel.runnerCorrectLane)

        assertTrue(viewModel.runnerLastAnswerCorrect == true)
        assertEquals(choices, viewModel.runnerOptions)
        assertTrue(viewModel.runnerRewardMessage.startsWith("⏱️ Bonus!") ||
            viewModel.runnerRewardMessage.startsWith("✨ Bonus!"))
    }

    @Test
    fun runnerHasNoFinishLineAtThreeHundredMetersAndDifficultyScalesWithDistance() {
        val viewModel = MainViewModel()
        val distance = MainViewModel::class.java.getDeclaredField("runnerDistance").apply {
            isAccessible = true
        }
        distance.setInt(viewModel, 325)

        assertFalse(viewModel.isRunnerGameOver)
        assertEquals(4, viewModel.runnerDifficulty)
        assertEquals(400, viewModel.runnerNextMilestone)
    }

    @Test
    fun hatchingUnlocksNextPet() {
        val viewModel = MainViewModel()

        val pet = viewModel.hatchEgg()

        assertEquals("cat", pet?.id)
        assertTrue(viewModel.pets.first { it.id == "cat" }.unlocked)
    }

    @Test
    fun listeningProgressStartsAtLevelOneAndRejectsLockedLevels() {
        val viewModel = MainViewModel()

        assertEquals(1, viewModel.unlockedListeningLevel)
        assertTrue(viewModel.isListeningLevelUnlocked(1))
        assertFalse(viewModel.isListeningLevelUnlocked(2))
        assertFalse(viewModel.selectListeningLevel(2))
        assertEquals(1, viewModel.selectedListeningLevel)
    }

    @Test
    fun listeningLevelOneStartsWithThreeDistractors() {
        val viewModel = MainViewModel()

        assertEquals(3, viewModel.listeningOptionDistractorCount)
    }

    @Test
    fun speakingProgressStartsAtLevelOneAndRejectsLockedLevels() {
        val viewModel = MainViewModel()

        assertEquals(1, viewModel.unlockedSpeakingLevel)
        assertTrue(viewModel.isSpeakingLevelUnlocked(1))
        assertFalse(viewModel.isSpeakingLevelUnlocked(2))
        assertFalse(viewModel.selectSpeakingLevel(2))
        assertEquals(1, viewModel.selectedSpeakingLevel)
    }

    @Test
    fun speakingPromptCannotBeMarkedCompleteBeforeLessonContentLoads() {
        val viewModel = MainViewModel()

        viewModel.markSpeakingSuccess()

        assertFalse(viewModel.isSpeakingQuestionAnswered)
        assertEquals(0, viewModel.speakingCorrectCount)
        assertEquals(0, viewModel.score)
    }

    @Test
    fun readingProgressStartsAtLevelOneAndRejectsLockedLevels() {
        val viewModel = MainViewModel()

        assertEquals(1, viewModel.unlockedReadingLevel)
        assertTrue(viewModel.isReadingLevelUnlocked(1))
        assertFalse(viewModel.isReadingLevelUnlocked(2))
        assertFalse(viewModel.selectReadingLevel(2))
        assertFalse(viewModel.startReadingLesson(2))
        assertEquals(1, viewModel.selectedReadingLevel)
    }

    @Test
    fun readingAnswersAreNotCountedOutsideAnActiveReadingLesson() {
        val viewModel = MainViewModel()

        assertFalse(viewModel.selectReadingAnswer("Quả táo"))

        assertEquals(0, viewModel.readingQuestionCount)
        assertEquals(0, viewModel.readingCorrectCount)
    }

    @Test
    fun writingProgressStartsAtLevelOneAndRejectsLockedLevels() {
        val viewModel = MainViewModel()

        assertEquals(1, viewModel.unlockedWritingLevel)
        assertTrue(viewModel.isWritingLevelUnlocked(1))
        assertFalse(viewModel.isWritingLevelUnlocked(2))
        assertFalse(viewModel.selectWritingLevel(2))
        assertFalse(viewModel.startWritingLesson(2))
        assertEquals(1, viewModel.selectedWritingLevel)
    }

    @Test
    fun writingLessonCannotBeAdvancedBeforeAWritingQuestionIsChecked() {
        val viewModel = MainViewModel()

        viewModel.continueWritingLesson()

        assertEquals(0, viewModel.writingQuestionCount)
        assertEquals(0, viewModel.writingCorrectCount)
        assertFalse(viewModel.isWritingLessonComplete)
    }
}
