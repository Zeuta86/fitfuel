package com.fitfuel.app.data.remote

import com.fitfuel.app.data.FoodItem
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.HttpClient
import com.fitfuel.app.data.core.validateBarcode
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import kotlin.math.roundToInt

object OpenFoodFactsClient {
    /**
     * Tries global v2, India mirror v2, and v0 fallback for maximum coverage
     * (especially Indian 890... packaged food barcodes).
     */
    fun lookupBarcode(rawBarcode: String, userAgent: String): ApiResult<Pair<FoodItem, String>> {
        val valid = when (val check = validateBarcode(rawBarcode)) {
            is ApiResult.Success -> check.data
            is ApiResult.InvalidCode -> return check
            else -> return ApiResult.InvalidCode("Invalid barcode.")
        }
        val headers = mapOf("User-Agent" to userAgent)
        val endpoints = listOf(
            "https://world.openfoodfacts.org/api/v2/product/$valid.json",
            "https://in.openfoodfacts.org/api/v2/product/$valid.json",
            "https://world.openfoodfacts.org/api/v0/product/$valid.json"
        )
        var lastFailure: ApiResult<Nothing> = ApiResult.InvalidCode("Product not found for barcode $valid.")
        for (url in endpoints) {
            when (val res = HttpClient.get(url, headers)) {
                is ApiResult.Success -> {
                    when (val parsed = parseProductResponse(res.data, valid)) {
                        is ApiResult.Success -> return ApiResult.Success(parsed.data to res.data)
                        is ApiResult.InvalidCode -> lastFailure = parsed
                        is ApiResult.Offline -> lastFailure = parsed
                        is ApiResult.RateLimited -> return parsed
                        is ApiResult.Error -> lastFailure = parsed
                    }
                }
                is ApiResult.Offline -> return res
                is ApiResult.RateLimited -> return res
                is ApiResult.InvalidCode -> lastFailure = res
                is ApiResult.Error -> lastFailure = res
            }
        }
        return lastFailure
    }

    /**
     * Fallback search by brand or product name when barcode scan misses.
     */
    fun searchByName(query: String, userAgent: String): ApiResult<List<FoodItem>> {
        val clean = query.trim()
        if (clean.isEmpty()) return ApiResult.InvalidCode("Type a product or brand name to search.")
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val url = "https://world.openfoodfacts.org/cgi/search.pl?search_terms=$encoded&search_simple=1&action=process&json=1&page_size=12"
        return when (val res = HttpClient.get(url, mapOf("User-Agent" to userAgent))) {
            is ApiResult.Success -> parseSearchResponse(res.data)
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    private fun parseSearchResponse(rawJson: String): ApiResult<List<FoodItem>> {
        return try {
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("products") ?: JSONArray()
            val list = mutableListOf<FoodItem>()
            for (i in 0 until arr.length()) {
                val p = arr.optJSONObject(i) ?: continue
                val item = parseProductObject(p, p.optString("code"))
                if (item != null && item.name.isNotBlank()) list.add(item)
            }
            if (list.isEmpty()) ApiResult.InvalidCode("No packaged foods found matching that name.")
            else ApiResult.Success(list)
        } catch (e: Exception) {
            ApiResult.Error("Could not read search results.")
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
                    "Open Food Facts: $verbose. Try searching by name or add it manually.",
                    root.optString("code", fallbackBarcode)
                )
            }
            val item = parseProductObject(root.getJSONObject("product"), root.optString("code", fallbackBarcode))
                ?: return ApiResult.InvalidCode("Product record is incomplete — try searching by name.")
            ApiResult.Success(item)
        } catch (e: Exception) {
            ApiResult.Error("Malformed Open Food Facts response: ${e.message ?: "parse error"}")
        }
    }

    private fun parseProductObject(product: JSONObject, code: String): FoodItem? {
        val name = product.optString("product_name")
            .ifBlank { product.optString("product_name_en") }
            .ifBlank { product.optString("generic_name") }
            .trim()
        if (name.isEmpty()) return null
        val brand = product.optString("brands").substringBefore(",").trim()
        val displayName = if (brand.isNotEmpty() && !name.contains(brand, ignoreCase = true)) "$brand $name" else name
        val nutriments = product.optJSONObject("nutriments") ?: JSONObject()

        // Prefer energy-kcal_100g; gracefully convert energy_100g (kJ) -> kcal if needed
        val kcalRaw = when {
            nutriments.has("energy-kcal_100g") && !nutriments.isNull("energy-kcal_100g") ->
                nutriments.optDouble("energy-kcal_100g", 0.0)
            nutriments.has("energy-kcal") && !nutriments.isNull("energy-kcal") ->
                nutriments.optDouble("energy-kcal", 0.0)
            nutriments.has("energy_100g") && !nutriments.isNull("energy_100g") ->
                nutriments.optDouble("energy_100g", 0.0) / 4.184
            nutriments.has("energy-kcal_serving") && !nutriments.isNull("energy-kcal_serving") ->
                nutriments.optDouble("energy-kcal_serving", 0.0)
            else -> 0.0
        }.toFloat()

        val protein = nutriments.optDouble("proteins_100g", nutriments.optDouble("proteins", 0.0)).toFloat()
        val carbs = nutriments.optDouble("carbohydrates_100g", nutriments.optDouble("carbohydrates", 0.0)).toFloat()
        val fat = nutriments.optDouble("fat_100g", nutriments.optDouble("fat", 0.0)).toFloat()

        val nutriscore = product.optString("nutriscore_grade", "").uppercase()
        val novaGroup = product.optInt("nova_group", 0)
        val additives = joinCleanTags(product.optJSONArray("additives_tags"))
        val allergens = joinCleanTags(product.optJSONArray("allergens_tags"))
        val servingSize = product.optString("serving_size", "").ifBlank { "100 g" }

        return FoodItem(
            name = displayName,
            category = "Packaged (OFF)",
            servingLabel = "100 g (pkg: $servingSize)",
            servingGrams = 100f,
            calories = kcalRaw.roundToInt(),
            proteinG = protein,
            carbsG = carbs,
            fatG = fat,
            source = "off",
            externalId = code,
            nutriscore = nutriscore,
            novaGroup = novaGroup,
            additives = additives,
            allergens = allergens,
            barcode = code
        )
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
