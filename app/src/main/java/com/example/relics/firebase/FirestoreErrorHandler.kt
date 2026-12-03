package com.example.relics.firebase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException

enum class FirestoreOpType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

object FirestoreErrorHandler {
    private const val TAG = "FirestoreDiagnostics"

    fun formatAndLog(
        error: Throwable,
        opType: FirestoreOpType,
        path: String
    ): String {
        val user = FirebaseAuth.getInstance().currentUser
        val detail = if (error is FirebaseFirestoreException) {
            "code=${error.code} msg=${error.message}"
        } else {
            error.message ?: error.javaClass.simpleName
        }
        Log.e(
            TAG,
            "Firestore op=$opType path=$path uid=${user?.uid ?: "signed_out"} email=${user?.email ?: "-"} error=$detail"
        )
        return detail
    }
}
