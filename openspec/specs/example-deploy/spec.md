# example-deploy 规范

## 目的
仓库在 `easyws-examples` 下提供 `easyws-deploy`，用 Docker Compose 以 Redis 集群模式部署两个服务端示例节点，并以 nginx 作为浏览器页面和 WebSocket 的默认入口，同时提供 PowerShell 与 shell 部署脚本。

## 需求

### 需求:提供示例部署目录
仓库必须在 `easyws-examples` 下提供 `easyws-deploy` 部署目录。该目录必须包含 Docker Compose 配置、nginx 与 Redis 配置、镜像构建文件，以及用于打包、构建镜像和启停部署的脚本。`easyws-deploy` 禁止作为 Maven 模块加入反应器。

#### 场景:查看部署目录
- **当** 查看 `easyws-examples` 目录
- **那么** 存在 `easyws-deploy`，并且其中包含 Compose 配置和部署脚本

### 需求:Compose 以集群模式部署示例
部署必须使用 Docker Compose 启动 `redis:7`、两个 `easyws-server-example` 节点和 `nginx:alpine`。两个服务端节点必须以 Redis 集群模式运行，并使用不同的节点标识。Redis 必须作为共享会话目录和跨节点投递依赖。

#### 场景:启动部署后两个节点都在集群中
- **当** 完成打包和镜像构建后启动部署
- **那么** Redis、两个服务端节点和 nginx 均在运行，两个服务端节点都连接到该 Redis

### 需求:nginx 作为默认入口并暴露节点端口
nginx 必须作为浏览器页面和 WebSocket 的默认入口。访问 nginx 时必须能打开客户端示例页，并且必须能通过同一入口连接到 `/easyws`。部署必须同时把两个服务端节点的端口暴露到宿主机，以便直接连接指定节点。

#### 场景:通过 nginx 打开页面并连接
- **当** 部署已启动，浏览器访问 nginx 入口并使用示例账号连接
- **那么** 页面打开成功，认证成功，并且可以完成一次 `echo` 收发

#### 场景:直接连接暴露的节点端口
- **当** 部署已启动，客户端直接连接某个已暴露的服务端节点端口上的 `/easyws`
- **那么** 握手成功，连接进入认证流程

### 需求:提供双平台部署脚本
部署目录必须同时提供 PowerShell 脚本和 shell 脚本。这些脚本必须能够完成服务端打包、镜像构建，以及启动和停止 Compose 部署。两套脚本的步骤和结果必须一致。

#### 场景:使用脚本完成部署
- **当** 在已安装 Maven 和 Docker 的环境中依次执行打包、构建镜像和启动脚本
- **那么** 集群部署启动成功，nginx 入口可以访问
