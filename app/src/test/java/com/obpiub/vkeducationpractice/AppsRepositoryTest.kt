package com.obpiub.vkeducationpractice

import com.obpiub.vkeducationpractice.data.AppDetailsDto
import com.obpiub.vkeducationpractice.data.AppMapper
import com.obpiub.vkeducationpractice.data.AppsApi
import com.obpiub.vkeducationpractice.data.AppsRepositoryImpl
import com.obpiub.vkeducationpractice.data.CatalogAppDto
import com.obpiub.vkeducationpractice.data.CatalogAppMapper
import com.obpiub.vkeducationpractice.data.RatingApi
import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AppsRepositoryTest {
    private val api = FakeAppsApi()
    private val repository = AppsRepositoryImpl(AppMapper(), api, CatalogAppMapper(), RatingApi())

    @Test
    fun detailsAreMappedAndRequestedById() = runTest {
        assertEquals(appDetails, repository.getApp(detailsDto.id))
        assertEquals(listOf(detailsDto.id), api.requestedIds)
    }

    @Test
    fun catalogMapsItemsInServerOrder() = runTest {
        api.catalog = listOf(catalogDto.copy(id = "second"), catalogDto)
        assertEquals(listOf(catalogApp.copy(id = "second"), catalogApp), repository.getCatalog())
    }

    @Test
    fun emptyCatalogReturnsEmptyList() = runTest {
        api.catalog = emptyList()
        assertTrue(repository.getCatalog().isEmpty())
    }

    @Test
    fun detailsReadAgainAfterTheServerChanges() = runTest {
        assertEquals(appDetails, repository.getApp(detailsDto.id))
        api.details = detailsDto.copy(description = "New description")
        assertEquals(appDetails.copy(description = "New description"), repository.getApp(detailsDto.id))
        assertEquals(listOf(detailsDto.id, detailsDto.id), api.requestedIds)
    }

    @Test
    fun detailsNetworkFailureIsPropagated() = runTest {
        val failure = IOException("offline")
        api.detailsFailure = failure
        assertSame(failure, runCatching { repository.getApp(detailsDto.id) }.exceptionOrNull())
    }

    @Test
    fun parallelRatingsReturnOneRatingPerRequestedId() = runTest {
        val ids = listOf("maps", "weather")
        val ratings = repository.loadRatingsInParallel(ids)
        assertEquals(ids.toSet(), ratings.keys)
        assertTrue(ratings.values.all { it in 3.0f..5.0f })
    }

    private class FakeAppsApi : AppsApi {
        var catalog = listOf(catalogDto)
        var details = detailsDto
        var detailsFailure: IOException? = null
        val requestedIds = mutableListOf<String>()

        override suspend fun getCatalogApp(): List<CatalogAppDto> = catalog

        override suspend fun getAppDetails(id: String): AppDetailsDto {
            requestedIds.add(id)
            detailsFailure?.let { throw it }
            return details
        }
    }
}
