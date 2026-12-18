## 1. 统一认证模型

- [x] 1.1 新增统一 `Authenticator` 接口，并移除 `PasswordCredentialVerifier`、`TokenVerifier`、`ExternalAuthenticator`
- [x] 1.2 将 `AuthPayload` 改为保存 `authType` 和原始凭证 JSON，codec 只读取 `authType`
- [x] 1.3 将 `SessionRecord` 的认证类型字段改为 `authType`

## 2. 引擎分发

- [x] 2.1 让引擎在 `authType` 缺失或不是 `basic`/`token` 时直接返回认证错误
- [x] 2.2 让引擎按 `authType` 选择匹配的 `Authenticator`，并把完整凭证交给该实现
- [x] 2.3 认证成功后把本次 `authType` 写入会话

## 3. Starter 与示例

- [x] 3.1 将配置用户校验和 HMAC JWT 校验改为 `Authenticator` 实现，分别读取 `username`/`password` 与 `authorization`
- [x] 3.2 更新自动配置，去掉外部认证装配，并改为注入 `Authenticator`
- [x] 3.3 将 Redis 会话目录中的认证类型字段改为 `authType`
- [x] 3.4 更新浏览器示例页，发送 `authType`，令牌写入 `authorization`，并移除外部认证入口

## 4. 验证

- [x] 4.1 更新 starter 测试报文，覆盖 `basic`、`token`、缺少 `authType` 和非法 `authType`
- [x] 4.2 运行认证、重连、集群和 codec 相关测试，确认新凭证格式可用
- [x] 4.3 启动服务端示例，用浏览器页以 `demo`/`demo` 完成认证和回显
