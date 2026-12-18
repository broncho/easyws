## 1. Core 包结构与下沉实现

- [x] 1.1 按领域调整 `easyws-core` 包结构，使接口和契约类型留在根包，现有默认实现进入对应子包
- [x] 1.2 将 `EasyWsMessenger` 下沉到 core，保持按会话发送、按主体发送、查询在线会话和关闭会话的现有方法
- [x] 1.3 将 WS/WSS 与可信代理判断下沉到 core，并补充不依赖 Spring 的判断测试
- [x] 1.4 在 core 用 Lettuce 实现 Redis 会话目录和 Redis 节点投递，保持现有 key、频道、确认和超时未送达语义
- [x] 1.5 将 `lettuce-core` 作为 core 的可选依赖，单机模式不要求 Redis

## 2. Starter 装配与接入

- [x] 2.1 更新 starter 自动配置，注册 core 发送能力，并用 Spring Data Redis 提供的 Lettuce 客户端装配 core Redis 实现
- [x] 2.2 让握手拦截器只读取 HTTP 信息，并把 core 的判断结果用于接受或拒绝握手
- [x] 2.3 删除 starter 中已下沉的 Redis 实现、发送门面和握手判断逻辑
- [x] 2.4 在缺少 Redis 依赖或客户端不是 Lettuce 时，保持集群模式启动失败
- [x] 2.5 更新服务端示例中的 `EasyWsMessenger` 引用

## 3. 验证

- [x] 3.1 运行 core 与 starter 测试，确认单机认证回显、自定义认证、传输判断和 Redis 集群行为仍然可用
- [x] 3.2 启动服务端示例，用浏览器页以 `demo`/`demo` 完成认证和回显
