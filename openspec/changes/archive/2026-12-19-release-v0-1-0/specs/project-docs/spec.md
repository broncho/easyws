## 重命名需求

- FROM: `### 需求:文档说明公开源码和快照仓库`
- TO: `### 需求:文档说明公开源码和正式版坐标`

## 修改需求

### 需求:文档说明公开源码和正式版坐标
根目录 `README.md` 和文档站点必须把公开源码链接写成 `https://github.com/broncho/easyws`。这两处的依赖说明必须使用 `io.github.broncho` 坐标和最近一次正式版。当前最近一次正式版必须是 `0.1.0`。文档必须说明正式构件从 Maven Central 解析。文档禁止保留快照仓库说明，禁止把接入版本写成 `SNAPSHOT`，并且禁止把 Gitee 写成对外主源码地址。主干版本回到 `0.1.1-SNAPSHOT` 之后，文档仍必须描述最近一次正式版 `0.1.0`。

#### 场景:README 给出正式版接入方式
- **当** 阅读根目录 `README.md` 的依赖说明
- **那么** 文档使用 `io.github.broncho:easyws-spring-boot-starter:0.1.0`，并且不要求加入 Central 快照仓库

#### 场景:站点快速开始给出正式版接入方式
- **当** 打开站点首页或快速开始文档
- **那么** 页面使用 `io.github.broncho:easyws-spring-boot-starter:0.1.0`，并且不要求加入 Central 快照仓库

#### 场景:文档使用 GitHub 源码地址
- **当** 阅读 README 或站点中的公开源码链接
- **那么** 链接指向 `https://github.com/broncho/easyws`

#### 场景:主干回到开发版本后文档仍写正式版
- **当** `master` 版本已经是 `0.1.1-SNAPSHOT`
- **那么** README 和站点的接入说明仍使用正式版 `0.1.0`，并且不出现快照仓库说明

## 新增需求

### 需求:文档链接到变更记录
根目录 `README.md` 必须提供指向仓库内 `CHANGELOG.md` 的入口。文档站点必须能让读者找到同一份变更记录，或提供与该文件一致的变更说明入口。

#### 场景:从 README 打开变更记录
- **当** 阅读根目录 `README.md`
- **那么** 可以进入 `CHANGELOG.md`
