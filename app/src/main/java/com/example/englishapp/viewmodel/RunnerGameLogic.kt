package com.example.englishapp.viewmodel

import com.example.englishapp.model.Word
import kotlin.random.Random

data class RunnerQuestion(
    val targetWord: Word,
    val laneWords: List<String>,
    val correctLane: Int
)

class RunnerQuestionGenerator(
    sourceWords: List<Word>,
    private val random: Random = Random.Default
) {
    private val validWords: List<Word> = sourceWords
        .asSequence()
        .map { it.copy(english = it.english.trim(), vietnamese = it.vietnamese.trim()) }
        .filter { it.english.isNotEmpty() && it.vietnamese.isNotEmpty() }
        .distinctBy { it.english.lowercase() }
        .toList()

    private var lastEnglishKey: String? = null

    val hasEnoughVocabulary: Boolean
        get() = validWords.any { canBuildQuestionFor(it) }

    fun nextQuestion(): RunnerQuestion? {
        val eligible = validWords.filter { canBuildQuestionFor(it) }
        if (eligible.isEmpty()) return null

        val pool = eligible.filterNot { it.english.equals(lastEnglishKey, ignoreCase = true) }
            .ifEmpty { eligible }
        val target = pool[random.nextInt(pool.size)]
        lastEnglishKey = target.english

        val distractors = pickTwoDistractors(target) ?: return null
        val correctLane = random.nextInt(3)
        val lanes = MutableList(3) { "" }
        var distractorIdx = 0
        for (lane in 0 until 3) {
            lanes[lane] = if (lane == correctLane) {
                target.english
            } else {
                distractors[distractorIdx++]
            }
        }
        return RunnerQuestion(
            targetWord = target,
            laneWords = lanes,
            correctLane = correctLane
        )
    }

    private fun canBuildQuestionFor(target: Word): Boolean =
        pickTwoDistractors(target) != null

    private fun pickTwoDistractors(target: Word): List<String>? {
        val targetKey = target.english.lowercase()
        val chosen = ArrayList<String>(2)
        val seenKeys = HashSet<String>().apply { add(targetKey) }

        val fromWords = validWords
            .filter { !seenKeys.contains(it.english.lowercase()) }
            .shuffled(random)
        for (candidate in fromWords) {
            val key = candidate.english.lowercase()
            if (seenKeys.add(key)) {
                chosen.add(candidate.english)
                if (chosen.size == 2) return chosen
            }
        }

        val fallback = target.distractors
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !seenKeys.contains(it.lowercase()) }
            .toList()
            .shuffled(random)
        for (candidate in fallback) {
            val key = candidate.lowercase()
            if (seenKeys.add(key)) {
                chosen.add(candidate)
                if (chosen.size == 2) return chosen
            }
        }

        return null
    }
}
