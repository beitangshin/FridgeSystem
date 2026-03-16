# FridgeSystem

安卓冰箱食物出入库管理应用，基于 Kotlin、Jetpack Compose、MVVM、Room、Coroutines/Flow 和 Hilt。

## 已实现

- 多冰箱管理：创建、重命名、删除、切换
- 库存管理：新增、编辑、删除食物，支持搜索
- 出入库管理：入库、出库、自动记录流水
- 统计：按冰箱查看当前库存、流水和时间范围过滤
- 业务规则：名称非空、数量大于 0、单位必填、库存不能减到 0 以下、同冰箱食物名唯一、编辑库存生成 `ADJUST`
- 测试：JUnit 单元测试和基础 Compose Instrumented Test

## 项目结构

```text
app/src/main/java/com/fridgesystem/
  data/
  domain/
  ui/
  di/
  navigation/
```

## 构建要求

- JDK 17 或更高
- Android SDK Platform 35
- Android Build Tools
- Gradle 8.x

## Debug APK

```bash
./gradlew assembleDebug
```

生成物路径：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 单元测试

```bash
./gradlew testDebugUnitTest
```

## UI / 集成测试

```bash
./gradlew connectedDebugAndroidTest
```

需要已启动的模拟器或已连接的 Android 设备。

## Release 说明

当前 `release` 构建已配置基础 buildType，正式发布前需要补充：

- 签名配置
- 混淆和资源裁剪策略
- 版本号管理
- Play 上架所需的隐私与权限审查
