package com.fitfuel.app.data.remote

import com.fitfuel.app.data.FoodItem
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.HttpClient
import com.fitfuel.app.data.core.validateBarcode
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

object OpenFoodFactsClient {
    fun lookupBarcode(rawBarcode: String, userAgent: String): ApiResult<Pair<FoodItem, String>> {
        val valid = when (val check = validateBarcode(rawBarcode)) {
            is ApiResult.Success -> check.data
            is ApiResult.InvalidCode -> return check
            else -> return ApiResult.InvalidCode("Invalid barcode.")
        }
        val url = "https://world.openfoodfacts.org/api/v2/product/$valid.json"
        return when (val res = HttpClient.get(url, mapOf("User-Agent" to userAgent))) {
            is ApiResult.Success -> parseProductResponse(res.data, valid).let { parsed ->
                when (parsed) {
                    is ApiResult.Success -> ApiResult.Success(parsed.data to res.data)
                    is ApiResult.InvalidCode -> parsed
                    is ApiResult.Offline -> parsed
                    is ApiResult.RateLimited -> parsed
                    is ApiResult.Error -> parsed
                }
            }
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    /**
     * Handles Open Food Facts responses including invalid/missing barcodes such as:
     * {"code":"","status":0,"status_verbose":"no code or invalid code"}
     */
    fun parseProductResponse(rawJson: String, fallbackBarcode: String = ""): ApiResult<FoodItem> {
        return try {
            val root = JSONObject(rawJson)
            val status = root.optInt("status", 0)
            val verbose = root.optString("status_verbose", "product not found")
            if (status == 0 || !root.has("product")) {
                return ApiResult.InvalidCode(
                    "Open Food Facts: $verbose. Use manual entry or search homemade/USDA foods instead.",
                    root.optString("code", fallbackBarcode)
                )
            }
            val product = root.getJSONObject("product")
            val name = product.optString("product_name").trim().ifEmpty { "Packaged Food" }
            val brand = product.optString("brands").trim()
            val displayName = if (brand.isNotEmpty() && !name.contains(brand, ignoreCase = true)) "$brand $name" else name
            val nutriments = product.optJSONObject("nutriments") ?: JSONObject()

            val kcal = nutriments.optDouble("energy-kcal_100g", nutriments.optDouble("energy-kcal", 0.0)).toFloat()
            val protein = nutriments.optDouble("proteins_100g", nutriments.optDouble("proteins", 0.0)).toFloat()
            val carbs = nutriments.optDouble("carbohydrates_100g", nutriments.optDouble("carbohydrates", 0.0)).toFloat()
            val fat = nutriments.optDouble("fat_100g", nutriments.optDouble("fat", 0.0)).toFloat()

            val nutriscore = product.optString("nutriscore_grade", "").uppercase()
            val novaGroup = product.optInt("nova_group", 0)
            val additives = joinCleanTags(product.optJSONArray("additives_tags"))
            val allergens = joinCleanTags(product.optJSONArray("allergens_tags"))
            val servingSize = product.optString("serving_size", "").ifBlank { "100 g" }

            ApiResult.Success(
                FoodItem(
                    name = displayName,
                    category = "Packaged (OFF)",
                    servingLabel = "100 g (pkg: $servingSize)",
                    servingGrams = 100f,
                    calories = kcal.roundToInt(),
                    proteinG = protein,
                    carbsG = carbs,
                    fatG = fat,
                    source = "off",
                    externalId = root.optString("code", fallbackBarcode),
                    nutriscore = nutriscore,
                    novaGroup = novaGroup,
                    additives = additives,
                    allergens = allergens,
                    barcode = root.optString("code", fallbackBarcode)
                )
            )
        } catch (e: Exception) {
            ApiResult.Error("Malformed Open Food Facts response: ${e.message ?: "parse error"}")
        }
    }

    private fun joinCleanTags(arr: JSONArray?): String {
        if (arr == null) return ""
        val items = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val tag = arr.optString(i).substringAfter(':').replace('-', ' ').trim()
            if (tag.isNotEmpty()) items.add(tag)
        }
        return items.joinToString(", ")
    }
}
