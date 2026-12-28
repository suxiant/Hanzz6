package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "HanziAiRepository"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class HanziAiRepository {

    private val sentenceListSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "hanzi" to Schema.string(description = "Natural Simplified Chinese sentence using the target character(s)"),
                        "pinyin" to Schema.string(description = "Accurate tone-marked Hanyu Pinyin for the sentence"),
                        "meaning" to Schema.string(description = "Concise, natural English translation"),
                        "targetUsed" to Schema.string(description = "The exact target character(s) included in this sentence")
                    )
                ),
                description = "List of generated Chinese speed-reading sentences"
            )
        )
    )

    private val enrichSchema = Schema.obj(
        properties = mapOf(
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "hanzi" to Schema.string(description = "Original Chinese item verbatim"),
                        "pinyin" to Schema.string(description = "Accurate tone-marked Hanyu Pinyin"),
                        "meaning" to Schema.string(description = "Concise English meaning")
                    )
                ),
                description = "Enriched items matching the input order"
            )
        )
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "type" to Schema.enumeration(
                            values = listOf("FILL_IN_BLANK", "COMPREHENSION"),
                            description = "Type of reading recall question"
                        ),
                        "prompt" to Schema.string(description = "Short, clear question prompt in English"),
                        "contextSentence" to Schema.string(description = "Chinese sentence with ____ for fill-in-the-blank, or relevant Chinese cue/empty string for comprehension"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exactly 4 answer choices. For FILL_IN_BLANK use 4 Chinese characters/words including visually similar distractors."
                        ),
                        "correctIndex" to Schema.integer(description = "0-based index (0 to 3) of the correct option"),
                        "correctHanzi" to Schema.string(description = "The complete correct Chinese word or sentence"),
                        "pinyin" to Schema.string(description = "Tone-marked Hanyu Pinyin for the correct answer or key word"),
                        "explanation" to Schema.string(description = "Brief 1-sentence explanation in English")
                    )
                ),
                description = "1 to 2 comprehension or fill-in-the-blank questions based strictly on the recently read items"
            )
        )
    )

    private fun createJsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        maxTokens: Int
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        }
    )

    private val primarySentenceModel by lazy {
        createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, sentenceListSchema, 8192)
    }
    private val fallbackSentenceModel by lazy {
        createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, sentenceListSchema, 8192)
    }

    private val primaryEnrichModel by lazy {
        createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, enrichSchema, 8192)
    }
    private val fallbackEnrichModel by lazy {
        createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, enrichSchema, 8192)
    }

    private val primaryQuizModel by lazy {
        createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, quizSchema, 4096)
    }
    private val fallbackQuizModel by lazy {
        createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, quizSchema, 4096)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private suspend fun streamJson(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): String = runWithFallback(primary, fallback) { model ->
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
            }
        }
        buffer.toString()
    }

    suspend fun generateSentencesFromCharacters(
        targetInput: String,
        difficulty: DifficultyLevel,
        length: SentenceLength,
        count: Int = 10
    ): List<FlashItem> {
        val prompt = """
            You are a Mandarin Chinese reading coach creating natural Simplified Chinese speed-reading sentences.
            Target characters/words provided by the user: $targetInput
            Difficulty: ${difficulty.label} (${difficulty.promptHint})
            Sentence length: ${length.charRange}
            Number of sentences: $count

            Rules:
            - Every generated sentence MUST contain at least one exact target character or word verbatim.
            - Distribute all provided target characters/words evenly across the $count sentences.
            - Keep sentences natural, idiomatic, crisp, and pleasant to flash-read.
            - Provide accurate tone-marked Hanyu Pinyin and a concise English meaning for each item.
            - Output strictly in the requested JSON schema.
        """.trimIndent()

        val rawJson = streamJson(primarySentenceModel, fallbackSentenceModel, prompt)
        if (rawJson.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }

        val json = JSONObject(rawJson)
        val array = json.getJSONArray("items")
        val results = mutableListOf<FlashItem>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val hanzi = obj.optString("hanzi").trim()
            if (hanzi.isNotEmpty()) {
                results.add(
                    FlashItem(
                        hanzi = hanzi,
                        pinyin = obj.optString("pinyin").trim(),
                        meaning = obj.optString("meaning").trim(),
                        sourceCharacters = obj.optString("targetUsed").trim()
                    )
                )
            }
        }
        if (results.isEmpty()) {
            throw IllegalStateException("No sentences were returned. Try different characters.")
        }
        return results
    }

    suspend fun enrichItemsWithPinyin(items: List<FlashItem>): List<FlashItem> {
        val missing = items.filter { it.pinyin.isBlank() || it.meaning.isBlank() }
        if (missing.isEmpty()) return items

        val batch = missing.take(30)
        val numbered = batch.mapIndexed { index, item -> "${index + 1}. ${item.hanzi}" }.joinToString("\n")
        val prompt = """
            Provide accurate tone-marked Hanyu Pinyin and a concise English meaning for each Mandarin Chinese item below.
            Keep the exact original hanzi verbatim and preserve the exact same order.
            $numbered
        """.trimIndent()

        val rawJson = streamJson(primaryEnrichModel, fallbackEnrichModel, prompt)
        if (rawJson.isBlank()) return items

        val json = JSONObject(rawJson)
        val array = json.optJSONArray("items") ?: return items
        val lookup = mutableMapOf<String, Pair<String, String>>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val hanzi = obj.optString("hanzi").trim()
            val pinyin = obj.optString("pinyin").trim()
            val meaning = obj.optString("meaning").trim()
            if (hanzi.isNotEmpty()) {
                lookup[hanzi] = pinyin to meaning
            }
        }

        return items.map { item ->
            val match = lookup[item.hanzi]
            if (match != null) {
                item.copy(
                    pinyin = item.pinyin.ifBlank { match.first },
                    meaning = item.meaning.ifBlank { match.second }
                )
            } else {
                item
            }
        }
    }

    suspend fun generateQuizBatch(recentItems: List<FlashItem>): List<QuizQuestion> {
        val itemLines = recentItems.mapIndexed { index, item ->
            val meta = buildString {
                if (item.pinyin.isNotBlank()) append(" (${item.pinyin})")
                if (item.meaning.isNotBlank()) append(" — ${item.meaning}")
            }
            "${index + 1}. ${item.hanzi}$meta"
        }.joinToString("\n")

        val questionCount = if (recentItems.size >= 3) 2 else 1
        val prompt = """
            Generate exactly $questionCount quick Mandarin Chinese reading recall quiz question(s) based STRICTLY on the items the learner just speed-read below:

            $itemLines

            Requirements:
            - Mix question types when generating 2 questions:
              1) One FILL_IN_BLANK question quoting one exact sentence/word above with a key character or word replaced by "____". Provide 4 short Chinese options including visually similar distractor characters (same radical, shape, or similar look).
              2) One COMPREHENSION question asking which sentence/item matched a meaning or detail (e.g. "Which sentence mentioned X?" or "What does the phrase mean?"). Provide 4 options drawn from the batch or plausible distractors.
            - Set correctIndex to the exact 0-based index (0..3) of the right option.
            - Provide correctHanzi (complete correct phrase/word), tone-marked pinyin, and a brief 1-sentence English explanation.
            - Do NOT reference items outside the list above.
        """.trimIndent()

        val rawJson = streamJson(primaryQuizModel, fallbackQuizModel, prompt)
        if (rawJson.isBlank()) {
            throw IllegalStateException("Gemini returned an empty quiz.")
        }

        val json = JSONObject(rawJson)
        val array = json.getJSONArray("questions")
        val questions = mutableListOf<QuizQuestion>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val typeStr = obj.optString("type", "COMPREHENSION")
            val type = if (typeStr == "FILL_IN_BLANK") {
                QuizQuestionType.FILL_IN_BLANK
            } else {
                QuizQuestionType.COMPREHENSION
            }
            val optsArray = obj.optJSONArray("options") ?: continue
            val options = (0 until optsArray.length()).map { optsArray.getString(it) }
            if (options.size < 2) continue
            val correctIdx = obj.optInt("correctIndex", 0).coerceIn(0, options.lastIndex)

            questions.add(
                QuizQuestion(
                    type = type,
                    prompt = obj.optString("prompt").trim(),
                    contextSentence = obj.optString("contextSentence").trim(),
                    options = options,
                    correctIndex = correctIdx,
                    correctHanzi = obj.optString("correctHanzi").trim(),
                    pinyin = obj.optString("pinyin").trim(),
                    explanation = obj.optString("explanation").trim()
                )
            )
        }
        if (questions.isEmpty()) {
            throw IllegalStateException("Could not build quiz questions from the recent items.")
        }
        return questions
    }
}
