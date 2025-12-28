package com.oveapp.di

import android.content.Context
import com.oveapp.data.local.AppDatabase
import com.oveapp.data.local.dao.MapDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class) // 作用域为整个 App 生命周期
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun provideMapDao(database: AppDatabase): MapDao {
        return database.mapDao()
    }
}
