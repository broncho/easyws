## 上下文

`easyws-core` 现在用封闭枚举 `MessageKind` 识别 8 种消息。`business` 交给 `BusinessMessageHandler`，并按 `type` 匹配。codec 在缺少 `id` 时继续解析；`EasyWsMessenger` 主动推送时把 `id` 设为 `null`，写出时省略该字段。`auth_result`、`heartbeat_ack` 和 `error` 沿用请求 `id`。protocol 下的 14 个类目前平铺在同一包中。

已确认的约束：

- `MessageKind` 继续封装，不开放注册。
- 线上 `payload` 继续是 JSON 对象，`type` 继续做分发键。
- `business` 改为 `application`。
- 内置消息不继承 `ApplicationMessage`。
- 每条消息必须有 `id`。入站由客户端提供，出站由服务端提供。
- 入站缺少 `id` 时拒绝并保持连接。
- 响应消息使用服务端新 ID，并用 `replyTo` 带回请求 ID。
- `sendToSubject` 广播共用同一个服务端 ID。
- `protocol` 拆分子包。

## 目标 / 非目标

**目标：**

- 用 `application` 表达“框架投递、应用完成”的消息。
- 让每条消息都有明确的 ID 归属，并用 `replyTo` 对账。
- 按契约、消息、载荷和编解码整理 protocol 包。

**非目标：**

- 开放自定义 `kind`。
- 把 `payload` 改成字符串，或把 `type` 改成 `label`。
- 让内置消息继承 `ApplicationMessage`。
- 把应用回发自动升级成带 `replyTo` 的协议响应。
- 兼容旧客户端继续发送 `kind: "business"`。

## 决策

### 1. 应用消息命名为 application

线上 `kind` 使用 `application`，Java 类型使用 `ApplicationMessage`、`ApplicationMessageHandler`、`ApplicationMessageContext`。

选择这个名字，是为了表达框架层与应用层的分工。备选 `extension` 更贴近“扩展点”，但对客户端不够直观。备选继续使用 `business`：改动最小，但名称仍然偏业务标签。

`payload` 和 `type` 保持现状，避免把命名调整和分发模型绑在一起。

### 2. MessageKind 继续封闭

`MessageKind` 继续由框架定义全部合法种类。未知 `kind` 仍返回错误并保持连接。应用扩展继续走 `application.type`。

备选是开放自定义 `kind`：扩展面更大，但会推翻现有“种类只由框架增加”的边界，这次不做。

### 3. 消息 ID 按方向归属

入站消息必须带客户端提供的非空 `id`。缺少或空白时返回 `missing_id`，连接保持打开。出站消息一律由服务端生成 `id`。`EasyWsMessenger` 继续只接收 `type` 和 `payload`，写出前补上 ID。

`sendToSubject` 先生成一个 ID，再编码一次，投递给该主体的全部在线会话。

备选是入站缺 ID 时由服务端补齐：对端无法用这个 ID 对上自己发出的请求。

### 4. 响应使用新 ID 加 replyTo

`auth_result`、`heartbeat_ack` 和针对入站请求的 `error` 使用服务端新 `id`，`replyTo` 等于请求 `id`。请求本身没有可用 ID 时，错误消息只有服务端 `id`。

应用处理器通过发送门面回发的 `application` 消息是主动推送，只有服务端 `id`，不带 `replyTo`。处理器如需对上原请求，继续读取上下文中的入站消息标识。

备选是响应继续沿用请求 ID：实现更省，但出站 ID 不再全部由服务端提供。

### 5. protocol 子包

```text
protocol/
  Envelope, MessageKind
  message/     ApplicationMessage 与各类内置消息
  payload/     AuthPayload, AuthResultPayload
  codec/       EnvelopeCodec, UnknownKindException, MissingIdException
```

根包保留信封契约和种类定义。消息类型进入 `message` 子包。`Envelope` 是密封接口，允许的实现可以位于同一模块的其他包，因此 `easyws-core` 增加 `module-info.java`。内置消息与 `ApplicationMessage` 并列，互不继承。载荷和编解码进入各自子包。

备选是继续把消息类型留在根包：可以不引入模块声明，但消息类无法归入 `message` 子包。备选是把 `Envelope` 和消息类型一起放进 `message` 子包：可以继续使用未命名模块，但信封契约会离开 protocol 根包。

## 风险 / 权衡

- [旧客户端继续发送 business] → 在提案中标记 BREAKING，并同步修改浏览器示例、测试和文档。
- [响应不再沿用请求 ID] → 客户端改为读取 `replyTo`；示例错误展示同步调整。
- [应用回发没有 replyTo] → 文档写明应用回发是主动推送；需要对账时使用入站消息标识。
- [protocol 包路径变化] → 同步更新 core、starter、示例中的 import。
- [密封信封跨包实现] → 为 `easyws-core` 增加模块声明，并导出当前公开包。

## 迁移计划

1. 调整 protocol 类型、子包、codec 的 ID 校验和 `replyTo` 写出。
2. 更新引擎分发、发送门面、starter 装配和测试。
3. 更新示例客户端、README 和站点协议说明。
4. 回滚时恢复 `business`、旧 ID 规则和原包结构。已按 `application` 与 `replyTo` 编写的客户端需要改回。

## 待决问题

没有阻塞实现的未决项。`missing_id` 作为缺 ID 错误码，实现时按该约定落地。
