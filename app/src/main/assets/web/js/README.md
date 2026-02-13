# JavaScript 库文件

此目录用于存放 Three.js 和 MMD 相关的 JavaScript 库文件。

## 需要下载的文件

请从以下来源下载并放置到此目录：

### Three.js 核心库 (r150+)
- 下载地址: https://github.com/mrdoob/three.js/releases
- 文件: `three.min.js` 或 `three.module.js`
- 放置位置: `app/src/main/assets/web/js/three.min.js`

### MMD 扩展库
从 Three.js 的 examples 目录获取以下文件:
- `MMDLoader.js` - MMD 模型加载器
- `MMDAnimationHelper.js` - MMD 动画辅助类
- `CCDIKSolver.js` - IK 求解器（MMD 依赖）
- `MMDPhysics.js` - MMD 物理模拟（可选）

下载地址: https://github.com/mrdoob/three.js/tree/master/examples/jsm/loaders
或使用 CDN: https://cdn.jsdelivr.net/npm/three@0.150.0/examples/jsm/loaders/

### 相机控制
- `OrbitControls.js` - 轨道相机控制
- 下载地址: https://github.com/mrdoob/three.js/tree/master/examples/jsm/controls

## 使用 CDN 的替代方案

如果不想手动下载,可以在 index.html 中使用 CDN:

```html
<!-- Three.js 核心 -->
<script src="https://cdn.jsdelivr.net/npm/three@0.150.0/build/three.min.js"></script>

<!-- MMD Loader -->
<script src="https://cdn.jsdelivr.net/npm/three@0.150.0/examples/js/loaders/MMDLoader.js"></script>

<!-- Animation Helper -->
<script src="https://cdn.jsdelivr.net/npm/three@0.150.0/examples/js/animation/MMDAnimationHelper.js"></script>

<!-- Orbit Controls -->
<script src="https://cdn.jsdelivr.net/npm/three@0.150.0/examples/js/controls/OrbitControls.js"></script>
```

注意: 使用 CDN 需要网络连接,建议下载到本地以支持离线使用。
