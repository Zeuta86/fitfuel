package com.fitfuel.app.data.remote

import com.fitfuel.app.BuildConfig
import com.fitfuel.app.data.IndianMealTemplate
import com.fitfuel.app.data.SkincareConflict
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlin.math.roundToInt

data class CoachChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val badge: String = ""
)

data class MealPhotoItem(
    val name: String,
    val portion: String,
    val grams: Float,
    val calories: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float
)

data class MealPhotoAnalysis(
    val summary: String,
    val items: List<MealPhotoItem>,
    val usedAi: Boolean
)

data class CoachDailySnapshot(
    val caloriesConsumed: Int,
    val caloriesGoal: Int,
    val proteinConsumed: Int,
    val proteinGoal: Int,
    val carbsConsumed: Int,
    val fatConsumed: Int,
    val waterMl: Int,
    val waterGoalMl: Int,
    val sleepHours: Float,
    val stepsToday: Int,
    val stepGoal: Int,
    val gymSessionsThisWeek: Int,
    val gymDaysTotal: Int,
    val skincareCount: Int,
    val skincareConflicts: List<SkincareConflict>,
    val supplementsTaken: Int,
    val supplementsTotal: Int,
    val mealBowls: List<IndianMealTemplate>
) {
    fun toPromptContext(): String = buildString {
        appendLine("Calories: $caloriesConsumed / $caloriesGoal kcal (remaining: ${max(0, caloriesGoal - caloriesConsumed)})")
        appendLine("Protein: $proteinConsumed / $proteinGoal g (remaining: ${max(0, proteinGoal - proteinConsumed)} g)")
        appendLine("Carbs: $carbsConsumed g | Fat: $fatConsumed g")
        appendLine("Water: $waterMl / $waterGoalMl ml | Sleep: ${"%.1f".format(sleepHours)} hrs")
        appendLine("Steps: $stepsToday / $stepGoal | Gym this week: $gymSessionsThisWeek | Total gym days: $gymDaysTotal")
        appendLine("Skincare products: $skincareCount | Active clashes: ${skincareConflicts.size}")
        if (skincareConflicts.isNotEmpty()) {
            skincareConflicts.take(3).forEach { c ->
                appendLine("- Clash: ${c.firstProduct} + ${c.secondProduct} (${c.firstActive} / ${c.secondActive})")
            }
        }
        appendLine("Supplements taken today: $supplementsTaken / $supplementsTotal")
    }
}

object AiCoachClient {
    private val proxyUrl: String get() = BuildConfig.COACH_PROXY_URL.trim().trimEnd('/')
    val isProxyConfigured: Boolean get() = proxyUrl.startsWith("https://") || proxyUrl.startsWith("http://")

    private fun postJson(endpointUrl: String, bodyJson: String, timeoutMs: Int = 25000): Pair<Int, String> {
        val conn = (URL(endpointUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12000
            readTimeout = timeoutMs
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            conn.outputStream.use { it.write(bodyJson.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it)).use(BufferedReader::readText) }.orEmpty()
            code to text
        } finally {
            conn.disconnect()
        }
    }

    fun askCoach(question: String, snapshot: CoachDailySnapshot): Pair<String, String> {
        if (isProxyConfigured) {
            try {
                val req = JSONObject().apply {
                    put("question", question)
                    put("context", snapshot.toPromptContext())
                }.toString()
                val (code, body) = postJson("$proxyUrl/coach", req, timeoutMs = 20000)
                if (code in 200..299) {
                    val obj = JSONObject(body)
                    val ans = obj.optString("answer").trim()
                    val provider = obj.optString("provider", "ai").uppercase()
                    if (ans.isNotBlank()) return ans to "AI Coach ($provider)"
                }
            } catch (_: Exception) {
                // Smoothly fall back to Offline Smart Coach
            }
        }
        return OfflineWellnessCoach.answer(question, snapshot) to "Offline Coach"
    }

