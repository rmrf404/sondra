package com.example.sondra.data.remote

import com.example.sondra.data.local.dao.RecordingDao
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserStatsService @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firebaseAuth: FirebaseAuth,
    private val recordingDao: RecordingDao
) {
    suspend fun ensureUserDocument() {
        val user = firebaseAuth.currentUser ?: return
        try {
            val docRef = firestore.collection("users").document(user.uid)
            if (!docRef.get().await().exists()) {
                docRef.set(
                    mapOf(
                        "uid" to user.uid,
                        "email" to (user.email ?: ""),
                        "createdAt" to System.currentTimeMillis()
                    )
                ).await()
            }
        } catch (_: Exception) {}
    }

    suspend fun syncStats() {
        val user = firebaseAuth.currentUser ?: return
        try {
            val count = recordingDao.getDoneRecordingCount(user.uid)
            val totalMs = recordingDao.getTotalDurationMs(user.uid)
            val totalMinutes = totalMs / 60000.0
            val avgMinutes = if (count > 0) totalMinutes / count else 0.0

            firestore.collection("users").document(user.uid)
                .update(
                    mapOf(
                        "recordingCount" to count,
                        "totalMinutes" to totalMinutes,
                        "avgMinutes" to avgMinutes,
                        "lastUpdated" to System.currentTimeMillis()
                    )
                )
                .await()
        } catch (_: Exception) {
            // Stats sync is non-critical — fail silently
        }
    }
}
