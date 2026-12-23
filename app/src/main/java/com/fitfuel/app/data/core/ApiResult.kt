package com.fitfuel.app.data.core

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T, val fromCache: Boolean = false) : ApiResult<T>
    data class InvalidCode(val message: String, val rawCode: String = "") : ApiResult<Nothing>
    data class Offline(val message: String = "No internet connection — using local data.") : ApiResult<Nothing>
    data class RateLimited(val message: String = "Rate limit reached — try again shortly or use local data.") : ApiResult<Nothing>
    data class Error(val message: String, val httpCode: Int? = null) : ApiResult<Nothing>
}

fun validateBarcode(raw: String): ApiResult<String> {
    val clean = raw.trim().filter { !it.isWhitespace() }
    if (clean.isEmpty()) {
        return ApiResult.InvalidCode("No barcode entered — try manual entry or paste the ingredient label.", raw)
    }
    if (!clean.all(Char::isDigit) || clean.length !in 8..14) {
        return ApiResult.InvalidCode(
            "Invalid barcode \"$clean\" (expected 8–14 digits) — use manual entry or label text instead.",
            clean
        )
    }
    return ApiResult.Success(clean)
}
