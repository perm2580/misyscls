# 小米系统程序清理（miapk）

清理 / 禁用小米系统中遥测、广告与冗余组件的 Android 工具，基于 Shizuku 免 Root 提权。

## 基本信息

| 项目 | 内容 |
|---|---|
| 包名 | `com.lee.miapkcls` |
| 当前版本 | `1.002`（versionCode 1002） |
| 最低系统 | Android 12（API 31） |
| 目标系统 | Android 15（API 35） |
| 架构 | arm64-v8a（兼容 armv8 / armv9） |
| 提权通道 | Shizuku（已实装）；Root、无线调试（预留接口，暂不可用） |

## 版本号规则

```
versionName = [大版本号].[3位序号]
versionCode = 大版本号 * 1000 + 序号
```

- 大版本号未指定则保持不变；序号依次累加，大版本不变时不重置。
- 示例：`1.002` 对应 versionCode `1002`；下一版为 `1.003` / `1003`。
- **更新日期与详情只写入 Release 更新日志，不体现在版本号中。**

## 功能特性

- **三档风险清单**：安全 / 注意 / 危险，分级提示与二次确认
- **批量操作**：卸载、禁用、恢复、回滚，支持清空应用数据
- **操作日志**：完整记录命令、退出码、输出，支持一键导出
- **安全防护**：核心包黑名单、操作快照、危险档强制等待 3 秒
- **命令预览**：dry-run 模式先预览将执行的命令
- **现代化界面**：Material You 设计，支持日夜模式

## 三档清单

| 风险档 | 数量 | 说明 |
|---|---|---|
| 安全 | 9 | 广告中心、负一屏、快应用、游戏服务等 |
| 注意 | 4 | BUG 反馈、服务与反馈、商城插件等；清理后关联组件可能失效 |
| 危险 | 3 | 系统升级、广告分析、计步/热能管理；可能导致无法启动，需备份 |

清单唯一数据源：`app/src/main/java/com/lee/miapkcls/data/catalog/PackageCatalog.kt`

## 工程结构（四层解耦）

```
app/src/main/java/com/lee/miapkcls/
├── data/        数据层：模型、清单、设置、日志仓储
│   ├── model/       数据模型
│   ├── catalog/     PackageCatalog（增删应用只改这里）
│   ├── prefs/       设置持久化
│   └── repo/        日志仓储
├── executor/    执行层：三通道统一接口 + 命令构造器
│   ├── command/     CommandBuilder（改 pm 命令只改这里）
│   └── impl/        Shizuku / Root / 无线调试实现
├── domain/      用例层：扫描/卸载/禁用/恢复编排 + 风险守卫
│   └── usecase/
└── ui/          界面层：主题、组件、页面、ViewModel
    ├── theme/
    ├── components/
    ├── screen/
    └── viewmodel/
```

**解耦原则**：UI 只调 domain 用例；三通道实现同一 `PackageExecutor` 接口，新增通道只加一个实现类；清单与命令各自单点定义，改一层不联动其他层。

## 本地编译

```bash
# release 签名构建（需本地放置 keystore.properties + release.jks，均不入库）
./gradlew assembleRelease

# debug 构建
./gradlew assembleDebug
```

产物：`app/build/outputs/apk/release/app-release.apk`

> 签名配置从工程根目录 `keystore.properties` 读取，`*.jks` 与 `keystore.properties` 已加入 `.gitignore`，不会提交到仓库。

## 使用方式

1. 安装 [Shizuku](https://github.com/RikkaApps/Shizuku) 并完成授权（无线调试或电脑 ADB 启动）
2. 在本应用中授权 Shizuku 权限
3. 进入清单，按需选择风险档勾选应用，执行卸载 / 禁用 / 恢复
4. 危险档操作前请务必备份，强制等待 3 秒后二次确认

## 版本发布

测试版 APK 通过 GitHub Releases 发布，更新日志包含发布日期与详情。

## 声明

本工具仅供学习和个人设备清理使用。修改 / 禁用系统应用存在风险，操作前请自行备份，作者不对任何设备损坏负责。
