package com.fitfuel.app.data.remote

import com.fitfuel.app.data.SkincareProduct
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.HttpClient
import com.fitfuel.app.data.core.validateBarcode
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

object OpenBeautyFactsClient {
    fun lookupBarcode(rawBarcode: String, userAgent: String): ApiResult<SkincareProduct> {
        val valid = when (val check = validateBarcode(rawBarcode)) {
            is ApiResult.Success -> check.data
            is ApiResult.InvalidCode -> return check
            else -> return ApiResult.InvalidCode("Invalid barcode.")
        }
        val headers = mapOf("User-Agent" to userAgent)
        val endpoints = listOf(
            "https://world.openbeautyfacts.org/api/v2/product/$valid.json",
            "https://world.openbeautyfacts.org/api/v0/product/$valid.json"
        )
        var lastFailure: ApiResult<Nothing> = ApiResult.InvalidCode("Product not found for barcode $valid.")
        for (url in endpoints) {
            when (val res = HttpClient.get(url, headers)) {
                is ApiResult.Success -> {
                    when (val parsed = parseProductResponse(res.data, valid)) {
                        is ApiResult.Success -> return parsed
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

    fun searchByName(query: String, userAgent: String): ApiResult<List<SkincareProduct>> {
        val clean = query.trim()
        if (clean.isEmpty()) return ApiResult.InvalidCode("Type a product name to search.")
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val url = "https://world.openbeautyfacts.org/cgi/search.pl?search_terms=$encoded&search_simple=1&action=process&json=1&page_size=10"
        return when (val res = HttpClient.get(url, mapOf("User-Agent" to userAgent))) {
            is ApiResult.Success -> try {
                val arr = JSONObject(res.data).optJSONArray("products") ?: JSONArray()
                val out = mutableListOf<SkincareProduct>()
                for (i in 0 until arr.length()) {
                    val p = arr.optJSONObject(i) ?: continue
                    val inci = extractInci(p)
                    val name = extractName(p)
                    if (name.isNotBlank() && inci.isNotBlank()) {
                        out.add(
                            SkincareProduct(
                                barcode = p.optString("code"),
                                brand = p.optString("brands").substringBefore(",").trim(),
                                name = name,
                                inciRaw = inci,
                                allergens = joinCleanTags(p.optJSONArray("allergens_tags")),
                                labels = joinCleanTags(p.optJSONArray("labels_tags")),
                                source = "obf",
                                routineSlot = "PM"
                            )
                        )
                    }
                }
                if (out.isEmpty()) ApiResult.InvalidCode("No products with ingredient lists found.")
                else ApiResult.Success(out)
            } catch (_: Exception) {
                ApiResult.Error("Could not read skincare search results.")
            }
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    fun parseProductResponse(rawJson: String, fallbackBarcode: String = ""): ApiResult<SkincareProduct> {
        return try {
            val root = JSONObject(rawJson)
            val status = root.optInt("status", 0)
            val verbose = root.optString("status_verbose", "product not found")
            if (status == 0 || !root.has("product")) {
                return ApiResult.InvalidCode(
                    "Open Beauty Facts: $verbose. Paste the ingredient list below instead.",
                    root.optString("code", fallbackBarcode)
                )
            }
            val product = root.getJSONObject("product")
            val name = extractName(product).ifEmpty { "Skincare Product" }
            val brand = product.optString("brands").substringBefore(",").trim()
            val inci = extractInci(product)
            if (inci.isEmpty()) {
                return ApiResult.InvalidCode(
                    "Found \"$name\", but ingredients are missing online. Paste them from the bottle below.",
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

    private fun extractName(product: JSONObject): String =
        product.optString("product_name").ifBlank { product.optString("product_name_en") }.trim()

    private fun extractInci(product: JSONObject): String =
        product.optString("ingredients_text")
            .ifBlank { product.optString("ingredients_text_en") }
            .ifBlank { product.optString("ingredients_text_with_allergens") }
            .trim()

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
