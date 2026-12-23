package com.fitfuel.app.data.remote

import com.fitfuel.app.data.FoodItem
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.HttpClient
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import kotlin.math.roundToInt

object UsdaFdcClient {
    private const val BASE_URL = "https://api.nal.usda.gov/fdc/v1"

    fun searchFoods(query: String, apiKey: String): ApiResult<List<FoodItem>> {
        val clean = query.trim()
        if (clean.isEmpty()) return ApiResult.InvalidCode("Enter a food name to search USDA FoodData Central.")
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val key = apiKey.ifBlank { "DEMO_KEY" }
        val url = "$BASE_URL/foods/search?query=$encoded&pageSize=12&api_key=${URLEncoder.encode(key, "UTF-8")}"
        return when (val res = HttpClient.get(url)) {
            is ApiResult.Success -> parseFoodsJson(res.data)
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    /**
     * Parses USDA FoodData Central JSON responses AND bulk Foundation / SR Legacy /
     * Survey (FNDDS) / Branded Foods JSON files.
     */
    fun parseFoodsJson(rawJson: String): ApiResult<List<FoodItem>> {
        return try {
            val trimmed = rawJson.trim()
            val array: JSONArray = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                val root = JSONObject(trimmed)
                when {
                    root.has("foods") -> root.getJSONArray("foods")
                    root.has("FoundationFoods") -> root.getJSONArray("FoundationFoods")
                    root.has("SRLegacyFoods") -> root.getJSONArray("SRLegacyFoods")
                    root.has("SurveyFoods") -> root.getJSONArray("SurveyFoods")
                    root.has("BrandedFoods") -> root.getJSONArray("BrandedFoods")
                    else -> return ApiResult.Error("Unrecognized USDA JSON format (expected foods array).")
                }
            }
            val list = mutableListOf<FoodItem>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val desc = obj.optString("description").trim()
                if (desc.isEmpty()) continue
                val fdcId = obj.optLong("fdcId", 0L).let { if (it == 0L) "" else it.toString() }
                val dataType = obj.optString("dataType", "USDA").ifBlank { "USDA" }
                val nutrients = obj.optJSONArray("foodNutrients") ?: JSONArray()

                var kcal = 0f
                var protein = 0f
                var carbs = 0f
                var fat = 0f
                val micros = JSONObject()

                for (n in 0 until nutrients.length()) {
                    val nut = nutrients.optJSONObject(n) ?: continue
                    val nested = nut.optJSONObject("nutrient")
                    val name = nut.optString("nutrientName").ifBlank { nested?.optString("name").orEmpty() }
                    val unit = nut.optString("unitName").ifBlank { nested?.optString("unitName").orEmpty() }
                    val value = when {
                        nut.has("value") && !nut.isNull("value") -> nut.optDouble("value", 0.0)
                        nut.has("amount") && !nut.isNull("amount") -> nut.optDouble("amount", 0.0)
                        else -> 0.0
                    }.toFloat()

                    val lower = name.lowercase()
                    when {
                        lower == "energy" && (unit.equals("KCAL", ignoreCase = true) || unit.isBlank()) -> kcal = value
                        lower.startsWith("protein") -> protein = value
                        lower.startsWith("carbohydrate") -> carbs = value
                        lower.startsWith("total lipid") -> fat = value
                        value > 0f && name.isNotBlank() && micros.length() < 8 -> {
                            micros.put(name, "${trimOne(value)} $unit".trim())
                        }
                    }
                }

                list.add(
                    FoodItem(
                        name = desc,
                        category = "USDA $dataType",
                        servingLabel = "100 g",
                        servingGrams = 100f,
                        calories = kcal.roundToInt(),
                        proteinG = protein,
                        carbsG = carbs,
                        fatG = fat,
                        isCustom = false,
                        source = "usda_fdc",
                        externalId = fdcId,
                        servingUnit = "g",
                        micronutrientsJson = if (micros.length() > 0) micros.toString() else ""
                    )
                )
            }
            if (list.isEmpty()) ApiResult.InvalidCode("No valid foods found in USDA JSON.")
            else ApiResult.Success(list)
        } catch (e: Exception) {
            ApiResult.Error("Failed to parse USDA JSON: ${e.message ?: "invalid format"}")
        }
    }

    /**
     * Parses a simple CSV import: name,calories,protein_g,carbs_g,fat_g[,category]
     */
    fun parseFoodsCsv(rawCsv: String): ApiResult<List<FoodItem>> {
        return try {
            val lines = rawCsv.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
            if (lines.size < 2) return ApiResult.InvalidCode("CSV needs a header row plus at least one food row.")
            val result = mutableListOf<FoodItem>()
            lines.drop(1).forEach { line ->
                val cols = splitCsvLine(line)
                if (cols.size >= 5) {
                    val name = cols[0].trim()
                    if (name.isNotEmpty()) {
                        result.add(
                            FoodItem(
                                name = name,
                                category = cols.getOrNull(5)?.trim().orEmpty().ifEmpty { "USDA CSV" },
                                servingLabel = "100 g",
                                servingGrams = 100f,
                                calories = cols[1].toFloatOrNull()?.roundToInt() ?: 0,
                                proteinG = cols[2].toFloatOrNull() ?: 0f,
                                carbsG = cols[3].toFloatOrNull() ?: 0f,
                                fatG = cols[4].toFloatOrNull() ?: 0f,
                                source = "usda_fdc"
                            )
                        )
                    }
                }
            }
            if (result.isEmpty()) ApiResult.InvalidCode("No valid food rows found in CSV.")
            else ApiResult.Success(result)
        } catch (e: Exception) {
            ApiResult.Error("Failed to parse CSV: ${e.message ?: "invalid format"}")
        }
    }

    private fun splitCsvLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    out.add(cur.toString())
                    cur.clear()
                }
                else -> cur.append(ch)
            }
        }
        out.add(cur.toString())
        return out
    }

    private fun trimOne(v: Float): String =
        if (v % 1f == 0f) v.toInt().toString() else String.format(java.util.Locale.US, "%.1f", v)
}
