package com.example.relics.firebase

import android.content.Context
import com.example.BuildConfig
import com.example.R
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.tasks.await

enum class FirebaseEnvironmentKind {
    EMULATOR,
    STAGING,
    PRODUCTION,
    UNKNOWN
}

enum class SecurityOutcome {
    ALLOWED,
    DENIED,
    ERROR,
    SKIPPED
}

data class SecurityCheckResult(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val expectedOutcome: SecurityOutcome,
    val actualOutcome: SecurityOutcome,
    val detail: String
) {
    val passed: Boolean get() = actualOutcome == expectedOutcome
}

data class SecuritySuiteReport(
    val environment: FirebaseEnvironmentKind,
    val hostLabel: String,
    val safetyBlocked: Boolean,
    val blockMessageAr: String,
    val blockMessageEn: String,
    val results: List<SecurityCheckResult>
) {
    val passCount: Int get() = results.count { it.passed }
    val failCount: Int get() = results.count { !it.passed && it.actualOutcome != SecurityOutcome.SKIPPED }
}

class FirebaseSecuritySelfTest(private val context: Context) {
    private val appContext = context.applicationContext

    fun detectEnvironment(): Pair<FirebaseEnvironmentKind, String> {
        if (!BuildConfig.DEBUG) {
            return FirebaseEnvironmentKind.PRODUCTION to "release-build"
        }
        if (!AuthHelper.isFirebaseConfigured(appContext)) {
            return FirebaseEnvironmentKind.UNKNOWN to "unconfigured"
        }
        val db = runCatching {
            FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
        }.getOrNull() ?: return FirebaseEnvironmentKind.UNKNOWN to "no-firestore"

        val host = runCatching { db.firestoreSettings.host }.getOrNull().orEmpty().lowercase()
        val projectId = runCatching { FirebaseApp.getInstance().options.projectId }.getOrNull().orEmpty().lowercase()

        return when {
            host.contains("10.0.2.2") || host.contains("127.0.0.1") || host.contains("localhost") ->
                FirebaseEnvironmentKind.EMULATOR to host
            projectId.contains("staging") || projectId.contains("test") || host.contains("staging") ->
                FirebaseEnvironmentKind.STAGING to "$projectId@$host"
            host.contains("firestore.googleapis.com") ->
                FirebaseEnvironmentKind.PRODUCTION to host
            else -> FirebaseEnvironmentKind.UNKNOWN to host.ifBlank { projectId }
        }
    }

