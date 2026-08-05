package com.example.sondra.data.remote

import com.example.sondra.data.remote.gemini.GeminiAnalysisResult
import com.example.sondra.domain.model.AiQuotaExceededException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.FirebaseFunctionsException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CloudFunctionsService @Inject constructor(
    private val functions: FirebaseFunctions,
    private val auth: FirebaseAuth
) {
    /**
     * Fetches the Deepgram API key from our Cloud Function.
     * The actual Deepgram API key lives in Google Cloud Secret Manager — never in the app.
     */
    suspend fun getDeepgramToken(forceRefresh: Boolean = true): String {
        // Ensure authenticated and token is fresh before calling the function
        auth.currentUser?.getIdToken(forceRefresh)?.await()
            ?: throw IllegalStateException("User not signed in")

        val result = functions
            .getHttpsCallable("getDeepgramToken")
            .call()
            .await()
        @Suppress("UNCHECKED_CAST")
        val data = result.data as Map<String, Any>
        return data["token"] as? String
            ?: throw IllegalStateException("No token in response")
    }

    /**
     * Sends the transcript to our Cloud Function, which calls Gemini server-side.
     * The Gemini API key lives in Google Cloud Secret Manager — never in the app.
     * Throws [AiQuotaExceededException] if the free tier quota is exhausted.
     */
    suspend fun generateSummary(transcript: String): GeminiAnalysisResult {
        try {
            val result = functions
                .getHttpsCallable("generateSummary")
                .call(mapOf("transcript" to transcript))
                .await()
            @Suppress("UNCHECKED_CAST")
            val data = result.data as Map<String, Any>
            return GeminiAnalysisResult(
                summary = data["summary"] as? String ?: "",
                keyPoints = (data["keyPoints"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                actionItems = (data["actionItems"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()
            )
        } catch (e: FirebaseFunctionsException) {
            if (e.code == FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED) {
                throw AiQuotaExceededException(e.message ?: "Quota exceeded")
            }
            throw e
        }
    }

    /**
     * Validates a Play Store purchase token server-side and updates the user's subscription.
     */
    suspend fun validatePurchase(purchaseToken: String, productId: String): SubscriptionStatusDto {
        val result = functions
            .getHttpsCallable("validatePurchase")
            .call(mapOf("purchaseToken" to purchaseToken, "productId" to productId))
            .await()
        @Suppress("UNCHECKED_CAST")
        return SubscriptionStatusDto.fromMap(result.data as Map<String, Any>)
    }

    /**
     * Deletes all Firestore data for the current user server-side.
     * The Auth account must be deleted client-side afterward.
     */
    suspend fun deleteUserData(): Result<Unit> {
        return try {
            functions.getHttpsCallable("deleteUserData").call().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Submits a user-reported issue for a recording.
     */
    suspend fun submitReport(recordingId: String, reportType: String, notes: String): Result<Unit> {
        return try {
            functions.getHttpsCallable("submitReport")
                .call(mapOf("recordingId" to recordingId, "reportType" to reportType, "notes" to notes))
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Fetches the current subscription status and AI usage for the authenticated user.
     */
    suspend fun getSubscriptionStatus(): SubscriptionStatusDto {
        val result = functions
            .getHttpsCallable("getSubscriptionStatus")
            .call()
            .await()
        @Suppress("UNCHECKED_CAST")
        return SubscriptionStatusDto.fromMap(result.data as Map<String, Any>)
    }
}
