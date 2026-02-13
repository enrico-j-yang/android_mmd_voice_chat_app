package com.mmdviewer.app.di

import android.content.Context
import com.mmdviewer.app.data.repository.FileRepository
import com.mmdviewer.app.data.repository.FileRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Repository Module
 * 提供 Repository 实例
 */
@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    /**
     * 提供 FileRepository 实例
     */
    @Provides
    @Singleton
    fun provideFileRepository(
        @ApplicationContext context: Context
    ): FileRepository {
        return FileRepositoryImpl(context)
    }
}
