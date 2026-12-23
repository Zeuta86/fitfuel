package com.fitfuel.app.data.remote

import com.fitfuel.app.data.ParsedMealIntent
import com.fitfuel.app.data.SkincareConflict
import com.fitfuel.app.data.SkincareRule
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.ApiSettings
import com.fitfuel.app.data.core.HttpClient
import org.json.JSONArray
import org.json.JSONObject

/**
 * Free-tier Google AI Studio (Gemini) helper.
 * STRICT GROUNDING RULE:
 * - Never invents nutrition numbers, dosing facts, or diagnoses.
 * - Only parses natural-language input into structured JSON, explains
 *   rule-table skincare conflicts, and summarizes grounded NIH ODS/DSLD context.
 */
object GeminiClient {

    private fun generateText(settings: ApiSettings, systemInstruction: String, userPrompt: String): ApiResult<String> {
        if (!settings.hasGeminiKey) {
            return ApiResult.Offline("No GEMINI_API_KEY configured — using deterministic offline mode.")
        }
        val model = settings.geminiModel.ifBlank { "gemini-2.0-flash" }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=${settings.geminiApiKey}"
        val payload = JSONObject()
            .put(
                "system_instruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            )
            .put(
                "contents",
                JSONArray().put(
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
                )
            )
            .put(
                "generationConfig",
                JSONObject().put("temperature", 0.1).put("maxOutputTokens", 512)
            )

        return when (val res = HttpClient.postJson(url, payload.toString())) {
            is ApiResult.Success -> {
                try {
                    val root = JSONObject(res.data)
                    val text = root.optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?.optJSONObject(0)
                        ?.optString("text")
                        .orEmpty()
                    if (text.isBlank()) ApiResult.Error("Gemini returned an empty response.")
                    else ApiResult.Success(text.trim())
                } catch (e: Exception) {
                    ApiResult.Error("Failed to read Gemini response: ${e.message}")
                }
            }
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    /**
     * Parses free-text meal descriptions into structured item intents ONLY.
     * Calories and macros are always computed deterministically from SQLite in Kotlin.
     */
    fun parseMealText(settings: ApiSettings, input: String): ApiResult<List<ParsedMealIntent>> {
        val system = """
            You are a strict food parser. Extract ONLY food item names and quantities from the user's meal text.
            Do NOT estimate calories, protein, carbs, or fat.
            Return ONLY valid JSON array of objects with keys: "query" (string), "amount_value" (number), "amount_unit" ("katori"|"piece"|"g"|"ml").
            Example: [{"query":"roti","amount_value":2,"amount_unit":"piece"},{"query":"dal tadka","amount_value":1,"amount_unit":"katori"}]
        """.trimIndent()
        return when (val res = generateText(settings, system, input)) {
            is ApiResult.Success -> {
                try {
                    val cleanJson = extractJsonArray(res.data)
                    val arr = JSONArray(cleanJson)
                    val out = mutableListOf<ParsedMealIntent>()
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val q = o.optString("query").trim()
                        if (q.isEmpty()) continue
                        out.add(
                            ParsedMealIntent(
                                query = q,
                                amountValue = o.optDouble("amount_value", 1.0).toFloat().coerceAtLeast(0.1f),
                                amountUnit = o.optString("amount_unit", "g").lowercase()
                            )
                        )
                    }
                    if (out.isEmpty()) ApiResult.InvalidCode("No foods extracted from text.")
                    else ApiResult.Success(out)
                } catch (e: Exception) {
                    ApiResult.Error("Could not parse structured JSON from Gemini.")
                }
            }
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    fun summarizeSkincareRoutine(
        settings: ApiSettings,
        productsSummary: String,
        matchedRules: List<SkincareRule>,
        conflicts: List<SkincareConflict>
    ): ApiResult<String> {
        val system = """
            You are a non-diagnostic skincare routine assistant.
            Use ONLY the provided INCI ingredients, local rule records, and detected conflicts.
            Never invent hidden ingredients, never diagnose skin disease, and remind users to consult a dermatologist for irritation or prescriptions.
            Keep response concise (under 140 words) with bullet points.
        """.trimIndent()
        val prompt = buildString {
            append("Products & INCI:\n").append(productsSummary).append("\n\n")
            append("Matched Rules:\n")
            matchedRules.forEach { append("- ${it.displayName} (Risk: ${it.irritationRisk}, Typical: ${it.typicalRange}): ${it.notes}\n") }
            append("\nDetected Conflicts:\n")
            if (conflicts.isEmpty()) append("- None\n")
            else conflicts.forEach { append("- ${it.firstProduct} [${it.firstActive}] × ${it.secondProduct} [${it.secondActive}]: ${it.detail}\n") }
        }
        return generateText(settings, system, prompt)
    }

    fun answerSupplementQuestion(
        settings: ApiSettings,
        question: String,
        groundedContext: String
    ): ApiResult<String> {
        val system = """
            You are a strictly grounded supplement reference assistant.
            Answer ONLY using the provided cached NIH ODS fact sheets, NIH DSLD U.S.-marketed reference labels, and the user's logged stack.
            If the answer is not present in the context, reply: "Not found in your cached NIH sources."
            Never invent doses or diagnose conditions. Mention source titles briefly and note that DSLD records are U.S.-marketed reference data.
        """.trimIndent()
        val prompt = "Context:\n$groundedContext\n\nQuestion: $question"
        return generateText(settings, system, prompt)
    }

    private fun extractJsonArray(raw: String): String {
        val start = raw.indexOf('[')
        val end = raw.lastIndexOf(']')
        return if (start >= 0 && end > start) raw.substring(start, end + 1) else raw.trim()
    }
}
