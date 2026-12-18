## 1. 类型化消息模型

- [x] 1.1 将 `Envelope` 改为密封接口，并为 8 个 `MessageKind` 各增加一个消息子类
- [x] 1.2 为框架消息补齐类型化字段；`auth.credentials` 和 `business.payload` 继续使用 `JsonNode`
- [x] 1.3 保持 `MessageKind` 为框架封闭集合，不提供接入方注册新 `kind` 的入口

## 2. 编解码

- [x] 2.1 让 `EnvelopeCodec.parse` 把现有 `{kind, id, type, payload}` JSON 转成对应消息子类
- [x] 2.2 让 `EnvelopeCodec.write` 仍输出原来的 JSON 字段；`heartbeat` 和 `close` 写出 `"payload": {}`
- [x] 2.3 未知 `kind` 和非法信封继续按现有失败语义处理

## 3. 引擎与发送入口

- [x] 3.1 让 `EasyWsEngine` 按消息子类处理认证、重连、心跳、关闭和业务分发
- [x] 3.2 出站 `auth_result`、`heartbeat_ack`、`error` 改为构造对应消息子类后再编码
- [x] 3.3 更新 `EasyWsEngine.sendToSession` 与 starter 的 `EasyWsMessenger`，业务发送仍按会话、类型和载荷调用
- [x] 3.4 确认集群投递继续传递 codec 写出的 JSON 文本

## 4. 验证

- [x] 4.1 更新 starter 测试和示例中的 Java 调用，并保持测试报文仍使用现有 JSON 字段
- [x] 4.2 运行现有认证、心跳、重连、业务分发和集群测试，确认线上行为不变
- [x] 4.3 补充 codec 往返测试：8 种消息编码后再解析，字段与子类一致
