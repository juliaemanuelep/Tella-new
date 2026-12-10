package com.juliaemanuelep.tella.data.remote

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Acesso ao mesmo documento de nuvem utilizado pela versão anterior.
 * A gravação é explícita; esta classe nunca sincroniza nem sobrescreve dados sozinha.
 */
class TellaCloudLibraryDataSource(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun readBackup(uid: String): String? {
        require(uid.isNotBlank())
        val snapshot = firestore.collection("users").document(uid)
            .collection("library").document("current")
            .get().awaitResult()
        return snapshot.getString("backupJson")
    }

    suspend fun writeBackup(uid: String, backupJson: String) {
        require(uid.isNotBlank())
        require(backupJson.isNotBlank())
        firestore.collection("users").document(uid)
            .collection("library").document("current")
            .set(
                mapOf("backupJson" to backupJson, "updatedAt" to FieldValue.serverTimestamp()),
                SetOptions.merge()
            ).awaitResult()
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { result ->
        if (continuation.isActive) continuation.resume(result)
    }
    addOnFailureListener { error ->
        if (continuation.isActive) continuation.resumeWithException(error)
    }
    addOnCanceledListener {
        continuation.cancel()
    }
}
