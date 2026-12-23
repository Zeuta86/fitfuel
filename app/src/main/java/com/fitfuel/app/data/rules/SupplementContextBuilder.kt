package com.fitfuel.app.data.rules

import com.fitfuel.app.data.DsldLabelRecord
import com.fitfuel.app.data.NihOdsSheet
import com.fitfuel.app.data.SupplementEntry

object SupplementContextBuilder {

    fun buildContext(
        stack: List<SupplementEntry>,
        odsSheets: List<NihOdsSheet>,
        dsldLabels: List<DsldLabelRecord>
    ): Pair<String, List<String>> {
        val citations = mutableListOf<String>()
        val sb = StringBuilder()

        sb.append("### User Supplement Stack\n")
        if (stack.isEmpty()) {
            sb.append("(Empty)\n")
        } else {
            stack.forEach { s ->
                val dose = if (s.doseAmount > 0f) "${s.doseAmount} ${s.doseUnit}" else "dose not set"
                val refTag = if (s.isUsRef) " [U.S. DSLD ref]" else ""
                sb.append("- ${s.name}${if (s.form.isNotBlank()) " (${s.form})" else ""}: $dose · ${s.timing}$refTag\n")
            }
        }

        sb.append("\n### Cached NIH ODS Fact Sheets\n")
        if (odsSheets.isEmpty()) {
            sb.append("(None cached yet)\n")
        } else {
            odsSheets.take(4).forEach { sheet ->
                citations.add("NIH ODS: ${sheet.title}")
                sb.append("--- ${sheet.title} ---\n").append(sheet.plainText.take(2200)).append("\n")
            }
        }

        sb.append("\n### NIH DSLD Reference Labels (U.S.-marketed reference data)\n")
        if (dsldLabels.isEmpty()) {
            sb.append("(None cached yet)\n")
        } else {
            dsldLabels.take(4).forEach { label ->
                citations.add("NIH DSLD (U.S. ref): ${label.productName}")
                sb.append("- ${label.productName} | Serving: ${label.servingSize} | ${label.ingredientsSummary}\n")
                if (label.statements.isNotBlank()) sb.append("  Notes: ${label.statements}\n")
            }
        }

        return sb.toString() to citations
    }

    /**
     * Deterministic offline keyword search over cached NIH ODS sheets, DSLD labels, and stack.
     */
    fun offlineAnswer(
        question: String,
        stack: List<SupplementEntry>,
        odsSheets: List<NihOdsSheet>,
        dsldLabels: List<DsldLabelRecord>
    ): Pair<String, String> {
        val keywords = question.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 && it !in setOf("the", "and", "for", "with", "what", "how", "much", "does", "take", "can", "about") }
            .distinct()

        val snippets = mutableListOf<String>()
        val citations = mutableListOf<String>()

        odsSheets.forEach { sheet ->
            val paras = sheet.plainText.split(Regex("\\n+")).map { it.trim() }.filter { it.length >= 25 }
            val matched = paras.filter { p -> keywords.any { k -> p.lowercase().contains(k) } }.take(2)
            if (matched.isNotEmpty()) {
                citations.add("NIH ODS: ${sheet.title}")
                matched.forEach { snippets.add("• [${sheet.title}] $it") }
            }
        }

        dsldLabels.forEach { label ->
            val blob = "${label.productName} ${label.ingredientsSummary} ${label.statements}".lowercase()
            if (keywords.any { blob.contains(it) }) {
                citations.add("NIH DSLD (U.S. ref): ${label.productName}")
                snippets.add("• [DSLD U.S. ref] ${label.productName} (${label.servingSize}): ${label.ingredientsSummary}")
            }
        }

        stack.forEach { s ->
            if (keywords.any { s.name.lowercase().contains(it) || s.form.lowercase().contains(it) }) {
                citations.add("Your stack: ${s.name}")
                snippets.add("• [Your Stack] ${s.name}: ${s.doseAmount} ${s.doseUnit} (${s.timing})")
            }
        }

        return if (snippets.isEmpty()) {
            "Not found in your cached NIH sources. Fetch a matching NIH ODS fact sheet or load the sample fixture, then try again." to "No cached matches"
        } else {
            snippets.take(4).joinToString("\n\n") to citations.distinct().joinToString(" · ")
        }
    }
}
