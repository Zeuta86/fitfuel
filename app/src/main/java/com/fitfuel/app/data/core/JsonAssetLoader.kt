package com.fitfuel.app.data.core

import android.content.Context
import android.net.Uri
import java.io.BufferedReader
import java.io.InputStreamReader

object JsonAssetLoader {
    fun readAssetText(context: Context, assetPath: String): String {
        return context.assets.open(assetPath).use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        }
    }

    fun readUriText(context: Context, uri: Uri): ApiResult<String> {
        return try {
            val stream = context.contentResolver.openInputStream(uri)
                ?: return ApiResult.Error("Could not open selected file.")
            val text = stream.use { s ->
                BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
            }
            if (text.isBlank()) ApiResult.Error("Selected file is empty.")
            else ApiResult.Success(text)
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Failed to read file.")
        }
    }
}
