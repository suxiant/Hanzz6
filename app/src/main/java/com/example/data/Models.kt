package com.example.data

import androidx.compose.runtime.Immutable
import java.util.UUID

enum class InputMode(val label: String) {
    MY_LIST("My List"),
    AI_GENERATE("From Characters")
}

enum class DisplayMode(val label: String, val description: String) {
    STANDARD_FLASH("Standard Flash", "Crisp instant display"),
    GLANCE_FADE("Glance Fade", "Softly blurs & fades at end")
}

enum class ItemOrder(val label: String) {
    SEQUENTIAL("Sequential"),
    SHUFFLED("Shuffled")
}

enum class QuizFrequency(val count: Int, val label: String) {
    EVERY_5(5, "Every 5"),
    EVERY_10(10, "Every 10"),
    EVERY_20(20, "Every 20"),
    END_ONLY(0, "At End")
}

enum class HanziFontStyle(val label: String, val shortLabel: String) {
    SANS("Sans-Serif (Noto Sans)", "黑 Sans"),
    SERIF("Serif / Kai (Noto Serif)", "宋 Serif")
}

enum class DifficultyLevel(val label: String, val promptHint: String) {
    BEGINNER("Beginner", "HSK 1–2, everyday simple vocabulary and basic grammar"),
    INTERMEDIATE("Intermediate", "HSK 3–4, natural conversational phrasing"),
    ADVANCED("Advanced", "HSK 5–6, nuanced and idiomatic phrasing")
}

enum class SentenceLength(val label: String, val charRange: String) {
    SHORT("Short", "5–9 Chinese characters"),
    MEDIUM("Medium", "10–16 Chinese characters"),
    LONG("Long", "17–24 Chinese characters")
}

enum class QuizQuestionType(val label: String) {
    FILL_IN_BLANK("Fill in the Blank"),
    COMPREHENSION("Comprehension")
}

enum class SessionScreen {
    SETUP,
    PLAYER,
    QUIZ,
    SUMMARY
}

@Immutable
data class FlashItem(
    val id: String = UUID.randomUUID().toString(),
    val hanzi: String,
    val pinyin: String = "",
    val meaning: String = "",
    val sourceCharacters: String = ""
)

@Immutable
data class SessionSettings(
    val baseSpeedSec: Float = 1.0f,
    val adaptiveSpeed: Boolean = true,
    val displayMode: DisplayMode = DisplayMode.STANDARD_FLASH,
    val rsvpCenterFocus: Boolean = true,
    val audioShadowing: Boolean = false,
    val speechRate: Float = 1.0f,
    val showPinyinWhenPaused: Boolean = true,
    val quizFrequency: QuizFrequency = QuizFrequency.EVERY_5,
    val order: ItemOrder = ItemOrder.SEQUENTIAL,
    val fontStyle: HanziFontStyle = HanziFontStyle.SANS
)

@Immutable
data class QuizQuestion(
    val id: String = UUID.randomUUID().toString(),
    val type: QuizQuestionType,
    val prompt: String,
    val contextSentence: String,
    val options: List<String>,
    val correctIndex: Int,
    val correctHanzi: String,
    val pinyin: String,
    val explanation: String
)

@Immutable
sealed interface AiGenerationState {
    data object Idle : AiGenerationState
    data object Loading : AiGenerationState
    data class Success(val message: String) : AiGenerationState
    data class Error(val message: String) : AiGenerationState
}

@Immutable
sealed interface QuizUiState {
    data object Loading : QuizUiState
    data class Ready(
        val questions: List<QuizQuestion>,
        val currentIndex: Int = 0,
        val selectedOptionIndex: Int? = null,
        val speedDeltaAppliedSec: Float? = null
    ) : QuizUiState {
        val currentQuestion: QuizQuestion?
            get() = questions.getOrNull(currentIndex)
        val isAnswered: Boolean
            get() = selectedOptionIndex != null
        val isCorrect: Boolean
            get() = selectedOptionIndex != null && selectedOptionIndex == currentQuestion?.correctIndex
        val isLastQuestion: Boolean
            get() = currentIndex >= questions.lastIndex
    }
    data class Error(val message: String) : QuizUiState
}

@Immutable
data class SessionSummaryData(
    val totalItemsRead: Int,
    val totalCharactersRead: Int,
    val startSpeedSec: Float,
    val finalSpeedSec: Float,
    val quizCorrectCount: Int,
    val quizTotalCount: Int,
    val flaggedItems: List<FlashItem>
)

