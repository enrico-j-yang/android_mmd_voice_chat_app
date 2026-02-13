package com.mmdviewer.app.rendering

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.mmdviewer.app.data.model.MmdModel
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * MMD 渲染器
 * 负责使用 OpenGL ES 3.0 渲染 MMD 模型
 */
class MmdRenderer : GLSurfaceView.Renderer {

    // 渲染管理器
    private var shaderManager: ShaderManager? = null
    private var textureManager: TextureManager? = null
    
    // 动画引擎
    private var animationEngine: com.mmdviewer.app.rendering.AnimationEngine? = null
    
    // 当前模型
    var currentModel: MmdModel? = null
        private set
    private var modelBuffers: ModelBuffers? = null
    private var pendingModel: MmdModel? = null // 等待上传的模型
    
    // 当前动作
    var currentMotion: com.mmdviewer.app.data.model.VmdMotion? = null
        private set
    
    // 时间管理（用于动画）
    private var lastFrameTime = 0L
    
    // 变换矩阵
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val tempMatrix = FloatArray(16)
    
    // 相机参数
    private var cameraDistance = 35f  // 增加相机距离,看到完整模型
    private var cameraRotationX = 10f  // 向下倾斜10度
    private var cameraRotationY = 180f  // 旋转180度,从正面看
    private var cameraTranslationX = 0f
    private var cameraTranslationY = 8f  // 向上移动,居中显示
    
    // 骨骼变换矩阵（用于动画）
    private val boneMatrices = FloatArray(256 * 16) // 最多 256 个骨骼
    
    // 渲染状态
    private var isInitialized = false
    private var surfaceWidth = 0
    private var surfaceHeight = 0
    
    // 测试模式
    private var testMode = true // 设置为 true 启用测试模式
    private var testRotation = 0f
    
    /**
     * Surface 创建时调用
     * 初始化 OpenGL 状态和资源
     */
    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // 检查 OpenGL ES 版本
        val version = GLES30.glGetString(GLES30.GL_VERSION)
        android.util.Log.i("MmdRenderer", "OpenGL ES version: $version")
        
        // 初始化管理器
        shaderManager = ShaderManager()
        textureManager = TextureManager()
        
        // 设置清除颜色（深灰色背景）
        GLES30.glClearColor(0.2f, 0.2f, 0.2f, 1.0f)
        
        // 启用深度测试
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glDepthFunc(GLES30.GL_LEQUAL)
        
        // 启用背面剔除
        GLES30.glEnable(GLES30.GL_CULL_FACE)
        GLES30.glCullFace(GLES30.GL_BACK)
        
        // 启用混合（用于透明度）
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        
        // 初始化着色器
        shaderManager?.initialize()
        
        // 初始化模型矩阵为单位矩阵
        Matrix.setIdentityM(modelMatrix, 0)
        
        // 初始化骨骼矩阵为单位矩阵
        for (i in 0 until 256) {
            Matrix.setIdentityM(boneMatrices, i * 16)
        }
        
        isInitialized = true
        
