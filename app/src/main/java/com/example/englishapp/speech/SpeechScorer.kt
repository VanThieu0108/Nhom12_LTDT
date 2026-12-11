package com.example.englishapp.speech

import java.text.Normalizer

data class SpeechScore(
    val percentage: Int,
    val recognizedText: String,
    val normalizedTarget: String,
    val unmatchedWords: List<String>,
    val confidence: Float?
)

object SpeechScorer {
    fun score(
        recognizedText: String,
        targetText: String,
        confidence: Float? = null,
        threshold: Int = 70
    ): SpeechScore {
        val normalizedRecognized = normalize(recognizedText)
        val normalizedTarget = normalize(targetText)

        val recognizedWords = normalizedRecognized.split(' ').filter { it.isNotEmpty() }
        val targetWords = normalizedTarget.split(' ').filter { it.isNotEmpty() }

        val percentage = if (normalizedTarget.isEmpty()) {
            0
        } else if (targetWords.size <= 1) {
            similarityPercentage(normalizedTarget, normalizedRecognized)
        } else {
            val wordMatches = targetWords.map { targetWord ->
                recognizedWords.maxOfOrNull { recognizedWord ->
                    similarityPercentage(targetWord, recognizedWord)
                } ?: 0
            }
            wordMatches.average().roundToInt().coerceIn(0, 100)
        }

        val unmatchedWords = targetWords.filterIndexed { index, targetWord ->
            val best = recognizedWords.maxOfOrNull { recognizedWord ->
                similarityPercentage(targetWord, recognizedWord)
            } ?: 0
            best < threshold
        }

        return SpeechScore(
            percentage = percentage,
            recognizedText = recognizedText.trim(),
            normalizedTarget = normalizedTarget,
            unmatchedWords = unmatchedWords,
            confidence = confidence
        )
    }

    fun normalize(text: String): String {
        val decomposed = Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD)
        return decomposed
            .replace("\\p{M}+".toRegex(), "")
            .replace("[^a-z0-9]+".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }

    fun similarityPercentage(left: String, right: String): Int {
        val a = normalize(left)
        val b = normalize(right)
        if (a.isEmpty() && b.isEmpty()) return 100
        if (a.isEmpty() || b.isEmpty()) return 0
        val distance = levenshteinDistance(a, b)
        val maxLength = maxOf(a.length, b.length)
        return (((maxLength - distance).toDouble() / maxLength) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)
    }

    fun levenshteinDistance(left: String, right: String): Int {
        val a = normalize(left)
        val b = normalize(right)
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var previous = IntArray(b.length + 1) { it }
        var current = IntArray(b.length + 1)
        for (i in a.indices) {
            current[0] = i + 1
            for (j in b.indices) {
                val substitution = previous[j] + if (a[i] == b[j]) 0 else 1
                val insertion = current[j] + 1
                val deletion = previous[j + 1] + 1
                current[j + 1] = minOf(substitution, insertion, deletion)
            }
            val swap = previous
            previous = current
            current = swap
            current.fill(0)
        }
        return previous[b.length]
    }

    private fun Double.roundToInt(): Int = kotlin.math.round(this).toInt()
}
