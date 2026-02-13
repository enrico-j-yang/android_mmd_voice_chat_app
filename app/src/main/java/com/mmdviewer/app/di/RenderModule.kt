package com.mmdviewer.app.di

import com.mmdviewer.app.rendering.AnimationEngine
import com.mmdviewer.app.rendering.MmdRenderer
import com.mmdviewer.app.rendering.ShaderManager
import com.mmdviewer.app.rendering.TextureManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Render Module
 * 
 * 提供渲染引擎相关的依赖注入。
 * 包括渲染器、动画引擎、着色器管理器和纹理管理器。
 */
@Module
@InstallIn(SingletonComponent::class)
object RenderModule {

    /**
     * 提供 MmdRenderer 实例
     * 
     * 注意：MmdRenderer 是单例，在整个应用生命周期中共享
     */
    @Provides
    @Singleton
    fun provideMmdRenderer(): MmdRenderer {
        return MmdRenderer()
    }

    /**
     * 提供 AnimationEngine 实例
     */
    @Provides
    @Singleton
    fun provideAnimationEngine(): AnimationEngine {
        return AnimationEngine()
    }

    /**
     * 提供 ShaderManager 实例
     * 
     * 注意：ShaderManager 需要在 OpenGL 上下文中初始化，
     * 这里只是提供实例，实际初始化在 MmdRenderer 中进行。
     */
    @Provides
    fun provideShaderManager(): ShaderManager {
        return ShaderManager()
    }

    /**
     * 提供 TextureManager 实例
     * 
     * 注意：TextureManager 需要在 OpenGL 上下文中使用，
     * 这里只是提供实例，实际使用在 MmdRenderer 中进行。
     */
    @Provides
    fun provideTextureManager(): TextureManager {
        return TextureManager()
    }
}
