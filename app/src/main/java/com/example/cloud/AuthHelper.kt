package com.example.cloud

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/** أسباب فشل الدخول بالبريد؛ تُترجم إلى نص في الواجهة. */
enum class AuthFailure {
    NOT_CONFIGURED,
    INVALID_EMAIL,
    WEAK_PASSWORD,
    WRONG_CREDENTIALS,
    EMAIL_IN_USE,
    NETWORK,
    GENERIC
}

object AuthHelper {

    private const val TAG = "Auth"
    const val MIN_PASSWORD_LENGTH = 6

    private val developerEmails = setOf(
        "zmalqpgg7777@gmail.com",
        "zmalqpgg77@gmail.com"
    )

    fun isDeveloperUser(user: FirebaseUser?): Boolean {
        if (user == null || !user.isEmailVerified) return false
        val email = user.email?.trim()?.lowercase() ?: return false
        return email in developerEmails
    }

    fun isFirebaseConfigured(context: Context): Boolean =
        runCatching { FirebaseApp.getApps(context.applicationContext).isNotEmpty() }
            .getOrDefault(false)

    fun authStateFlow(context: Context): Flow<FirebaseUser?> {
        if (!isFirebaseConfigured(context)) return flowOf(null)
        val auth = Firebase.auth
        return callbackFlow {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                trySend(firebaseAuth.currentUser)
            }
            auth.addAuthStateListener(listener)
            awaitClose { auth.removeAuthStateListener(listener) }
        }
    }

    /** الجلسة السابقة تُستعاد تلقائياً من Firebase؛ نكتفي بمعرفة هل المستخدم مسجّل. */
    fun hasSession(context: Context): Boolean =
        isFirebaseConfigured(context) && Firebase.auth.currentUser != null

    fun isValidEmail(email: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    /** يسجّل الدخول، أو ينشئ حساباً جديداً إن كان [createAccount] صحيحاً. */
    fun signInWithEmail(
        context: Context,
        email: String,
        password: String,
        createAccount: Boolean,
        scope: CoroutineScope,
        onSuccess: () -> Unit,
        onFailure: (AuthFailure) -> Unit
    ) {
        if (!isFirebaseConfigured(context)) {
            onFailure(AuthFailure.NOT_CONFIGURED)
            return
        }
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) {
            onFailure(AuthFailure.INVALID_EMAIL)
            return
        }
        if (createAccount && password.length < MIN_PASSWORD_LENGTH) {
            onFailure(AuthFailure.WEAK_PASSWORD)
            return
        }
        if (password.isEmpty()) {
            onFailure(AuthFailure.WRONG_CREDENTIALS)
            return
        }
        scope.launch {
            try {
                val auth = Firebase.auth
                if (createAccount) {
                    val created = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
                    // رسالة التحقق مفيدة لصلاحيات المطوّر؛ فشلها لا يمنع إنشاء الحساب.
                    runCatching { created.user?.sendEmailVerification()?.await() }
                } else {
                    auth.signInWithEmailAndPassword(cleanEmail, password).await()
                }
                onSuccess()
            } catch (e: Exception) {
                Log.e(TAG, "Email auth failed", e)
                onFailure(classify(e))
            }
        }
    }

    /** يرسل رسالة استعادة كلمة المرور إلى [email]. */
    fun sendPasswordReset(
        context: Context,
        email: String,
        scope: CoroutineScope,
        onSuccess: () -> Unit,
        onFailure: (AuthFailure) -> Unit
    ) {
        if (!isFirebaseConfigured(context)) {
            onFailure(AuthFailure.NOT_CONFIGURED)
            return
        }
        val cleanEmail = email.trim()
        if (!isValidEmail(cleanEmail)) {
            onFailure(AuthFailure.INVALID_EMAIL)
            return
        }
        scope.launch {
            try {
                Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
                onSuccess()
            } catch (e: Exception) {
                Log.e(TAG, "Password reset failed", e)
                onFailure(classify(e))
            }
        }
    }

    private fun classify(e: Exception): AuthFailure = when (e) {
        is FirebaseAuthWeakPasswordException -> AuthFailure.WEAK_PASSWORD
        is FirebaseAuthUserCollisionException -> AuthFailure.EMAIL_IN_USE
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> {
            if ((e as? FirebaseAuthException)?.errorCode == "ERROR_INVALID_EMAIL") {
                AuthFailure.INVALID_EMAIL
            } else {
                AuthFailure.WRONG_CREDENTIALS
            }
        }
        is FirebaseNetworkException -> AuthFailure.NETWORK
        else -> AuthFailure.GENERIC
    }

    fun signOut(
        context: Context,
        onSignOutComplete: () -> Unit = {}
    ) {
        if (isFirebaseConfigured(context)) {
            Firebase.auth.signOut()
        }
        onSignOutComplete()
    }
}
