package com.fitfuel.app.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.fitfuel.app.data.FitFuelRepository
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

fun Context.findHostActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Shared Google Sign-In flow:
 * 1. Tries Android Credential Manager's official GetSignInWithGoogleOption (native account chooser).
 * 2. Automatically falls back to Firebase's Google web sign-in (OAuthProvider) if Credential Manager
 *    returns NoCredentialException or is unavailable on the device.
 */
suspend fun performGoogleSignIn(
    context: Context,
    repository: FitFuelRepository
): Result<Boolean> {
    val activity = context.findHostActivity()
        ?: return Result.failure(IllegalStateException("Could not open sign-in screen. Please try again."))

    val webClientIdRes = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName
    )
    val webClientId = if (webClientIdRes != 0) context.getString(webClientIdRes) else ""

    return try {
        if (webClientId.isNotBlank()) {
            val credentialManager = CredentialManager.create(activity)
            val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val response = credentialManager.getCredential(context = activity, request = request)
            val cred = response.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val tokenCred = GoogleIdTokenCredential.createFrom(cred.data)
                repository.signInWithGoogleCloud(tokenCred.idToken).map { true }
            } else {
                repository.signInWithGoogleWebCloud(activity).map { true }
            }
        } else {
            repository.signInWithGoogleWebCloud(activity).map { true }
        }
    } catch (_: GetCredentialCancellationException) {
        Result.success(false) // user dismissed picker
    } catch (_: NoCredentialException) {
        repository.signInWithGoogleWebCloud(activity).map { true }
    } catch (_: GetCredentialException) {
        repository.signInWithGoogleWebCloud(activity).map { true }
    } catch (e: Exception) {
        Result.failure(e)
    }
}
