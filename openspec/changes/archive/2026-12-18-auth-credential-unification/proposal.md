## 为什么

当前认证由引擎按 `method` 分支，并分别调用密码、令牌、外部三套接口。框架自己拆用户名、密码和令牌字段，新增或替换认证方式时要同时改协议模型和引擎。需要把认证收成统一抽象，凭证解析交给具体实现。

## 变更内容

- `auth` 消息的 `payload` 本身就是凭证，必须包含 `authType`。
- `authType` 只接受 `basic` 和 `token`。`basic` 使用 `username` 与 `password`，`token` 使用 `authorization`。
- **BREAKING**：原来的 `method` 改为 `authType`；`password` 取值改为 `basic`；令牌字段由 `token` 改为 `authorization`。
- **BREAKING**：移除外部认证。`authType` 缺失或不是 `basic`/`token` 时直接返回错误，不做缺省或优先规则。
- 框架通过统一认证接口按 `authType` 选择实现，具体如何解析凭证由该实现决定。
- 会话记录中的认证类型字段改为 `authType`。

## 功能 (Capabilities)

### 新增功能

### 修改功能

- `client-authentication`: 认证改为用户名密码与令牌两种方式，凭证统一提交，外部认证移除，会话记录 `authType`。
- `typed-message-kinds`: `auth` 载荷改为以 `authType` 区分 `basic` 与 `token`，不再按 `method` 处理外部认证。

## 影响

- `easyws-core` 的认证接口、`AuthPayload`、引擎认证分支和 `SessionRecord`。
- `easyws-spring-boot-starter` 的默认密码校验、令牌校验、自动配置，以及 Redis 会话中的认证类型字段。
- 浏览器示例页、服务端示例和 starter 测试中的认证报文。
- 主规范 `client-authentication` 与 `typed-message-kinds`。
