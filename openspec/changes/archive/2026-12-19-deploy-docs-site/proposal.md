## 为什么

文档站点目前只能在本机用 VuePress 预览。集群部署的 nginx 只提供客户端示例页和 `/easyws`，访问部署入口的人看不到项目介绍和文档。

## 变更内容

- 打包脚本在打包服务端和客户端静态文件时，同时构建 `site` 并把产物交给 nginx。
- nginx 继续在 `/` 提供客户端示例页，并在 `/docs/` 提供文档站点。`/easyws` 仍只代理 WebSocket。
- 文档站点的 VuePress `base` 改为 `/docs/`，使本地预览和部署使用同一套资源路径。
- 不把 `site` 加入 Maven 模块，不改框架协议和集群节点行为。

## 功能 (Capabilities)

### 新增功能

### 修改功能

- `example-deploy`: 部署脚本构建文档站点，nginx 在保留客户端示例页和 `/easyws` 的同时提供 `/docs/`。
- `project-docs`: 文档站点使用 `/docs/` 作为基础路径，本地预览首页也位于该路径下。

## 影响

- `easyws-examples/easyws-deploy` 的打包脚本、nginx 配置和 nginx 镜像构建。
- `site` 的 VuePress `base`，以及根 README、示例 README 中的预览和部署地址说明。
- 打包环境需要 Node.js 18 或更高版本。不修改 `easyws-core` 和 starter。
