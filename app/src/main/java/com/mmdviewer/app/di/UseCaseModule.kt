package com.mmdviewer.app.di

import com.mmdviewer.app.data.repository.FileRepository
import com.mmdviewer.app.domain.usecase.ExtractZipContentUseCase
import com.mmdviewer.app.domain.usecase.PrepareWebAssetsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Use Case Module
 * 提供 Use Case 实例
 */
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    
    /**
     * 提供 ExtractZipContentUseCase 实例
     */
    @Provides
    fun provideExtractZipContentUseCase(
        fileRepository: FileRepository
    ): ExtractZipContentUseCase {
        return ExtractZipContentUseCase(fileRepository)
    }
    
    /**
     * 提供 PrepareWebAssetsUseCase 实例
     */
    @Provides
    fun providePrepareWebAssetsUseCase(): PrepareWebAssetsUseCase {
        return PrepareWebAssetsUseCase()
    }
}
