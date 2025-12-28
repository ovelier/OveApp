package com.oveapp.di

import com.oveapp.data.repository.IMapRepository
import com.oveapp.data.repository.MapRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton // 确保全局使用同一个 Repository 实例
    abstract fun bindMapRepository(
        mapRepositoryImpl: MapRepository
    ): IMapRepository
}
