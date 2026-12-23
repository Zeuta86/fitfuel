package com.fitfuel.app.data.remote

import com.fitfuel.app.data.ExerciseItem
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.HttpClient
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

object ExerciseDatasetAdapters {

    const val REPDB_ATTRIBUTION = "RepDB Free Exercise Dataset (https://repdb.app)"

    fun parseRepDbJson(rawJson: String): ApiResult<List<ExerciseItem>> {
        return try {
            val trimmed = rawJson.trim()
            val attribution: String
            val arr: JSONArray
            if (trimmed.startsWith("[")) {
                attribution = REPDB_ATTRIBUTION
                arr = JSONArray(trimmed)
            } else {
                val root = JSONObject(trimmed)
                attribution = root.optString("attribution").ifBlank { REPDB_ATTRIBUTION }
                arr = root.optJSONArray("exercises") ?: return ApiResult.Error("RepDB JSON missing 'exercises' array.")
            }
            val list = mutableListOf<ExerciseItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                if (name.isEmpty()) continue
                val primary = joinArray(obj.optJSONArray("primaryMuscles")).ifBlank { obj.optString("target", "Other") }
                val secondary = joinArray(obj.optJSONArray("secondaryMuscles"))
                val equip = obj.optString("equipment", "Bodyweight").ifBlank { "Bodyweight" }
                val instructions = when {
                    obj.optJSONArray("instructions") != null -> joinArray(obj.optJSONArray("instructions"), "\n")
                    else -> obj.optString("instructions", "")
                }
                list.add(
                    ExerciseItem(
                        name = name,
                        muscleGroup = primary.substringBefore(",").trim().ifEmpty { "Other" },
                        equipment = equip,
                        source = "repdb",
                        externalId = obj.optString("id", name.lowercase().replace(" ", "_")),
                        secondaryMuscles = secondary,
                        instructions = instructions,
                        imageRef = obj.optString("image", ""),
                        attribution = attribution
                    )
                )
            }
            if (list.isEmpty()) ApiResult.InvalidCode("No exercises found in RepDB file.")
            else ApiResult.Success(list)
        } catch (e: Exception) {
            ApiResult.Error("RepDB parse error: ${e.message ?: "invalid JSON"}")
        }
    }

    fun parseMoveKitJson(rawJson: String): ApiResult<List<ExerciseItem>> {
        return try {
            val trimmed = rawJson.trim()
            val arr = if (trimmed.startsWith("[")) JSONArray(trimmed) else JSONObject(trimmed).getJSONArray("exercises")
            val list = mutableListOf<ExerciseItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                if (name.isEmpty()) continue
                list.add(
                    ExerciseItem(
                        name = name,
                        muscleGroup = obj.optString("muscle_group", obj.optString("muscleGroup", "Other")),
                        equipment = obj.optString("equipment", "Other"),
                        source = "movekit",
                        externalId = obj.optString("id", ""),
                        aliases = joinArray(obj.optJSONArray("aliases")),
                        instructions = obj.optString("instructions", ""),
                        mediaUrl = obj.optString("video_url", obj.optString("videoUrl", "")),
                        attribution = "MoveKit Open Exercise Database"
                    )
                )
            }
            if (list.isEmpty()) ApiResult.InvalidCode("No exercises found in MoveKit JSON.")
            else ApiResult.Success(list)
        } catch (e: Exception) {
            ApiResult.Error("MoveKit JSON parse error: ${e.message ?: "invalid JSON"}")
        }
    }

    /**
     * Parses MoveKit CSV format: name,muscle_group,equipment,aliases,video_url,instructions
     */
    fun parseMoveKitCsv(rawCsv: String): ApiResult<List<ExerciseItem>> {
        return try {
            val lines = rawCsv.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
            if (lines.size < 2) return ApiResult.InvalidCode("CSV needs a header and at least one exercise row.")
            val list = mutableListOf<ExerciseItem>()
            lines.drop(1).forEach { line ->
                val cols = line.split(",")
                if (cols.size >= 3) {
                    val name = cols[0].trim().removeSurrounding("\"")
                    if (name.isNotEmpty()) {
                        list.add(
                            ExerciseItem(
                                name = name,
                                muscleGroup = cols[1].trim().removeSurrounding("\"").ifEmpty { "Other" },
                                equipment = cols[2].trim().removeSurrounding("\"").ifEmpty { "Other" },
                                source = "movekit",
                                aliases = cols.getOrNull(3)?.trim()?.removeSurrounding("\"").orEmpty(),
                                mediaUrl = cols.getOrNull(4)?.trim()?.removeSurrounding("\"").orEmpty(),
                                instructions = cols.getOrNull(5)?.trim()?.removeSurrounding("\"").orEmpty(),
                                attribution = "MoveKit Open Exercise Database"
                            )
                        )
                    }
                }
            }
            if (list.isEmpty()) ApiResult.InvalidCode("No valid exercise rows in CSV.")
            else ApiResult.Success(list)
        } catch (e: Exception) {
            ApiResult.Error("MoveKit CSV parse error: ${e.message ?: "invalid CSV"}")
        }
    }

    /**
     * Optional self-hosted ExerciseDB adapter (AGPL-3.0).
     * Never hits rate-limited public playground endpoints; requires user-configured base URL.
     */
    fun fetchSelfHostedExerciseDb(baseUrl: String, query: String): ApiResult<List<ExerciseItem>> {
        val cleanBase = baseUrl.trim().trimEnd('/')
        if (cleanBase.isEmpty()) {
            return ApiResult.InvalidCode("No self-hosted ExerciseDB URL set in API Settings. Import static JSON or configure your server URL.")
        }
        val encoded = URLEncoder.encode(query.trim(), "UTF-8")
        val url = if (encoded.isEmpty()) "$cleanBase/api/v1/exercises?limit=25"
        else "$cleanBase/api/v1/exercises/search?q=$encoded&limit=25"
        return when (val res = HttpClient.get(url)) {
            is ApiResult.Success -> parseExerciseDbJson(res.data)
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    fun parseExerciseDbJson(rawJson: String): ApiResult<List<ExerciseItem>> {
        return try {
            val trimmed = rawJson.trim()
            val arr = if (trimmed.startsWith("[")) {
                JSONArray(trimmed)
            } else {
                val root = JSONObject(trimmed)
                root.optJSONArray("data") ?: root.optJSONArray("exercises")
                    ?: return ApiResult.Error("Unrecognized ExerciseDB JSON format.")
            }
            val list = mutableListOf<ExerciseItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name").trim()
                if (name.isEmpty()) continue
                val target = joinArray(obj.optJSONArray("targetMuscles")).ifBlank { obj.optString("target", "Other") }
                val secondary = joinArray(obj.optJSONArray("secondaryMuscles"))
                val equip = joinArray(obj.optJSONArray("equipments")).ifBlank { obj.optString("equipment", "Other") }
                val instructions = joinArray(obj.optJSONArray("instructions"), "\n")
                list.add(
                    ExerciseItem(
                        name = name,
                        muscleGroup = target.substringBefore(",").trim().ifEmpty { "Other" },
                        equipment = equip.substringBefore(",").trim().ifEmpty { "Other" },
                        source = "exercisedb",
                        externalId = obj.optString("exerciseId", obj.optString("id", "")),
                        secondaryMuscles = secondary,
                        instructions = instructions,
                        mediaUrl = obj.optString("gifUrl", obj.optString("videoUrl", "")),
                        attribution = "Self-hosted ExerciseDB (AGPL-3.0)"
                    )
                )
            }
            if (list.isEmpty()) ApiResult.InvalidCode("No exercises found in ExerciseDB payload.")
            else ApiResult.Success(list)
        } catch (e: Exception) {
            ApiResult.Error("ExerciseDB parse error: ${e.message ?: "invalid JSON"}")
        }
    }

    private fun joinArray(arr: JSONArray?, sep: String = ", "): String {
        if (arr == null) return ""
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val v = arr.optString(i).trim()
            if (v.isNotEmpty()) out.add(v)
        }
        return out.joinToString(sep)
    }
}