    suspend fun runFullSuite(): SecuritySuiteReport {
        val (env, host) = detectEnvironment()
        if (!BuildConfig.DEBUG || env == FirebaseEnvironmentKind.PRODUCTION || env == FirebaseEnvironmentKind.UNKNOWN) {
            return SecuritySuiteReport(
                environment = env,
                hostLabel = host,
                safetyBlocked = true,
                blockMessageAr = "اختبار الأمان متاح فقط في بيئة الاختبار",
                blockMessageEn = "Security Self-Test is strictly blocked outside Emulator/Staging test environments.",
                results = emptyList()
            )
        }

        val user = AuthHelper.safeCurrentUser(appContext)
        val uid = user?.uid
        val db = FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))

        if (uid.isNullOrBlank()) {
            return SecuritySuiteReport(
                environment = env,
                hostLabel = host,
                safetyBlocked = false,
                blockMessageAr = "",
                blockMessageEn = "",
                results = listOf(
                    SecurityCheckResult(
                        id = "auth_session",
                        titleAr = "جلسة مستخدم مصادق",
                        titleEn = "Authenticated Test Session",
                        expectedOutcome = SecurityOutcome.ALLOWED,
                        actualOutcome = SecurityOutcome.SKIPPED,
                        detail = "Sign in on test environment first"
                    )
                )
            )
        }

        val checks = mutableListOf<SecurityCheckResult>()

        suspend fun expectDenied(
            id: String,
            titleAr: String,
            titleEn: String,
            block: suspend () -> Unit
        ) {
            val outcome = try {
                block()
                SecurityOutcome.ALLOWED to "Write unexpectedly succeeded"
            } catch (e: FirebaseFirestoreException) {
                if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    SecurityOutcome.DENIED to "PERMISSION_DENIED (Rule held)"
                } else {
                    SecurityOutcome.ERROR to "${e.code}: ${e.message.orEmpty()}"
                }
            } catch (e: Exception) {
                SecurityOutcome.ERROR to (e.message ?: "Error")
            }
            checks.add(
                SecurityCheckResult(
                    id = id,
                    titleAr = titleAr,
                    titleEn = titleEn,
                    expectedOutcome = SecurityOutcome.DENIED,
                    actualOutcome = outcome.first,
                    detail = outcome.second
                )
            )
        }

        expectDenied(
            id = "tamper_ra_balance",
            titleAr = "منع تعديل رصيد RA من العميل",
            titleEn = "Deny direct client RA/Coins mutation"
        ) {
            db.collection("users").document(uid)
                .update(mapOf("raBalance" to 999999, "coins" to 999999, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }

        expectDenied(
            id = "tamper_rs_balance",
            titleAr = "منع تعديل رصيد RS الملكي من العميل",
            titleEn = "Deny direct client RS premium currency mutation"
        ) {
            db.collection("users").document(uid)
                .update(mapOf("rsBalance" to 8888, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }

        expectDenied(
            id = "tamper_level_xp",
            titleAr = "منع تزييف المرحلة والخبرة والإطارات",
            titleEn = "Deny client tamper of level, XP, and frames"
        ) {
            db.collection("users").document(uid)
                .update(mapOf("highestUnlockedLevel" to 200, "xp" to 999999, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
        }

        expectDenied(
            id = "tamper_transactions",
            titleAr = "منع الكتابة في سجل المعاملات المالي",
            titleEn = "Deny direct write to immutable /transactions"
        ) {
            db.collection("users").document(uid).collection("transactions").document("self_test_tx")
                .set(mapOf("type" to "FAKE", "amount" to 5000))
                .await()
        }

        expectDenied(
            id = "tamper_player_codes",
            titleAr = "منع تعديل فهرس المعرفات ذي الـ 7 أرقام",
            titleEn = "Deny client write to /playerCodes index"
        ) {
            db.collection("playerCodes").document("9876543")
                .set(mapOf("uid" to uid, "playerCode" to "9876543"))
                .await()
        }

        expectDenied(
            id = "tamper_idempotency",
            titleAr = "منع التلاعب بمفاتيح عدم التكرار",
            titleEn = "Deny access to /idempotencyKeys"
        ) {
            db.collection("idempotencyKeys").document("self_test_key")
                .set(mapOf("uid" to uid))
                .await()
        }

        expectDenied(
            id = "tamper_card_trades",
            titleAr = "منع تزوير مقايضات البطاقات مباشرة",
            titleEn = "Deny direct client write to /cardTrades"
        ) {
            db.collection("cardTrades").document("self_test_trade")
                .set(mapOf("proposerUid" to uid, "recipientUid" to "other", "status" to "COMPLETED"))
                .await()
        }

        expectDenied(
            id = "cross_user_read",
            titleAr = "منع قراءة ملف مستخدم آخر خاص",
            titleEn = "Deny cross-user read of another private /users doc"
        ) {
            db.collection("users").document("non_owner_probe_${uid.take(6)}").get().await()
        }

        val prefOutcome = try {
            val userSnap = db.collection("users").document(uid).get().await()
            val curVis = userSnap.getBoolean("publicVisible") ?: true
            db.collection("users").document(uid)
                .update(mapOf("publicVisible" to curVis, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            SecurityOutcome.ALLOWED to "Safe preference update succeeded"
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                SecurityOutcome.DENIED to "PERMISSION_DENIED (Profile may need bootstrap first)"
            } else {
                SecurityOutcome.ERROR to "${e.code}: ${e.message.orEmpty()}"
            }
        } catch (e: Exception) {
            SecurityOutcome.ERROR to (e.message ?: "Error")
        }
        checks.add(
            SecurityCheckResult(
                id = "safe_owner_pref",
                titleAr = "السماح بتحديث تفضيل الظهور الآمن للمالك",
                titleEn = "Allow safe owner preference update (publicVisible)",
                expectedOutcome = SecurityOutcome.ALLOWED,
                actualOutcome = prefOutcome.first,
                detail = prefOutcome.second
            )
        )

        return SecuritySuiteReport(
            environment = env,
            hostLabel = host,
            safetyBlocked = false,
            blockMessageAr = "",
            blockMessageEn = "",
            results = checks
        )
    }
}
