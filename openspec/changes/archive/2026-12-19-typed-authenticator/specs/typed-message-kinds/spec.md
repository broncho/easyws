## 修改需求

### 需求:认证消息保持单一入口
`auth` 消息必须继续使用同一个 `kind`。`payload` 必须作为凭证本身提交。框架必须根据 `payload.authType` 区分 `basic` 与 `token` 认证，并把该凭证映射成具体类型后交给对应的认证实现。`payload` 可以包含可选字段 `extras`。框架禁止再按 `method` 处理外部认证。

#### 场景:密码认证仍走 auth
- **当** 客户端发送 `kind` 为 `auth` 且 `authType` 为 `basic` 的消息
- **那么** 框架按用户名和密码认证处理，并返回 `auth_result`

#### 场景:令牌认证仍走 auth
- **当** 客户端发送 `kind` 为 `auth` 且 `authType` 为 `token` 的消息
- **那么** 框架按令牌认证处理，并返回 `auth_result`

#### 场景:认证载荷可以携带 extras
- **当** 客户端发送 `kind` 为 `auth` 的消息，且 `payload` 包含 JSON 对象形式的 `extras`
- **那么** 框架仍按该消息的 `authType` 处理认证，并把 `extras` 交给对应认证实现
