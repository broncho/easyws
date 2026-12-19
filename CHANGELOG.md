# 变更记录

本文件记录 easyws 已发布版本。首个正式版以功能清单为主；后续版本按新增、删除、修复等分类记录。

## 0.1.0 - 2026-12-19

首个正式版。

### 功能

- 浏览器通过默认端点 `/easyws` 建立 WebSocket 连接，消息使用 JSON 文本信封。
- 连接后先认证，认证成功前不接受应用消息。默认支持用户名密码和 HS256 令牌。
- 每个认证成功的连接获得独立 `sessionId`。同一主体可以同时保持多个在线会话。
- 应用消息使用 `kind` 为 `application`，每条消息必须有 `id`。响应消息使用服务端新 `id` 和 `replyTo`。
- 客户端发送 `heartbeat`，服务端回复 `heartbeat_ack`。
- 意外断开后，在保留时间内可用原 `sessionId` 和 `reconnectToken` 恢复会话。
- 业务代码可以按会话发送、按主体发送、查询在线会话和关闭会话。
- 默认单机模式使用进程内会话目录，不需要 Redis。
- 集群模式使用 Redis 共享会话目录，并把消息投递到持有连接的节点。
- 按配置选择 WS 或 WSS。反向代理场景只信任已配置的代理。
- 引入 Spring Boot Starter 后自动装配，配置前缀为 `easyws`。
- 对外 Maven 坐标为 `io.github.broncho:easyws-spring-boot-starter:0.1.0`，Java 包根为 `io.github.broncho`。
