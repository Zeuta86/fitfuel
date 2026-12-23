package com.fitfuel.app.data.rules

import com.fitfuel.app.data.SkincareConflict
import com.fitfuel.app.data.SkincareProduct
import com.fitfuel.app.data.SkincareRule
import org.json.JSONObject

object SkincareRuleEngine {

    fun parseRulesAsset(rawJson: String): List<SkincareRule> {
        val root = JSONObject(rawJson)
        val arr = root.optJSONArray("rules") ?: return emptyList()
        val list = mutableListOf<SkincareRule>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val syns = mutableListOf<String>()
            val synArr = o.optJSONArray("synonyms")
            if (synArr != null) {
                for (j in 0 until synArr.length()) syns.add(synArr.optString(j).lowercase().trim())
            }
            val conflicts = mutableListOf<String>()
            val cArr = o.optJSONArray("conflicts")
            if (cArr != null) {
                for (j in 0 until cArr.length()) conflicts.add(cArr.optString(j).trim())
            }
            list.add(
                SkincareRule(
                    id = o.optString("id"),
                    ingredientKey = o.optString("ingredient_key"),
                    displayName = o.optString("display_name"),
                    synonyms = syns,
                    typicalRange = o.optString("typical_range"),
                    irritationRisk = o.optString("irritation_risk"),
                    conflicts = conflicts,
                    notes = o.optString("notes")
                )
            )
        }
        return list
    }

    fun tokenizeInci(inciRaw: String): List<String> {
        return inciRaw
            .replace(Regex("\\([^)]*\\)"), ",")
            .replace(Regex("[;|/]"), ",")
            .split(",")
            .map { it.replace(Regex("\\d+(\\.\\d+)?%"), "").trim().lowercase() }
            .filter { it.length >= 2 }
            .distinct()
    }

    fun matchRules(inciRaw: String, rules: List<SkincareRule>): List<SkincareRule> {
        val tokens = tokenizeInci(inciRaw)
        val joined = " " + inciRaw.lowercase() + " "
        return rules.filter { rule ->
            rule.synonyms.any { syn ->
                tokens.any { tok -> tok == syn || tok.contains(syn) } || joined.contains(syn)
            }
        }
    }

    fun detectConflicts(
        products: List<SkincareProduct>,
        rules: List<SkincareRule>
    ): Pair<Map<Long, List<SkincareRule>>, List<SkincareConflict>> {
        val matchedMap = products.associate { p -> p.id to matchRules(p.inciRaw, rules) }
        val conflicts = mutableListOf<SkincareConflict>()
        val seenPairs = mutableSetOf<String>()

        for (i in products.indices) {
            val p1 = products[i]
            val r1List = matchedMap[p1.id].orEmpty()
            for (j in i until products.size) {
                val p2 = products[j]
                val r2List = matchedMap[p2.id].orEmpty()
                // Only flag pairing conflicts if products share a routine slot (AM/PM/BOTH)
                val shareSlot = p1.routineSlot == "BOTH" || p2.routineSlot == "BOTH" || p1.routineSlot == p2.routineSlot
                if (!shareSlot) continue

                r1List.forEach { r1 ->
                    r2List.forEach { r2 ->
                        if (r1.id != r2.id && r1.conflicts.contains(r2.id)) {
                            val pairKey = listOf("${p1.id}:${r1.id}", "${p2.id}:${r2.id}").sorted().joinToString("|")
                            if (seenPairs.add(pairKey)) {
                                conflicts.add(
                                    SkincareConflict(
                                        firstProduct = p1.name,
                                        firstActive = r1.displayName,
                                        secondProduct = p2.name,
                                        secondActive = r2.displayName,
                                        detail = "Pairing in the same routine (${if (p1.id == p2.id) "single formula" else p1.routineSlot}) may increase irritation. Consider alternating AM/PM or nights."
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
        return matchedMap to conflicts
    }

    fun buildOfflineSummary(
        matchedMap: Map<Long, List<SkincareRule>>,
        products: List<SkincareProduct>,
        conflicts: List<SkincareConflict>
    ): String {
        val sb = StringBuilder()
        if (conflicts.isEmpty()) {
            sb.append("No active pairing conflicts detected from your local skincare rule table.\n")
        } else {
            sb.append("Pairing cautions found (${conflicts.size}):\n")
            conflicts.forEach { c ->
                sb.append("• ${c.firstProduct} (${c.firstActive}) + ${c.secondProduct} (${c.secondActive}): ${c.detail}\n")
            }
        }
        val highRisk = matchedMap.values.flatten().distinctBy { it.id }.filter {
            it.irritationRisk.contains("High", ignoreCase = true) || it.irritationRisk.contains("Moderate", ignoreCase = true)
        }
        if (highRisk.isNotEmpty()) {
            sb.append("\nKey actives to monitor:\n")
            highRisk.forEach { sb.append("• ${it.displayName} [${it.irritationRisk}]: ${it.notes}\n") }
        }
        if (products.isEmpty()) {
            sb.append("\nAdd a product via barcode or pasted INCI list to run checks.")
        }
        return sb.toString().trim()
    }
}
