# 水尺读数器 (Water Level Reader)

一个基于AI视觉识别的船舶吃水标尺读数Android应用，支持拍照和视频分析，具备专业的波浪修正功能。

## 项目状态

🚧 **开发中** - 核心功能已实现，正在优化准确性

## 功能特性

### ✅ 已实现功能

1. **拍照识别**
   - 实时拍摄水尺照片
   - AI识别水位读数
   - 显示置信度和分析结果

2. **视频分析（带波浪修正）**
   - 支持5-15秒视频分析
   - 10fps高频帧提取（最多150帧）
   - 智能水线位置检测
   - 波峰波谷自动识别
   - 多重验证机制：
     - 简单平均
     - 加权平均（考虑AI置信度）
     - 中位数
     - 去除极值后的平均
   - 详细分析报告（波浪幅度、标准差、置信度）

3. **API测试工具**
   - 连接测试
   - 配置管理
   - 错误诊断

4. **崩溃日志系统**
   - 自动捕获崩溃
   - 详细错误信息
   - 便于调试

### 🔧 技术架构

#### 核心组件

- **WaveDetector** - 波浪检测器
  - 边缘检测算法
  - 水线位置识别
  - 波峰波谷识别

- **KeyFrameSelector** - 关键帧选择器
  - 智能选择代表性帧
  - 成本优化（只分析10帧）

- **WaveCorrectionCalculator** - 波浪修正计算器
  - 多种计算方法
  - 置信度评估
  - 稳健性优化

- **RealApiDetector** - AI识别引擎
  - GPT-4o视觉模型
  - 专业提示词优化
  - 船舶吃水标尺专用

#### 技术栈

- **语言**: Kotlin
- **最低SDK**: Android 7.0 (API 24)
- **目标SDK**: Android 14 (API 34)
- **AI模型**: GPT-4o (via API)
- **图像处理**: Android MediaMetadataRetriever, Bitmap
- **异步处理**: Kotlin Coroutines

## 船舶吃水标尺读数规则

### 标尺刻度规则
- 刻度标注：0, 2, 4, 6, 8, 1M, 2, 4, 6, 8, 2M, 2, 4, 6, 8, 3M...
- 只标注偶数（0, 2, 4, 6, 8）
- "M"标记表示米数（1M=1米, 2M=2米, 10M=10米）
- 每个数字高度：10cm
- 数字笔画宽度：约2cm
- **关键规则**：数字底部代表该读数值

### 读数示例
- 水线在"2"正中间 → 读数为 X.25M（X为米标记）
- 水线在"10M"上方的"2"处 → 读数为 10.2M（不是0.2M）
- 水线在"4"和"6"之间 → 读数为 X.5M

## 波浪修正原理

### 为什么需要波浪修正？
船舶在水中会受到波浪影响，水线位置不断变化。单帧照片只能捕捉某一瞬间的水位，无法代表真实吃水深度。

### 专业解决方案
1. **高频采样**：10fps提取视频帧（最多150帧）
2. **水线检测**：对每帧检测水线位置
3. **波浪分析**：识别波峰和波谷
4. **关键帧选择**：选择3个波峰、3个波谷、4个平均位置帧
5. **AI分析**：只对10个关键帧进行AI识别（成本优化）
6. **波浪修正**：(波峰平均 + 波谷平均) / 2

### 多重验证
- 简单平均
- 加权平均（考虑AI置信度）
- 中位数（抗干扰）
- 去除极值后的平均（稳健性）

最终采用**加权平均**作为结果。

## 快速开始

### 环境要求

- Android Studio Hedgehog 2023.1.1 或更高版本
- JDK 17
- Android SDK 34
- Gradle 8.2

### 配置步骤

1. **克隆项目**
   ```bash
   git clone https://github.com/YOUR_USERNAME/WaterLevelReader.git
   cd WaterLevelReader
   ```

2. **配置SDK路径**
   
   创建 `local.properties` 文件：
   ```properties
   sdk.dir=C\:\\Users\\YOUR_USERNAME\\AppData\\Local\\Android\\Sdk
   ```

3. **配置API**
   
   在 `ApiConfigManager.kt` 中配置：
   - Base URL: `https://api.bltcy.ai/v1/chat/completions`
   - API Key: 你的API密钥
   - Model: `gpt-4o`

4. **编译运行**
   ```bash
   gradlew assembleDebug
   gradlew installDebug
   ```

### 使用说明

1. **拍照识别**
   - 点击"拍照识别"
   - 对准水尺拍摄
   - 等待AI分析
   - 查看读数结果

2. **视频分析**
   - 点击"视频分析"
   - 选择5-15秒的水尺视频
   - 观察分析进度：
     - 提取视频帧
     - 检测水线位置
     - 分析波浪
     - 选择关键帧
     - AI分析
     - 波浪修正计算
   - 查看详细结果

3. **查看日志**
   ```bash
   adb logcat | findstr "VideoAnalysis WaveDetector KeyFrameSelector WaveCorrectionCalc"
   ```

## 项目结构

```
WaterLevelReader/
├── app/
│   ├── src/main/
│   │   ├── java/com/waterlevel/reader/
│   │   │   ├── MainActivity.kt                    # 主界面
│   │   │   ├── VideoAnalysisActivity.kt          # 视频分析
│   │   │   ├── RealApiDetector.kt                # AI识别引擎
│   │   │   ├── WaveDetector.kt                   # 波浪检测器
│   │   │   ├── KeyFrameSelector.kt               # 关键帧选择器
│   │   │   ├── WaveCorrectionCalculator.kt       # 波浪修正计算器
│   │   │   ├── WaveAnalysisModels.kt             # 数据模型
│   │   │   ├── ApiConfigManager.kt               # API配置
│   │   │   ├── CrashHandler.kt                   # 崩溃处理
│   │   │   └── ...
│   │   ├── res/                                   # 资源文件
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── docs/                                          # 文档
│   ├── 船舶吃水标尺读数规则.md
│   ├── 波浪修正方案.md
│   ├── AI提示词说明.md
│   └── ...
├── build.gradle
├── settings.gradle
└── README.md
```

## 开发文档

详细文档请查看：

- [船舶吃水标尺读数规则](./船舶吃水标尺读数规则.md)
- [波浪修正方案](./波浪修正方案.md)
- [AI提示词说明](./AI提示词说明.md)
- [快速开始指南](./QUICK_START.md)
- [技术原理](./TECHNICAL_PRINCIPLES.md)

## 已知问题

### 准确性问题
- ⚠️ AI识别准确率仍需提高
- ⚠️ 不同视频场景表现不一致
- ⚠️ 水线检测算法需要优化

### 待优化项
1. 改进水线检测算法（考虑Canny边缘检测）
2. 优化波峰波谷识别（信号处理算法）
3. 增强AI提示词（根据帧类型调整）
4. 添加用户反馈机制
5. 支持手动调整水线位置

## 下一步计划

- [ ] 优化水线检测算法
- [ ] 改进波峰波谷识别
- [ ] 增加更多测试用例
- [ ] 性能优化
- [ ] UI/UX改进
- [ ] 支持更多水尺类型
- [ ] 离线模式（本地模型）

## 贡献指南

欢迎提交Issue和Pull Request！

## 许可证

[待定]

## 联系方式

[待补充]

---

**注意**：本项目仍在开发中，核心功能已实现但准确性仍需优化。不建议用于生产环境。
