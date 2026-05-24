# SmartCar Remote 遥控应用

一款通过 WiFi TCP 套接字远程控制 SmartCar 小车的 Android 应用。

## 功能特性

- **WiFi 连接** - 通过 IP 地址和端口连接小车控制端
- **方向控制** - 虚拟方向键控制小车前进、后退、左转、右转
- **紧急停止** - 一键发送停止命令
- **连接历史** - 自动保存最近 5 个连接记录，快速重连
- **自动重连** - 连接断开后自动尝试重新连接
- **状态显示** - 实时显示连接状态和当前执行的命令

## 界面预览

应用采用暗色调赛博朋克风格设计：
- 左侧面板：连接管理（IP/端口输入、连接按钮、连接历史）
- 右侧区域：方向控制 pad 和小车状态指示器
- 中央：紧急停止按钮（红色圆形）

## 通信协议

小车通信使用简单的单字符命令协议：

| 命令 | 字符 | 说明 |
|------|------|------|
| 停止 | `1` | 紧急停止 |
| 前进 | `2` | 向前移动 |
| 后退 | `3` | 向后移动 |
| 左转 | `4` | 向左转向 |
| 右转 | `5` | 向右转向 |

默认端口：`2321`

## 技术栈

- **语言**：Kotlin
- **UI**：Jetpack Compose + Material 3
- **架构**：MVVM + 清晰架构
- **依赖注入**：Hilt 2.50
- **异步**：Kotlin Coroutines + Flow
- **持久化**：DataStore Preferences
- **最低 Android 版本**：8.0 (API 26)
- **目标 Android 版本**：13 (API 33)

## 项目结构

```
app/src/main/java/com/smartcar/remote/
├── SmartCarRemoteApp.kt          # Application 类（Hilt 入口）
├── MainActivity.kt               # 主 Activity
├── di/
│   └── AppModule.kt              # Hilt 依赖注入模块
├── data/
│   ├── model/
│   │   ├── CarCommand.kt        # 命令枚举
│   │   ├── ConnectionState.kt    # 连接状态密封类
│   │   └── SavedConnection.kt    # 保存的连接数据类
│   ├── network/
│   │   └── TcpClient.kt         # TCP 套接字客户端
│   └── repository/
│       └── ConnectionRepository.kt  # 连接数据仓库
├── viewmodel/
│   └── RemoteControlViewModel.kt    # 主 ViewModel
└── ui/
    ├── theme/
    │   ├── Color.kt             # 颜色定义
    │   ├── Type.kt             # 字体定义
    │   └── Theme.kt            # Compose Theme
    ├── components/
    │   ├── ConnectionPanel.kt   # 连接面板组件
    │   ├── DirectionalPad.kt    # 方向控制组件
    │   ├── EmergencyStopButton.kt  # 紧急停止按钮
    │   └── CarIndicator.kt      # 小车状态指示器
    └── screens/
        └── RemoteControlScreen.kt   # 主屏幕
```

## 构建

### 环境要求

- Android Studio Hedgehog 或更高版本
- JDK 17
- Android SDK 34

### 构建命令

```bash
# 构建调试 APK
./gradlew assembleDebug

# 构建发布 APK
./gradlew assembleRelease

# 清理构建缓存
./gradlew clean

# 运行单元测试
./gradlew test

# 运行 Instrumented 测试
./gradlew connectedAndroidTest

# 安装到已连接的设备
./gradlew installDebug

# 查看完整依赖树
./gradlew dependencies
```

### 生成调试 APK

调试 APK 输出路径：
```
app/build/outputs/apk/debug/app-debug.apk
```

## 使用说明

1. 确保手机与小车控制端连接至同一 WiFi 网络
2. 打开应用，在左侧面板输入小车控制端的 IP 地址和端口
3. 点击「Connect」按钮建立连接
4. 连接成功后，使用方向键控制小车移动
5. 遇到紧急情况，点击红色的紧急停止按钮
6. 开启「Auto Reconnect」可在连接断开时自动重连

## 网络权限

应用需要以下权限（已在 AndroidManifest.xml 中声明）：

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
```

应用使用明文流量（HTTP），因此 `android:usesCleartextTraffic="true"` 已启用。