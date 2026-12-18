## 为什么

框架已经能完成浏览器与服务器的 WebSocket 通信，但仓库里只有 `clients/browser` 下的静态页，没有一个可直接启动的服务端示例。接入方无法用一条命令拉起依赖 `easyws-spring-boot-starter` 的服务，再用浏览器页面连上去验证。

## 变更内容

- 将现有 `clients` 目录升级为示例聚合模块 `easyws-examples`。
- 新增 `easyws-server-example`：依赖 `easyws-spring-boot-starter`，启动可接受浏览器连接的 WebSocket 服务。
- 新增 `easyws-client-example`：提供浏览器页面，连接上述服务端，完成认证、收发消息和断线重连。
- 删除原来的 `clients/browser` 位置，示例页面改由 `easyws-client-example` 提供。
- 根工程加入 `easyws-examples` 模块。框架协议、认证和会话行为保持不变。

## 功能 (Capabilities)

### 新增功能

- `example-apps`: 提供可启动的服务端示例和可连接该服务的浏览器示例页。

### 修改功能

## 影响

- 根 `pom.xml` 增加 `easyws-examples` 聚合模块。
- 新增 `easyws-examples/easyws-server-example` 与 `easyws-examples/easyws-client-example`。
- 移除 `clients/browser`。
- `easyws-core`、`easyws-spring-boot-starter` 的对外协议和配置项不因本变更改变。
- 现有主规范 `multi-client-session`、`connection-reconnect`、`wss-transport`、`client-authentication`、`message-dispatch`、`cluster-deployment` 的需求不变。
