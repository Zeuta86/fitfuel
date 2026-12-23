package com.fitfuel.app.data.remote

import com.fitfuel.app.data.DsldLabelRecord
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.HttpClient
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder

object NihDsldClient {
    /**
     * Searches NIH Dietary Supplement Label Database (DSLD v9).
     * Returned records represent U.S.-marketed reference labels.
     */
    fun searchLabels(query: String): ApiResult<List<DsldLabelRecord>> {
        val clean = query.trim()
        if (clean.isEmpty()) return ApiResult.InvalidCode("Enter a supplement name to search NIH DSLD.")
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val url = "https://api.ods.od.nih.gov/dsld/v9/search-filter?q=$encoded&size=10"
        return when (val res = HttpClient.get(url)) {
            is ApiResult.Success -> parseSearchJson(res.data)
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    fun parseSearchJson(rawJson: String): ApiResult<List<DsldLabelRecord>> {
        return try {
            val root = JSONObject(rawJson)
            val arr: JSONArray = root.optJSONArray("hits")
                ?: root.optJSONArray("results")
                ?: JSONArray()
            val list = mutableListOf<DsldLabelRecord>()
            for (i in 0 until arr.length()) {
                val outer = arr.optJSONObject(i) ?: continue
                val obj = outer.optJSONObject("_source") ?: outer
                val id = outer.optString("_id").ifBlank { obj.optString("id", "dsld_$i") }
                val productName = obj.optString("fullName").ifBlank { obj.optString("productName", "") }.trim()
                if (productName.isEmpty()) continue
                val brand = obj.optString("brandName", "").trim()
                val serving = obj.optString("servingSize", "").ifBlank {
                    obj.optJSONArray("servingSizes")?.optJSONObject(0)?.let { s ->
                        "${s.optString("quantity")} ${s.optString("unit")}".trim()
                    }.orEmpty()
                }
                val ingredients = parseIngredients(obj.optJSONArray("ingredientRows"))
                val statements = parseStatements(obj.optJSONArray("statements"))
                list.add(
                    DsldLabelRecord(
                        id = id,
                        productName = productName,
                        brand = brand,
                        servingSize = serving.ifBlank { "See label" },
                        ingredientsSummary = ingredients,
                        statements = statements,
                        isUsMarketed = true
                    )
                )
            }
            if (list.isEmpty()) ApiResult.InvalidCode("No matching U.S. reference labels found in NIH DSLD.")
            else ApiResult.Success(list)
        } catch (e: Exception) {
            ApiResult.Error("NIH DSLD parse error: ${e.message ?: "invalid JSON"}")
        }
    }

    private fun parseIngredients(arr: JSONArray?): String {
        if (arr == null || arr.length() == 0) return "Ingredient list not included in summary."
        val parts = mutableListOf<String>()
        for (i in 0 until minOf(arr.length(), 8)) {
            val o = arr.optJSONObject(i) ?: continue
            val name = o.optString("name").trim()
            val form = o.optString("form").trim()
            val qty = if (o.has("quantity") && !o.isNull("quantity")) o.optDouble("quantity", 0.0) else 0.0
            val unit = o.optString("unit").trim()
            val doseStr = if (qty > 0.0) " ${trimNum(qty)} $unit" else ""
            val formStr = if (form.isNotEmpty() && !form.equals(name, ignoreCase = true)) " ($form)" else ""
            if (name.isNotEmpty()) parts.add("$name$formStr$doseStr".trim())
        }
        return parts.joinToString(" · ")
    }

    private fun parseStatements(arr: JSONArray?): String {
        if (arr == null) return ""
        val parts = mutableListOf<String>()
        for (i in 0 until minOf(arr.length(), 4)) {
            val item = arr.opt(i)
            val txt = when (item) {
                is String -> item.trim()
                is JSONObject -> item.optString("notes", item.optString("statement", "")).trim()
                else -> ""
            }
            if (txt.isNotEmpty()) parts.add(txt)
        }
        return parts.joinToString(" ")
    }

    private fun trimNum(v: Double): String =
        if (v % 1.0 == 0.0) v.toInt().toString() else String.format(java.util.Locale.US, "%.1f", v)
}
