/**
 * MMD Viewer - Three.js 渲染引擎
 * 负责 MMD 模型的加载、渲染和动画播放
 */

class MMDViewer {
    constructor() {
        // 场景组件
        this.scene = null;
        this.camera = null;
        this.renderer = null;
        this.controls = null;
        
        // MMD 相关
        this.mesh = null;
        this.helper = null;
        this.clock = new THREE.Clock();
        
        // 状态
        this.isInitialized = false;
        this.isAnimating = false;
        
        // 初始化
        this.init();
    }
    
    /**
     * 初始化 Three.js 场景
     */
    init() {
        try {
            console.log('初始化 MMD Viewer...');
            
            // 创建场景
            this.scene = new THREE.Scene();
            this.scene.background = new THREE.Color(0xffffff);
            
            // 创建相机
            const container = document.getElementById('container');
            const width = container.clientWidth;
            const height = container.clientHeight;
            
            this.camera = new THREE.PerspectiveCamera(
                45,
                width / height,
                1,
                2000
            );
            this.camera.position.set(0, 10, 30);
            
            // 创建渲染器
            this.renderer = new THREE.WebGLRenderer({ 
                antialias: true,
                alpha: false
            });
            this.renderer.setSize(width, height);
            this.renderer.setPixelRatio(window.devicePixelRatio);
            this.renderer.shadowMap.enabled = true;
            this.renderer.shadowMap.type = THREE.PCFSoftShadowMap;
            
            // 将渲染器添加到容器
            container.appendChild(this.renderer.domElement);
            
            // 创建轨道控制器
            this.controls = new THREE.OrbitControls(this.camera, this.renderer.domElement);
            this.controls.target.set(0, 10, 0);
            this.controls.minDistance = 5;
            this.controls.maxDistance = 100;
            this.controls.enableDamping = true;
            this.controls.dampingFactor = 0.05;
            this.controls.update();
            
            // 添加光照
            this.setupLights();
            
            // 添加网格地面（可选）
            this.addGrid();
            
            // 初始化 MMD 动画辅助类
            this.helper = new THREE.MMDAnimationHelper();
            
            // 监听窗口大小变化
            window.addEventListener('resize', () => this.onWindowResize());
            
            // 开始渲染循环
            this.isInitialized = true;
            this.animate();
            
            console.log('MMD Viewer 初始化成功');
            
            // 通知 Android 层初始化完成
            this.notifyAndroid('onViewerInitialized', 'success');
            
        } catch (error) {
            console.error('初始化失败:', error);
            this.showError('初始化失败: ' + error.message);
            this.notifyAndroid('onError', '初始化失败: ' + error.message);
        }
    }
    
    /**
     * 设置光照
     */
    setupLights() {
        // 环境光
        const ambient = new THREE.AmbientLight(0xffffff, 0.6);
        this.scene.add(ambient);
        
        // 方向光
        const directional = new THREE.DirectionalLight(0xffffff, 0.8);
        directional.position.set(1, 1, 1).normalize();
        directional.castShadow = true;
        directional.shadow.mapSize.width = 2048;
        directional.shadow.mapSize.height = 2048;
        this.scene.add(directional);
        
        // 补光
        const fillLight = new THREE.DirectionalLight(0xffffff, 0.3);
        fillLight.position.set(-1, 0.5, -1).normalize();
        this.scene.add(fillLight);
    }
    
    /**
     * 添加网格地面
     */
    addGrid() {
        const gridHelper = new THREE.GridHelper(100, 50, 0xcccccc, 0xeeeeee);
        gridHelper.position.y = 0;
        this.scene.add(gridHelper);
    }
    
    /**
     * 渲染循环
     */
    animate() {
        if (!this.isInitialized) return;
        
        requestAnimationFrame(() => this.animate());
        
        const delta = this.clock.getDelta();
        
        // 更新动画
        if (this.helper && this.isAnimating) {
            this.helper.update(delta);
        }
        
        // 更新控制器
        if (this.controls) {
            this.controls.update();
        }
        
        // 渲染场景
        if (this.renderer && this.scene && this.camera) {
            this.renderer.render(this.scene, this.camera);
        }
    }
    
    /**
     * 窗口大小调整处理
     */
    onWindowResize() {
        if (!this.camera || !this.renderer) return;
        
        const container = document.getElementById('container');
        const width = container.clientWidth;
        const height = container.clientHeight;
        
        this.camera.aspect = width / height;
        this.camera.updateProjectionMatrix();
        this.renderer.setSize(width, height);
        
        console.log('窗口大小调整:', width, 'x', height);
    }
    
    /**
     * 显示加载提示
     */
    showLoading(show = true) {
        const loading = document.getElementById('loading');
        if (loading) {
            if (show) {
                loading.classList.add('show');
            } else {
                loading.classList.remove('show');
            }
        }
    }
    
