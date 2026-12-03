package com.example.relics.firebase

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** أسباب فشل الدخول بالبريد؛ تُترجم إلى نص في الواجهة. */
enum class AuthFailure { INVALID_EMAIL, WEAK_PASSWORD, WRONG_CREDENTIALS, EMAIL_IN_USE, NETWORK, GENERIC }

object AuthHelper {
    private const val TAG = "RelicsAuth"
    const val MIN_PASSWORD_LENGTH = 6

    val DEVELOPER_ADMIN_EMAILS: Set<String> = setOf(
        "zmalqpgg7777@gmail.com",
        "zmalqpgg77@gmail.com"
    )

    fun isFirebaseConfigured(context: Context? = null): Boolean = runCatching {
        if (context != null) {
            FirebaseApp.getApps(context.applicationContext).isNotEmpty()
        } else {
            FirebaseApp.getInstance()
            true
        }
    }.getOrDefault(false)

    fun safeAuth(): FirebaseAuth? =
        if (isFirebaseConfigured()) runCatching { Firebase.auth }.getOrNull() else null

    fun safeCurrentUser(): FirebaseUser? =
        runCatching { safeAuth()?.currentUser }.getOrNull()

    /** صلاحية المطوّر تتطلب بريداً موثّقاً حتى لا ينتحلها من يسجّل ببريد غيره. */
    fun isDeveloperUser(user: FirebaseUser?): Boolean {
        if (user == null || !user.isEmailVerified) return false
        val email = user.email?.lowercase() ?: return false
        return email in DEVELOPER_ADMIN_EMAILS
    }

    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val firebaseAuth = safeAuth()
        if (firebaseAuth == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { authInstance ->
            trySend(authInstance.currentUser)
        }
        runCatching {
            firebaseAuth.addAuthStateListener(listener)
            trySend(firebaseAuth.currentUser)
        }.onFailure {
            trySend(null)
        }
        awaitClose {
            runCatching { firebaseAuth.removeAuthStateListener(listener) }
        }
    }

    sealed interface SignInResult {
        data class Success(val user: FirebaseUser) : SignInResult
        data class Failure(val reason: AuthFailure) : SignInResult
    }

    fun isValidEmail(email: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    /** يسجّل الدخول، أو ينشئ حساباً جديداً إن كان [createAccount] صحيحاً. */
    suspend fun signInWithEmail(email: String, password: String, createAccount: Boolean): SignInResult {
        val firebaseAuth = safeAuth() ?: return SignInResult.Failure(AuthFailure.NETWORK)
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) return SignInResult.Failure(AuthFailure.INVALID_EMAIL)
        if (createAccount && password.length < MIN_PASSWORD_LENGTH) {
            return SignInResult.Failure(AuthFailure.WEAK_PASSWORD)
        }
        if (password.isEmpty()) return SignInResult.Failure(AuthFailure.WRONG_CREDENTIALS)
        return try {
            val result = if (createAccount) {
                firebaseAuth.createUserWithEmailAndPassword(cleanEmail, password).await().also {
                    // رسالة التحقق مطلوبة لصلاحيات المطوّر؛ فشلها لا يمنع إنشاء الحساب.
                    runCatching { it.user?.sendEmailVerification()?.await() }
                }
            } else {
                firebaseAuth.signInWithEmailAndPassword(cleanEmail, password).await()
            }
            val user = result.user ?: return SignInResult.Failure(AuthFailure.GENERIC)
            SignInResult.Success(user)
        } catch (e: Exception) {
            Log.w(TAG, "Email auth failed", e)
            SignInResult.Failure(classify(e))
        }
    }

    /** يرسل رسالة استعادة كلمة المرور؛ يرجع null عند النجاح أو سبب الفشل. */
    suspend fun sendPasswordReset(email: String): AuthFailure? {
        val firebaseAuth = safeAuth() ?: return AuthFailure.NETWORK
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) return AuthFailure.INVALID_EMAIL
        return try {
            firebaseAuth.sendPasswordResetEmail(cleanEmail).await()
            null
        } catch (e: Exception) {
            Log.w(TAG, "Password reset failed", e)
            classify(e)
        }
    }

    private fun classify(e: Exception): AuthFailure = when (e) {
        is FirebaseAuthWeakPasswordException -> AuthFailure.WEAK_PASSWORD
        is FirebaseAuthUserCollisionException -> AuthFailure.EMAIL_IN_USE
        is FirebaseAuthInvalidUserException, is FirebaseAuthInvalidCredentialsException ->
            if ((e as? FirebaseAuthException)?.errorCode == "ERROR_INVALID_EMAIL") {
                AuthFailure.INVALID_EMAIL
            } else {
                AuthFailure.WRONG_CREDENTIALS
            }
        is FirebaseNetworkException -> AuthFailure.NETWORK
        else -> AuthFailure.GENERIC
    }

    suspend fun signOut(@Suppress("UNUSED_PARAMETER") context: Context) {
        withContext(NonCancellable) {
            runCatching { safeAuth()?.signOut() }
        }
    }
}
