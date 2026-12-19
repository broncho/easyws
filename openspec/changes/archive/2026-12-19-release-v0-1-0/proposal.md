## 为什么

框架已经按 `io.github.broncho` 发布了 `0.1.0-SNAPSHOT`，但还没有正式版 `0.1.0`，仓库里也没有变更记录。接入方目前仍需额外加入 Central 快照仓库，无法按 Maven Central 的正式坐标直接引入。

## 变更内容

- 在仓库根目录新增变更记录。首版 `0.1.0` 以功能清单为主；后续版本按新增、删除、修复等分类记录。
- 将全部模块版本从 `0.1.0-SNAPSHOT` 调整为正式版 `0.1.0`，并发布 `easyws-parent`、`easyws-core` 和 `easyws-spring-boot-starter` 到 Maven Central。
- Central 发布插件打开自动发布。正式版上传并通过校验后自动发布，无需在 Portal 上手动点击发布。
- 更新 README 和文档站点：依赖坐标改为最近一次正式版 `0.1.0`，去掉快照仓库和 `SNAPSHOT` 接入说明，并指向仓库内变更记录。
- 确认 Central 能解析到 `0.1.0` 后，在对应提交上创建 tag `v0.1.0`，推送到 Gitee。Gitee 已配置同步，会自动同步到 GitHub。
- 正式版发布并打 tag 之后，基于 `master` 创建 `develop` 分支，再把主干版本调整为 `0.1.1-SNAPSHOT`。此后文档仍描述最近一次正式版，不再保留快照版本说明。
- `artifactId`、模块目录、配置前缀 `easyws`、端点 `/easyws`、Java 包根和线上 JSON 协议保持不变。示例模块继续不发布。

## 功能 (Capabilities)

### 新增功能

- `release-notes`: 仓库内变更记录的位置、首版写法，以及后续版本的新增、删除、修复等分类方式。

### 修改功能

- `project-coordinates`: 正式发布时版本为 `0.1.0`；发布并创建 `develop` 之后，主干版本改为 `0.1.1-SNAPSHOT`。
- `project-docs`: README 和站点改为说明最近一次正式版坐标，去掉快照仓库说明，并链接到仓库内变更记录。
- `central-publish`: 正式版发布打开 Portal 自动发布，并在发布完成后创建并推送 `v0.1.0` tag。

## 影响

- 根 POM 与各模块 POM 的版本，以及 Central 发布插件的自动发布配置。
- 根目录新增变更记录文件。
- 根目录 `README.md`、站点首页和快速开始中的版本、接入方式和变更记录入口。
- Maven Central 正式构件、Gitee/GitHub 上的 `v0.1.0` tag，以及新建的 `develop` 分支。
- 接入方改为从 Maven Central 解析 `io.github.broncho:easyws-spring-boot-starter:0.1.0`，不再需要快照仓库。
