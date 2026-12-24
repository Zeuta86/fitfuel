package com.fitfuel.app.data.core

import android.content.Context
import com.fitfuel.app.BuildConfig

data class ApiSettings(
    val geminiApiKey: String = "",
    val geminiModel: String = "gemini-3.5-flash-lite",
    val usdaApiKey: String = "",
    val exerciseDbBaseUrl: String = "",
    val userAgent: String = "HealthBuddy/1.5.2 (Android; offline-first wellness tracker)"
) {
    val effectiveUsdaKey: String get() = usdaApiKey.ifBlank { "DEMO_KEY" }
    val hasGeminiKey: Boolean get() = geminiApiKey.isNotBlank()
    val hasSelfHostedExerciseDb: Boolean get() = exerciseDbBaseUrl.isNotBlank()
}

class ApiKeyStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("fitfuel_api_keys", Context.MODE_PRIVATE)

    fun load(): ApiSettings = ApiSettings(
        geminiApiKey = prefs.getString("gemini_api_key", null).takeUnless { it.isNullOrBlank() } ?: BuildConfig.GEMINI_API_KEY,
        geminiModel = prefs.getString("gemini_model", null).takeUnless { it.isNullOrBlank() } ?: BuildConfig.GEMINI_MODEL,
        usdaApiKey = prefs.getString("usda_api_key", null).takeUnless { it.isNullOrBlank() } ?: BuildConfig.USDA_FDC_API_KEY,
        exerciseDbBaseUrl = prefs.getString("exercisedb_base_url", null).takeUnless { it.isNullOrBlank() } ?: BuildConfig.EXERCISEDB_BASE_URL,
        userAgent = BuildConfig.OPEN_FACTS_USER_AGENT
    )

    fun save(geminiKey: String, geminiModel: String, usdaKey: String, exerciseDbUrl: String) {
        prefs.edit()
            .putString("gemini_api_key", geminiKey.trim())
            .putString("gemini_model", geminiModel.trim().ifEmpty { "gemini-2.0-flash" })
            .putString("usda_api_key", usdaKey.trim())
            .putString("exercisedb_base_url", exerciseDbUrl.trim().trimEnd('/'))
            .apply()
    }
}