@Immutable
data class HanziUiState(
    val screen: SessionScreen = SessionScreen.SETUP,
    val inputMode: InputMode = InputMode.MY_LIST,
    val rawListText: String = "",
    val targetCharsText: String = "",
    val difficulty: DifficultyLevel = DifficultyLevel.INTERMEDIATE,
    val sentenceLength: SentenceLength = SentenceLength.MEDIUM,
    val aiGenerateState: AiGenerationState = AiGenerationState.Idle,
    val generatedItems: List<FlashItem> = emptyList(),
    val settings: SessionSettings = SessionSettings(),
    val deck: List<FlashItem> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isItemVisible: Boolean = true,
    val isGlanceFading: Boolean = false,
    val isSpeakingAudio: Boolean = false,
    val itemProgress: Float = 0f,
    val currentSpeedSec: Float = 1.0f,
    val startSpeedSec: Float = 1.0f,
    val flaggedIds: Set<String> = emptySet(),
    val itemsReadSinceQuiz: Int = 0,
    val uniqueItemsSeenIndices: Set<Int> = emptySet(),
    val quizCorrectCount: Int = 0,
    val quizTotalCount: Int = 0,
    val quizState: QuizUiState = QuizUiState.Loading,
    val isEnrichingPinyin: Boolean = false,
    val statusNotice: String? = null,
    val ttsAvailable: Boolean = true,
    val isPracticingFlagged: Boolean = false
) {
    val currentItem: FlashItem?
        get() = deck.getOrNull(currentIndex)

    val isCurrentFlagged: Boolean
        get() = currentItem?.id?.let { it in flaggedIds } == true

    val flaggedItems: List<FlashItem>
        get() = deck.filter { it.id in flaggedIds }

    val sessionProgress: Float
        get() = if (deck.isEmpty()) 0f else (currentIndex + 1).toFloat() / deck.size.toFloat()

    val canStart: Boolean
        get() = when (inputMode) {
            InputMode.MY_LIST -> rawListText.lines().any { it.trim().isNotEmpty() }
            InputMode.AI_GENERATE -> generatedItems.isNotEmpty()
        }
}

object HanziPresets {
    val sampleListText = """
        每天早上我都喜欢喝一杯热咖啡。
        学习中文最重要的是坚持练习阅读。
        请问去地铁站怎么走？
        今天天气非常好，我们去公园散步吧。
        这个想法听起来很有意思。
        虽然工作很忙，但是她每天都会看书。
        我们明天下午三点在图书馆见面。
        慢慢来，你会发现阅读越来越轻松。
        这座城市的夜景让人觉得特别安静。
        他一边听音乐，一边认真地写笔记。
    """.trimIndent()

    val sampleTargetCharacters = "阅读 坚持 速度 理解 练习 轻松 意思"

    val sampleGeneratedPreviews = mapOf(
        "每天早上我都喜欢喝一杯热咖啡。" to ("Měitiān zǎoshang wǒ dōu xǐhuān hē yì bēi rè kāfēi." to "Every morning I like to drink a cup of hot coffee."),
        "学习中文最重要的是坚持练习阅读。" to ("Xuéxí Zhōngwén zuì zhòngyào de shì jiānchí liànxí yuèdú." to "The most important thing in learning Chinese is to keep practicing reading."),
        "请问去地铁站怎么走？" to ("Qǐngwèn qù dìtiězhàn zěnme zǒu?" to "Excuse me, how do I get to the subway station?"),
        "今天天气非常好，我们去公园散步吧。" to ("Jīntiān tiānqì fēicháng hǎo, wǒmen qù gōngyuán sànbù ba." to "The weather is great today; let's go for a walk in the park."),
        "这个想法听起来很有意思。" to ("Zhège xiǎngfǎ tīng qǐlái hěn yǒu yìsi." to "This idea sounds very interesting."),
        "虽然工作很忙，但是她每天都会看书。" to ("Suīrán gōngzuò hěn máng, dànshì tā měitiān dōu huì kànshū." to "Although work is busy, she reads every day."),
        "我们明天下午三点在图书馆见面。" to ("Wǒmen míngtiān xiàwǔ sān diǎn zài túshūguǎn jiànmiàn." to "Let's meet at the library tomorrow at 3 PM."),
        "慢慢来，你会发现阅读越来越轻松。" to ("Mànmàn lái, nǐ huì fāxiàn yuèdú yuèláiyuè qīngsōng." to "Take it slow and you'll find reading gets easier and easier."),
        "这座城市的夜景让人觉得特别安静。" to ("Zhè zuò chéngshì de yèjǐng ràng rén juéde tèbié ānjìng." to "The night view of this city feels especially peaceful."),
        "他一边听音乐，一边认真地写笔记。" to ("Tā yìbiān tīng yīnyuè, yìbiān rènzhēn de xiě bǐjì." to "He listens to music while carefully taking notes.")
    )
}
