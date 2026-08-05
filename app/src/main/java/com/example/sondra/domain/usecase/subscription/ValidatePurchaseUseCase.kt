package com.example.sondra.domain.usecase.subscription

import com.example.sondra.domain.repository.SubscriptionRepository
import javax.inject.Inject

class ValidatePurchaseUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    suspend operator fun invoke(purchaseToken: String, productId: String) {
        subscriptionRepository.validatePurchase(purchaseToken, productId)
    }
}
