## 上下文

easyws 已具备 core、starter 和示例，但仓库根目录没有 README，也没有对外介绍站点。现有说明集中在 `easyws-examples/README.md`，只覆盖示例启动。

参考材料：

- `D:\github\tlmqtt\README.md`：中文开发者手册，含目录、功能、环境、快速开始、完整配置、模块、认证和扩展点。
- https://forest.kim/：VuePress + Vdoing 站点。首页有项目名、一句话说明、开始使用入口和特性卡片，导航可进入文档。

当前产品事实：

- Java 17，Spring Boot 4.2.1，版本 `0.1.0-SNAPSHOT`
- groupId `org.dromara.easyws`，starter 为 `easyws-spring-boot-starter`
- 引入 starter 后自动装配，无需额外启用注解
- 配置前缀 `easyws`，默认端点 `/easyws`
- 认证 `authType=basic|token`；默认用户来自 `easyws.auth.users`，token 使用 `easyws.auth.token.hmac-secret`
- 业务扩展点 `BusinessMessageHandler`，发送门面 `EasyWsMessenger`
- 默认 `cluster.mode=local`；`redis` 模式复用 Spring Data Redis 的 Lettuce 客户端

利益相关者是准备接入框架的开发者，以及从仓库或站点了解项目的读者。

## 目标 / 非目标

**目标：**

- 用根目录 `README.md` 提供与 tlmqtt README 同级的接入手册。
- 用 `site` 提供可本地预览的中文介绍站，首页和文档页覆盖快速开始、配置、认证、协议、集群和示例。
- 文档只写当前已实现行为。

**非目标：**

- 不发布到线上域名，不配置 GitHub Pages 或 CI 发布。
- 不把 `site` 做成 Maven 模块。
- 不复制 Forest 的赞助、企业用户、社区和友情链接区块。
- 不修改框架协议、配置默认值、示例页面或部署脚本。
- 不新增英文文档。

## 决策

### 1. 根文档使用 `README.md`

用户写的是 `README.d`。仓库惯例和 GitHub 入口都是 `README.md`，因此创建 `README.md`。

备选：按字面创建 `README.d`。否决，因为托管平台不会把它当作仓库首页。

### 2. README 按 tlmqtt 手册结构改写，不照搬 MQTT 章节

保留标题、简介、目录、核心功能、环境要求、快速开始、完整配置、模块与依赖、认证、传输、扩展点和示例。把 MQTT 的 QoS、主题、共享订阅换成 easyws 的消息种类、心跳、重连、发送和集群。

备选：只写简短 README，细节全部放到站点。否决，因为参考目标是完整开发者手册，且未启动站点时仍要能从仓库读完接入步骤。

### 3. 站点使用 VuePress 1 与 Vdoing

用户确认站点形态对齐 forest.kim，并选择 VuePress + Vdoing。forest.kim 页脚标明 Theme by Vdoing，该主题基于 VuePress 1。`site` 作为独立 Node 项目，包含 `package.json`、VuePress/Vdoing 配置、首页和 Markdown 文档。

备选：静态 HTML。用户未选。备选：VitePress。用户未选，且与 Vdoing 不是同一套主题。

### 4. 首页只保留 easyws 有材料的介绍区块

首页包含项目名、一句话说明、进入快速开始的按钮、特性卡片、特性列表、当前 Maven 坐标和运行环境。不放赞助商、企业用户、知识星球、友情链接和 dromara 项目墙。

备选：完整复刻 forest.kim 首页区块。否决，因为那些区块依赖 Forest 自己的运营材料。

### 5. 文档页与 README 共用同一套事实

站点文档至少包括：

- 快速开始
- 完整配置
- 认证
- 协议与消息
- 集群部署
- 示例

README 是仓库入口的完整手册。站点把同一内容拆成可导航页面。示例页链接到 `easyws-examples` 的本机启动和集群脚本，不复制部署实现。

备选：站点只做首页，细节只放 README。用户选择了首页加文档页。

### 6. 版本号和坐标从当前工程读取

文档中的版本写当前父工程版本 `0.1.0-SNAPSHOT`。坐标使用 `org.dromara.easyws:easyws-spring-boot-starter`。集群说明写明 starter 的 Redis 依赖是可选的，`cluster.mode=redis` 时需要可用的 Lettuce 连接。

备选：写成尚未发布的正式版本号。否决，因为仓库当前版本仍是 SNAPSHOT。

### 7. 本地预览即可，不在本次接入发布流水线

`site/package.json` 提供安装、预览和构建脚本。README 或 `site` 内说明如何本地打开。是否发布到静态托管留到后续变更。

备选：本次同时加 GitHub Actions 发布。否决，因为当前需求是编写文档和新增 site 目录。

## 风险 / 权衡

- [VuePress 1 与较新的 Node 版本可能不兼容] → 在 `site` 中写明可用的 Node 版本，并选用与 VuePress 1、Vdoing 匹配的依赖版本。
- [README 与站点内容漂移] → 两边使用同一组配置默认值、坐标和示例账号；任务中安排对照检查。
- [SNAPSHOT 坐标无法从公共仓库直接下载] → 快速开始同时写本地 `mvn install` 后引用当前版本，避免假设已经发布到中央仓库。
- [Vdoing 默认带博客和运营向配置] → 只启用项目介绍和文档所需配置，关闭与本仓库无关的板块。

## 迁移计划

这是新增文档，没有运行时迁移。回滚时删除根目录 `README.md` 和 `site` 目录即可。框架和示例行为保持不变。

## 待决问题

无。站点技术栈和文档范围已确认。
