## 上下文

`easyws-core` 目前只提供 `Authenticator` 接口。默认用户名密码校验 `ConfigPasswordCredentialVerifier` 和 HMAC JWT 校验 `HmacJwtTokenVerifier` 位于 starter，并直接读取 `EasyWsProperties`。未配置 HMAC 密钥时，starter 装配 `RejectingTokenVerifier`。引擎按 `authType` 选择第一个 `supports` 的实现。默认 bean 使用 `LOWEST_PRECEDENCE`，应用自定义实现可以排在前面。

已确认的约束：

- 默认实现下沉到 core。
- core 不依赖 Spring，也不自己读配置文件。
- starter 继续读取现有配置，并把用户列表和 HMAC 密钥传给 core 默认实现。
- 自定义认证通过注册自己的 `Authenticator` 完成，不要求继承默认实现。
- 配置键、线上认证报文和会话行为保持不变。

## 目标 / 非目标

**目标：**

- 在 `easyws-core` 提供默认 `basic` 与 `token` 认证实现。
- 让 starter 用现有配置装配这些默认实现。
- 保持自定义 `Authenticator` 可替换默认实现。
- 删除 starter 中重复的默认校验类。

**非目标：**

- 让 core 直接读取 `application.yml` 或其他配置文件。
- 改变 `authType`、凭证字段或认证失败码。
- 要求接入方继承默认实现。
- 增加新的认证类型。

## 决策

### 1. 默认实现放在 core，配置由构造参数传入

core 新增默认 `basic` 实现和默认 `token` 实现。前者接收用户列表，后者接收 HMAC 密钥。用户条目包含 `username`、`password` 和可选 `subject`。

选择构造参数，是为了让 core 保持与 Spring 无关。备选是让 core 读取配置文件：这会和 starter 的配置绑定重复，并把 core 绑到某一种配置格式上。

### 2. 未配置密钥时由默认 token 实现自行拒绝

默认 token 实现在密钥为空时拒绝全部令牌请求。starter 不再单独装配 `RejectingTokenVerifier`。

选择把拒绝逻辑收进默认实现，是为了让“未配置密钥则不能使用默认令牌认证”成为 core 行为，而不是 starter 装配细节。

### 3. 自定义继续靠替换 Authenticator

默认实现保持可被替换的 `Authenticator`。starter 继续以较低优先级注册默认 bean。应用注册自己的 `Authenticator` 后，引擎仍按现有规则选择第一个匹配实现。

选择替换而不是继承，是因为当前引擎已经按接口分发，自定义方通常要换成查库或对接现有用户体系，而不是改默认比对步骤。

### 4. 配置键保持不变

starter 继续使用 `easyws.auth.users` 和 `easyws.auth.token.hmac-secret`。示例和测试配置不用改字段名。

## 风险 / 权衡

- [core 默认实现与现有 starter 行为不一致] → 把现有比对、常量时间比较、HS256 校验和缺密钥拒绝原样迁到 core，并补 core 单测。
- [自定义实现被默认实现抢先匹配] → 保持默认 bean 的低优先级，自定义实现仍排在前面。
- [starter 残留旧类导致两套默认实现同时注册] → 删除 starter 中的默认校验类，并检查自动配置只装配 core 实现。

## 迁移计划

1. 在 core 增加默认认证实现和单测。
2. 更新 starter 自动配置，改为装配 core 实现，并删除旧校验类。
3. 运行现有认证测试；启动服务端示例，用浏览器页完成认证和回显。
4. 回滚时恢复 starter 内的默认校验类和自动配置装配。

## 待决问题

没有阻塞实现的未决项。
