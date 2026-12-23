package com.fitfuel.app.data.remote

import com.fitfuel.app.data.NihOdsSheet
import com.fitfuel.app.data.core.ApiResult
import com.fitfuel.app.data.core.HttpClient
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.URLEncoder

object NihOdsClient {
    val commonResources = listOf(
        "VitaminD" to "Vitamin D",
        "Magnesium" to "Magnesium",
        "Omega3FattyAcids" to "Omega-3 Fatty Acids",
        "Iron" to "Iron",
        "VitaminB12" to "Vitamin B12",
        "Zinc" to "Zinc",
        "Calcium" to "Calcium",
        "ExerciseAndAthleticPerformance" to "Creatine & Performance"
    )

    fun fetchFactSheet(resourceName: String): ApiResult<NihOdsSheet> {
        val clean = resourceName.trim()
        if (clean.isEmpty()) return ApiResult.InvalidCode("Select a supplement fact sheet name.")
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val url = "https://ods.od.nih.gov/api/?resourcename=$encoded&readinglevel=Consumer&outputformat=XML"
        return when (val res = HttpClient.get(url)) {
            is ApiResult.Success -> parseXml(res.data, clean)
            is ApiResult.InvalidCode -> res
            is ApiResult.Offline -> res
            is ApiResult.RateLimited -> res
            is ApiResult.Error -> res
        }
    }

    /**
     * Parses NIH ODS XML fact sheets using Android's built-in XmlPullParser
     * and strips HTML tags into clean plain text suitable for offline RAG caching.
     */
    fun parseXml(rawXml: String, resourceName: String): ApiResult<NihOdsSheet> {
        return try {
            val factory = XmlPullParserFactory.newInstance()
            factory.isNamespaceAware = false
            val parser = factory.newPullParser()
            parser.setInput(StringReader(rawXml))

            var title = resourceName
            var sourceUrl = "https://ods.od.nih.gov/factsheets/$resourceName-Consumer/"
            val textParts = StringBuilder()
            var currentTag = ""

            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> currentTag = parser.name?.lowercase().orEmpty()
                    XmlPullParser.TEXT, XmlPullParser.CDSECT -> {
                        val txt = parser.text.orEmpty()
                        when (currentTag) {
                            "title" -> if (txt.isNotBlank()) title = stripHtml(txt).trim()
                            "url" -> if (txt.isNotBlank()) sourceUrl = txt.trim()
                            "heading" -> {
                                val h = stripHtml(txt).trim()
                                if (h.isNotEmpty()) textParts.append("\n\n## ").append(h).append("\n")
                            }
                            "content", "summary", "text" -> {
                                val body = stripHtml(txt).trim()
                                if (body.isNotEmpty()) textParts.append(body).append("\n")
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> currentTag = ""
                }
                eventType = parser.next()
            }

            val cleanBody = textParts.toString().trim()
            if (cleanBody.isEmpty()) {
                ApiResult.InvalidCode("No readable fact sheet content found for \"$resourceName\".")
            } else {
                ApiResult.Success(
                    NihOdsSheet(
                        resourceName = resourceName,
                        title = title,
                        plainText = cleanBody.take(12_000),
                        sourceUrl = sourceUrl
                    )
                )
            }
        } catch (e: Exception) {
            ApiResult.Error("NIH ODS XML parse error: ${e.message ?: "invalid XML"}")
        }
    }

    private fun stripHtml(input: String): String {
        return input
            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("</p>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&#39;", "'")
            .replace("&quot;", "\"")
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex("\\n{3,}"), "\n\n")
    }
}
