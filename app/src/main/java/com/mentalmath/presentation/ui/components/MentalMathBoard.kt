package com.mentalmath.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mentalmath.R
import com.mentalmath.domain.model.MentalMathGame
import com.mentalmath.engine.MentalMathBank
import com.mentalmath.domain.model.LearningLanguage
import com.mentalmath.domain.model.MathQuestion
import com.mentalmath.domain.model.MathStepMode

private val cardColors = listOf(
    Color(0xFF42A5F5), Color(0xFF66BB6A), Color(0xFFFFA726),
    Color(0xFFAB47BC), Color(0xFF26A69A), Color(0xFFEF5350)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MentalMathBoard(
    game: MentalMathGame,
    learningLanguage: LearningLanguage,
    reducedMotion: Boolean,
    onNextVisual: () -> Unit,
    onNextStep: () -> Unit,
    onAnswer: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val step = game.currentStep ?: return
    val progress = (game.currentStepIndex + 1f) / game.level.steps.size
    val cardColor = cardColors[game.level.lessonIndex() % cardColors.size]

    val boardDescription = stringResource(R.string.color_sort)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .semantics { contentDescription = boardDescription },
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = cardColor,
        )

        Text(
            text = stringResource(R.string.step_progress, game.currentStepIndex + 1, game.level.steps.size),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = MentalMathBank.byIndex(game.level.lessonIndex()).title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        when (step) {
            MathStepMode.VISUAL -> VisualStep(game, cardColor, learningLanguage, onNextVisual, onNextStep)
            MathStepMode.PRACTICE -> AnswerStep(game, cardColor, learningLanguage, "Practice", onAnswer, practiceMode = true)
            MathStepMode.CHALLENGE -> AnswerStep(game, cardColor, learningLanguage, "Challenge", onAnswer, practiceMode = false)
        }

        Spacer(Modifier.height(8.dp))
    }
}

private fun com.mentalmath.domain.model.MentalMathLevel.lessonIndex(): Int =
    (levelNumber - 1).coerceAtLeast(0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VisualStep(
    game: MentalMathGame,
    cardColor: Color,
    learningLanguage: LearningLanguage,
    onNextVisual: () -> Unit,
    onNextStep: () -> Unit
) {
    val question = game.currentQuestion ?: return
    val atLast = game.visualQuestionIndex >= game.level.questions.lastIndex

    QuestionCard(question, cardColor, learningLanguage, showVisual = true)

    Button(
        onClick = if (atLast) onNextStep else onNextVisual,
        modifier = Modifier.fillMaxWidth().height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = cardColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = if (atLast) stringResource(R.string.tap_next) else "Next →",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AnswerStep(
    game: MentalMathGame,
    cardColor: Color,
    learningLanguage: LearningLanguage,
    modeLabel: String,
    onAnswer: (Int) -> Unit,
    practiceMode: Boolean
) {
    val question = game.currentQuestion ?: return
    val qIndex = game.currentQuestionIndex
    val eliminated = if (practiceMode) {
        game.eliminatedPracticeOptions.getOrElse(qIndex) { emptySet() }
    } else {
        game.eliminatedChallengeOptions.getOrElse(qIndex) { emptySet() }
    }
    val selectedIndex = if (practiceMode) game.practiceAnswers.getOrNull(qIndex) else game.challengeAnswers.getOrNull(qIndex)

    Text(
        text = "$modeLabel • Question ${qIndex + 1}/${game.level.questions.size}",
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
    )
    if (game.level.timedChallenge && !practiceMode) {
        Text("⏱ Timed mode", color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
    }

    QuestionCard(question, cardColor, learningLanguage, showVisual = question.visualCount != null)

    question.options.forEachIndexed { index, option ->
        val eliminated = index in eliminated
        val wasAnswered = game.awaitingAdvance
        val selected = selectedIndex == index
        val isCorrect = index == question.correctIndex
        val showResult = game.awaitingAdvance && selected

        val bg = when {
            showResult && isCorrect -> MaterialTheme.colorScheme.primaryContainer
            showResult && !isCorrect -> MaterialTheme.colorScheme.errorContainer
            eliminated -> MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
            else -> cardColors[index % cardColors.size].copy(alpha = 0.35f)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .border(2.dp, cardColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .clickable(enabled = !eliminated && !wasAnswered) { onAnswer(index) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (eliminated) "— $option" else option,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionCard(
    question: MathQuestion,
    cardColor: Color,
    learningLanguage: LearningLanguage,
    showVisual: Boolean
) {
    val showEnglishSubtitle = learningLanguage != LearningLanguage.ENGLISH
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = question.promptFor(learningLanguage, bilingual = showEnglishSubtitle),
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )
            question.equation?.let {
                Text(text = it, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = cardColor)
            }
            if (showVisual && question.visualCount != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(question.visualCount.coerceAtMost(12)) {
                        Text(text = question.visualEmoji, fontSize = 32.sp)
                    }
                    if (question.visualCount > 12) {
                        Text(text = "+${question.visualCount - 12}", fontSize = 24.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun GameStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}
