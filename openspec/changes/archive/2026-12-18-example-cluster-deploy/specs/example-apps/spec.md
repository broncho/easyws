## 修改需求

### 需求:提供示例聚合模块
仓库必须提供 `easyws-examples` 聚合模块，并且必须包含 `easyws-server-example`、`easyws-client-example` 与部署目录 `easyws-deploy`。原来的 `clients/browser` 示例位置必须移除。

#### 场景:示例模块位于聚合目录
- **当** 查看仓库模块结构
- **那么** 存在 `easyws-examples/easyws-server-example`、`easyws-examples/easyws-client-example` 和 `easyws-examples/easyws-deploy`，并且不存在 `clients/browser`

### 需求:服务端示例依赖 starter 并启动 WebSocket 服务
`easyws-server-example` 必须依赖 `easyws-spring-boot-starter` 和 Redis 客户端依赖。默认启动后，服务必须在 `/easyws` 接受浏览器 WebSocket 连接，并且必须可以在不启动 Redis 的情况下以单机模式运行。部署为集群时，服务端示例必须能够通过配置切换到 Redis 集群模式。

#### 场景:启动后可以建立连接
- **当** 启动 `easyws-server-example`，浏览器向 `ws://localhost:8080/easyws` 发起连接
- **那么** 握手成功，连接进入认证流程

#### 场景:部署时切换到集群模式
- **当** 以 Redis 集群配置启动两个服务端示例节点，并且 Redis 可用
- **那么** 两个节点都以集群模式运行，客户端认证后的会话可以登记到共享目录

### 需求:浏览器示例连接服务端
`easyws-client-example` 必须提供浏览器页面。该页面必须能够连接已启动的服务端示例，完成认证、发送业务消息、显示收到的业务消息，并在断线后重连到原会话。页面默认 WebSocket 地址必须跟随当前访问入口；通过本机 `8080` 打开时，默认地址必须仍指向该服务端示例。

#### 场景:页面完成认证和收发
- **当** 服务端示例已启动，用户在浏览器示例页使用示例账号连接并发送 `echo` 消息
- **那么** 页面显示认证成功，并显示服务端发回的业务消息

#### 场景:页面断线后恢复原会话
- **当** 页面已认证成功，连接意外断开且仍在重连保留时间内
- **那么** 页面重新连接后恢复原会话标识

#### 场景:通过 nginx 入口打开页面
- **当** 集群部署已启动，用户通过 nginx 入口打开浏览器示例页
- **那么** 页面默认 WebSocket 地址指向该 nginx 入口上的 `/easyws`
