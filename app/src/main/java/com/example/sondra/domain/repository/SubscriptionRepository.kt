package com.example.sondra.domain.repository

import com.example.sondra.domain.model.SubscriptionStatus
import kotlinx.coroutines.flow.Flow

interface SubscriptionRepository {
    val subscriptionStatus: Flow<SubscriptionStatus>
    suspend fun refreshStatus()
    suspend fun validatePurchase(purchaseToken: String, productId: String)
    suspend fun restorePurchases()
}
