package com.obpiub.vkeducationpractice.data

import com.obpiub.vkeducationpractice.data.room.AppDetailsDao
import com.obpiub.vkeducationpractice.data.room.toDomain
import com.obpiub.vkeducationpractice.data.room.toEntity
import com.obpiub.vkeducationpractice.domain.App
import com.obpiub.vkeducationpractice.domain.AppDetailsRepository
import com.obpiub.vkeducationpractice.domain.AppsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

class AppDetailsRepositoryImpl @Inject constructor(
    private val appsRepository: AppsRepository,
    private val dao: AppDetailsDao,
) : AppDetailsRepository {
    override suspend fun refreshAppDetails(id: String): App {
        val details = appsRepository.getApp(id)
        check(details.id == id) { "Server returned an unexpected app ID" }
        return dao.saveFromServer(details.toEntity()).toDomain()
    }

    override suspend fun toggleWishlist(id: String) {
        check(dao.toggleWishlist(id) == 1) { "App details are not available for $id" }
    }

    override fun observeAppDetails(id: String): Flow<App> = dao.observeById(id)
        .filterNotNull()
        .map { it.toDomain() }
        .distinctUntilChanged()
}
