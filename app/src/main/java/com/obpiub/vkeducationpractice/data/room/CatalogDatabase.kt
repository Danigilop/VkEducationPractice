package com.obpiub.vkeducationpractice.data.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [AppDetailsEntity::class], version = 1, exportSchema = true)
@TypeConverters(ScreenshotUrlsConverter::class)
abstract class CatalogDatabase : RoomDatabase() {
    abstract fun appDetailsDao(): AppDetailsDao
}
