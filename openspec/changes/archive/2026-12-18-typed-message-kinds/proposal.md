## 为什么

`easyws-core` 的信封目前把所有 `payload` 都放在同一个 `JsonNode` 里，引擎再按 `kind` 用字符串字段拆开。框架消息的形状已经固定，却没有对应的类型，新增一种 `MessageKind` 时也缺少明确的扩展位置。

## 变更内容

- 线上 JSON 继续使用 `{kind, id, type, payload}`，浏览器客户端和现有测试报文保持可用。
- Java 侧按 8 个框架 `kind` 拆成不同子类：`auth`、`auth_result`、`heartbeat`、`heartbeat_ack`、`reconnect`、`close`、`error` 由框架处理，`business` 交给业务扩展点。
- `auth` 的三种 method 暂不拆成子类。`business.payload` 和外部认证的 `credentials` 继续使用 `JsonNode`。
- 新的 `MessageKind` 只由框架增加，接入方不能注册新的 `kind`。
- **BREAKING**：`easyws-core` 中 `Envelope` 的 Java 模型从单一记录改为按 `kind` 区分的子类。线上协议不变。

## 功能 (Capabilities)

### 新增功能

- `typed-message-kinds`: 在保持现有 JSON 信封的前提下，按 `MessageKind` 提供类型化消息模型，并限定框架消息种类只能由框架扩展。

### 修改功能

## 影响

- `easyws-core` 的 `Envelope`、`EnvelopeCodec` 和 `EasyWsEngine` 改为使用按 `kind` 区分的消息类型。
- `easyws-spring-boot-starter` 的发送入口可以继续按会话、类型和载荷调用，内部改为组装业务消息子类。
- 浏览器示例、集群节点间转发的 JSON 文本、现有主规范中的认证、重连、心跳和业务分发行为保持不变。
- `easyws-examples` 变更已完成但尚未归档，本变更不依赖它的归档结果。
