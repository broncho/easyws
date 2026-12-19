## 上下文

`easyws-core` 现在由 codec 读取 `authType`，把整份 `auth` 载荷作为 `JsonNode` 放进 `AuthPayload`。引擎按 `authType` 选择 `Authenticator`，再调用 `authenticate(JsonNode)`。默认 `basic` 实现读取 `username`、`password`，并用 `ConfiguredUser` 校验；默认 `token` 实现只读取 `authorization`，主体取自 JWT `sub`。认证成功后引擎只拿到 subject 字符串。

已确认的约束：

- token 请求不新增 `subject`，身份仍取 JWT `sub`。
- `authenticate` 入参不再使用 `JsonNode`。
- 认证成功返回 `AuthUser`，`basic` 成功类型不含密码。
- `ConfiguredUser` 继续只做服务端配置。
- `extras` 由客户端显式传入，可选；缺失或 `null` 视为未提供；提供时必须是 JSON 对象，并转为 `Map<String, Object>`。
- `extras` 类型不正确时记录解析失败并忽略，不因此拒绝认证。
- 使用单一 `Authenticator` 和密封入站凭证。

## 目标 / 非目标

**目标：**

- 让认证实现接收具体凭证并返回用户主体。
- 在协议中增加可选 `extras` 对象，供自定义认证使用。
- 保持默认 basic/token 校验规则和现有会话主体字符串模型。

**非目标：**

- 在 token 请求中增加 `subject`，或改用客户端声明的身份。
- 新增第三种 `authType`。
- 把 `AuthUser` 扩散到会话目录、业务上下文或 `auth_result` 的完整结构。
- 要求客户端示例页展示 `extras`。
- 由框架解释 `extras` 中的业务键。

## 决策

### 1. 单一认证接口加密封凭证

保持：

```text
Authenticator
  supports(authType)
  authenticate(AuthCredential) -> Optional<AuthUser>
```

`AuthCredential` 为密封类型，包含 `BasicCredential` 与 `TokenCredential`。两种凭证都提供 `authType` 和 `extras`。

选择这一形状，是为了保住现有“实现一个 `Authenticator` 并按 `authType` 替换默认实现”的扩展方式。备选是泛型 `Authenticator<C>`：方法签名更严，但 starter 收集的是一组实现，引擎仍要在运行期匹配凭证类型。备选是拆成两个认证接口：类型最直接，但会回到 unification 之前的分发方式。

引擎按 `authType` 生成对应凭证后，只把它交给声明支持该类型的实现。实现内部用模式匹配取出具体凭证；类型不符时返回 empty。

### 2. 认证成功返回 AuthUser

```text
AuthUser
  subject()

BasicUser(username, subject)
TokenUser(subject)
```

`AuthUser` 保持开放接口，便于自定义认证返回自己的主体类型。引擎第一期只读取 `subject()`，再写入会话、`auth_result` 和业务上下文。

`ConfiguredUser` 继续保存 `username`、`password`、`subject`，只给默认 basic 实现做配置匹配。认证成功后返回 `BasicUser`，避免密码进入引擎。

备选是继续返回 `Optional<String>`：改动更小，但用户主体抽象到不了 SPI 边界。备选是直接返回 `ConfiguredUser`：会把密码带到认证结果上。

### 3. extras 作为可选 JSON 对象

线上字段是对象，不是 JSON 字符串。codec 或引擎负责：

1. 缺失或 `null`：凭证上的 `extras` 为 `null`。
2. JSON 对象：转为 `Map<String, Object>`，嵌套对象保持为 Map，数组保持为 List。
3. 其他类型：记录解析失败，凭证上的 `extras` 为 `null`，认证继续。

选择 `Map<String, Object>`，是为了让 `authenticate` 入参离开 Jackson。备选是凭证上保留 JSON 字符串：自定义实现还要再解析一次。备选是由框架收集未知字段：与“客户端显式传入 `extras`”不一致。

默认实现忽略 `extras`。自定义实现按自己的键读取。`extras` 不进入业务上下文，日志不写原文。

### 4. 协议与默认校验保持现状

`basic` 仍要求 `username`、`password`。`token` 仍要求 `authorization`，主体仍取 JWT `sub`。`authType` 缺失或无法识别时仍直接返回认证错误。`extras` 解析失败不影响这些规则。

客户端示例页可以继续只发送标准字段。README 和站点认证文档需要写明类型化接口和可选 `extras`。

## 风险 / 权衡

- [自定义 Authenticator 签名不兼容] → 在提案中标记 BREAKING，并同步修改自定义认证测试和文档。
- [extras 类型错误被忽略后，自定义认证读不到扩展字段] → 文档写明必须传 JSON 对象；解析失败打日志但不中断默认认证。
- [Map 中嵌套值类型不稳定] → 约定对象转 Map、数组转 List，自定义实现按该约定读取。
- [AuthUser 暂不进入会话模型] → 第一期只消费 `subject()`，避免把会话、Redis 和业务上下文一起改掉。

## 迁移计划

1. 增加凭证、用户主体和 `extras` 映射，替换 `Authenticator` 签名。
2. 更新默认 basic/token 实现、引擎分发和自定义认证测试。
3. 更新 README 与站点认证文档，并跑认证相关测试。
4. 回滚时恢复 `authenticate(JsonNode)` 和旧文档。已按新接口编写的自定义认证需要改回 JSON 读取。

## 待决问题

没有阻塞实现的未决项。
