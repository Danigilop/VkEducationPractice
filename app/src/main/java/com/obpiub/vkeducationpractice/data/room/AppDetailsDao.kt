package com.obpiub.vkeducationpractice.data.room

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AppDetailsDao {
    @Query("SELECT * FROM app_details WHERE id = :id")
    abstract fun observeById(id: String): Flow<AppDetailsEntity?>

    @Query("UPDATE app_details SET isInWishlist = NOT isInWishlist WHERE id = :id")
    abstract suspend fun toggleWishlist(id: String): Int

    @Query("SELECT isInWishlist FROM app_details WHERE id = :id")
    protected abstract suspend fun findWishlist(id: String): Boolean?

    @Upsert
    protected abstract suspend fun upsert(details: AppDetailsEntity)

    @Transaction
    open suspend fun saveFromServer(details: AppDetailsEntity): AppDetailsEntity {
        val saved = details.copy(isInWishlist = findWishlist(details.id) ?: false)
        upsert(saved)
        return saved
    }
}