    fun analyzeMealPhoto(imageBase64: String, hint: String = ""): Result<MealPhotoAnalysis> {
        if (!isProxyConfigured) {
            return Result.failure(
                IllegalStateException("Photo AI isn't connected yet. Use the quick meal description box below to log from our 130+ offline food database!")
            )
        }
        return try {
            val req = JSONObject().apply {
                put("imageBase64", imageBase64)
                put("mimeType", "image/jpeg")
                put("hint", hint)
            }.toString()
            val (code, body) = postJson("$proxyUrl/analyze-meal", req, timeoutMs = 30000)
            if (code !in 200..299) {
                val msg = runCatching { JSONObject(body).optString("error") }.getOrNull().orEmpty()
                return Result.failure(IllegalStateException(msg.ifBlank { "AI meal scan failed ($code)." }))
            }
            val obj = JSONObject(body)
            val summary = obj.optString("summary", "Meal estimate ready — review before logging.")
            val arr = obj.optJSONArray("items") ?: JSONArray()
            val items = mutableListOf<MealPhotoItem>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                items.add(
                    MealPhotoItem(
                        name = o.optString("name", "Meal item"),
                        portion = o.optString("portion", "1 serving"),
                        grams = o.optDouble("grams", 100.0).toFloat(),
                        calories = o.optInt("calories", 0).coerceAtLeast(0),
                        proteinG = o.optDouble("protein_g", 0.0).toFloat().coerceAtLeast(0f),
                        carbsG = o.optDouble("carbs_g", 0.0).toFloat().coerceAtLeast(0f),
                        fatG = o.optDouble("fat_g", 0.0).toFloat().coerceAtLeast(0f)
                    )
                )
            }
            Result.success(MealPhotoAnalysis(summary = summary, items = items, usedAi = true))
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Could not reach AI photo scanner right now — try again online or describe your meal below."))
        }
    }
}

/**
 * Grounded zero-cost on-device assistant that reads your live Health Buddy logs
 * so Coach always feels smart, personal, and genuinely helpful — even offline.
 */
object OfflineWellnessCoach {
    fun answer(question: String, s: CoachDailySnapshot): Pair<String, String> = answerInternal(question.lowercase(), s) to ""

