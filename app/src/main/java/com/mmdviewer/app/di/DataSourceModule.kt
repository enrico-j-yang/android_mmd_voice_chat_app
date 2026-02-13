package com.mmdviewer.app.di

import com.mmdviewer.app.data.source.PmdParser
import com.mmdviewer.app.data.source.PmxParser
import com.mmdviewer.app.data.source.VmdParser
import com.mmdviewer.app.data.source.ZipDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Data Source Module
 * 
 * 提供 Data Source 层的依赖注入。
 * 包括文件解析器和数据源实例。
 */
@Module
@InstallIn(SingletonComponent::class)
object DataSourceModule {

    /**
     * 提供 ZipDataSource 实例
     */
    @Provides
    @Singleton
    fun provideZipDataSource(): ZipDataSource {
        return ZipDataSource()
    }

    /**
     * 提供 PmdParser 实例
     */
    @Provides
    @Singleton
    fun providePmdParser(): PmdParser {
        return PmdParser()
    }

    /**
     * 提供 PmxParser 实例
     */
    @Provides
    @Singleton
    fun providePmxParser(): PmxParser {
        return PmxParser()
    }

    /**
     * 提供 VmdParser 实例
     */
    @Provides
    @Singleton
    fun provideVmdParser(): VmdParser {
        return VmdParser()
    }
}
