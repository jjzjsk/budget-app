# 记账本

一个极简的安卓记账 App，数据全部保存在本机，不联网、不需要账号。

## 功能

- 记一笔：金额、支出/收入、分类、账户（微信 / 支付宝）、日期、备注
- 月度概览：结余、收入、支出，可翻月查看
- 分类占比：环形图 + 每个分类的金额、笔数、百分比
- 搜索筛选：按备注或分类搜索，可按收支类型、账户筛选
- 分类管理：13 个默认分类，可新增、改名、换图标、删除
- 备份恢复：导出完整备份（JSON，可恢复）和 CSV 报表（给人看）；导入时先确认再覆盖
![Uploading Screenshot_20261210_104456.jpg…]()


## 技术栈

Kotlin + Jetpack Compose（Material 3）+ Room（SQLite），构建用 Gradle 9.9.3 + AGP 9.3.0。

## 装机

把 `app/build/outputs/apk/debug/app-debug.apk` 传到手机后直接安装。

## 自行构建

```bash
# 需先装好 Android SDK（compileSdk 37）与 JDK 17+
./gradlew assembleDebug
```

如果项目路径含中文，需要在 `gradle.properties` 保留：

```properties
android.overridePathCheck=true
```

## 备份说明

数据只存在本机数据库里，卸载 App 会一并删除。养成定期在「备份」页导出 JSON 的习惯。

## 目录

| 路径 | 内容 |
|---|---|
| `app/src/main/java/com/example/budget/data` | Room 实体、DAO、数据库、仓库层、备份格式 |
| `app/src/main/java/com/example/budget/ui` | ViewModel、各屏幕、主题 |
| `app/src/main/java/com/example/budget/util` | 金额与日期工具 |
| `app/src/test` | 单元测试 |
| `docs/decisions-budget-app.md` | 需求与技术决策记录 |
