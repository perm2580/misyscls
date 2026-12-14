# 小米系统程序清理（miapk）

清理 / 禁用小米系统中遥测与冗余组件的 Android 工具。

## 基本信息

- 包名：`com.lee.miapkcls`
- 版本：`1.261213.1`（versionCode 12612131）
- 最低系统：Android 12（API 31）
- 架构：arm64-v8a（兼容 armv8 / armv9）
- 提权通道：Shizuku（已启用）；Root、无线调试（预留接口，暂不可用）

## 功能

- 三档清单：安全 / 注意 / 危险，分级提示
- 批量卸载、禁用、恢复、回滚
- 操作日志与一键导出
- 现代化 Material You 界面，支持日夜模式
- 命令预览（dry-run）、核心包黑名单、操作快照

## 版本规则

`versionName = [指定版本].[YYMMDD].[序号]`，例如 `1.261213.1`。

## 工程结构（四层解耦）

```
app/src/main/java/com/lee/miapkcls/
├── data/        数据层：模型、清单单一数据源、设置、日志仓储
│   ├── model/       数据模型
│   ├── catalog/     PackageCatalog（增删应用只改这里）
│   ├── prefs/       设置持久化
│   └── repo/        日志仓储
├── executor/    执行层：三通道统一接口 + 命令构造器
│   ├── command/     CommandBuilder（改 pm 命令只改这里）
│   └── impl/        Shizuku / Root / 无线调试实现
├── domain/      用例层：扫描/卸载/禁用/恢复/日志编排 + 风险守卫
│   └── usecase/
└── ui/          界面层：主题、组件、页面、ViewModel
    ├── theme/
    ├── components/
    ├── screen/
    └── viewmodel/
```

**解耦原则**：UI 只调 domain 用例；三通道实现同一 `PackageExecutor` 接口，新增通道只加一个实现类；清单与命令各自单点定义；改一层不联动其他层。

## 本地编译

用 Android Studio 打开工程根目录，或命令行：

```bash
./gradlew assembleDebug
```

产物：`app/build/outputs/apk/debug/app-debug.apk`

## 危险操作提示

- 注意档：清理后可能导致关联组件失效
- 危险档：有概率导致系统无法启动，需等待 3 秒并二次确认，操作前请备份
