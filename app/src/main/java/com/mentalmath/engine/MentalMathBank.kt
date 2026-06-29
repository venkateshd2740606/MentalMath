package com.mentalmath.engine

import com.mentalmath.domain.model.DrillDifficulty
import com.mentalmath.domain.model.DrillOperation
import com.mentalmath.domain.model.MathQuestion

data class MentalMathSet(
    val id: Int,
    val difficulty: DrillDifficulty,
    val operation: DrillOperation,
    val title: String,
    val questions: List<MathQuestion>
)

object MentalMathBank {

    val all: List<MentalMathSet> = buildSets()

    fun byIndex(index: Int): MentalMathSet = all[index.coerceIn(0, all.lastIndex)]

    fun byDifficulty(difficulty: DrillDifficulty): List<MentalMathSet> =
        all.filter { it.difficulty == difficulty }

    private fun buildSets(): List<MentalMathSet> {
        val sets = mutableListOf<MentalMathSet>()
        var id = 1
        for (diff in DrillDifficulty.entries) {
            for (op in DrillOperation.entries) {
                repeat(6) { round ->
                    val questions = generateQuestions(diff, op, round)
                    sets.add(
                        MentalMathSet(
                            id = id,
                            difficulty = diff,
                            operation = op,
                            title = "${diff.displayName} ${op.displayName} Set $round",
                            questions = questions
                        )
                    )
                    id++
                }
            }
        }
        return sets
    }

    private fun generateQuestions(
        difficulty: DrillDifficulty,
        operation: DrillOperation,
        seed: Int
    ): List<MathQuestion> {
        val (maxA, maxB) = when (difficulty) {
            DrillDifficulty.EASY -> 10 to 10
            DrillDifficulty.MEDIUM -> 50 to 12
            DrillDifficulty.HARD -> 99 to 20
        }
        return (1..8).map { i ->
            val a = ((seed * 3 + i * 7) % maxA) + 1
            val b = ((seed * 5 + i * 11) % maxB) + 1
            when (operation) {
                DrillOperation.ADD -> {
                    val ans = a + b
                    q(i, "$a + $b = ?", ans, listOf(ans, ans + 1, maxOf(1, ans - 1), ans + 2))
                }
                DrillOperation.SUBTRACT -> {
                    val x = maxOf(a, b)
                    val y = minOf(a, b)
                    val ans = x - y
                    q(i, "$x - $y = ?", ans, listOf(ans, ans + 1, maxOf(0, ans - 1), ans + 3))
                }
                DrillOperation.MULTIPLY -> {
                    val ans = a * b
                    q(i, "$a × $b = ?", ans, listOf(ans, ans + a, maxOf(1, ans - b), ans + 1))
                }
            }
        }
    }

    private fun q(id: Int, prompt: String, answer: Int, options: List<Int>): MathQuestion {
        val opts = options.distinct().take(4).map { "$it" }
        val padded = if (opts.size < 4) opts + listOf("${answer + 5}", "${answer + 7}").take(4 - opts.size) else opts
        return MathQuestion(
            id = id,
            promptEn = prompt,
            promptHi = prompt,
            equation = prompt,
            options = padded.take(4),
            correctIndex = padded.take(4).indexOf("$answer").coerceAtLeast(0)
        )
    }
}
