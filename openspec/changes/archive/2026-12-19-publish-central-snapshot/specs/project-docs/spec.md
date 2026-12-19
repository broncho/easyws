## 修改需求

### 需求:仓库根目录提供 README
仓库必须在根目录提供 `README.md`。该文档必须使用中文，并且必须按开发者手册组织：标题与简介、目录、核心功能、环境要求、快速开始、完整配置参考、模块与依赖、认证、协议与传输、扩展点、示例。文档必须说明当前 Maven 坐标 `io.github.broncho`、配置前缀 `easyws` 和默认端点 `/easyws`。

#### 场景:从仓库根目录阅读接入说明
- **当** 查看仓库根目录
- **那么** 存在 `README.md`，并且其中包含快速开始、完整配置参考、认证和示例说明

#### 场景:README 使用当前产品标识
- **当** 阅读根目录 `README.md` 中的依赖和连接说明
- **那么** groupId 为 `io.github.broncho`，配置前缀为 `easyws`，默认 WebSocket 端点为 `/easyws`

## 新增需求

### 需求:文档说明公开源码和快照仓库
根目录 `README.md` 和文档站点必须把公开源码链接写成 `https://github.com/broncho/easyws`。这两处的依赖说明必须使用 `io.github.broncho` 坐标和当前版本 `0.1.0-SNAPSHOT`，并且必须写明 Central 快照仓库 `https://central.sonatype.com/repository/maven-snapshots/`。文档禁止把 Gitee 写成对外主源码地址。

#### 场景:README 给出快照接入方式
- **当** 阅读根目录 `README.md` 的依赖说明
- **那么** 文档使用 `io.github.broncho:easyws-spring-boot-starter:0.1.0-SNAPSHOT`，并说明需要加入 Central 快照仓库

#### 场景:站点快速开始给出快照接入方式
- **当** 打开站点首页或快速开始文档
- **那么** 页面使用 `io.github.broncho` 坐标，并说明需要加入 Central 快照仓库

#### 场景:文档使用 GitHub 源码地址
- **当** 阅读 README 或站点中的公开源码链接
- **那么** 链接指向 `https://github.com/broncho/easyws`
