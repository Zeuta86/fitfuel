package com.fitfuel.app.data.remote

import com.fitfuel.app.data.SkincareProduct
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.HttpClient
import com.fitfuel.app.data.core.validateBarcode
import org.json.JSONArray
import org.json.JSONObject

object OpenBeautyFactsClient {
    fun lookupBarcode(rawBarcode: String, userAgent: String): ApiResult<SkincareProduct> {
        val valid = when (val check = validateBarcode(rawBarcode)) {
            is ApiResult.Success -> check.data
            is ApiResult.InvalidCode -> return check
            else -> return ApiResult.InvalidCode("Invalid barcode.")
        }
        val url = "https://world.openbeautyfacts.org/api/v2/product/$valid.json"
        return when (val res = HttpClient.get(url, mapOf("User-Agent" to userAgent))) {
            is ApiResult.Success -> parseProductResponse(res.data, valid)
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    /**
     * Handles Open Beauty Facts responses including invalid/missing barcodes such as:
     * {"code":"","status":0,"status_verbose":"no code or invalid code"}
     */
    fun parseProductResponse(rawJson: String, fallbackBarcode: String = ""): ApiResult<SkincareProduct> {
        return try {
            val root = JSONObject(rawJson)
            val status = root.optInt("status", 0)
            val verbose = root.optString("status_verbose", "product not found")
            if (status == 0 || !root.has("product")) {
                return ApiResult.InvalidCode(
                    "Open Beauty Facts: $verbose. Paste the INCI ingredient list or OCR text below instead.",
                    root.optString("code", fallbackBarcode)
                )
            }
            val product = root.getJSONObject("product")
            val name = product.optString("product_name").trim().ifEmpty { "Skincare Product" }
            val brand = product.optString("brands").trim()
            val inci = product.optString("ingredients_text").trim()
            if (inci.isEmpty()) {
                return ApiResult.InvalidCode(
                    "Found \"$name\" but INCI ingredient text is missing on Open Beauty Facts. Paste the label ingredients below.",
                    root.optString("code", fallbackBarcode)
                )
            }
            ApiResult.Success(
                SkincareProduct(
                    barcode = root.optString("code", fallbackBarcode),
                    brand = brand,
                    name = name,
                    inciRaw = inci,
                    allergens = joinCleanTags(product.optJSONArray("allergens_tags")),
                    labels = joinCleanTags(product.optJSONArray("labels_tags")),
                    source = "obf",
                    routineSlot = "PM"
                )
            )
        } catch (e: Exception) {
            ApiResult.Error("Malformed Open Beauty Facts response: ${e.message ?: "parse error"}")
        }
    }

    /**
     * Optional importer for filtered Open Beauty Facts JSONL bulk dumps (1 JSON object per line).
     */
    fun parseBulkDumpJsonl(rawJsonl: String, maxItems: Int = 50): ApiResult<List<SkincareProduct>> {
        return try {
            val items = mutableListOf<SkincareProduct>()
            rawJsonl.lineSequence()
                .map { it.trim() }
                .filter { it.startsWith("{") }
                .take(maxItems * 2)
                .forEach { line ->
                    if (items.size >= maxItems) return@forEach
                    val obj = JSONObject(line)
                    val wrapped = if (obj.has("product")) obj else JSONObject().put("status", 1).put("product", obj)
                    val res = parseProductResponse(wrapped.toString())
                    if (res is ApiResult.Success) items.add(res.data)
                }
            if (items.isEmpty()) ApiResult.InvalidCode("No products with INCI lists found in dump.")
            else ApiResult.Success(items)
        } catch (e: Exception) {
            ApiResult.Error("Failed to parse OBF dump: ${e.message ?: "invalid JSONL"}")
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
