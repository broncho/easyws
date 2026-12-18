## 为什么

仓库目前没有根目录 README，接入方无法从仓库入口看到依赖、配置、协议和示例用法。框架能力已经可用，但缺少一份按开发者手册组织的说明，也缺少一个可浏览的项目介绍站点。

## 变更内容

- 在仓库根目录新增 `README.md`。用户输入中的 `README.d` 按 `README.md` 处理。结构和写法参考 `D:\github\tlmqtt\README.md`：标题与简介、目录、核心功能、环境要求、快速开始、完整配置、模块与依赖、认证、协议与传输、扩展点、示例。
- 在仓库根目录新增 `site` 目录，用 VuePress 和 Vdoing 主题搭建项目介绍站点，形态参考 https://forest.kim/。站点包含首页介绍，以及快速开始、配置、认证、协议、集群和示例等文档页。
- 文档内容必须与当前框架行为一致：`org.dromara.easyws` 坐标、`easyws` 配置前缀、`/easyws` 端点、basic/token 认证、心跳、重连、按会话和按主体发送、WS/WSS、单机与 Redis 集群。
- 站点不加入 Maven 反应器。不改框架协议、配置项和示例行为。
- 站点不复制 Forest 的赞助商、企业用户、知识星球、友情链接和 dromara 项目墙。仓库没有这些材料。

## 功能 (Capabilities)

### 新增功能

- `project-docs`: 仓库根 README 与 `site` 项目介绍站点的内容范围、站点形态和本地可浏览要求。

### 修改功能

## 影响

- 新增根目录 `README.md` 和 `site/` 文档站点源码、依赖清单与本地启动说明。
- `site` 使用 Node 依赖构建和预览，不进入 Maven 模块列表。
- 不修改 `easyws-core`、`easyws-spring-boot-starter`、示例应用和现有主规范中的框架行为。
- `easyws-examples/README.md` 继续作为示例启动说明；根 README 和站点可以引用它，但不把它改成唯一入口。