    /**
     * 显示错误提示
     */
    showError(message) {
        const error = document.getElementById('error');
        if (error) {
            error.textContent = message;
            error.classList.add('show');
            
            // 5秒后自动隐藏
            setTimeout(() => {
                error.classList.remove('show');
            }, 5000);
        }
        console.error(message);
    }
    
    /**
     * 通知 Android 层
     */
    notifyAndroid(method, data) {
        try {
            if (window.AndroidBridge && typeof window.AndroidBridge[method] === 'function') {
                window.AndroidBridge[method](data);
            } else {
                console.log('AndroidBridge 未就绪:', method, data);
            }
        } catch (error) {
            console.error('通知 Android 失败:', error);
        }
    }
}

// 创建全局实例
console.log('创建 MMDViewer 实例...');
window.mmdViewer = new MMDViewer();

    /**
     * 加载 MMD 模型
     * @param {string} modelUrl - 模型文件的 URL (file:// 或 http://)
     */
    async loadModel(modelUrl) {
        try {
            console.log('开始加载模型:', modelUrl);
            this.showLoading(true);
            
            // 移除旧模型
            if (this.mesh) {
                console.log('移除旧模型');
                this.scene.remove(this.mesh);
                
                // 从动画辅助类中移除
                if (this.helper) {
                    this.helper.remove(this.mesh);
                }
                
                // 释放资源
                if (this.mesh.geometry) {
                    this.mesh.geometry.dispose();
                }
                if (this.mesh.material) {
                    if (Array.isArray(this.mesh.material)) {
                        this.mesh.material.forEach(mat => mat.dispose());
                    } else {
                        this.mesh.material.dispose();
                    }
                }
                
                this.mesh = null;
            }
            
            // 创建 MMD 加载器
            const loader = new THREE.MMDLoader();
            
            // 加载模型
            this.mesh = await new Promise((resolve, reject) => {
                loader.load(
                    modelUrl,
                    (mesh) => {
                        console.log('模型加载成功');
                        resolve(mesh);
                    },
                    (xhr) => {
                        // 加载进度
                        if (xhr.lengthComputable) {
                            const percentComplete = (xhr.loaded / xhr.total) * 100;
                            console.log('加载进度:', percentComplete.toFixed(2) + '%');
                        }
                    },
                    (error) => {
                        console.error('模型加载失败:', error);
                        reject(error);
                    }
                );
            });
            
            // 添加到场景
            this.scene.add(this.mesh);
            
            // 添加到动画辅助类（不带动画）
            this.helper.add(this.mesh, {
                animation: null,
                physics: false
            });
            
            // 调整相机位置以适应模型
            this.fitCameraToModel();
            
            this.showLoading(false);
            
            // 提取模型名称
            const modelName = modelUrl.split('/').pop();
            console.log('模型加载完成:', modelName);
            
            // 通知 Android 层
            this.notifyAndroid('onModelLoaded', modelName);
            
        } catch (error) {
            this.showLoading(false);
            const errorMsg = '模型加载失败: ' + error.message;
            this.showError(errorMsg);
            this.notifyAndroid('onError', errorMsg);
            throw error;
        }
    }
    
    /**
     * 调整相机以适应模型
     */
    fitCameraToModel() {
        if (!this.mesh) return;
        
        // 计算模型的包围盒
        const box = new THREE.Box3().setFromObject(this.mesh);
        const center = box.getCenter(new THREE.Vector3());
        const size = box.getSize(new THREE.Vector3());
        
        // 计算最大尺寸
        const maxDim = Math.max(size.x, size.y, size.z);
        const fov = this.camera.fov * (Math.PI / 180);
        let cameraZ = Math.abs(maxDim / 2 / Math.tan(fov / 2));
        
        // 添加一些边距
        cameraZ *= 1.5;
        
        // 设置相机位置
        this.camera.position.set(center.x, center.y + size.y * 0.3, center.z + cameraZ);
        
        // 设置控制器目标
        this.controls.target.copy(center);
        this.controls.update();
        
        console.log('相机已调整到模型:', {
            center: center,
            size: size,
            cameraPosition: this.camera.position
        });
    }

    /**
     * 加载 VMD 动作文件
     * @param {string} motionUrl - 动作文件的 URL (file:// 或 http://)
     */
    async loadMotion(motionUrl) {
        try {
            if (!this.mesh) {
                throw new Error('请先加载模型');
            }
            
            console.log('开始加载动作:', motionUrl);
            this.showLoading(true);
            
            // 停止当前动画
            this.stop();
            
            // 创建 MMD 加载器
            const loader = new THREE.MMDLoader();
            
            // 加载动作
            const vmd = await new Promise((resolve, reject) => {
                loader.loadAnimation(
                    motionUrl,
                    this.mesh,
                    (vmd) => {
                        console.log('动作加载成功');
                        resolve(vmd);
                    },
                    (xhr) => {
                        // 加载进度
                        if (xhr.lengthComputable) {
                            const percentComplete = (xhr.loaded / xhr.total) * 100;
                            console.log('加载进度:', percentComplete.toFixed(2) + '%');
                        }
                    },
                    (error) => {
                        console.error('动作加载失败:', error);
                        reject(error);
                    }
                );
            });
            
            // 从动画辅助类中移除旧配置
            this.helper.remove(this.mesh);
            
            // 添加新的动画配置
            this.helper.add(this.mesh, {
                animation: vmd,
                physics: false
            });
            
            this.showLoading(false);
            
            // 提取动作名称
            const motionName = motionUrl.split('/').pop();
            console.log('动作加载完成:', motionName);
            
            // 自动播放
            this.play();
            
            // 通知 Android 层
            this.notifyAndroid('onMotionLoaded', motionName);
            
        } catch (error) {
            this.showLoading(false);
            const errorMsg = '动作加载失败: ' + error.message;
            this.showError(errorMsg);
            this.notifyAndroid('onError', errorMsg);
            throw error;
        }
    }
    
    /**
     * 播放动画
     */
    play() {
        if (!this.helper || !this.mesh) {
            console.warn('无法播放: 模型或动画未加载');
            return;
        }
        
        console.log('播放动画');
        this.helper.enable('animation', true);
        this.isAnimating = true;
        
        // 通知 Android 层
        this.notifyAndroid('onAnimationStateChanged', 'playing');
    }
    
    /**
     * 暂停动画
     */
    pause() {
        if (!this.helper) {
            console.warn('无法暂停: 动画辅助类未初始化');
            return;
        }
        
        console.log('暂停动画');
        this.helper.enable('animation', false);
        this.isAnimating = false;
        
        // 通知 Android 层
        this.notifyAndroid('onAnimationStateChanged', 'paused');
    }
    
    /**
     * 停止动画并重置
     */
    stop() {
        if (!this.helper || !this.mesh) {
            console.warn('无法停止: 模型或动画未加载');
            return;
        }
        
        console.log('停止动画');
        this.helper.enable('animation', false);
        this.isAnimating = false;
        
        // 重置动画到初始状态
        if (this.mesh) {
            this.helper.remove(this.mesh);
            this.helper.add(this.mesh, {
                animation: null,
                physics: false
            });
        }
        
        // 通知 Android 层
        this.notifyAndroid('onAnimationStateChanged', 'stopped');
    }
    
    /**
     * 获取动画播放状态
     */
    isPlaying() {
        return this.isAnimating;
    }

    /**
     * 重置相机到初始位置
     */
    resetCamera() {
        if (!this.camera || !this.controls) {
            console.warn('无法重置相机: 相机或控制器未初始化');
            return;
        }
        
        console.log('重置相机');
        
        if (this.mesh) {
            // 如果有模型，调整到适合模型的位置
            this.fitCameraToModel();
        } else {
            // 否则重置到默认位置
            this.camera.position.set(0, 10, 30);
            this.controls.target.set(0, 10, 0);
            this.controls.update();
        }
        
        // 通知 Android 层
        this.notifyAndroid('onCameraReset', 'success');
    }
    
    /**
     * 设置相机位置
     * @param {number} x - X 坐标
     * @param {number} y - Y 坐标
     * @param {number} z - Z 坐标
     */
    setCameraPosition(x, y, z) {
        if (!this.camera) {
            console.warn('无法设置相机位置: 相机未初始化');
            return;
        }
        
        this.camera.position.set(x, y, z);
        this.controls.update();
        console.log('相机位置已设置:', { x, y, z });
    }
    
    /**
     * 设置相机目标（看向的位置）
     * @param {number} x - X 坐标
     * @param {number} y - Y 坐标
     * @param {number} z - Z 坐标
     */
    setCameraTarget(x, y, z) {
        if (!this.controls) {
            console.warn('无法设置相机目标: 控制器未初始化');
            return;
        }
        
        this.controls.target.set(x, y, z);
        this.controls.update();
        console.log('相机目标已设置:', { x, y, z });
    }
    
    /**
     * 设置相机缩放限制
     * @param {number} min - 最小距离
     * @param {number} max - 最大距离
     */
    setZoomLimits(min, max) {
        if (!this.controls) {
            console.warn('无法设置缩放限制: 控制器未初始化');
            return;
        }
        
        this.controls.minDistance = min;
        this.controls.maxDistance = max;
        console.log('缩放限制已设置:', { min, max });
    }
    
    /**
     * 获取相机信息
     */
    getCameraInfo() {
        if (!this.camera || !this.controls) {
            return null;
        }
        
        return {
            position: {
                x: this.camera.position.x,
                y: this.camera.position.y,
                z: this.camera.position.z
            },
            target: {
                x: this.controls.target.x,
                y: this.controls.target.y,
                z: this.controls.target.z
            },
            fov: this.camera.fov
        };
    }
}

// 在类定义结束后添加结束注释
console.log('MMDViewer 类定义完成');
