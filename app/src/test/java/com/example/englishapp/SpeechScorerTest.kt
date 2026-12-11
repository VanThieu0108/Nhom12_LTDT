package com.example.englishapp

import com.example.englishapp.speech.SpeechScorer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechScorerTest {
    @Test
    fun identicalTextScoresOneHundred() {
        val result = SpeechScorer.score("Apple", "apple")
        assertEquals(100, result.percentage)
        assertTrue(result.unmatchedWords.isEmpty())
    }

    @Test
    fun punctuationAndCaseAreNormalized() {
        val result = SpeechScorer.score("  APPLE!!! ", "apple")
        assertEquals(100, result.percentage)
    }

    @Test
    fun closeWordPassesSeventyPercentThreshold() {
        val result = SpeechScorer.score("aple", "apple")
        assertTrue(result.percentage >= 70)
    }

    @Test
    fun unrelatedWordScoresBelowThreshold() {
        val result = SpeechScorer.score("banana", "apple")
        assertTrue(result.percentage < 70)
    }

    @Test
    fun phraseReportsUnmatchedWord() {
        val result = SpeechScorer.score("Could you say banana clearly", "Could you say apple clearly")
        assertTrue(result.unmatchedWords.contains("apple"))
    }

    @Test
    fun levenshteinDistanceIsCalculated() {
        assertEquals(1, SpeechScorer.levenshteinDistance("apple", "aple"))
        assertEquals(3, SpeechScorer.levenshteinDistance("kitten", "sitting"))
    }
}
