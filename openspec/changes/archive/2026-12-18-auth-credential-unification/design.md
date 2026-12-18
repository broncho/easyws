## 上下文

`easyws-core` 现在用三套接口做认证：`PasswordCredentialVerifier`、`TokenVerifier`、`ExternalAuthenticator`。`EasyWsEngine` 读取 `AuthPayload.method`，再自己取出 `username`、`password`、`token` 或 `credentials`。Starter 提供配置用户校验和 HMAC JWT 校验。会话记录保存 `authMethod`，Redis 目录也按这个字段存储。

已确认的约束：

- `auth.payload` 就是凭证本身，不再外包一层 `credentials`。
- 凭证必须带 `authType`，取值只有 `basic` 和 `token`。
- `basic` 使用 `username`、`password`；`token` 使用 `authorization`。
- `authType` 缺失或无法识别时直接报错，不做缺省或优先规则。
- 外部认证移除。
- 会话字段改为 `authType`。
- 框架按 `authType` 选择实现，字段解析由实现完成。

## 目标 / 非目标

**目标：**

- 用统一认证接口替换三套认证接口。
- 引擎只校验 `authType` 并分发凭证，不解析用户名、密码或令牌字段。
- 更新线上认证报文、会话字段、浏览器示例和测试。
- 同步修改 `client-authentication` 与 `typed-message-kinds`。

**非目标：**

- 恢复外部认证，或增加第三种 `authType`。
- 在 `authType` 缺失时猜测认证方式。
- 改变认证成功后的会话、重连、心跳行为。

## 决策

### 1. 统一认证接口

新增：

```text
Authenticator
  supports(authType)
  authenticate(credential) -> subject
```

`credential` 是 `auth.payload` 的 JSON。实现通过 `supports` 声明自己处理 `basic` 或 `token`，并自行读取所需字段。引擎收集已注册的 `Authenticator`，按 `authType` 找到匹配实现后调用 `authenticate`。

选择统一接口，是为了让框架不再依赖三套方法签名。备选是保留 `PasswordCredentialVerifier` 与 `TokenVerifier`，只改字段名：引擎仍要知道每种认证读哪些字段，和“解析交给实现”不一致。

### 2. 凭证模型

`AuthPayload` 改为保存 `authType` 和原始 JSON 凭证。codec 只读取 `authType`，其余字段留给认证实现。`basic` 实现读取 `username`、`password`；`token` 实现读取 `authorization`。

选择保留原始 JSON，是为了让 payload 本身就是 credentials。备选是继续把用户名、密码、令牌拆成记录字段：框架又会重新解释凭证结构。

### 3. 分发规则

引擎处理 `auth` 时：

1. payload 不是对象，或 `authType` 缺失、空白：返回认证错误。
2. `authType` 不是 `basic` 或 `token`：返回认证错误。
3. 没有实现声明支持该 `authType`：返回认证失败。
4. 匹配实现返回主体：建立会话，并把该 `authType` 写入会话。

不做“缺省 basic”或“优先 token”。多个实现可以同时注册，但每次请求只按报文中的 `authType` 选择一个。

### 4. Starter 默认实现

- 配置用户校验改为 `Authenticator`，仅支持 `basic`，从凭证读取 `username`、`password`。
- HMAC JWT 校验改为 `Authenticator`，仅支持 `token`，从凭证读取 `authorization`。未配置密钥时继续拒绝令牌认证。
- 删除外部认证装配。应用通过注册自己的 `Authenticator` 替换默认实现。

同一 `authType` 若出现多个实现，使用第一个声明支持的实现。这与现在“应用替换默认校验器”的方式一致。

### 5. 会话字段与客户端

`SessionRecord.authMethod` 改为 `authType`。Redis 哈希字段同步改为 `authType`。已有 Redis 会话若仍只有旧字段，重连后该字段可能为空；本变更按开发期快照处理，不做旧字段兼容读取。

浏览器示例页改为发送 `authType`，令牌输入写入 `authorization`，并去掉外部认证入口。测试报文同步更新。

## 风险 / 权衡

- [线上认证字段不兼容] → 在提案中标记 BREAKING，并同时改示例页和测试。旧客户端继续发送 `method` 会得到认证错误。
- [认证实现读错字段] → 默认实现与示例、测试使用同一套字段名；自定义实现以凭证 JSON 为准。
- [Redis 中旧 `authMethod` 字段] → 开发期直接改字段名，不保留双写。
- [同一 authType 注册多个实现] → 使用第一个匹配实现，避免引擎再引入优先级规则。

## 迁移计划

1. 替换 core 认证接口、凭证模型和引擎分发。
2. 更新 starter 默认实现、自动配置和 Redis 会话字段。
3. 更新浏览器示例、测试报文，并跑认证、重连和示例相关测试。
4. 回滚时恢复三套认证接口和旧报文。已按新字段写入的 Redis 会话需要重新认证。

## 待决问题

没有阻塞实现的未决项。
