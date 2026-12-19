## 1. 协议模型与编解码

- [x] 1.1 将 `protocol` 拆成根包契约、`message`、`payload` 和 `codec` 子包，并把 `BusinessMessage` 改为 `ApplicationMessage`，线上 `kind` 改为 `application`
- [x] 1.4 增加 `module-info.java`，把各类消息移到 `org.dromara.easyws.protocol.message`，并更新相关 import
- [x] 1.2 让 codec 要求入站消息带有非空 `id`，缺少或空白时拒绝；写出时始终带上服务端或消息自身的 `id`
- [x] 1.3 为 `auth_result`、`heartbeat_ack` 和针对入站请求的 `error` 写出服务端新 `id` 与 `replyTo`；主动推送的 `application` 消息不写 `replyTo`

## 2. 引擎、分发与发送

- [x] 2.1 将 `BusinessMessageHandler`、`BusinessMessageContext` 改为 `ApplicationMessageHandler`、`ApplicationMessageContext`，并继续按 `type` 分发
- [x] 2.2 入站缺少 `id` 时返回 `missing_id` 并保持连接；响应消息使用服务端新 `id` 和 `replyTo`
- [x] 2.3 让 `EasyWsMessenger` 在按会话发送时生成服务端 `id`，按主体广播时让各会话收到同一个 `id`
- [x] 2.4 更新 starter 装配，以及认证、分发相关测试中的 `application`、`id` 和 `replyTo` 断言

## 3. 示例与文档

- [x] 3.1 更新服务端示例处理器和浏览器客户端，发送并接收 `kind` 为 `application` 的消息，客户端入站消息继续自带 `id`
- [x] 3.2 更新根目录 `README.md` 的协议和扩展点说明，写明 `application`、消息 `id` 和 `replyTo`
- [x] 3.3 更新 `site` 协议文档，使其与 README 和当前协议行为一致

## 4. 验证

- [x] 4.1 运行 core 与 starter 的协议、认证和分发测试，确认应用消息、缺 ID 拒绝、响应 `replyTo` 和广播共用 ID
- [x] 4.2 启动服务端示例，用浏览器页以 `demo`/`demo` 完成认证和 `echo` 回显
- [x] 4.3 运行 `openspec-cn validate application-message-protocol --type change`，确认变更产出物有效
