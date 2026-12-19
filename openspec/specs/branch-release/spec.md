# branch-release 规范

## 目的
约定 `develop` 用于日常迭代，`master` 用于正式发布和创建 tag，并规定发布、升版、合回和紧急修复的顺序。

## 需求

### 需求:develop 用于日常迭代
日常功能开发必须在 `develop` 或其功能分支上进行。功能分支必须从 `develop` 拉出，完成后合并回 `develop`，并推送到 Gitee。`develop` 上各模块版本必须保持下一正式版对应的 `SNAPSHOT`。两次发布之间，`master` 只接收发布相关提交。

#### 场景:功能从 develop 迭代
- **当** 开始一项日常功能开发
- **那么** 从 `develop` 拉出功能分支，完成后合并回 `develop` 并推送，且 `develop` 上的 POM 版本仍是下一正式版 `SNAPSHOT`

#### 场景:迭代期间文档仍写最近正式版
- **当** 最近一次正式版已发布，主干和 `develop` 的版本已经是下一 `SNAPSHOT`
- **那么** README 和文档站点的接入说明仍使用最近一次正式版，直到下一正式版发布时再改文档

### 需求:master 用于正式发布和创建 tag
正式发布、把版本改为正式版、执行 Central 发布和创建 tag 必须在 `master` 上进行。发布前必须先确认 `develop` 已包含要发布的内容且测试通过，并在 `develop` 上更新变更记录和公开文档。随后必须把 `develop` 合并到 `master`，再把各模块版本从当前 `SNAPSHOT` 改为本次正式版号。

#### 场景:发布前先在 develop 准备文档
- **当** 准备发布正式版 `X.Y.Z`
- **那么** `develop` 上的 `CHANGELOG.md` 已按新增、删除、修复记录该版本，README 和站点接入说明已改为正式版 `X.Y.Z`

#### 场景:正式版号只出现在 master 发布提交
- **当** `develop` 已合并到 `master` 并完成版本修改
- **那么** `master` 发布提交上各模块版本是 `X.Y.Z`，并且该提交已推送到 Gitee

### 需求:按固定顺序完成正式发布
正式版发布必须按以下顺序执行：推送发布提交并等待 GitHub 同步；执行 `mvn -Pcentral clean deploy` 并等待自动发布完成；确认 Maven Central 能解析本次正式版；在版本仍是正式版号的发布提交上创建 tag `vX.Y.Z` 并推送到 Gitee；再把 `master` 各模块版本改为下一 `SNAPSHOT`，文档继续描述刚发布的正式版；最后把 `master` 合回 `develop`。tag 必须打在升到下一 `SNAPSHOT` 之前的发布提交上。仓库禁止把发布令牌、私钥或口令写入发布说明、tag 说明或相关文档。

#### 场景:Central 可解析后才打 tag
- **当** 正式版 `X.Y.Z` 已推送，但 Maven Central 还不能解析该版本
- **那么** 仓库还不能创建 tag `vX.Y.Z`

#### 场景:tag 指向正式版发布提交
- **当** Maven Central 已能解析 `io.github.broncho:easyws-spring-boot-starter:X.Y.Z`
- **那么** 存在指向该次发布提交的 tag `vX.Y.Z`，该提交上的模块版本是 `X.Y.Z`，并且 Gitee 远程包含该 tag

#### 场景:发布后主干升版并合回 develop
- **当** tag `vX.Y.Z` 已推送
- **那么** `master` 随后升到下一正式版对应的 `SNAPSHOT`，文档仍描述正式版 `X.Y.Z`，并且 `develop` 已合并这次主干升版

### 需求:发布后紧急修复从 tag 拉出
已发布版本的紧急修复必须从对应 tag 拉出修复分支。修复完成后必须合并到 `master` 并按正式发布顺序发出补丁版本，再把同样的修复合并回 `develop`。

#### 场景:从已发布 tag 修复并合回
- **当** 正式版 `vX.Y.Z` 需要紧急修复
- **那么** 从该 tag 拉出修复分支，修好后合并到 `master` 发布补丁版本，并把同样修复合并回 `develop`
