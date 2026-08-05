package com.example.sondra.domain.usecase.subscription

import com.example.sondra.domain.model.SubscriptionStatus
import com.example.sondra.domain.repository.SubscriptionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSubscriptionStatusUseCase @Inject constructor(
    private val subscriptionRepository: SubscriptionRepository
) {
    operator fun invoke(): Flow<SubscriptionStatus> = subscriptionRepository.subscriptionStatus
}
