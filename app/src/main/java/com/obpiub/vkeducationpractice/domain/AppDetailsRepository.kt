package com.obpiub.vkeducationpractice.domain

import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    suspend fun refreshAppDetails(id: String): App
    suspend fun toggleWishlist(id: String)
    fun observeAppDetails(id: String): Flow<App>
}
