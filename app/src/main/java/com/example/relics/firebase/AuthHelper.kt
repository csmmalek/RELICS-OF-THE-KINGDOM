package com.example.relics.firebase

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object AuthHelper {
    private const val TAG = "RelicsAuth"

    val DEVELOPER_ADMIN_EMAILS: Set<String> = setOf(
        "zmalqpgg7777@gmail.com",
        "zmalqpgg77@gmail.com"
    )

    val auth: FirebaseAuth
        get() = Firebase.auth

    fun isDeveloperUser(user: FirebaseUser?): Boolean {
        val email = user?.email?.lowercase() ?: return false
        return email in DEVELOPER_ADMIN_EMAILS
    }

    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    sealed interface SignInResult {
        data class Success(val user: FirebaseUser) : SignInResult
        data object Cancelled : SignInResult
        data class Failure(val message: String) : SignInResult
    }

    suspend fun signInWithGoogle(activityContext: Context): SignInResult {
        val webClientId = activityContext.getString(R.string.default_web_client_id)
        val credentialManager = CredentialManager.create(activityContext)

        suspend fun attempt(useSignInButtonOption: Boolean): SignInResult {
            val request = if (useSignInButtonOption) {
                val opt = GetSignInWithGoogleOption.Builder(webClientId).build()
                GetCredentialRequest.Builder().addCredentialOption(opt).build()
            } else {
                val opt = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false)
                    .build()
                GetCredentialRequest.Builder().addCredentialOption(opt).build()
            }

            val result = credentialManager.getCredential(
                request = request,
                context = activityContext
            )
            val cred = result.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val tokenCred = GoogleIdTokenCredential.createFrom(cred.data)
                val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user
                    ?: return SignInResult.Failure("Firebase sign-in returned no user.")
                return SignInResult.Success(user)
            }
            return SignInResult.Failure("Unsupported credential type: ${cred.type}")
        }

        return try {
            attempt(useSignInButtonOption = true)
        } catch (_: NoCredentialException) {
            try {
                attempt(useSignInButtonOption = false)
            } catch (e: GetCredentialCancellationException) {
                Log.i(TAG, "Google sign-in cancelled by user", e)
                SignInResult.Cancelled
            } catch (e: Exception) {
                Log.w(TAG, "Google sign-in failed", e)
                SignInResult.Failure(e.message ?: "Google sign-in failed")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.i(TAG, "Google sign-in cancelled by user", e)
            SignInResult.Cancelled
        } catch (e: Exception) {
            Log.w(TAG, "Google sign-in failed", e)
            SignInResult.Failure(e.message ?: "Google sign-in failed")
        }
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            auth.signOut()
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }
}
