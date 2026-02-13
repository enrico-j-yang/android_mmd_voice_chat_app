package com.mmdviewer.app.rendering

import android.opengl.GLES30
import android.util.Log

/**
 * 着色器管理器
 * 负责加载、编译和管理 OpenGL 着色器程序
 */
class ShaderManager {

    private var shaderProgram: Int = 0

    companion object {
        private const val TAG = "ShaderManager"
        
        // 顶点着色器代码
        private const val VERTEX_SHADER_CODE = """
            #version 300 es
            
            layout(location = 0) in vec3 aPosition;
            layout(location = 1) in vec3 aNormal;
            layout(location = 2) in vec2 aTexCoord;
            layout(location = 3) in ivec4 aBoneIndices;
            layout(location = 4) in vec4 aBoneWeights;
            
            uniform mat4 uMVPMatrix;
            uniform mat4 uBoneMatrices[256];
            uniform bool uEnableBoneTransform;
            
            out vec3 vNormal;
            out vec2 vTexCoord;
            out vec3 vPosition;
            
            void main() {
                vec4 position;
                vec3 normal;
                
                if (uEnableBoneTransform) {
                    // 计算骨骼变换后的位置
                    mat4 boneTransform = mat4(0.0);
                    boneTransform += uBoneMatrices[aBoneIndices.x] * aBoneWeights.x;
                    boneTransform += uBoneMatrices[aBoneIndices.y] * aBoneWeights.y;
                    boneTransform += uBoneMatrices[aBoneIndices.z] * aBoneWeights.z;
                    boneTransform += uBoneMatrices[aBoneIndices.w] * aBoneWeights.w;
                    
                    // 变换顶点位置
                    position = boneTransform * vec4(aPosition, 1.0);
                    
                    // 变换法线
                    mat3 normalMatrix = mat3(boneTransform);
                    normal = normalMatrix * aNormal;
                } else {
                    // 不应用骨骼变换,使用原始位置
                    position = vec4(aPosition, 1.0);
                    normal = aNormal;
                }
                
                gl_Position = uMVPMatrix * position;
                
                // 传递法线、纹理坐标和位置
                vNormal = normal;
                vTexCoord = aTexCoord;
                vPosition = position.xyz;
            }
        """
        
        // 片段着色器代码
        private const val FRAGMENT_SHADER_CODE = """
            #version 300 es
            precision mediump float;
            
            in vec3 vNormal;
            in vec2 vTexCoord;
            in vec3 vPosition;
            
            uniform vec4 uDiffuseColor;
            uniform vec3 uSpecularColor;
            uniform float uSpecularPower;
            uniform sampler2D uTexture;
            uniform bool uHasTexture;
            
            out vec4 fragColor;
            
            void main() {
                // 归一化法线
                vec3 normal = normalize(vNormal);
                
                // 光照方向（简单的方向光）
                vec3 lightDir = normalize(vec3(0.5, 1.0, 0.5));
                
                // 漫反射光照
                float diff = max(dot(normal, lightDir), 0.0);
                
                // 基础颜色
                vec4 baseColor = uDiffuseColor;
                if (uHasTexture) {
                    baseColor *= texture(uTexture, vTexCoord);
                }
                
                // 环境光
                vec3 ambient = baseColor.rgb * 0.5;
                
                // 漫反射
                vec3 diffuse = baseColor.rgb * diff * 0.5;
                
                // 镜面反射
                vec3 viewDir = normalize(-vPosition);
                vec3 reflectDir = reflect(-lightDir, normal);
                float spec = pow(max(dot(viewDir, reflectDir), 0.0), uSpecularPower);
                vec3 specular = uSpecularColor * spec * 0.3;
                
                // 最终颜色
                vec3 result = ambient + diffuse + specular;
                fragColor = vec4(result, baseColor.a);
            }
        """
    }

    /**
     * 初始化着色器
     */
    fun initialize() {
        // 编译顶点着色器
        val vertexShader = loadShader(GLES30.GL_VERTEX_SHADER, VERTEX_SHADER_CODE)
        if (vertexShader == 0) {
            Log.e(TAG, "Failed to load vertex shader")
            return
        }
        
        // 编译片段着色器
        val fragmentShader = loadShader(GLES30.GL_FRAGMENT_SHADER, FRAGMENT_SHADER_CODE)
        if (fragmentShader == 0) {
            Log.e(TAG, "Failed to load fragment shader")
            GLES30.glDeleteShader(vertexShader)
            return
        }
        
        // 创建着色器程序
        shaderProgram = createProgram(vertexShader, fragmentShader)
        if (shaderProgram == 0) {
            Log.e(TAG, "Failed to create shader program")
        } else {
            Log.i(TAG, "Shader program created successfully: $shaderProgram")
        }
        
        // 删除着色器对象（已链接到程序中）
        GLES30.glDeleteShader(vertexShader)
        GLES30.glDeleteShader(fragmentShader)
    }

    /**
     * 加载并编译着色器
     */
    private fun loadShader(type: Int, shaderCode: String): Int {
        // 创建着色器对象
        val shader = GLES30.glCreateShader(type)
        if (shader == 0) {
            Log.e(TAG, "Error creating shader")
            return 0
        }
        
        // 加载着色器源代码
        GLES30.glShaderSource(shader, shaderCode)
        
        // 编译着色器
        GLES30.glCompileShader(shader)
        
        // 检查编译状态
        val compiled = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, compiled, 0)
        
        if (compiled[0] == 0) {
            // 编译失败，获取错误信息
            val error = GLES30.glGetShaderInfoLog(shader)
            Log.e(TAG, "Error compiling shader: $error")
            Log.e(TAG, "Shader code:\n$shaderCode")
            GLES30.glDeleteShader(shader)
            return 0
        }
        
        return shader
    }

    /**
     * 创建着色器程序
     */
    private fun createProgram(vertexShader: Int, fragmentShader: Int): Int {
        // 创建程序对象
        val program = GLES30.glCreateProgram()
        if (program == 0) {
            Log.e(TAG, "Error creating program")
            return 0
        }
        
        // 附加着色器
        GLES30.glAttachShader(program, vertexShader)
        GLES30.glAttachShader(program, fragmentShader)
        
        // 链接程序
        GLES30.glLinkProgram(program)
        
        // 检查链接状态
        val linked = IntArray(1)
        GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, linked, 0)
        
        if (linked[0] == 0) {
            // 链接失败，获取错误信息
            val error = GLES30.glGetProgramInfoLog(program)
            Log.e(TAG, "Error linking program: $error")
            GLES30.glDeleteProgram(program)
            return 0
        }
        
        // 验证程序
        GLES30.glValidateProgram(program)
        val validated = IntArray(1)
        GLES30.glGetProgramiv(program, GLES30.GL_VALIDATE_STATUS, validated, 0)
        
        if (validated[0] == 0) {
            val error = GLES30.glGetProgramInfoLog(program)
            Log.w(TAG, "Program validation warning: $error")
        }
        
        return program
    }

    /**
     * 获取着色器程序
     */
    fun getShaderProgram(): Int = shaderProgram

    /**
     * 释放资源
     */
    fun release() {
        if (shaderProgram != 0) {
            GLES30.glDeleteProgram(shaderProgram)
            shaderProgram = 0
        }
    }
}
