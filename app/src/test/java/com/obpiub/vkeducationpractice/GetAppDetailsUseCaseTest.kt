package com.obpiub.vkeducationpractice

import com.obpiub.vkeducationpractice.domain.App
import com.obpiub.vkeducationpractice.domain.AppDetailsRepository
import com.obpiub.vkeducationpractice.domain.GetAppDetailsUseCase
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GetAppDetailsUseCaseTest {
    private val repository = DetailsRepository()
    private val getDetails = GetAppDetailsUseCase(repository)

    @Test
    fun returnsTheAppLoadedByTheRepository() = runTest {
        assertEquals(appDetails, getDetails(appDetails.id))
    }

    @Test
    fun passesTheCatalogIdUnchanged() = runTest {
        getDetails("com.example.app_123")
        assertEquals(listOf("com.example.app_123"), repository.requestedIds)
    }

    @Test
    fun rejectsBlankIdWithoutCallingTheRepository() = runTest {
        val result = runCatching { getDetails("  ") }
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertTrue(repository.requestedIds.isEmpty())
    }

    @Test
    fun propagatesNetworkFailureToTheCaller() = runTest {
        val failure = IOException("offline")
        repository.failure = failure
        assertSame(failure, runCatching { getDetails(appDetails.id) }.exceptionOrNull())
    }

    @Test
    fun propagatesCoroutineCancellationToTheCaller() = runTest {
        val failure = CancellationException("screen closed")
        repository.failure = failure
        assertSame(failure, runCatching { getDetails(appDetails.id) }.exceptionOrNull())
    }

    private class DetailsRepository : AppDetailsRepository {
        var failure: Exception? = null
        val requestedIds = mutableListOf<String>()

        override suspend fun refreshAppDetails(id: String): App {
            requestedIds.add(id)
            failure?.let { throw it }
            return appDetails
        }

        override fun observeAppDetails(id: String) = emptyFlow<App>()

        override suspend fun toggleWishlist(id: String) = error("Unexpected wishlist request")
    }
}
