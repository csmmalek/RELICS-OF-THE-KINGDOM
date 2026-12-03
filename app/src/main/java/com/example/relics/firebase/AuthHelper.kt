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
enum class AuthFailure {
    INVALID_EMAIL,
    WEAK_PASSWORD,
    WRONG_CREDENTIALS,
    EMAIL_IN_USE,
    OPERATION_NOT_ALLOWED,
    TOO_MANY_REQUESTS,
    NETWORK,
    NOT_CONFIGURED,
    GENERIC
}

object AuthHelper {
    private const val TAG = "RelicsAuth"
    const val MIN_PASSWORD_LENGTH = 6

    val DEVELOPER_ADMIN_EMAILS: Set<String> = setOf(
        "zmalqpgg7777@gmail.com",
        "zmalqpgg77@gmail.com"
    )

    fun isFirebaseConfigured(context: Context? = null): Boolean = runCatching {
        if (context != null) {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                true
            } else {
                FirebaseApp.initializeApp(appCtx) != null
            }
        } else {
            FirebaseApp.getInstance()
            true
        }
    }.getOrDefault(false)

    fun safeAuth(context: Context? = null): FirebaseAuth? =
        if (isFirebaseConfigured(context)) runCatching { Firebase.auth }.getOrNull() else null

    fun safeCurrentUser(context: Context? = null): FirebaseUser? =
        runCatching { safeAuth(context)?.currentUser }.getOrNull()

    /** يتحقق فقط من انتماء البريد لقائمة المطوّرين (سواءً كان موثّقاً بعد أم بانتظار التفعيل). */
    fun isDeveloperEmail(user: FirebaseUser?): Boolean {
        val email = user?.email?.trim()?.lowercase() ?: return false
        return email in DEVELOPER_ADMIN_EMAILS
    }

    /** صلاحية المطوّر السحابية الكاملة تتطلب بريداً موثّقاً متطابقاً مع قواعد Firestore. */
    fun isDeveloperUser(user: FirebaseUser?): Boolean {
        if (user == null || !user.isEmailVerified) return false
        return isDeveloperEmail(user)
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
    suspend fun signInWithEmail(
        email: String,
        password: String,
        createAccount: Boolean,
        context: Context? = null
    ): SignInResult {
        val firebaseAuth = safeAuth(context) ?: return SignInResult.Failure(AuthFailure.NOT_CONFIGURED)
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
            if (!createAccount) {
                runCatching { user.reload().await() }
                if (user.isEmailVerified) {
                    runCatching { user.getIdToken(true).await() }
                }
            }
            SignInResult.Success(user)
        } catch (e: Exception) {
            Log.w(TAG, "Email auth failed", e)
            SignInResult.Failure(classify(e))
        }
    }

    /** يعيد إرسال رابط تأكيد البريد الإلكتروني للمستخدم الحالي. */
    suspend fun resendEmailVerification(context: Context? = null): AuthFailure? {
        val user = safeCurrentUser(context) ?: return AuthFailure.NOT_CONFIGURED
        return try {
            user.sendEmailVerification().await()
            null
        } catch (e: Exception) {
            Log.w(TAG, "Resend verification failed", e)
            classify(e)
        }
    }

    /** يحدّث بيانات المستخدم من خادم FirebaseAuth ويجدّد رمز المصادقة بعد تأكيد البريد. */
    suspend fun reloadCurrentUser(context: Context? = null): FirebaseUser? {
        val user = safeCurrentUser(context) ?: return null
        return runCatching {
            user.reload().await()
            if (user.isEmailVerified) {
                runCatching { user.getIdToken(true).await() }
            }
            safeCurrentUser(context) ?: user
        }.getOrElse { user }
    }

    /** يرسل رسالة استعادة كلمة المرور؛ يرجع null عند النجاح أو سبب الفشل. */
    suspend fun sendPasswordReset(email: String, context: Context? = null): AuthFailure? {
        val firebaseAuth = safeAuth(context) ?: return AuthFailure.NOT_CONFIGURED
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

    private fun classify(e: Exception): AuthFailure {
        val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
        return when {
            e is FirebaseAuthWeakPasswordException -> AuthFailure.WEAK_PASSWORD
            e is FirebaseAuthUserCollisionException || code == "ERROR_EMAIL_ALREADY_IN_USE" ->
                AuthFailure.EMAIL_IN_USE
            code == "ERROR_OPERATION_NOT_ALLOWED" -> AuthFailure.OPERATION_NOT_ALLOWED
            code == "ERROR_TOO_MANY_REQUESTS" -> AuthFailure.TOO_MANY_REQUESTS
            code == "ERROR_INVALID_EMAIL" -> AuthFailure.INVALID_EMAIL
            e is FirebaseAuthInvalidUserException || e is FirebaseAuthInvalidCredentialsException ||
                code == "ERROR_INVALID_CREDENTIAL" || code == "ERROR_WRONG_PASSWORD" ||
                code == "ERROR_USER_NOT_FOUND" -> AuthFailure.WRONG_CREDENTIALS
            e is FirebaseNetworkException -> AuthFailure.NETWORK
            else -> AuthFailure.GENERIC
        }
    }

    suspend fun signOut(@Suppress("UNUSED_PARAMETER") context: Context) {
        withContext(NonCancellable) {
            runCatching { safeAuth()?.signOut() }
        }
    }
}
