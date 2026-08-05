package com.example.sondra.domain.usecase.subscription

import com.example.sondra.domain.repository.SubscriptionRepository
import javax.inject.Inject

class RestorePurchasesUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    suspend operator fun invoke() {
        subscriptionRepository.restorePurchases()
    }
}