        android.util.Log.i("MmdRenderer", "OpenGL initialized successfully")
    }

    /**
     * Surface 尺寸改变时调用
     * 更新视口和投影矩阵
     */
    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        surfaceWidth = width
        surfaceHeight = height
        
        // 设置视口
        GLES30.glViewport(0, 0, width, height)
        
        // 计算宽高比
        val aspect = width.toFloat() / height.toFloat()
        
        // 设置透视投影矩阵
        val fov = 45f // 视野角度
        val near = 0.1f // 近裁剪面
        val far = 100f // 远裁剪面
        Matrix.perspectiveM(projectionMatrix, 0, fov, aspect, near, far)
        
        android.util.Log.i("MmdRenderer", "Surface changed: ${width}x${height}, aspect: $aspect")
    }

    /**
     * 每帧渲染时调用
     */
    override fun onDrawFrame(gl: GL10?) {
        if (!isInitialized) {
            android.util.Log.w("MmdRenderer", "渲染器未初始化, 实例: ${this.hashCode()}")
            return
        }
        
        // 清除颜色和深度缓冲
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        
        // 测试模式：渲染一个旋转的正方形
        if (testMode) {
            renderTestSquare()
            return
        }
        
        // 检查是否有待上传的模型
        pendingModel?.let { model ->
            android.util.Log.i("MmdRenderer", "上传待处理的模型到 GPU: ${model.name}, 渲染器实例: ${this.hashCode()}")
            
            // 释放旧模型的资源
            currentModel?.let { oldModel ->
                // 释放旧模型的纹理
                for (texture in oldModel.textures) {
                    if (texture.glTextureId != -1) {
                        textureManager?.releaseTexture(texture.glTextureId)
                        texture.glTextureId = -1
                    }
                }
            }
            
            // 释放旧的模型缓冲
            modelBuffers?.release()
            
            // 设置新模型
            currentModel = model
            modelBuffers = uploadModelToGpu(model)
            
            // 上传新模型的纹理
            for (texture in model.textures) {
                // 重置纹理ID并重新上传
                texture.glTextureId = -1
                texture.glTextureId = textureManager?.loadTexture(texture.bitmap) ?: -1
            }
            
            pendingModel = null
        }
        
        // 更新动画
        val currentTime = System.currentTimeMillis()
        if (lastFrameTime > 0) {
            val deltaTime = (currentTime - lastFrameTime) / 1000f
            animationEngine?.let { engine ->
                val boneMatrices = engine.updateAnimation(deltaTime)
                updateBoneMatrices(boneMatrices)
            }
        }
        lastFrameTime = currentTime
        
        // 更新视图矩阵
        updateViewMatrix()
        
        // 渲染模型
        currentModel?.let { model ->
            modelBuffers?.let { buffers ->
                renderModel(model, buffers)
            } ?: run {
                android.util.Log.w("MmdRenderer", "模型缓冲为空,无法渲染, 渲染器实例: ${this.hashCode()}")
            }
        }
    }
    
    /**
     * 渲染测试正方形
     */
    private fun renderTestSquare() {
        // 更新旋转角度
        testRotation += 1f
        if (testRotation >= 360f) testRotation = 0f
        
        // 正方形顶点 (x, y, z)
        val vertices = floatArrayOf(
            -0.5f,  0.5f, 0f,  // 左上
            -0.5f, -0.5f, 0f,  // 左下
             0.5f, -0.5f, 0f,  // 右下
             0.5f,  0.5f, 0f   // 右上
        )
        
        // 颜色 (r, g, b, a)
        val colors = floatArrayOf(
            1f, 0f, 0f, 1f,  // 红色
            0f, 1f, 0f, 1f,  // 绿色
            0f, 0f, 1f, 1f,  // 蓝色
            1f, 1f, 0f, 1f   // 黄色
        )
        
        // 索引
        val indices = shortArrayOf(
            0, 1, 2,  // 第一个三角形
            0, 2, 3   // 第二个三角形
        )
        
        // 创建缓冲区
        val vertexBuffer = java.nio.ByteBuffer.allocateDirect(vertices.size * 4)
            .order(java.nio.ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(vertices)
        vertexBuffer.position(0)
        
        val colorBuffer = java.nio.ByteBuffer.allocateDirect(colors.size * 4)
            .order(java.nio.ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(colors)
        colorBuffer.position(0)
        
        val indexBuffer = java.nio.ByteBuffer.allocateDirect(indices.size * 2)
            .order(java.nio.ByteOrder.nativeOrder())
            .asShortBuffer()
            .put(indices)
        indexBuffer.position(0)
        
        // 设置模型矩阵（旋转）
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, testRotation, 0f, 0f, 1f)
        
        // 设置视图矩阵
        Matrix.setLookAtM(viewMatrix, 0,
            0f, 0f, 3f,   // 相机位置
            0f, 0f, 0f,   // 目标位置
            0f, 1f, 0f    // 上方向
        )
        
        // 计算 MVP 矩阵
        Matrix.multiplyMM(tempMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, tempMatrix, 0)
        
        // 简单的顶点着色器
        val vertexShaderCode = """
            attribute vec4 vPosition;
            attribute vec4 vColor;
            uniform mat4 uMVPMatrix;
            varying vec4 fColor;
            void main() {
                gl_Position = uMVPMatrix * vPosition;
                fColor = vColor;
            }
        """.trimIndent()
        
        // 简单的片段着色器
        val fragmentShaderCode = """
            precision mediump float;
            varying vec4 fColor;
            void main() {
                gl_FragColor = fColor;
            }
        """.trimIndent()
        
        // 编译着色器（简化版，实际应该缓存）
        val vertexShader = GLES30.glCreateShader(GLES30.GL_VERTEX_SHADER)
        GLES30.glShaderSource(vertexShader, vertexShaderCode)
        GLES30.glCompileShader(vertexShader)
        
        val fragmentShader = GLES30.glCreateShader(GLES30.GL_FRAGMENT_SHADER)
        GLES30.glShaderSource(fragmentShader, fragmentShaderCode)
        GLES30.glCompileShader(fragmentShader)
        
        val program = GLES30.glCreateProgram()
        GLES30.glAttachShader(program, vertexShader)
        GLES30.glAttachShader(program, fragmentShader)
        GLES30.glLinkProgram(program)
        
        // 使用程序
        GLES30.glUseProgram(program)
        
        // 获取属性位置
        val positionHandle = GLES30.glGetAttribLocation(program, "vPosition")
        val colorHandle = GLES30.glGetAttribLocation(program, "vColor")
        val mvpMatrixHandle = GLES30.glGetUniformLocation(program, "uMVPMatrix")
        
        // 启用顶点属性
        GLES30.glEnableVertexAttribArray(positionHandle)
        GLES30.glVertexAttribPointer(positionHandle, 3, GLES30.GL_FLOAT, false, 12, vertexBuffer)
        
        GLES30.glEnableVertexAttribArray(colorHandle)
        GLES30.glVertexAttribPointer(colorHandle, 4, GLES30.GL_FLOAT, false, 16, colorBuffer)
        
        // 设置 MVP 矩阵
        GLES30.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0)
        
        // 绘制
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, 6, GLES30.GL_UNSIGNED_SHORT, indexBuffer)
        
        // 禁用顶点属性
        GLES30.glDisableVertexAttribArray(positionHandle)
        GLES30.glDisableVertexAttribArray(colorHandle)
        
        // 清理
        GLES30.glDeleteShader(vertexShader)
        GLES30.glDeleteShader(fragmentShader)
        GLES30.glDeleteProgram(program)
        
        // 每秒记录一次
        if (System.currentTimeMillis() % 1000 < 16) {
            android.util.Log.d("MmdRenderer", "测试模式：渲染旋转正方形，角度: $testRotation")
        }
    }

    /**
     * 更新视图矩阵
     * 根据相机参数计算视图变换
     */
    private fun updateViewMatrix() {
        // 计算相机位置
        val eyeX = cameraTranslationX
        val eyeY = cameraTranslationY
        val eyeZ = cameraDistance
        
        // 设置 Look At 矩阵
        Matrix.setLookAtM(
            viewMatrix, 0,
            eyeX, eyeY, eyeZ,  // 相机位置
            eyeX, eyeY, 0f,     // 目标位置
            0f, 1f, 0f          // 上方向
        )
        
        // 应用旋转
        Matrix.rotateM(viewMatrix, 0, cameraRotationX, 1f, 0f, 0f)
        Matrix.rotateM(viewMatrix, 0, cameraRotationY, 0f, 1f, 0f)
    }

    /**
     * 渲染模型
     */
    private fun renderModel(model: MmdModel, buffers: ModelBuffers) {
        val shader = shaderManager?.getShaderProgram()
        if (shader == null) {
            android.util.Log.e("MmdRenderer", "着色器程序为空")
            return
        }
        
        // 使用着色器程序
        GLES30.glUseProgram(shader)
        
        // 计算 MVP 矩阵
        Matrix.multiplyMM(tempMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, tempMatrix, 0)
        
        // 设置 MVP 矩阵 uniform
        val mvpMatrixHandle = GLES30.glGetUniformLocation(shader, "uMVPMatrix")
        GLES30.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0)
        
        // 设置骨骼矩阵 uniform
        val boneMatricesHandle = GLES30.glGetUniformLocation(shader, "uBoneMatrices")
        GLES30.glUniformMatrix4fv(boneMatricesHandle, 256, false, boneMatrices, 0)
        
        // 设置是否启用骨骼变换（只有在动画播放时才启用）
        val enableBoneTransformHandle = GLES30.glGetUniformLocation(shader, "uEnableBoneTransform")
        val isAnimationPlaying = animationEngine?.isPlaying() ?: false
        GLES30.glUniform1i(enableBoneTransformHandle, if (isAnimationPlaying) 1 else 0)
        
        // 绑定 VAO
        GLES30.glBindVertexArray(buffers.vao)
        
        // 记录第一次渲染
        if (System.currentTimeMillis() % 5000 < 16) {
            android.util.Log.d("MmdRenderer", "渲染模型: ${model.name}, 材质数: ${model.materials.size}, VAO: ${buffers.vao}")
        }
        
        // 按材质渲染
        for ((index, material) in model.materials.withIndex()) {
            // 设置是否有纹理
            val hasTexture = material.textureIndex >= 0 && material.textureIndex < model.textures.size
            val hasTextureHandle = GLES30.glGetUniformLocation(shader, "uHasTexture")
            GLES30.glUniform1i(hasTextureHandle, if (hasTexture) 1 else 0)
            
            // 调试日志 - 显示所有材质信息
            if (System.currentTimeMillis() % 5000 < 16) {
                android.util.Log.d("MmdRenderer", "材质 $index: name=${material.name}, hasTexture=$hasTexture, textureIndex=${material.textureIndex}, " +
                    "diffuse=(${material.diffuseColor.x}, ${material.diffuseColor.y}, ${material.diffuseColor.z}, ${material.diffuseColor.w})")
            }
            
            // 绑定纹理
            if (hasTexture) {
                val texture = model.textures[material.textureIndex]
                textureManager?.bindTexture(texture.glTextureId, 0)
                
                // 设置纹理采样器
                val textureHandle = GLES30.glGetUniformLocation(shader, "uTexture")
                GLES30.glUniform1i(textureHandle, 0)
            }
            
            // 设置材质 uniform
            setMaterialUniforms(shader, material)
            
            // 绘制
            GLES30.glDrawElements(
                GLES30.GL_TRIANGLES,
                material.indexCount,
                GLES30.GL_UNSIGNED_INT,
                material.indexOffset * 4 // 字节偏移
            )
            
            // 检查 OpenGL 错误
            val error = GLES30.glGetError()
            if (error != GLES30.GL_NO_ERROR && System.currentTimeMillis() % 1000 < 16) {
                android.util.Log.e("MmdRenderer", "渲染材质 $index 时发生 OpenGL 错误: $error")
            }
        }
        
        // 解绑 VAO
        GLES30.glBindVertexArray(0)
    }

    /**
     * 设置材质 uniform
     */
    private fun setMaterialUniforms(shader: Int, material: com.mmdviewer.app.data.model.Material) {
        // 漫反射颜色
        val diffuseHandle = GLES30.glGetUniformLocation(shader, "uDiffuseColor")
        GLES30.glUniform4f(
            diffuseHandle,
            material.diffuseColor.x,
            material.diffuseColor.y,
            material.diffuseColor.z,
            material.diffuseColor.w
        )
        
        // 镜面反射颜色
        val specularHandle = GLES30.glGetUniformLocation(shader, "uSpecularColor")
        GLES30.glUniform3f(
            specularHandle,
            material.specularColor.x,
            material.specularColor.y,
            material.specularColor.z
        )
        
        // 镜面反射强度
        val specularPowerHandle = GLES30.glGetUniformLocation(shader, "uSpecularPower")
        GLES30.glUniform1f(specularPowerHandle, material.specularPower)
    }

    /**
     * 设置要渲染的模型
     * 模型将在下一帧渲染时上传到 GPU
     */
    fun setModel(model: MmdModel) {
        android.util.Log.i("MmdRenderer", "设置模型：${model.name}, 渲染器实例: ${this.hashCode()}")
        
        // 检查是否是同一个模型对象
        if (currentModel === model) {
            android.util.Log.i("MmdRenderer", "模型对象相同,跳过重新上传")
            return
        }
        
        pendingModel = model
        testMode = false // 退出测试模式，开始渲染 MMD 模型
        android.util.Log.i("MmdRenderer", "测试模式已关闭，准备渲染 MMD 模型")
    }

    /**
     * 释放模型资源
     */
    fun releaseModel() {
        modelBuffers?.release()
        modelBuffers = null
        currentModel = null
        android.util.Log.i("MmdRenderer", "Model released")
    }

    /**
     * 设置动作
     */
    fun setMotion(motion: com.mmdviewer.app.data.model.VmdMotion) {
        currentMotion = motion
        android.util.Log.i("MmdRenderer", "Motion set: ${motion.name}")
    }

    /**
     * 释放动作资源
     */
    fun releaseMotion() {
        currentMotion = null
        android.util.Log.i("MmdRenderer", "Motion released")
    }
    
    /**
     * 设置动画引擎
     */
    fun setAnimationEngine(engine: com.mmdviewer.app.rendering.AnimationEngine) {
        animationEngine = engine
        android.util.Log.i("MmdRenderer", "Animation engine set")
    }

    /**
     * 上传模型数据到 GPU
     */
    private fun uploadModelToGpu(model: MmdModel): ModelBuffers {
        // 创建 VAO
        val vaoArray = IntArray(1)
        GLES30.glGenVertexArrays(1, vaoArray, 0)
        val vao = vaoArray[0]
        
        // 绑定 VAO
        GLES30.glBindVertexArray(vao)
        
        // 创建 VBO（顶点位置）
        val vbo = createBuffer(model.vertices)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, 0)
        
        // 创建 NBO（法线）
        val nbo = createBuffer(model.normals)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, nbo)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, 0, 0)
        
        // 创建 TBO（纹理坐标）
        val tbo = createBuffer(model.texCoords)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, tbo)
        GLES30.glEnableVertexAttribArray(2)
        GLES30.glVertexAttribPointer(2, 2, GLES30.GL_FLOAT, false, 0, 0)
        
        // 创建骨骼索引缓冲
        val boneIndexBuffer = createIntBuffer(model.boneIndices)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, boneIndexBuffer)
        GLES30.glEnableVertexAttribArray(3)
        GLES30.glVertexAttribPointer(3, 4, GLES30.GL_INT, false, 0, 0)
        
        // 创建骨骼权重缓冲
        val boneWeightBuffer = createBuffer(model.boneWeights)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, boneWeightBuffer)
        GLES30.glEnableVertexAttribArray(4)
        GLES30.glVertexAttribPointer(4, 4, GLES30.GL_FLOAT, false, 0, 0)
        
        // 创建 EBO（索引）
        val ebo = createIntBuffer(model.indices)
        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, ebo)
        
        // 解绑 VAO
        GLES30.glBindVertexArray(0)
        
        android.util.Log.i("MmdRenderer", "Model uploaded to GPU: VAO=$vao, vertices=${model.vertices.size/3}, indices=${model.indices.size}")
        
        return ModelBuffers(vao, vbo, nbo, tbo, ebo)
    }
    
    /**
     * 创建浮点数缓冲对象
     */
    private fun createBuffer(data: FloatArray): Int {
        val bufferArray = IntArray(1)
        GLES30.glGenBuffers(1, bufferArray, 0)
        val buffer = bufferArray[0]
        
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, buffer)
        
        val byteBuffer = java.nio.ByteBuffer.allocateDirect(data.size * 4)
        byteBuffer.order(java.nio.ByteOrder.nativeOrder())
        val floatBuffer = byteBuffer.asFloatBuffer()
        floatBuffer.put(data)
        floatBuffer.position(0)
        
        GLES30.glBufferData(
            GLES30.GL_ARRAY_BUFFER,
            data.size * 4,
            floatBuffer,
            GLES30.GL_STATIC_DRAW
        )
        
        return buffer
    }
    
    /**
     * 创建整数缓冲对象
     */
    private fun createIntBuffer(data: IntArray): Int {
        val bufferArray = IntArray(1)
        GLES30.glGenBuffers(1, bufferArray, 0)
        val buffer = bufferArray[0]
        
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, buffer)
        
        val byteBuffer = java.nio.ByteBuffer.allocateDirect(data.size * 4)
        byteBuffer.order(java.nio.ByteOrder.nativeOrder())
        val intBuffer = byteBuffer.asIntBuffer()
        intBuffer.put(data)
        intBuffer.position(0)
        
        GLES30.glBufferData(
            GLES30.GL_ARRAY_BUFFER,
            data.size * 4,
            intBuffer,
            GLES30.GL_STATIC_DRAW
        )
        
        return buffer
    }

    /**
     * 更新相机变换
     */
    fun updateCamera(
        distance: Float,
        rotationX: Float,
        rotationY: Float,
        translationX: Float,
        translationY: Float
    ) {
        cameraDistance = distance
        cameraRotationX = rotationX
        cameraRotationY = rotationY
        cameraTranslationX = translationX
        cameraTranslationY = translationY
    }

    /**
     * 更新骨骼变换矩阵（用于动画）
     */
    fun updateBoneMatrices(matrices: FloatArray) {
        if (matrices.size <= boneMatrices.size) {
            System.arraycopy(matrices, 0, boneMatrices, 0, matrices.size)
        }
    }

    /**
     * 释放资源
     */
    fun release() {
        modelBuffers?.release()
        textureManager?.release()
        shaderManager?.release()
    }

    /**
     * 模型缓冲对象
     * 存储 OpenGL 缓冲对象的句柄
     */
    data class ModelBuffers(
        val vao: Int,           // Vertex Array Object
        val vbo: Int,           // Vertex Buffer Object
        val nbo: Int,           // Normal Buffer Object
        val tbo: Int,           // Texture Coordinate Buffer Object
        val ebo: Int            // Element Buffer Object
    ) {
        fun release() {
            if (vao != 0) GLES30.glDeleteVertexArrays(1, intArrayOf(vao), 0)
            if (vbo != 0) GLES30.glDeleteBuffers(1, intArrayOf(vbo), 0)
            if (nbo != 0) GLES30.glDeleteBuffers(1, intArrayOf(nbo), 0)
            if (tbo != 0) GLES30.glDeleteBuffers(1, intArrayOf(tbo), 0)
            if (ebo != 0) GLES30.glDeleteBuffers(1, intArrayOf(ebo), 0)
        }
    }
}
