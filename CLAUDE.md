# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

这是一个通过 WiFi TCP 套接字远程控制 SmartCar 小车的 Android 应用。使用 Kotlin、Jetpack Compose 和 Hilt 构建。

## 构建命令

```bash
# 构建调试 APK
./gradlew assembleDebug

# 构建发布 APK
./gradlew assembleRelease

# 清理构建
./gradlew clean

# 运行测试
./gradlew test

# 安装到已连接设备
./gradlew installDebug
```

## 架构

**模式**：MVVM + 清晰架构原则

**分层结构**：
- `ui/` - Jetpack Compose 界面和组件
- `viewmodel/` - 使用 Hilt 注入的 ViewModel
- `data/network/` - 与小车通信的 TCP 客户端
- `data/repository/` - 使用 DataStore 持久化连接设置
- `data/model/` - 数据类（CarCommand、ConnectionState、SavedConnection）
- `di/` - Hilt 模块

**核心流程**：
1. 用户在 `ConnectionPanel` 输入 IP:端口 并点击连接
2. `RemoteControlViewModel.connect()` 调用 `TcpClient.connect()`
3. `TcpClient` 维护套接字连接，通过 StateFlow 暴露 `connectionState` 和 `currentCommand`
4. 方向键通过 `TcpClient.sendCommand()` 发送 `CarCommand`（单字符：'1'-'5'）
5. `ConnectionRepository` 使用 DataStore 持久化最后连接和连接历史记录

## 核心类

| 类 | 职责 |
|---|------|
| `TcpClient` | 管理与小车 TCP 套接字连接的單例（默认端口 2321） |
| `RemoteControlViewModel` | UI 状态管理、连接处理、命令分发 |
| `ConnectionRepository` | DataStore 持久化（连接历史、自动重连） |
| `RemoteControlScreen` | 主 Compose UI 布局 |

## 依赖

- **依赖注入**：Hilt 2.50
- **UI**：Jetpack Compose + Material3
- **异步**：Kotlin Coroutines + Flow
- **持久化**：DataStore Preferences
- **最低 SDK**：26（Android 8.0）| **目标 SDK**：33