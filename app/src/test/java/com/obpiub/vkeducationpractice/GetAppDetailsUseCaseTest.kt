package com.obpiub.vkeducationpractice

import com.obpiub.vkeducationpractice.domain.App
import com.obpiub.vkeducationpractice.domain.AppsRepository
import com.obpiub.vkeducationpractice.domain.GetAppDetailsUseCase
import java.io.IOException
import kotlinx.coroutines.CancellationException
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

    private class DetailsRepository : AppsRepository {
        var failure: Exception? = null
        val requestedIds = mutableListOf<String>()

        override suspend fun getApp(id: String): App {
            requestedIds.add(id)
            failure?.let { throw it }
            return appDetails
        }

        override suspend fun getCatalog() = error("Unexpected catalog request")

        override suspend fun loadRatingsSequentially(ids: List<String>) = error("Unexpected ratings request")

        override suspend fun loadRatingsInParallel(ids: List<String>) = error("Unexpected ratings request")
    }
}
