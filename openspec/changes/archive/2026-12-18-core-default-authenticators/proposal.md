## 为什么

`easyws-core` 目前只定义了 `Authenticator` 接口，默认的用户名密码校验和 HMAC 令牌校验放在 starter 中。默认认证能力因此绑在 Spring 接入层，core 无法单独提供可复用的默认实现。需要把这两种默认实现下沉到 core，配置仍由接入方提供，自定义认证继续通过替换实现完成。

## 变更内容

- `easyws-core` 提供默认 `basic` 认证实现，按传入的用户列表校验 `username` 和 `password`。
- `easyws-core` 提供默认 `token` 认证实现，按传入的 HMAC 密钥校验 `authorization` 中的 HS256 JWT。
- 未提供 HMAC 密钥时，默认令牌认证必须拒绝全部令牌请求。
- starter 继续读取现有配置 `easyws.auth.users` 和 `easyws.auth.token.hmac-secret`，并装配 core 的默认实现。
- 依赖方通过注册自己的 `Authenticator` 替换默认实现。引擎仍按 `authType` 选择实现。
- 删除 starter 中重复的默认校验类。线上认证报文和配置键保持不变。

## 功能 (Capabilities)

### 新增功能

### 修改功能

- `client-authentication`: 框架提供可替换的默认用户名密码认证和默认令牌认证；默认实现使用接入方提供的用户配置和 HMAC 密钥。

## 影响

- `easyws-core` 的认证包新增默认实现，并补充对应测试。
- `easyws-spring-boot-starter` 的自动配置改为装配 core 默认实现，并移除 starter 内的默认校验类。
- 主规范 `client-authentication`。
- 接入方自定义认证的方式保持为注册 `Authenticator`，不要求继承默认实现。
