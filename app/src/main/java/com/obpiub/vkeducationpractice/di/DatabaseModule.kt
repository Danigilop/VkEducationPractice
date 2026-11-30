package com.obpiub.vkeducationpractice.di

import android.content.Context
import androidx.room.Room
import com.obpiub.vkeducationpractice.data.room.AppDetailsDao
import com.obpiub.vkeducationpractice.data.room.CatalogDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideCatalogDatabase(@ApplicationContext context: Context): CatalogDatabase =
        Room.databaseBuilder(context, CatalogDatabase::class.java, "catalog.db").build()

    @Provides
    fun provideAppDetailsDao(database: CatalogDatabase): AppDetailsDao = database.appDetailsDao()
}
