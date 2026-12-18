## 上下文

`easyws-core` 用一个记录表示全部消息：`Envelope(kind, id, type, payload)`，其中 `kind` 是字符串，`payload` 是 `JsonNode`。`EnvelopeCodec` 只做字段搬运。`EasyWsEngine` 再按 `kind` 分支，并从 JSON 里读取 `method`、`username`、`sessionId` 等字段。出站的 `auth_result`、`heartbeat_ack`、`error` 也是现场拼 `ObjectNode`。

线上协议已经稳定：浏览器客户端、starter 测试和集群转发都使用 `{kind, id, type, payload}`。本次只整理 Java 模型，不改线上字段。

约束：

- 8 个 `kind` 保持不变。其中 7 个由框架处理，`business` 交给业务扩展点。
- `auth` 的 password / token / external 暂不拆成子类。
- `business.payload` 和外部认证 `credentials` 继续使用 `JsonNode`。
- 新 `kind` 只由框架增加。
- 现有主规范中的认证、重连、心跳、分发和集群行为保持不变。

## 目标 / 非目标

**目标：**

- 用按 `MessageKind` 区分的消息子类替换单一 `Envelope` 记录。
- 在 codec 边界完成 JSON 与类型化消息的互转，引擎按子类处理。
- 保持线上 JSON、浏览器客户端和集群 `envelopeJson` 不变。
- 让后续新增框架 `kind` 时有固定位置：枚举、子类、编解码、处理分支。

**非目标：**

- 修改线上字段名、拆分 `auth` 的三种 method，或把业务 payload 收成固定结构。
- 允许接入方注册新的 `kind`。
- 改浏览器客户端协议，或改 Redis 投递命令的 JSON 字符串形态。

## 决策

### 1. 密封消息层次，而不是只给 payload 分子类

`Envelope` 改为密封接口，8 个 `kind` 各对应一个子类。`kind` 使用 `MessageKind`，`type` 只出现在业务消息上。

```
Envelope
  AuthMessage
  AuthResultMessage
  HeartbeatMessage
  HeartbeatAckMessage
  ReconnectMessage
  CloseMessage
  ErrorMessage
  BusinessMessage
```

选择密封接口，是为了让 `kind` 和字段在类型上绑在一起，避免 `kind=auth` 却带着错误载荷这种组合。备选是保留 `Envelope(kind, id, type, Payload)`：改动更小，但 `kind` 与 payload 仍可能对不上。

### 2. 框架消息的 payload 收成记录，开放部分继续用 JsonNode

各子类携带该 `kind` 需要的字段：

- `auth`：`method`、`username`、`password`、`token`、`credentials`。`credentials` 仍是 `JsonNode`。三种 method 继续由 `method` 区分。
- `auth_result`：成功时的 `ok`、`sessionId`、`subject`、`reconnectToken`，失败时的 `ok`、`code`。
- `reconnect`：`sessionId`、`reconnectToken`。
- `heartbeat_ack`：`ok`。
- `error`：`code`、`message`。
- `heartbeat`、`close`：没有业务字段。
- `business`：`type` 和 `JsonNode payload`。

`auth` 这一层先收成记录，引擎不再从 `JsonNode` 读取认证字段。三种 method 以后若要再拆，只动 `AuthMessage` 内部。备选是 `auth` 暂时仍持有 `JsonNode`：改动更小，但认证路径继续靠字符串取字段。

### 3. 编解码停在边界，线上格式不变

`EnvelopeCodec.parse` 读入现有 JSON，产出对应子类。`write` 仍输出 `kind`、`id`，业务消息带 `type`，有载荷的消息带 `payload`。`heartbeat` 和 `close` 若线上带 `"payload": {}`，读入时忽略空对象；写出时补回空对象，现有浏览器客户端不用改。

未知 `kind`、无法识别的信封，继续走现有错误路径：返回错误并保持连接。缺少必填字段时，按该 `kind` 现有失败语义处理，例如认证失败或重连拒绝。

集群投递已经传递 `envelopeJson` 字符串。发送前仍由 codec 写成 JSON，接收节点再解析后写入本地连接。节点之间的文本不用改。

### 4. 引擎和发送 API

`EasyWsEngine` 按消息子类分发。业务处理仍把 `type` 和 `JsonNode payload` 放进 `BusinessMessageContext`。`EasyWsMessenger` 继续提供 `sendToSession(sessionId, type, payload)` 和按主体发送，内部组装 `BusinessMessage`。`EasyWsEngine.sendToSession` 的参数改为密封 `Envelope`。

选择保留 starter 的按类型发送方法，是为了让示例和接入方不必先构造完整消息对象。备选是让调用方直接传入 `BusinessMessage`：类型更整齐，但会把协议模型泄漏到更外层的发送 API。

### 5. 种类集合保持封闭

`MessageKind` 继续是框架枚举。codec 只映射这 8 个值。接入方扩展业务时注册 `BusinessMessageHandler`，使用 `business.type`。以后框架新增 `kind` 时，同步增加枚举、子类、编解码和引擎分支。

## 风险 / 权衡

- [Java 模型不兼容] → 线上 JSON 不变。仓库内的 starter、测试和示例一并改到新模型。对外说明 `Envelope` 的 Java 类型已变更。
- [空 payload 的读写不一致] → codec 对 `heartbeat`、`close` 同时接受缺省 payload 和 `{}`，写出时保持 `"payload": {}`。
- [auth 记录仍包含三种 method 的字段] → 未使用的字段保持为空。method 校验仍由引擎按现有规则执行。
- [业务载荷被误收成固定类型] → `BusinessMessage.payload` 和 `BusinessMessageContext.payload` 继续使用 `JsonNode`。

## 迁移计划

1. 在 `easyws-core` 引入密封消息类型和 codec 互转，并改引擎分发。
2. 更新 starter 发送入口、测试和示例中的 Java 调用。
3. 用现有认证、心跳、重连、业务和集群测试确认线上 JSON 行为不变。
4. 回滚时恢复单一 `Envelope` 记录和原来的 codec。线上客户端无需回滚。

## 待决问题

没有阻塞实现的未决项。`auth` 的三种 method 留待后续变更再拆。
