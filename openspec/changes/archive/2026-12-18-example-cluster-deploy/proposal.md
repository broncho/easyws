## 为什么

当前示例只能在本机以单节点方式启动服务端，再用浏览器页手工连接。集群能力已经具备，但缺少一套可重复的部署方式，无法用 nginx、Redis 和两个服务端节点把客户端示例与服务端示例一起拉起来。需要在 `easyws-examples` 下增加部署目录，并让服务端示例在部署时切换到集群模式。

## 变更内容

- 在 `easyws-examples` 下新增部署目录 `easyws-deploy`，不把它做成 Maven 模块。
- 使用 Docker Compose 部署 `easyws-client-example` 与 `easyws-server-example`，依赖 `nginx:alpine` 和 `redis:7`。
- 部署按集群模式运行两个服务端节点；nginx 作为页面和 WebSocket 的唯一默认入口，同时把两个节点端口暴露到宿主机。
- 提供 PowerShell 和 shell 脚本，完成打包、构建镜像和启动或停止 Compose。
- `easyws-server-example` 默认仍可单机启动；部署时通过环境变量切换到 Redis 集群模式，并引入 Redis 依赖。
- 浏览器示例页按当前访问入口生成默认 WebSocket 地址，部署后打开 nginx 页面即可连接。

## 功能 (Capabilities)

### 新增功能

- `example-deploy`: 用 Docker Compose 以集群模式部署客户端示例和服务端示例，包含 nginx 入口、Redis、双节点暴露，以及打包、构建镜像和启停脚本。

### 修改功能

- `example-apps`: 示例聚合目录增加 `easyws-deploy`；服务端示例默认可单机启动，并具备部署时切换集群的能力；浏览器页默认连接地址跟随当前访问入口。

## 影响

- `easyws-examples/easyws-deploy`：新增 Compose、配置、镜像构建文件和脚本。
- `easyws-server-example`：增加 Redis 依赖，默认配置保持单机。
- `easyws-client-example`：调整页面默认 WebSocket 地址。
- `easyws-examples/README.md`：补充本地启动和集群部署说明。
- 主规范：`example-apps`，以及新增的 `example-deploy`。
- 现有本机 `spring-boot:run` 和 `ws://localhost:8080/easyws` 验证路径保持可用。
