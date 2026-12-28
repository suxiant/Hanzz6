package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiGenerationState
import com.example.data.ChineseTtsManager
import com.example.data.DifficultyLevel
import com.example.data.DisplayMode
import com.example.data.FlashItem
import com.example.data.HanziAiRepository
import com.example.data.HanziFontStyle
import com.example.data.HanziPresets
import com.example.data.HanziUiState
import com.example.data.InputMode
import com.example.data.ItemOrder
import com.example.data.QuizFrequency
import com.example.data.QuizUiState
import com.example.data.SentenceLength
import com.example.data.SessionScreen
import com.example.data.SessionSummaryData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt

private const val TAG = "HanziFlashViewModel"
private const val TICK_INTERVAL_MS = 16L
private const val MIN_SPEED_SEC = 0.3f
private const val MAX_SPEED_SEC = 5.0f
private const val SPEED_CORRECT_DELTA = -0.1f
private const val SPEED_MISS_DELTA = 0.15f
private const val GLANCE_FADE_THRESHOLD = 0.28f

class HanziFlashViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepository = HanziAiRepository()

    private val _uiState = MutableStateFlow(HanziUiState())
    val uiState: StateFlow<HanziUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var enrichJob: Job? = null
    private var recentQuizBatch: MutableList<FlashItem> = mutableListOf()
    private var shouldShowSummaryAfterQuiz = false

    private val ttsManager = ChineseTtsManager(
        context = application.applicationContext,
        onAvailabilityChanged = { available ->
            _uiState.update { it.copy(ttsAvailable = available) }
        },
        onSpeakingStateChanged = { speaking ->
            _uiState.update { it.copy(isSpeakingAudio = speaking) }
        }
    )

    // --- Input & Setup Actions ---

    fun setInputMode(mode: InputMode) {
        _uiState.update { it.copy(inputMode = mode, statusNotice = null) }
    }

    fun updateRawListText(text: String) {
        _uiState.update { it.copy(rawListText = text) }
    }

    fun loadSampleList() {
        _uiState.update {
            it.copy(
                rawListText = HanziPresets.sampleListText,
                statusNotice = "Loaded 10 sample Mandarin sentences."
            )
        }
    }

    fun loadSampleTargetChars() {
        _uiState.update {
            it.copy(
                targetCharsText = HanziPresets.sampleTargetCharacters,
                statusNotice = "Sample target words filled. Tap Generate with Gemini."
            )
        }
    }

    fun importListFromText(text: String, fileName: String?) {
        val cleaned = text.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
        if (cleaned.isEmpty()) {
            _uiState.update { it.copy(statusNotice = "The selected .txt file appears to be empty.") }
            return
        }
        val count = cleaned.lines().size
        _uiState.update {
            it.copy(
                inputMode = InputMode.MY_LIST,
                rawListText = cleaned,
                statusNotice = "Imported $count lines${fileName?.let { n -> " from $n" }.orEmpty()}."
            )
        }
    }

    fun updateTargetCharsText(text: String) {
        _uiState.update { it.copy(targetCharsText = text) }
    }

    fun setDifficulty(difficulty: DifficultyLevel) {
        _uiState.update { it.copy(difficulty = difficulty) }
    }

    fun setSentenceLength(length: SentenceLength) {
        _uiState.update { it.copy(sentenceLength = length) }
    }

    fun clearStatusNotice() {
        _uiState.update { it.copy(statusNotice = null) }
    }

    fun generateSentences() {
        val target = _uiState.value.targetCharsText.trim()
        if (target.isEmpty()) {
            _uiState.update {
                it.copy(aiGenerateState = AiGenerationState.Error("Paste at least one Chinese character or word first."))
            }
            return
        }
        val difficulty = _uiState.value.difficulty
        val length = _uiState.value.sentenceLength

        viewModelScope.launch {
            _uiState.update { it.copy(aiGenerateState = AiGenerationState.Loading) }
            try {
                val items = aiRepository.generateSentencesFromCharacters(
                    targetInput = target,
                    difficulty = difficulty,
                    length = length,
                    count = 10
                )
                _uiState.update {
                    it.copy(
                        generatedItems = items,
                        aiGenerateState = AiGenerationState.Success("Generated ${items.size} natural sentences.")
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Sentence generation timed out", e)
                _uiState.update {
                    it.copy(aiGenerateState = AiGenerationState.Error("Generation timed out. Check your connection and retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate sentences", e)
                _uiState.update {
                    it.copy(
                        aiGenerateState = AiGenerationState.Error(
                            e.localizedMessage ?: "Could not generate sentences. Please try again."
                        )
                    )
                }
            }
        }
    }

    // --- Settings Actions ---

    fun updateBaseSpeed(speedSec: Float) {
        val snapped = ((speedSec * 20f).roundToInt() / 20f).coerceIn(MIN_SPEED_SEC, MAX_SPEED_SEC)
        _uiState.update { it.copy(settings = it.settings.copy(baseSpeedSec = snapped)) }
    }

    fun toggleAdaptiveSpeed(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(adaptiveSpeed = enabled)) }
    }

    fun setDisplayMode(mode: DisplayMode) {
        _uiState.update { it.copy(settings = it.settings.copy(displayMode = mode)) }
    }

    fun toggleRsvpCenterFocus(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(rsvpCenterFocus = enabled)) }
    }

    fun toggleAudioShadowing(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(audioShadowing = enabled)) }
    }

    fun updateSpeechRate(rate: Float) {
        val clamped = ((rate * 10f).roundToInt() / 10f).coerceIn(0.8f, 1.5f)
        ttsManager.setSpeechRate(clamped)
        _uiState.update { it.copy(settings = it.settings.copy(speechRate = clamped)) }
    }

    fun toggleShowPinyinWhenPaused(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(showPinyinWhenPaused = enabled)) }
    }

    fun setQuizFrequency(frequency: QuizFrequency) {
        _uiState.update { it.copy(settings = it.settings.copy(quizFrequency = frequency)) }
    }

    fun setItemOrder(order: ItemOrder) {
        _uiState.update { it.copy(settings = it.settings.copy(order = order)) }
    }

    fun toggleFontStyle() {
        _uiState.update {
            val next = if (it.settings.fontStyle == HanziFontStyle.SANS) {
                HanziFontStyle.SERIF
            } else {
                HanziFontStyle.SANS
            }
            it.copy(settings = it.settings.copy(fontStyle = next))
        }
    }

    fun setFontStyle(style: HanziFontStyle) {
        _uiState.update { it.copy(settings = it.settings.copy(fontStyle = style)) }
    }

    // --- Session Lifecycle ---

    fun startSession() {
        val state = _uiState.value
        val sourceItems = when (state.inputMode) {
            InputMode.MY_LIST -> state.rawListText.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { line ->
                    val preset = HanziPresets.sampleGeneratedPreviews[line]
                    FlashItem(
                        hanzi = line,
                        pinyin = preset?.first.orEmpty(),
                        meaning = preset?.second.orEmpty()
                    )
                }
            InputMode.AI_GENERATE -> state.generatedItems
        }

        if (sourceItems.isEmpty()) {
            _uiState.update { it.copy(statusNotice = "Add or generate at least one item to begin.") }
            return
        }

        val orderedDeck = if (state.settings.order == ItemOrder.SHUFFLED) {
            sourceItems.shuffled()
        } else {
            sourceItems
        }

        launchDeck(orderedDeck, practicingFlagged = false)

        // Quietly enrich pasted items with AI Pinyin & English for pause/review/summary
        if (orderedDeck.any { it.pinyin.isBlank() || it.meaning.isBlank() }) {
            enrichDeckInBackground(orderedDeck)
        }
    }

    fun practiceFlaggedItems() {
        val flagged = _uiState.value.flaggedItems
        if (flagged.isEmpty()) return
        val ordered = if (_uiState.value.settings.order == ItemOrder.SHUFFLED) {
            flagged.shuffled()
        } else {
            flagged
        }
        launchDeck(ordered, practicingFlagged = true)
    }

    private fun launchDeck(deck: List<FlashItem>, practicingFlagged: Boolean) {
        stopPlaybackAndTimer()
        recentQuizBatch.clear()
        shouldShowSummaryAfterQuiz = false
        val startSpeed = _uiState.value.settings.baseSpeedSec
        ttsManager.setSpeechRate(_uiState.value.settings.speechRate)

        _uiState.update {
            it.copy(
                screen = SessionScreen.PLAYER,
                deck = deck,
                currentIndex = 0,
                isPlaying = true,
                isItemVisible = true,
                isGlanceFading = false,
                isSpeakingAudio = false,
                itemProgress = 1f,
                currentSpeedSec = startSpeed,
                startSpeedSec = startSpeed,
                flaggedIds = if (practicingFlagged) deck.map { d -> d.id }.toSet() else emptySet(),
                itemsReadSinceQuiz = 0,
                uniqueItemsSeenIndices = if (deck.isNotEmpty()) setOf(0) else emptySet(),
                quizCorrectCount = 0,
                quizTotalCount = 0,
                isPracticingFlagged = practicingFlagged,
                statusNotice = null
            )
        }
        startItemTimer()
    }

    private fun enrichDeckInBackground(deck: List<FlashItem>) {
        enrichJob?.cancel()
        enrichJob = viewModelScope.launch {
            _uiState.update { it.copy(isEnrichingPinyin = true) }
            try {
                val enriched = aiRepository.enrichItemsWithPinyin(deck)
                val mapById = enriched.associateBy { it.id }
                _uiState.update { current ->
                    current.copy(
                        deck = current.deck.map { item -> mapById[item.id] ?: item },
                        isEnrichingPinyin = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Optional pinyin enrichment skipped: ${e.message}")
                _uiState.update { it.copy(isEnrichingPinyin = false) }
            }
        }
    }

    // --- Speed-Reading Player Controls ---

    fun togglePlayPause() {
        val state = _uiState.value
        if (state.screen != SessionScreen.PLAYER) return

        if (state.isPlaying) {
            timerJob?.cancel()
            ttsManager.stop()
            _uiState.update {
                it.copy(
                    isPlaying = false,
                    isItemVisible = true,
                    isGlanceFading = false
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isPlaying = true,
                    isItemVisible = true,
                    isGlanceFading = false,
                    itemProgress = if (it.itemProgress <= 0.05f) 1f else it.itemProgress
                )
            }
            startItemTimer()
        }
    }

    fun replayPreviousItem() {
        val state = _uiState.value
        if (state.screen != SessionScreen.PLAYER || state.deck.isEmpty()) return

        timerJob?.cancel()
        ttsManager.stop()

        val prevIndex = (state.currentIndex - 1).coerceAtLeast(0)
        val prevItem = state.deck[prevIndex]

        _uiState.update {
            it.copy(
                currentIndex = prevIndex,
                isPlaying = false,
                isItemVisible = true,
                isGlanceFading = false,
                itemProgress = 1f,
                uniqueItemsSeenIndices = it.uniqueItemsSeenIndices + prevIndex
            )
        }

        // Always replay audio on Left Arrow / Replay when Mandarin TTS is available
        if (state.ttsAvailable) {
            ttsManager.speak(prevItem.hanzi)
        }
    }

    fun replayCurrentAudio() {
        val item = _uiState.value.currentItem ?: return
        ttsManager.speak(item.hanzi)
    }

    fun skipToNextItem() {
        val state = _uiState.value
        if (state.screen != SessionScreen.PLAYER || state.deck.isEmpty()) return
        timerJob?.cancel()
        ttsManager.stop()
        val item = state.currentItem
        if (item != null && recentQuizBatch.none { it.id == item.id }) {
            recentQuizBatch.add(item)
        }
        advanceAfterCurrentItem(wasPlaying = state.isPlaying)
    }

    fun toggleFlagCurrentItem() {
        val currentId = _uiState.value.currentItem?.id ?: return
        _uiState.update { state ->
            val updated = if (currentId in state.flaggedIds) {
                state.flaggedIds - currentId
            } else {
                state.flaggedIds + currentId
            }
            state.copy(flaggedIds = updated)
        }
    }

    fun endSessionEarly() {
        stopPlaybackAndTimer()
        _uiState.update { it.copy(screen = SessionScreen.SUMMARY) }
    }

    fun returnToSetup() {
        stopPlaybackAndTimer()
        enrichJob?.cancel()
        _uiState.update {
            it.copy(
                screen = SessionScreen.SETUP,
                isPlaying = false,
                isItemVisible = true,
                isGlanceFading = false,
                isSpeakingAudio = false
            )
        }
    }

    private fun startItemTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                val state = _uiState.value
                if (state.screen != SessionScreen.PLAYER || !state.isPlaying) return@launch
                val currentItem = state.currentItem ?: return@launch

                val totalDurationMs = (state.currentSpeedSec * 1000f).coerceAtLeast(300f)
                val initialRemaining = if (state.itemProgress in 0.05f..1f) state.itemProgress else 1f
                var elapsedMs = ((1f - initialRemaining) * totalDurationMs).toLong()

                _uiState.update {
                    it.copy(
                        isItemVisible = true,
                        isGlanceFading = false,
                        itemProgress = 1f - (elapsedMs / totalDurationMs)
                    )
                }

                while (elapsedMs < totalDurationMs) {
                    delay(TICK_INTERVAL_MS)
                    val s = _uiState.value
                    if (s.screen != SessionScreen.PLAYER || !s.isPlaying) return@launch

                    elapsedMs += TICK_INTERVAL_MS
                    val remaining = (1f - elapsedMs / totalDurationMs).coerceIn(0f, 1f)
                    val fading = s.settings.displayMode == DisplayMode.GLANCE_FADE &&
                        remaining <= GLANCE_FADE_THRESHOLD

                    _uiState.update {
                        it.copy(
                            itemProgress = remaining,
                            isGlanceFading = fading
                        )
                    }
                }

                // Item finished flashing — track it for the quiz batch
                if (recentQuizBatch.none { it.id == currentItem.id }) {
                    recentQuizBatch.add(currentItem)
                }

                // Audio Shadowing: hide text FIRST, then read aloud in Mandarin (zh-CN)
                val currentSettings = _uiState.value.settings
                if (currentSettings.audioShadowing && _uiState.value.ttsAvailable) {
                    _uiState.update {
                        it.copy(
                            isItemVisible = false,
                            isGlanceFading = false,
                            itemProgress = 0f
                        )
                    }
                    val done = CompletableDeferred<Unit>()
                    ttsManager.speak(currentItem.hanzi) {
                        done.complete(Unit)
                    }
                    // Safety cap so a silent engine never stalls the session
                    withTimeoutOrNull(7_000L) { done.await() }
                    delay(180L)
                } else {
                    // Brief subtle blink transition between flashcards
                    _uiState.update {
                        it.copy(
                            isItemVisible = false,
                            isGlanceFading = false,
                            itemProgress = 0f
                        )
                    }
                    delay(110L)
                }

                if (_uiState.value.screen != SessionScreen.PLAYER || !_uiState.value.isPlaying) {
                    return@launch
                }

                val advanced = advanceAfterCurrentItem(wasPlaying = true)
                if (!advanced) return@launch
            }
        }
    }

    /**
     * Advances index, triggers quiz, or ends session.
     * Returns true if the player should keep looping inside the timer coroutine.
     */
    private fun advanceAfterCurrentItem(wasPlaying: Boolean): Boolean {
        val state = _uiState.value
        val newReadSinceQuiz = state.itemsReadSinceQuiz + 1
        val isLastItem = state.currentIndex >= state.deck.lastIndex
        val freq = state.settings.quizFrequency.count

        val shouldTriggerBatchQuiz = freq > 0 && newReadSinceQuiz >= freq && !isLastItem
        val shouldTriggerEndQuiz = isLastItem && recentQuizBatch.isNotEmpty()

        if (shouldTriggerBatchQuiz) {
            _uiState.update {
                it.copy(
                    itemsReadSinceQuiz = 0,
                    isPlaying = false,
                    isItemVisible = true,
                    isGlanceFading = false
                )
            }
            shouldShowSummaryAfterQuiz = false
            launchQuizForRecentBatch()
            return false
        }

        if (isLastItem) {
            _uiState.update {
                it.copy(
                    itemsReadSinceQuiz = 0,
                    isPlaying = false,
                    isItemVisible = true,
                    isGlanceFading = false
                )
            }
            if (shouldTriggerEndQuiz) {
                shouldShowSummaryAfterQuiz = true
                launchQuizForRecentBatch()
            } else {
                _uiState.update { it.copy(screen = SessionScreen.SUMMARY) }
            }
            return false
        }

        val nextIndex = state.currentIndex + 1
        _uiState.update {
            it.copy(
                currentIndex = nextIndex,
                itemsReadSinceQuiz = newReadSinceQuiz,
                isItemVisible = true,
                isGlanceFading = false,
                itemProgress = 1f,
                uniqueItemsSeenIndices = it.uniqueItemsSeenIndices + nextIndex
            )
        }
        return wasPlaying
    }

    // --- AI Comprehension & Recall Quiz ---

    private fun launchQuizForRecentBatch() {
        val batchSnapshot = recentQuizBatch.toList()
        recentQuizBatch.clear()

        _uiState.update {
            it.copy(
                screen = SessionScreen.QUIZ,
                quizState = QuizUiState.Loading
            )
        }

        viewModelScope.launch {
            try {
                val questions = aiRepository.generateQuizBatch(batchSnapshot)
                _uiState.update {
                    it.copy(quizState = QuizUiState.Ready(questions = questions))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz generation timed out", e)
                _uiState.update {
                    it.copy(quizState = QuizUiState.Error("Quiz generation timed out. You can continue reading or retry."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                _uiState.update {
                    it.copy(
                        quizState = QuizUiState.Error(
                            e.localizedMessage ?: "Couldn't load the comprehension quiz."
                        )
                    )
                }
            }
        }
    }

    fun retryQuizGeneration() {
        // Fallback to items around the current index if batch was already cleared
        val state = _uiState.value
        val startIdx = (state.currentIndex - (state.settings.quizFrequency.count.takeIf { it > 0 } ?: 5) + 1)
            .coerceAtLeast(0)
        val retryItems = state.deck.subList(startIdx, (state.currentIndex + 1).coerceAtMost(state.deck.size))
        if (retryItems.isEmpty()) {
            continueFromQuiz()
            return
        }
        recentQuizBatch.clear()
        recentQuizBatch.addAll(retryItems)
        launchQuizForRecentBatch()
    }

    fun selectQuizOption(optionIndex: Int) {
        val currentQuiz = _uiState.value.quizState as? QuizUiState.Ready ?: return
        if (currentQuiz.isAnswered) return
        val question = currentQuiz.currentQuestion ?: return

        val isCorrect = optionIndex == question.correctIndex
        val adaptiveEnabled = _uiState.value.settings.adaptiveSpeed
        val oldSpeed = _uiState.value.currentSpeedSec
        val newSpeed = if (adaptiveEnabled) {
            val delta = if (isCorrect) SPEED_CORRECT_DELTA else SPEED_MISS_DELTA
            (((oldSpeed + delta) * 20f).roundToInt() / 20f).coerceIn(MIN_SPEED_SEC, MAX_SPEED_SEC)
        } else {
            oldSpeed
        }
        val appliedDelta = if (adaptiveEnabled) (newSpeed - oldSpeed) else null

        _uiState.update { state ->
            state.copy(
                currentSpeedSec = newSpeed,
                quizCorrectCount = state.quizCorrectCount + if (isCorrect) 1 else 0,
                quizTotalCount = state.quizTotalCount + 1,
                quizState = currentQuiz.copy(
                    selectedOptionIndex = optionIndex,
                    speedDeltaAppliedSec = appliedDelta
                )
            )
        }
    }

    fun continueFromQuiz() {
        val currentQuiz = _uiState.value.quizState
        if (currentQuiz is QuizUiState.Ready && !currentQuiz.isLastQuestion) {
            _uiState.update {
                it.copy(
                    quizState = currentQuiz.copy(
                        currentIndex = currentQuiz.currentIndex + 1,
                        selectedOptionIndex = null,
                        speedDeltaAppliedSec = null
                    )
                )
            }
            return
        }

        if (shouldShowSummaryAfterQuiz || _uiState.value.currentIndex >= _uiState.value.deck.lastIndex) {
            _uiState.update {
                it.copy(
                    screen = SessionScreen.SUMMARY,
                    isPlaying = false
                )
            }
            return
        }

        val nextIndex = (_uiState.value.currentIndex + 1).coerceAtMost(_uiState.value.deck.lastIndex)
        _uiState.update {
            it.copy(
                screen = SessionScreen.PLAYER,
                currentIndex = nextIndex,
                isPlaying = true,
                isItemVisible = true,
                isGlanceFading = false,
                itemProgress = 1f,
                uniqueItemsSeenIndices = it.uniqueItemsSeenIndices + nextIndex
            )
        }
        startItemTimer()
    }

    // --- Summary & Export ---

    fun buildSummaryData(): SessionSummaryData {
        val state = _uiState.value
        val seenItems = state.uniqueItemsSeenIndices.mapNotNull { state.deck.getOrNull(it) }
        val totalChars = seenItems.sumOf { item ->
            item.hanzi.count { ch -> Character.UnicodeScript.of(ch.code) == Character.UnicodeScript.HAN }
        }.takeIf { it > 0 } ?: seenItems.sumOf { it.hanzi.length }

        return SessionSummaryData(
            totalItemsRead = seenItems.size,
            totalCharactersRead = totalChars,
            startSpeedSec = state.startSpeedSec,
            finalSpeedSec = state.currentSpeedSec,
            quizCorrectCount = state.quizCorrectCount,
            quizTotalCount = state.quizTotalCount,
            flaggedItems = state.flaggedItems
        )
    }

    fun formatFlaggedExportText(): String {
        val flagged = _uiState.value.flaggedItems
        return buildString {
            appendLine("# HanziFlash Flagged Items (${flagged.size})")
            appendLine()
            flagged.forEach { item ->
                val parts = buildList {
                    add(item.hanzi)
                    if (item.pinyin.isNotBlank()) add(item.pinyin)
                    if (item.meaning.isNotBlank()) add(item.meaning)
                }
                appendLine(parts.joinToString(" | "))
            }
        }.trimEnd()
    }

    private fun stopPlaybackAndTimer() {
        timerJob?.cancel()
        timerJob = null
        ttsManager.stop()
    }

    override fun onCleared() {
        super.onCleared()
        stopPlaybackAndTimer()
        enrichJob?.cancel()
        ttsManager.release()
    }
}