    private fun answerInternal(q: String, s: CoachDailySnapshot): String {
        val kcalLeft = max(0, s.caloriesGoal - s.caloriesConsumed)
        val proteinLeft = max(0, s.proteinGoal - s.proteinConsumed)
        val waterLeft = max(0, s.waterGoalMl - s.waterMl)

        return when {
            q.contains("protein") || q.contains("eat") || q.contains("meal") || q.contains("hungry") || q.contains("dinner") || q.contains("lunch") -> {
                val suggestions = s.mealBowls
                    .filter { kcalLeft <= 120 || it.calories <= kcalLeft + 120 }
                    .sortedByDescending { it.proteinG }
                    .take(3)
                    .ifEmpty { s.mealBowls.sortedByDescending { it.proteinG }.take(3) }
                buildString {
                    appendLine("You have **$kcalLeft kcal** and **$proteinLeft g protein** left today.")
                    if (suggestions.isNotEmpty()) {
                        appendLine("\nGreat Indian options from your library:")
                        suggestions.forEach { b ->
                            appendLine("• ${b.name} — ${b.calories} kcal, ${b.proteinG.roundToInt()} g P")
                        }
                    }
                    append("\nTip: pair your next meal with curd, boiled eggs, paneer, or soya chunks for an easy protein bump.")
                }
            }

            q.contains("skin") || q.contains("retinol") || q.contains("vitamin c") || q.contains("clash") || q.contains("routine") -> {
                if (s.skincareCount == 0) {
                    "Your skincare checklist is empty right now. Open **Skin** and pick a 1-tap starter routine (*Simple 3-Step*, *Glow & Clarity*, or *Acne Care*) — keep sunscreen (SPF 50) for mornings!\n\n*Not medical advice — consult a dermatologist for persistent issues.*"
                } else if (s.skincareConflicts.isEmpty()) {
                    "Your routine (${s.skincareCount} products) looks gentle with **zero harsh active clashes** detected.\n\nKeep strong actives like retinoids at night, seal with moisturizer, and wear SPF 50 daily.\n\n*Not medical advice — see a dermatologist for reactions.*"
                } else {
                    buildString {
                        appendLine("Heads-up: I spotted **${s.skincareConflicts.size} possible active clash(es)**:")
                        s.skincareConflicts.take(3).forEach { c ->
                            appendLine("• ${c.firstProduct} + ${c.secondProduct} — try alternating nights.")
                        }
                        append("\n*Educational check only — consult a dermatologist for prescriptions or irritation.*")
                    }
                }
            }

            q.contains("gym") || q.contains("workout") || q.contains("train") || q.contains("streak") || q.contains("exercise") -> {
                buildString {
                    appendLine("You've logged **${s.gymSessionsThisWeek} gym session(s)** in the last 7 days (${s.gymDaysTotal} total recorded days).")
                    append(
                        when {
                            s.gymSessionsThisWeek >= 4 -> "\nAwesome consistency! Prioritize sleep (${"%.1f".format(s.sleepHours)} h logged) and protein so recovery keeps up."
                            s.gymSessionsThisWeek in 1..3 -> "\nSolid momentum! Even a short 30-min session or quick visit check-in keeps your streak rolling."
                            else -> "\nReady for a fresh start? Head to **Train → Sessions** to check in or start a Push / Pull / Leg routine."
                        }
                    )
                }
            }

            q.contains("water") || q.contains("sleep") || q.contains("hydrat") || q.contains("tired") || q.contains("recovery") -> {
                buildString {
                    appendLine("• **Water:** ${s.waterMl} / ${s.waterGoalMl} ml (${if (waterLeft == 0) "goal hit!" else "$waterLeft ml to go"})")
                    appendLine("• **Sleep:** ${"%.1f".format(s.sleepHours)} hrs logged")
                    appendLine("• **Steps:** ${s.stepsToday} / ${s.stepGoal}")
                    append(
                        if (waterLeft > 500) "\nEasy win: grab a 250–500 ml glass now and update it in **Hydration & Meal Bowls**."
                        else "\nHydration looks strong — aim for 7–8.5 hrs of sleep tonight for best recovery."
                    )
                }
            }

            q.contains("supp") || q.contains("vitamin") || q.contains("creatine") || q.contains("magnesium") -> {
                "You've checked off **${s.supplementsTaken} of ${s.supplementsTotal} supplements** today.\n\nOpen **Supps** for quick NIH reference summaries on Vitamin D, Magnesium, Creatine, Omega-3, Iron, B12, Zinc, and Calcium.\n\n*Not medical advice — talk to a doctor before changing doses.*"
            }

            else -> {
                buildString {
                    appendLine("Here's your live **Health Buddy** snapshot:")
                    appendLine("• **Meals:** ${s.caloriesConsumed} / ${s.caloriesGoal} kcal ($kcalLeft left) · ${s.proteinConsumed}/${s.proteinGoal} g protein")
                    appendLine("• **Movement:** ${s.stepsToday} steps · ${s.gymSessionsThisWeek} gym days this week")
                    appendLine("• **Hydration & Sleep:** ${s.waterMl}/${s.waterGoalMl} ml · ${"%.1f".format(s.sleepHours)} h sleep")
                    appendLine("• **Routine:** ${s.supplementsTaken}/${s.supplementsTotal} supps · ${if (s.skincareConflicts.isEmpty()) "skin routine gentle" else "${s.skincareConflicts.size} skin clash(es)"}")
                    append("\nAsk me about *protein meal ideas*, *gym progress*, *skincare*, or *water & sleep*!")
                }
            }
        }
    }
}
