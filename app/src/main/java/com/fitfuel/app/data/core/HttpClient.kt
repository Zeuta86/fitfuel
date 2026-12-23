package com.fitfuel.app.data.core

import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

object HttpClient {
    private const val CONNECT_TIMEOUT_MS = 9000
    private const val READ_TIMEOUT_MS = 14000

    fun get(url: String, headers: Map<String, String> = emptyMap()): ApiResult<String> {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty()
            when {
                code in 200..299 -> ApiResult.Success(body)
                code == 429 -> ApiResult.RateLimited("API rate limit (HTTP 429) — wait a moment or use local cache/fixtures.")
                code == 404 -> ApiResult.InvalidCode("Not found (HTTP 404). Try manual entry or label fallback.")
                else -> ApiResult.Error("Request failed (HTTP $code).", httpCode = code)
            }
        } catch (_: UnknownHostException) {
            ApiResult.Offline("You appear to be offline — using cached or sample data.")
        } catch (_: SocketTimeoutException) {
            ApiResult.Offline("Connection timed out — try again or use offline mode.")
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Unexpected network error.")
        } finally {
            conn?.disconnect()
        }
    }

    fun postJson(url: String, jsonBody: String, headers: Map<String, String> = emptyMap()): ApiResult<String> {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = 20000
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(jsonBody) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty()
            when {
                code in 200..299 -> ApiResult.Success(body)
                code == 429 -> ApiResult.RateLimited("LLM free-tier rate limit reached (HTTP 429). Try again shortly or use offline fallback.")
                code == 401 || code == 403 -> ApiResult.Error("API key rejected (HTTP $code). Check your key in API Settings.", httpCode = code)
                else -> ApiResult.Error("API error (HTTP $code): ${body.take(180)}", httpCode = code)
            }
        } catch (_: UnknownHostException) {
            ApiResult.Offline("Offline — running deterministic local fallback.")
        } catch (_: SocketTimeoutException) {
            ApiResult.Offline("Request timed out — using local fallback.")
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Unexpected request error.")
        } finally {
            conn?.disconnect()
        }
    }
}
