package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AllahName
import com.example.data.model.DhikrItem
import com.example.data.model.DhikrPlaylistStep
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "TasbihAiRepository"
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

data class DailyNameCompanion(
    val nameNumber: Int,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val heartReflection: String,
    val rootInsight: String,
    val livingItToday: String,
    val recommendedDhikrArabic: String,
    val recommendedDhikrTranslit: String,
    val recommendedDhikrMeaning: String,
    val suggestedCount: Int,
    val duaReflectionNote: String = ""
)

data class GeneratedPlaylistDraft(
    val title: String,
    val subtitle: String,
    val intentionNote: String,
    val steps: List<DhikrPlaylistStep>
)

data class ScannedDhikrDraft(
    val arabicText: String,
    val transliteration: String,
    val englishTranslation: String,
    val category: String,
    val suggestedTarget: Int,
    val sourceNote: String
)

data class WeeklySpiritualInsight(
    val headline: String,
    val observation: String,
    val encouragement: String,
    val suggestedDailyGoal: Int
)

class TasbihAiRepository {

    private val systemPrompt: Content by lazy {
        content {
            text(
                "You are a serene, knowledgeable Islamic dhikr & reflection companion inside an Android Tasbih app. " +
                    "Stay warm, concise, respectful, and grounded in authentic Qur'anic and Sunnah remembrance. " +
                    "Never invent fabricated hadith attributions; keep Arabic vocalized (with harakat) where appropriate."
            )
        }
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

    private fun buildTextConfig(level: ThinkingLevel): GenerationConfig = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val textPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = buildTextConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val textFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = buildTextConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    // 1. Name of the Day Companion (Structured JSON)
    private val nameCompanionSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "heartReflection" to Schema.string(description = "2-3 warm sentences explaining this Name of Allah and how it comforts or anchors a believer."),
                "rootInsight" to Schema.string(description = "1-2 sentences on the Arabic linguistic root nuance of the Name."),
                "livingItToday" to Schema.string(description = "1 concise practical action to embody awareness of this Name today."),
                "recommendedDhikrArabic" to Schema.string(description = "Short authentic Arabic dhikr or invocation using this Name, with tashkeel."),
                "recommendedDhikrTranslit" to Schema.string(description = "Clear English transliteration of that dhikr."),
                "recommendedDhikrMeaning" to Schema.string(description = "Concise English translation of that dhikr."),
                "suggestedCount" to Schema.integer(description = "Traditional tasbih count such as 33, 40, or 99."),
                "duaReflectionNote" to Schema.string(description = "1 warm sentence showing how to make a personal du'a calling upon this Name (e.g., pausing to ask Allah for what the heart seeks right after reciting the Name's Qur'anic or Prophetic du'a).")
            )
        )
    }

    private fun nameCompanionConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = nameCompanionSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val namePrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = nameCompanionConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val nameFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = nameCompanionConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    suspend fun generateDailyNameCompanion(name: AllahName): DailyNameCompanion {
        val baseDua = name.propheticOrQuranicDua
        val prompt = """
            Generate a daily spiritual reflection for Name #${name.number} of Allah:
            Arabic: ${name.arabic}
            Transliteration: ${name.transliteration}
            Meaning: ${name.meaning}
            Associated Qur'anic/Prophetic Du'a (${baseDua.source}): ${baseDua.transliteration} — "${baseDua.meaning}"
            Keep each field concise, deeply uplifting, and practical for someone using a prayer bead counter today. Never invent or fabricate hadith references.
        """.trimIndent()

        val jsonText = runWithFallback(namePrimaryModel, nameFallbackModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text
                if (!text.isNullOrEmpty()) sb.append(text)
            }
            sb.toString()
        }

        val obj = JSONObject(jsonText)
        return DailyNameCompanion(
            nameNumber = name.number,
            arabic = name.arabic,
            transliteration = name.transliteration,
            meaning = name.meaning,
            heartReflection = obj.optString("heartReflection", name.dailyPractice),
            rootInsight = obj.optString("rootInsight", ""),
            livingItToday = obj.optString("livingItToday", name.dailyPractice),
            recommendedDhikrArabic = obj.optString("recommendedDhikrArabic", "يَا ${name.arabic}").ifBlank { "يَا ${name.arabic}" },
            recommendedDhikrTranslit = obj.optString("recommendedDhikrTranslit", "Ya ${name.transliteration}").ifBlank { "Ya ${name.transliteration}" },
            recommendedDhikrMeaning = obj.optString("recommendedDhikrMeaning", "O ${name.meaning}").ifBlank { "O ${name.meaning}" },
            suggestedCount = obj.optInt("suggestedCount", name.suggestedCount).coerceIn(11, 100),
            duaReflectionNote = obj.optString("duaReflectionNote", "").trim()
        )
    }

    // 2. Intent-Based Guided Playlist Builder ("Dhikr for This Moment")
    private val playlistSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "playlistTitle" to Schema.string(description = "Short 2-5 word title for this dhikr sequence."),
                "subtitle" to Schema.string(description = "Short calming summary."),
                "intentionNote" to Schema.string(description = "1-2 sentences setting the niyyah / intention for this state of heart."),
                "steps" to Schema.array(
                    description = "2 to 4 sequenced dhikr steps tailored to the user's intention.",
                    items = Schema.obj(
                        properties = mapOf(
                            "arabicText" to Schema.string(description = "Authentic Arabic dhikr with vocalization."),
                            "transliteration" to Schema.string(description = "Readable transliteration."),
                            "englishTranslation" to Schema.string(description = "Concise English meaning."),
                            "targetCount" to Schema.integer(description = "Bead target such as 11, 33, 40, or 99.")
                        )
                    )
                )
            )
        )
    }

    private fun playlistConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = playlistSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val playlistPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = playlistConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val playlistFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = playlistConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    suspend fun generateGuidedPlaylist(intention: String): GeneratedPlaylistDraft {
        val prompt = """
            The user wants a guided Tasbih playlist for this moment / feeling / need:
            "$intention"
            Compose 2 to 4 authentic, well-known Arabic adhkar or Qur'anic/Prophetic invocations with realistic bead counts (e.g. 11, 33, 40, 99).
        """.trimIndent()

        val jsonText = runWithFallback(playlistPrimaryModel, playlistFallbackModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text
                if (!text.isNullOrEmpty()) sb.append(text)
            }
            sb.toString()
        }

        val obj = JSONObject(jsonText)
        val stepsArr = obj.getJSONArray("steps")
        val steps = buildList {
            for (i in 0 until stepsArr.length()) {
                val item = stepsArr.getJSONObject(i)
                add(
                    DhikrPlaylistStep(
                        dhikrId = 8000L + i,
                        arabicText = item.getString("arabicText"),
                        transliteration = item.getString("transliteration"),
                        englishTranslation = item.getString("englishTranslation"),
                        targetCount = item.optInt("targetCount", 33).coerceIn(1, 100)
                    )
                )
            }
        }
        return GeneratedPlaylistDraft(
            title = obj.optString("playlistTitle", "Guided Heart Dhikr"),
            subtitle = obj.optString("subtitle", "${steps.size} steps • ${steps.sumOf { it.targetCount }} beads"),
            intentionNote = obj.optString("intentionNote", ""),
            steps = steps
        )
    }

    // 3. Multimodal Photo-to-Dhikr Scan
    private val scanSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "arabicText" to Schema.string(description = "Exact Arabic text visible in the image (or best vocalized transcription if partial)."),
                "transliteration" to Schema.string(description = "Readable phonetic English transliteration."),
                "englishTranslation" to Schema.string(description = "Clear English translation of the dua or dhikr."),
                "category" to Schema.enumeration(
                    values = listOf("Daily", "After Salah", "Forgiveness", "Quranic", "Custom"),
                    description = "Best matching category."
                ),
                "suggestedTarget" to Schema.integer(description = "Recommended repetition target (e.g., 1, 3, 7, 33, 99, 100)."),
                "sourceNote" to Schema.string(description = "Short note on what was recognized from the image.")
            )
        )
    }

    private fun scanConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = scanSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val scanPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = scanConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val scanFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = scanConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    suspend fun extractDhikrFromImage(bitmap: Bitmap): ScannedDhikrDraft {
        val promptContent = content {
            image(bitmap)
            text(
                "Extract the primary Arabic dhikr, dua, or verse from this image and provide its transliteration, " +
                    "English translation, category, and suggested Tasbih repetition count."
            )
        }

        val jsonText = runWithFallback(scanPrimaryModel, scanFallbackModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val text = chunk.text
                if (!text.isNullOrEmpty()) sb.append(text)
            }
            sb.toString()
        }

        val obj = JSONObject(jsonText)
        return ScannedDhikrDraft(
            arabicText = obj.optString("arabicText", ""),
            transliteration = obj.optString("transliteration", "Custom Dhikr"),
            englishTranslation = obj.optString("englishTranslation", ""),
            category = obj.optString("category", "Custom"),
            suggestedTarget = obj.optInt("suggestedTarget", 33).coerceIn(1, 1000),
            sourceNote = obj.optString("sourceNote", "")
        )
    }

    // 4. Live Streaming "Meaning & Tafakkur" Reflection
    suspend fun streamDhikrReflection(
        title: String,
        arabic: String,
        translation: String,
        reference: String,
        onChunk: (String) -> Unit
    ): String {
        val prompt = """
            Explain this dhikr / supplication warmly and clearly for deep mindfulness (tafakkur) while reciting:
            Phrase: $title
            Arabic: $arabic
            Translation: $translation
            ${if (reference.isNotBlank()) "Reference: $reference" else ""}

            Structure concisely in 3 short paragraphs (plain text, no markdown headings or bullet asterisks):
            1) Spiritual Meaning: What the heart is affirming.
            2) Arabic Root Nuance: One or two key Arabic words and why they are vivid.
            3) Presence Tip: How to hold this meaning while moving each bead.
        """.trimIndent()

        return runWithFallback(textPrimaryModel, textFallbackModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(sb.toString())
                }
            }
            sb.toString()
        }
    }

    // 5. Weekly Spiritual Rhythm Insight on Analytics
    private val analyticsSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "headline" to Schema.string(description = "Uplifting 4-7 word headline summarizing the user's consistency."),
                "observation" to Schema.string(description = "2 sentences highlighting patterns in their streak, daily goal, and favorite adhkar."),
                "encouragement" to Schema.string(description = "1-2 sentences of gentle spiritual encouragement focused on steady small habits (istiqamah)."),
                "suggestedDailyGoal" to Schema.integer(description = "Realistic next daily bead goal between 50 and 2000.")
            )
        )
    }

    private fun analyticsConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = analyticsSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val analyticsPrimaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = analyticsConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val analyticsFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = analyticsConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    suspend fun generateWeeklyInsight(
        todayTotal: Int,
        dailyGoal: Int,
        currentStreak: Int,
        longestStreak: Int,
        lifetimeTotal: Int,
        recentSevenDaysSummary: String,
        topDhikrsSummary: String
    ): WeeklySpiritualInsight {
        val prompt = """
            Provide a concise spiritual rhythm reflection based on these aggregated local Tasbih stats:
            - Today's count: $todayTotal (current daily goal: $dailyGoal)
            - Current streak: $currentStreak days (longest: $longestStreak days)
            - Lifetime total: $lifetimeTotal beads
            - Last 7 days counts: $recentSevenDaysSummary
            - Top adhkar: $topDhikrsSummary
        """.trimIndent()

        val jsonText = runWithFallback(analyticsPrimaryModel, analyticsFallbackModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val text = chunk.text
                if (!text.isNullOrEmpty()) sb.append(text)
            }
            sb.toString()
        }

        val obj = JSONObject(jsonText)
        return WeeklySpiritualInsight(
            headline = obj.optString("headline", "Steady Steps in Remembrance"),
            observation = obj.optString("observation", ""),
            encouragement = obj.optString("encouragement", ""),
            suggestedDailyGoal = obj.optInt("suggestedDailyGoal", dailyGoal).coerceIn(50, 2000)
        )
    }
}
