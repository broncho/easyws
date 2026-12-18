## 1. Core 默认认证实现

- [x] 1.1 在 `easyws-core` 新增默认 `basic` 认证实现，按传入用户列表校验 `username` 和 `password`
- [x] 1.2 在 `easyws-core` 新增默认 `token` 认证实现，按传入 HMAC 密钥校验 `authorization`；密钥为空时拒绝全部令牌请求
- [x] 1.3 为两种默认实现补充 core 单测，覆盖成功、失败和未配置密钥

## 2. Starter 装配

- [x] 2.1 更新自动配置，用现有 `easyws.auth.users` 和 `easyws.auth.token.hmac-secret` 装配 core 默认实现
- [x] 2.2 删除 starter 中的 `ConfigPasswordCredentialVerifier`、`HmacJwtTokenVerifier` 和 `RejectingTokenVerifier`
- [x] 2.3 确认自定义 `Authenticator` 仍能替换对应 `authType` 的默认实现

## 3. 验证

- [x] 3.1 运行 core 与 starter 的认证相关测试，确认默认认证和自定义替换可用
- [x] 3.2 启动服务端示例，用浏览器页以 `demo`/`demo` 完成认证和回显
