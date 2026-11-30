package com.obpiub.vkeducationpractice

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.obpiub.vkeducationpractice.data.room.AppDetailsEntity
import com.obpiub.vkeducationpractice.data.room.CatalogDatabase
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WishlistRoomTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val details = AppDetailsEntity(
        id = "example.maps",
        name = "Maps",
        developer = "Example Studio",
        category = "navigation",
        ageRating = 12,
        size = 14.75,
        iconUrl = "https://example.test/icon.png",
        screenshotUrlList = listOf("https://example.test/screen.png"),
        description = "Offline maps",
    )

    @Test
    fun missingRowThenInsertAndToggleEmitThePersistedDetails() {
        runBlocking {
            Room.inMemoryDatabaseBuilder(context, CatalogDatabase::class.java).build().useDatabase { db ->
                val dao = db.appDetailsDao()
                val flow = dao.observeById(details.id)
                assertNull(flow.first())
                assertEquals(0, dao.toggleWishlist(details.id))

                coroutineScope {
                    val emitted = async {
                        withTimeout(5_000) { flow.first { it?.isInWishlist == true } }
                    }
                    dao.saveFromServer(details)
                    assertEquals(details, flow.first())
                    assertEquals(1, dao.toggleWishlist(details.id))
                    assertEquals(details.copy(isInWishlist = true), emitted.await())
                }
            }
        }
    }

    @Test
    fun concurrentTogglesAndServerRefreshKeepEveryClick() {
        runBlocking {
            Room.inMemoryDatabaseBuilder(context, CatalogDatabase::class.java).build().useDatabase { db ->
                val dao = db.appDetailsDao()
                dao.saveFromServer(details)

                coroutineScope {
                    val toggles = List(11) { async { dao.toggleWishlist(details.id) } }
                    val refresh = async { dao.saveFromServer(details.copy(name = "Updated")) }
                    assertEquals(List(11) { 1 }, toggles.awaitAll())
                    refresh.await()
                }

                val saved = checkNotNull(dao.observeById(details.id).first())
                assertTrue(saved.isInWishlist)
                assertEquals("Updated", saved.name)
                dao.saveFromServer(details)
                assertTrue(checkNotNull(dao.observeById(details.id).first()).isInWishlist)
            }
        }
    }

    @Test
    fun wishlistSurvivesReopeningTheDatabaseAndCanBeRemoved() {
        val name = "wishlist-test-${java.util.UUID.randomUUID()}.db"
        try {
            runBlocking {
                Room.databaseBuilder(context, CatalogDatabase::class.java, name).build().useDatabase { db ->
                    db.appDetailsDao().saveFromServer(details)
                    db.appDetailsDao().toggleWishlist(details.id)
                }
                Room.databaseBuilder(context, CatalogDatabase::class.java, name).build().useDatabase { db ->
                    val dao = db.appDetailsDao()
                    assertTrue(checkNotNull(dao.observeById(details.id).first()).isInWishlist)
                    dao.toggleWishlist(details.id)
                    assertFalse(checkNotNull(dao.observeById(details.id).first()).isInWishlist)
                }
            }
        } finally {
            context.deleteDatabase(name)
        }
    }

    private inline fun <T> CatalogDatabase.useDatabase(block: (CatalogDatabase) -> T): T {
        try {
            return block(this)
        } finally {
            close()
        }
    }
}
