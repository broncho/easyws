## 上下文

仓库当前版本是 `0.1.0-SNAPSHOT`，`groupId` 和 Java 包根已经是 `io.github.broncho`。`0.1.0-SNAPSHOT` 已发布到 Central 快照仓库。README、站点首页和快速开始仍要求接入方加入 `https://central.sonatype.com/repository/maven-snapshots/`。仓库没有 `CHANGELOG.md`，也没有 `develop` 分支和 `v0.1.0` tag。Central 发布插件已配置 `publishingServerId` 为 `central`，但没有打开自动发布。

已确认的约束：

- 变更记录放在仓库内部。首版以功能为主，后续版本包含新增、删除、修复等分类。
- 正式版发布之后，基于 `master` 创建 `develop`，主干版本改为 `0.1.1-SNAPSHOT`。
- Portal 自动发布。
- tag 推到 Gitee。Gitee 已设置同步机制，会自动同步到 GitHub。
- 文档在正式版之后不再保留快照版本说明。文档描述最近一次正式版。

## 目标 / 非目标

**目标：**

- 新增仓库内变更记录，并完成 `0.1.0` 正式版工程准备、发布、打 tag。
- 让接入方按 Maven Central 正式坐标引入 `0.1.0`。
- 发布完成后建立 `develop`，并把 `master` 推进到 `0.1.1-SNAPSHOT`。

**非目标：**

- 发布示例模块。
- 改变认证、会话、重连、消息分发或挂载路径。
- 在 GitHub 上手动创建 Release。公开源码链接仍使用 GitHub，tag 通过 Gitee 同步过去。
- 把 Maven 令牌、GPG 私钥或口令写入仓库。

## 决策

### 1. 变更记录使用根目录 `CHANGELOG.md`

首版 `0.1.0` 用功能清单记录连接与会话、认证、消息投递、单机与集群、WS/WSS 等能力。后续版本再按新增、删除、修复等分类追加。README 提供入口。

选择仓库内文件，是因为变更记录需要随源码一起保存和同步。备选是只写 GitHub Release 说明：这与“放到仓库内部”不一致。

### 2. 发布顺序固定为先正式版、再 tag、再分支和回快照

顺序是：

1. 把版本改为 `0.1.0`，写变更记录，更新文档，打开自动发布。
2. 提交并推送到 Gitee，等待同步到 GitHub。
3. 执行正式版 `deploy`，等待 Portal 自动发布完成。
4. 确认 Central 能解析 `0.1.0`。
5. 在该发布提交上创建 `v0.1.0`，推送到 Gitee。
6. 基于当时的 `master` 创建 `develop`。
7. 把 `master` 版本改为 `0.1.1-SNAPSHOT` 并提交推送。文档继续写正式版 `0.1.0`。

tag 必须落在已经发布的 `0.1.0` 提交上，不能打在随后升到 `0.1.1-SNAPSHOT` 的主干提交上。

### 3. 正式版打开自动发布并等待发布完成

父 POM 的 Central 发布插件增加 `autoPublish=true` 和 `waitUntil=published`。这样 `mvn -Pcentral deploy` 会在校验通过后自动发布，并等到 Central 发布完成。

选择自动发布，是因为已经确认不再走 Portal 手动点击。只打开 `autoPublish` 但不等待 `published`，命令可能在真正可解析之前就结束，随后打 tag 会过早。

### 4. 文档始终描述最近一次正式版

README、站点首页和快速开始改为 `io.github.broncho:easyws-spring-boot-starter:0.1.0`，删除快照仓库配置。主干回到 `0.1.1-SNAPSHOT` 之后，文档仍写 `0.1.0`，直到下一次正式版发布。

这样可以同时满足“正式版之后不再保留快照说明”和“主干继续开发快照”。备选是文档跟随 POM 当前版本：主干一回到快照，文档就又要写快照仓库。

### 5. `develop` 从发布后的 `master` 拉出

`develop` 在 `v0.1.0` 已创建之后、主干升版本之前，从 `master` 创建。此时 `develop` 与正式版提交一致。后续功能开发可以进入 `develop`，`master` 保持发布主干。

## 风险 / 权衡

- [GitHub 源码尚未同步就发布] → 先推 Gitee，确认 GitHub `broncho/easyws` 已包含 `0.1.0` 提交后再 `deploy`。
- [Central 同步延迟导致误判发布失败] → 以 Maven Central 能解析 `0.1.0` 为准，必要时短暂重试。
- [tag 打在升版本之后的提交上] → 先打 `v0.1.0` 并推送，再改 `0.1.1-SNAPSHOT`。
- [文档在主干快照阶段仍写正式版，本地开发坐标不一致] → 文档明确写最近一次正式版；本仓库开发继续用当前 POM 版本。
- [自动发布失败后重复 deploy] → 先查看 Portal 发布结果和 Central 解析结果，再决定是否重试。

## 迁移计划

1. 更新 POM 版本为 `0.1.0`，打开自动发布，新增 `CHANGELOG.md`，更新 README 和站点。
2. 构建测试，提交并推送到 Gitee，确认 GitHub 已同步。
3. 执行 `mvn -Pcentral clean deploy`，确认 Central 可解析正式构件。
4. 创建并推送 `v0.1.0`，基于 `master` 创建 `develop`，再把 `master` 升到 `0.1.1-SNAPSHOT`。
5. 回滚时：未发布前可恢复版本和文档；已发布的 `0.1.0` 不能从 Central 撤回，只能继续发后续版本。

## 待决问题

没有阻塞实现的未决项。
