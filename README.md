# MMD Viewer for Android

一个 Android 应用，可以从手机存储中选择 ZIP 压缩包，加载里面的 MMD 模型和 VMD 动作，使用 OpenGL ES 渲染显示出来，并支持切换不同的 MMD 模型和 VMD 动作。

## 功能特性

- 📁 从手机存储选择 ZIP 压缩包
- 🎭 支持 PMD 和 PMX 格式的 MMD 模型
- 💃 支持 VMD 格式的动作文件
- 🎨 使用 OpenGL ES 3.0 进行 3D 渲染
- 🔄 动态切换模型和动作
- 👆 触摸手势控制（旋转、缩放、平移）
- ⚡ 流畅的 30+ FPS 渲染性能

## 技术栈

- **开发语言**: Kotlin
- **最低 Android 版本**: Android 5.0 (API 21)
- **目标 Android 版本**: Android 14 (API 34)
- **架构模式**: MVVM
- **UI 框架**: Jetpack Compose + GLSurfaceView
- **依赖注入**: Hilt
- **异步处理**: Kotlin Coroutines
- **3D 渲染**: OpenGL ES 3.0

## 项目结构

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/mmdviewer/app/
│   │   │   ├── data/           # 数据层
│   │   │   │   ├── model/      # 数据模型
│   │   │   │   ├── repository/ # 仓库接口和实现
│   │   │   │   └── source/     # 数据源（解析器）
│   │   │   ├── di/             # 依赖注入模块
│   │   │   ├── domain/         # 业务逻辑层
│   │   │   │   └── usecase/    # 用例
│   │   │   ├── rendering/      # 渲染引擎
│   │   │   ├── ui/             # UI 层
│   │   │   │   └── theme/      # Compose 主题
│   │   │   ├── util/           # 工具类
│   │   │   └── MmdApplication.kt
│   │   └── res/                # 资源文件
│   ├── test/                   # 单元测试
│   └── androidTest/            # 集成测试
└── build.gradle.kts
```

## 构建项目

### 前置要求

- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK API 34
- Gradle 8.2

### 构建步骤

1. 克隆项目
```bash
git clone <repository-url>
cd android_mmd_voice_chat_app
```

2. 在 Android Studio 中打开项目

3. 等待 Gradle 同步完成

4. 运行项目
   - 连接 Android 设备或启动模拟器
   - 点击 Run 按钮或使用快捷键 Shift+F10

## 开发进度

项目采用规格驱动开发（Spec-Driven Development）方式，详细的需求、设计和任务列表请查看：

- [需求文档](.kiro/specs/mmd-viewer-android/requirements.md)
- [设计文档](.kiro/specs/mmd-viewer-android/design.md)
- [任务列表](.kiro/specs/mmd-viewer-android/tasks.md)

### 当前状态

- [x] 任务 1: 创建 Android 项目基础结构
- [ ] 任务 2: 实现数据模型和基础类
- [ ] 任务 3: 实现文件解析器
- [ ] 任务 4: 实现 Repository 层
- [ ] 任务 5: 实现 OpenGL 渲染引擎
- [ ] 任务 6: 实现动画引擎
- [ ] 任务 7: 实现相机控制系统
- [ ] 任务 8: 实现 Use Case 层
- [ ] 任务 9: 实现 ViewModel 层
- [ ] 任务 10: 实现 UI 层
- [ ] 任务 11: 配置依赖注入
- [ ] 任务 12: 实现错误处理和日志
- [ ] 任务 13: 性能优化
- [ ] 任务 14: 集成测试和调试
- [ ] 任务 15: 完善和发布准备

## 使用说明

1. 启动应用
2. 点击"选择模型"按钮，从手机存储中选择包含 MMD 模型的 ZIP 文件
3. 等待模型加载完成
4. （可选）点击"选择动作"按钮，选择包含 VMD 动作的 ZIP 文件
5. 点击"播放"按钮开始播放动作
6. 使用触摸手势控制视角：
   - 单指拖动：旋转相机
   - 双指缩放：调整距离
   - 双指拖动：平移相机

## 支持的文件格式

- **模型格式**: .pmd (PMD 1.0), .pmx (PMX 2.0/2.1)
- **动作格式**: .vmd (VMD 标准格式)
- **压缩格式**: .zip

## 系统要求

- Android 5.0 (API 21) 或更高版本
- 支持 OpenGL ES 3.0 的设备
- 建议 2GB 以上 RAM
- 建议 100MB 可用存储空间

## 许可证

[待定]

## 贡献

欢迎提交 Issue 和 Pull Request！

## 联系方式

[待定]
