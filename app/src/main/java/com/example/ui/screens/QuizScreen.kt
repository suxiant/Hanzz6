package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HighlightOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HanziFontStyle
import com.example.data.QuizQuestionType
import com.example.data.QuizUiState
import com.example.ui.components.formatSpeed
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralDeep
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkButton
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintDeep
import com.example.ui.theme.NotoSansSCFamily
import com.example.ui.theme.NotoSerifSCFamily
import com.example.ui.theme.PastelCoral
import com.example.ui.theme.PastelCoralSoft
import com.example.ui.theme.PastelMint
import com.example.ui.theme.PastelMintSoft
import com.example.ui.theme.PastelYellow
import com.example.ui.theme.PastelYellowSoft
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.YellowDeep
import java.util.Locale
import kotlin.math.abs

@Composable
fun QuizScreen(
    quizState: QuizUiState,
    fontStyle: HanziFontStyle,
    currentSpeedSec: Float,
    isFinalBatch: Boolean,
    onSelectOption: (Int) -> Unit,
    onContinue: () -> Unit,
    onRetry: () -> Unit,
    onExitToSetup: () -> Unit
) {
    BackHandler { onExitToSetup() }

    val fontFamily = if (fontStyle == HanziFontStyle.SANS) NotoSansSCFamily else NotoSerifSCFamily

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter)
        ) {
            when (quizState) {
                is QuizUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PastelMintSoft,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(28.dp),
                                        strokeWidth = 2.5.dp,
                                        color = MintAccent
                                    )
                                }
                            }
                            Text(
                                text = "Quick Recall Check",
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkCharcoal
                            )
                            Text(
                                text = "Crafting 1–2 questions from what you just read…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                is QuizUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = PastelCoral,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = CoralDeep,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Quiz unavailable",
                                style = MaterialTheme.typography.headlineMedium,
                                color = InkCharcoal
                            )
                            Text(
                                text = quizState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = onRetry,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("quiz_retry_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = InkButton,
                                    contentColor = PureWhite
                                )
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Retry Quiz")
                            }
                            OutlinedButton(
                                onClick = onContinue,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("quiz_skip_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, HairlineBorder)
                            ) {
                                Text(
                                    text = if (isFinalBatch) "View Summary" else "Continue Reading",
                                    color = InkCharcoal
                                )
                            }
                        }
                    }
                }

                is QuizUiState.Ready -> {
                    val question = quizState.currentQuestion ?: return@Column
                    val scrollState = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(scrollState)
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Top meta row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (question.type == QuizQuestionType.FILL_IN_BLANK) {
                                    PastelYellow
                                } else {
                                    PastelMint
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (question.type == QuizQuestionType.FILL_IN_BLANK) YellowDeep else MintDeep,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = question.type.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (question.type == QuizQuestionType.FILL_IN_BLANK) YellowDeep else MintDeep
                                    )
                                }
                            }

                            Text(
                                text = "Question ${quizState.currentIndex + 1} of ${quizState.questions.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }

                        // Question Prompt
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkCharcoal
                        )

                        // Context sentence card (if provided)
                        if (question.contextSentence.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SoftSurface,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = question.contextSentence,
                                    fontFamily = fontFamily,
                                    fontSize = 24.sp,
                                    lineHeight = 36.sp,
                                    color = InkCharcoal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 22.dp)
                                )
                            }
                        }

                        // Answer options
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            question.options.forEachIndexed { idx, option ->
                                val isSelected = quizState.selectedOptionIndex == idx
                                val isCorrectOpt = idx == question.correctIndex
                                val showResult = quizState.isAnswered

                                val bgColor by animateColorAsState(
                                    targetValue = when {
                                        showResult && isCorrectOpt -> PastelMint
                                        showResult && isSelected && !isCorrectOpt -> PastelCoral
                                        else -> PureWhite
                                    },
                                    label = "quiz_opt_bg"
                                )
                                val borderColor by animateColorAsState(
                                    targetValue = when {
                                        showResult && isCorrectOpt -> MintAccent
                                        showResult && isSelected && !isCorrectOpt -> CoralAccent
                                        else -> HairlineBorder
                                    },
                                    label = "quiz_opt_border"
                                )
                                val textColor = when {
                                    showResult && isCorrectOpt -> MintDeep
                                    showResult && isSelected && !isCorrectOpt -> CoralDeep
                                    else -> InkCharcoal
                                }

                                Surface(
                                    onClick = { if (!showResult) onSelectOption(idx) },
                                    enabled = !showResult,
                                    shape = RoundedCornerShape(16.dp),
                                    color = bgColor,
                                    border = BorderStroke(if (showResult && (isCorrectOpt || isSelected)) 1.5.dp else 1.dp, borderColor),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .testTag("quiz_option_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = if (showResult && (isCorrectOpt || isSelected)) {
                                                    PureWhite.copy(alpha = 0.7f)
                                                } else {
                                                    SoftSurface
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = ('A' + idx).toString(),
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = if (showResult && (isCorrectOpt || isSelected)) textColor else InkSecondary
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = option,
                                                fontFamily = if (option.any { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN }) {
                                                    fontFamily
                                                } else {
                                                    MaterialTheme.typography.bodyLarge.fontFamily
                                                },
                                                fontSize = if (option.length <= 4) 22.sp else 16.sp,
                                                lineHeight = 24.sp,
                                                color = textColor,
                                                fontWeight = if (showResult && isCorrectOpt) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                        }

                                        if (showResult && isCorrectOpt) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Correct answer",
                                                tint = MintDeep,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        } else if (showResult && isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.HighlightOff,
                                                contentDescription = "Incorrect choice",
                                                tint = CoralDeep,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Instant Feedback Card
                        AnimatedVisibility(
                            visible = quizState.isAnswered,
                            enter = fadeIn()
                        ) {
                            val correct = quizState.isCorrect
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (correct) PastelMintSoft else PastelCoralSoft,
                                border = BorderStroke(1.dp, if (correct) PastelMint else PastelCoral),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_feedback_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (correct) "Spot on!" else "Not quite",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (correct) MintDeep else CoralDeep
                                        )
                                        quizState.speedDeltaAppliedSec?.let { delta ->
                                            val deltaLabel = when {
                                                delta < -0.001f -> "−${formatSpeed(abs(delta))} · Now ${formatSpeed(currentSpeedSec)}"
                                                delta > 0.001f -> "+${formatSpeed(delta)} · Now ${formatSpeed(currentSpeedSec)}"
                                                else -> "Speed at ${formatSpeed(currentSpeedSec)}"
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = PureWhite
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Speed,
                                                        contentDescription = null,
                                                        tint = if (correct) MintDeep else CoralDeep,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = deltaLabel,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                        color = if (correct) MintDeep else CoralDeep
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (question.correctHanzi.isNotBlank() || question.pinyin.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = PureWhite.copy(alpha = 0.85f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                if (question.correctHanzi.isNotBlank()) {
                                                    Text(
                                                        text = question.correctHanzi,
                                                        fontFamily = fontFamily,
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = InkCharcoal
                                                    )
                                                }
                                                if (question.pinyin.isNotBlank()) {
                                                    Text(
                                                        text = question.pinyin,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = YellowDeep
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (question.explanation.isNotBlank()) {
                                        Text(
                                            text = question.explanation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Continue button
                    AnimatedVisibility(visible = quizState.isAnswered) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = PureWhite,
                            border = BorderStroke(1.dp, HairlineBorder)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 20.dp, vertical = 14.dp)
                            ) {
                                Button(
                                    onClick = onContinue,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("quiz_continue_button"),
                                    shape = RoundedCornerShape(15.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = InkButton,
                                        contentColor = PureWhite
                                    )
                                ) {
                                    Text(
                                        text = when {
                                            !quizState.isLastQuestion -> "Next Question"
                                            isFinalBatch -> "View Session Summary"
                                            else -> "Continue Reading"
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
