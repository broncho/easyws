## 为什么

当前 `Authenticator.authenticate` 接收 `JsonNode`，默认实现和自定义实现都要自己拆 JSON。认证成功后引擎只拿到 subject 字符串，`basic` 与 `token` 缺少共同的用户主体类型。需要把认证边界改成明确类型，并给自定义认证留一个可选扩展字段。

## 变更内容

- 框架把 `auth` 载荷映射成具体凭证后再交给认证实现。`basic` 使用 `username`、`password`；`token` 使用 `authorization`。
- `auth` 载荷可以带可选字段 `extras`。缺失或 `null` 视为未提供。提供时必须是 JSON 对象，框架将其转为 `Map<String, Object>`。若提供的值不是 JSON 对象，框架记录解析失败并忽略该字段，认证继续按其余凭证字段进行。
- **BREAKING**：`Authenticator.authenticate` 不再接收 `JsonNode`，改为接收具体凭证，并返回 `Optional<AuthUser>`。
- 认证成功后的用户主体使用 `AuthUser`。`basic` 成功返回不含密码的用户类型；`token` 成功返回以 JWT `sub` 为主体标识的用户类型。token 请求不新增 `subject` 字段。
- `ConfiguredUser` 继续只表示服务端配置用户，不作为 `authenticate` 的返回值。
- 会话、`auth_result` 和业务上下文第一期仍只使用 `AuthUser.subject()`。
- 更新 README、站点认证说明和自定义认证测试。客户端示例页可以继续不展示 `extras`。

## 功能 (Capabilities)

### 新增功能

### 修改功能

- `client-authentication`: 认证实现改为接收类型化凭证并返回 `AuthUser`；`auth` 载荷支持可选 `extras` 对象；默认实现忽略 `extras`。
- `typed-message-kinds`: `auth` 载荷在现有 `authType` 与凭证字段之外，允许可选的 `extras` 对象。
- `project-docs`: README 和站点认证说明补充类型化认证接口与可选 `extras`。

## 影响

- `easyws-core` 的 `Authenticator`、认证凭证与用户主体类型、默认 basic/token 实现、`AuthPayload`、codec 和引擎认证分发。
- `easyws-spring-boot-starter` 的自定义认证替换测试。
- 根目录 `README.md` 与 `site` 认证文档。
- 主规范 `client-authentication`、`typed-message-kinds` 与 `project-docs`。
