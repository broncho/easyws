## 1. 正式版工程准备

- [x] 1.1 将根 POM 和各模块 POM 的版本改为 `0.1.0`
- [x] 1.2 在父 POM 的 Central 发布插件中打开 `autoPublish`，并将 `waitUntil` 设为 `published`
- [x] 1.3 在仓库根目录新增 `CHANGELOG.md`，用功能清单记录首个正式版 `0.1.0`
- [x] 1.4 更新 README、站点首页和快速开始：依赖改为 `0.1.0`，删除快照仓库说明，并加入变更记录入口

## 2. 发布前验证

- [x] 2.1 清理构建并运行现有测试，确认 `0.1.0` 可以打包
- [x] 2.2 打开 README、站点首页和快速开始，确认正式版坐标、无快照说明，并且能进入变更记录
- [x] 2.3 运行 `openspec-cn validate release-v0-1-0 --type change`，确认变更产出物有效

## 3. 发布正式版并打 tag

- [x] 3.1 提交正式版变更并推送到 Gitee，确认 GitHub `broncho/easyws` 已同步该提交
- [x] 3.2 执行 `mvn -Pcentral clean deploy`，等待自动发布完成
- [x] 3.3 确认 Maven Central 能解析 `io.github.broncho:easyws-parent:0.1.0`、`easyws-core:0.1.0` 和 `easyws-spring-boot-starter:0.1.0`
- [x] 3.4 在该发布提交上创建 tag `v0.1.0` 并推送到 Gitee

## 4. 发布后分支和主干版本

- [x] 4.1 基于当前 `master` 创建 `develop` 分支并推送到 Gitee
- [x] 4.2 将 `master` 各模块版本改为 `0.1.1-SNAPSHOT`，保持文档仍描述正式版 `0.1.0`
- [x] 4.3 提交主干版本调整并推送到 Gitee
