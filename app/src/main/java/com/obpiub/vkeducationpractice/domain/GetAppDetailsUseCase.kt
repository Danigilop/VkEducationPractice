package com.obpiub.vkeducationpractice.domain

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class GetAppDetailsUseCase @Inject constructor(
    private val repository: AppDetailsRepository,
) {
    suspend operator fun invoke(id: String): App {
        require(id.isNotBlank()) { "App ID must not be blank" }
        return repository.refreshAppDetails(id)
    }

    fun observe(id: String): Flow<App> = repository.observeAppDetails(id)

    suspend fun toggleWishlist(id: String) = repository.toggleWishlist(id)
}
