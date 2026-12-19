## 为什么

当前协议把留给应用处理的消息标成 `business`，名称不能清楚表达“框架只投递、应用来完成”。入站消息缺少 `id` 时仍会继续处理，服务端主动推送也可以不带 `id`，响应消息又沿用请求 ID，消息身份和对账混在同一个字段上。需要把应用消息命名、消息 ID 归属和 protocol 包结构一次理顺。

## 变更内容

- **BREAKING**：线上 `kind` 从 `business` 改为 `application`。Java 类型同步改为 `ApplicationMessage`、`ApplicationMessageHandler`、`ApplicationMessageContext`。
- `payload` 继续使用 JSON 对象，`type` 继续作为应用消息分发键，现有匹配逻辑不变。
- `MessageKind` 继续由框架封装。接入方不能注册新的 `kind`，应用扩展仍通过 `application.type` 完成。
- 内置消息不继承 `ApplicationMessage`。各类消息继续并列实现信封契约。
- **BREAKING**：每条消息都必须有 `id`。入站 `id` 由客户端提供；缺少或空白时框架拒绝该消息并保持连接。出站 `id` 由服务端提供。
- **BREAKING**：响应类消息使用服务端新 ID，并用 `replyTo` 带回请求 ID。`replyTo` 只出现在 `auth_result`、`heartbeat_ack`，以及针对入站请求的 `error` 上。
- 服务端主动推送的 `application` 消息只有服务端 `id`，不带 `replyTo`。`sendToSubject` 广播共用同一个服务端 `id`。
- `easyws-core` 的 `protocol` 按契约、消息、载荷和编解码拆分子包。
- 更新示例、测试、README 和站点协议说明。

## 功能 (Capabilities)

### 新增功能

### 修改功能

- `typed-message-kinds`: 应用消息种类改为 `application`；每条消息必须有 `id`；响应消息使用服务端新 ID 和 `replyTo`；`payload` 与 `type` 保持现状。
- `message-dispatch`: 应用消息按 `type` 交给扩展点；主动推送由服务端生成 `id`；按主体广播共用同一 `id`。
- `client-authentication`: 认证完成前拒绝的应用消息，以及认证相关响应，遵循新的种类名和 ID 规则。
- `example-apps`: 浏览器示例发送和接收 `application` 消息；服务端示例继续按 `echo` 回发。
- `project-docs`: README 和站点协议说明改为 `application`、消息 ID 和 `replyTo`。

## 影响

- `easyws-core` 的 protocol 类型、codec、引擎分发、发送门面和相关测试。
- `easyws-spring-boot-starter` 的装配与认证、分发测试。
- `easyws-examples` 的服务端处理器、浏览器客户端和协议文档。
- 根目录 `README.md` 与 `site` 协议说明。
- 主规范 `typed-message-kinds`、`message-dispatch`、`client-authentication`、`example-apps` 与 `project-docs`。
