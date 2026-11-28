package br.com.fitway.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import br.com.fitway.domain.model.GoogleAccount
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

sealed interface GoogleSignInResult {
    data class Success(val account: GoogleAccount) : GoogleSignInResult

    data object Cancelled : GoogleSignInResult

    data object NotConfigured : GoogleSignInResult

    data object NoAccount : GoogleSignInResult

    data class Failure(val cause: Throwable?) : GoogleSignInResult
}

interface GoogleSignIn {
    val isConfigured: Boolean get() = true

    suspend fun signIn(activityContext: Context): GoogleSignInResult

    suspend fun signOut(context: Context)
}

class CredentialManagerGoogleSignIn(private val webClientId: String) : GoogleSignIn {

    override val isConfigured: Boolean get() = webClientId.isNotBlank()

    override suspend fun signIn(activityContext: Context): GoogleSignInResult {
        if (!isConfigured) return GoogleSignInResult.NotConfigured
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId = webClientId).build())
            .build()
        return try {
            val credential = CredentialManager.create(activityContext).getCredential(activityContext, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val google = GoogleIdTokenCredential.createFrom(credential.data)
                val email: String = google.email ?: google.uniqueId
                val name = listOf(google.displayName, google.givenName).firstOrNull { !it.isNullOrBlank() }?.trim()
                    ?: email.substringBefore('@')
                GoogleSignInResult.Success(GoogleAccount(name = name, email = email))
            } else {
                GoogleSignInResult.Failure(null)
            }
        } catch (e: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (e: NoCredentialException) {
            GoogleSignInResult.NoAccount
        } catch (e: GetCredentialException) {
            GoogleSignInResult.Failure(e)
        } catch (e: GoogleIdTokenParsingException) {
            GoogleSignInResult.Failure(e)
        }
    }

    override suspend fun signOut(context: Context) {
        try {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        } catch (e: ClearCredentialException) {
        }
    }
}
