package com.example.sondra.domain.usecase.subscription

import com.example.sondra.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class CheckAiQuotaUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    // Optimistic client-side check only — server enforces the real gate
    suspend operator fun invoke(): Boolean {
        return try {
            subscriptionRepository.subscriptionStatus.first().canUseAi
        } catch (e: Exception) {
            true // fail open
        }
    }
}
