package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SessionScreen
import com.example.ui.screens.PlayerScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.SummaryScreen
import com.example.ui.theme.HanziFlashTheme
import com.example.viewmodel.HanziFlashViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            HanziFlashTheme {
                HanziFlashApp()
            }
        }
    }
}

@Composable
private fun HanziFlashApp(
    viewModel: HanziFlashViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = state.screen,
        transitionSpec = {
            fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(160))
        },
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            SessionScreen.SETUP -> SetupScreen(
                state = state,
                onInputModeChange = viewModel::setInputMode,
                onRawListTextChange = viewModel::updateRawListText,
                onLoadSampleList = viewModel::loadSampleList,
                onLoadSampleChars = viewModel::loadSampleTargetChars,
                onImportText = viewModel::importListFromText,
                onTargetCharsChange = viewModel::updateTargetCharsText,
                onDifficultyChange = viewModel::setDifficulty,
                onSentenceLengthChange = viewModel::setSentenceLength,
                onGenerateSentences = viewModel::generateSentences,
                onBaseSpeedChange = viewModel::updateBaseSpeed,
                onAdaptiveSpeedToggle = viewModel::toggleAdaptiveSpeed,
                onDisplayModeChange = viewModel::setDisplayMode,
                onRsvpToggle = viewModel::toggleRsvpCenterFocus,
                onAudioShadowingToggle = viewModel::toggleAudioShadowing,
                onSpeechRateChange = viewModel::updateSpeechRate,
                onShowPinyinToggle = viewModel::toggleShowPinyinWhenPaused,
                onQuizFrequencyChange = viewModel::setQuizFrequency,
                onItemOrderChange = viewModel::setItemOrder,
                onFontStyleChange = viewModel::setFontStyle,
                onClearNotice = viewModel::clearStatusNotice,
                onStartSession = viewModel::startSession
            )

            SessionScreen.PLAYER -> PlayerScreen(
                state = state,
                onTogglePlayPause = viewModel::togglePlayPause,
                onReplayPrevious = viewModel::replayPreviousItem,
                onReplayAudio = viewModel::replayCurrentAudio,
                onToggleFlag = viewModel::toggleFlagCurrentItem,
                onToggleFontStyle = viewModel::toggleFontStyle,
                onEndSession = viewModel::endSessionEarly,
                onExitToSetup = viewModel::returnToSetup
            )

            SessionScreen.QUIZ -> QuizScreen(
                quizState = state.quizState,
                fontStyle = state.settings.fontStyle,
                currentSpeedSec = state.currentSpeedSec,
                isFinalBatch = state.currentIndex >= state.deck.lastIndex,
                onSelectOption = viewModel::selectQuizOption,
                onContinue = viewModel::continueFromQuiz,
                onRetry = viewModel::retryQuizGeneration,
                onExitToSetup = viewModel::returnToSetup
            )

            SessionScreen.SUMMARY -> SummaryScreen(
                summary = viewModel.buildSummaryData(),
                fontStyle = state.settings.fontStyle,
                exportTextProvider = viewModel::formatFlaggedExportText,
                onPracticeFlagged = viewModel::practiceFlaggedItems,
                onBackToSetup = viewModel::returnToSetup
            )
        }
    }
}
