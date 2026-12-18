## 上下文

`easyws-core` 已持有协议、引擎、认证接口和默认认证实现，以及内存目录和本地投递。`easyws-spring-boot-starter` 仍包含 Redis 会话目录、Redis 节点投递、`EasyWsMessenger`，以及握手拦截器中的 WS/WSS 判断。Redis 实现当前依赖 `StringRedisTemplate` 和 `RedisMessageListenerContainer`。

已确认的约束：

- starter 只负责自动装配，并对外提供访问。
- 其余现有功能实现下沉到 core。
- Redis 实现进入 core，客户端走 Lettuce。
- Redis 连接继续复用 Spring Data Redis 提供的 Lettuce。
- `EasyWsMessenger` 算 core 发送能力。
- 握手的 WS/WSS 判断抽到 core，starter 只保留 HTTP 读取。
- core 采用领域根包放接口、子包放实现。
- core 不依赖 Spring，也不自己读配置文件。
- 配置键、端点 `/easyws` 和线上 JSON 保持不变。

## 目标 / 非目标

**目标：**

- 让 starter 只做装配和 WebSocket 接入。
- 把 Redis 实现、发送能力和握手判断下沉到 core。
- 让 core 通过 Lettuce 使用 Spring 提供的 Redis 客户端。
- 调整 core 包结构，使接口和实现可以从包路径区分。

**非目标：**

- 改变认证、会话、重连、集群投递或传输模式的对外行为。
- 让 core 读取 `application.yml` 或 `spring.data.redis.*`。
- 支持 Jedis 作为集群模式客户端。
- 新增模块或改变 Maven 坐标。
- 改变业务处理器接口。

## 决策

### 1. starter 只保留装配和接入适配

starter 保留 `EasyWsProperties`、自动配置、WebSocket Handler、连接适配和握手拦截器中的 HTTP 读取。`RedisEasyWsAutoConfiguration` 继续按 `easyws.cluster.mode=redis` 创建 bean，但只负责取出 Lettuce 客户端并构造 core 实现。

选择这个边界，是因为对外访问必须落在具体容器上，而目录、投递、发送和传输判断不依赖 Spring。备选是把 Handler 也下沉：这会让 core 依赖 Spring WebSocket，和现有约束冲突。

### 2. Redis 实现使用 Lettuce，客户端由 starter 注入

core 新增 `cluster.redis` 下的 `RedisSessionDirectory` 和 `RedisNodeDeliveryBus`。构造参数接收 Lettuce 客户端、key 前缀、节点标识和投递超时。实现自行打开命令连接和订阅连接，保持现有 key、频道、确认和超时未送达语义。

`lettuce-core` 作为 core 的可选依赖。单机模式不要求 Redis。starter 在集群模式下注入 `LettuceConnectionFactory`，调用 `getRequiredNativeClient()`，把客户端交给 core。core 只关闭自己打开的连接，不关闭共享客户端。

选择复用 Spring Data Redis 的 Lettuce，是为了继续使用现有 `spring.data.redis.*` 配置和测试。备选是 starter 自己按配置创建 Lettuce 客户端：这会重复 Spring 已有的连接管理。备选是继续使用 `StringRedisTemplate`：core 会重新绑上 Spring Data Redis。

集群模式要求连接工厂为 Lettuce。若缺少 Redis 依赖，或客户端类型不是 Lettuce，启动期失败。

### 3. 发送门面下沉到 core

`EasyWsMessenger` 移到 `org.dromara.easyws.send`，方法保持按会话发送、按主体发送、查询在线会话和关闭会话。starter 继续注册该 bean。服务端示例改为引用 core 包名。

选择下沉，是因为发送是框架能力，不依赖 Spring。包名变化对示例和现有注入类型可见，因此提案中标记为破坏性变更。

### 4. 握手判断下沉，拦截器只读 HTTP

core 新增传输判断，输入为模式、是否加密、远端地址、转发协议头和可信代理列表，输出为是否接受握手以及是否记为 WSS 到达。starter 拦截器读取 `HttpServletRequest`，把判断结果写成 HTTP 状态或连接属性，再交给引擎。

选择拆开读取和判断，是为了让 WSS 规则可在无 Spring 环境下测试，同时保留 starter 对 Servlet 请求的适配。

### 5. 领域根包放接口，子包放实现

core 包结构调整为：

- `auth`：`Authenticator`、`ConfiguredUser`；实现放入 `auth.basic`、`auth.token`
- `cluster`：`SessionDirectory`、`NodeDeliveryBus` 及契约类型；实现放入 `cluster.memory`、`cluster.local`、`cluster.redis`
- `session`：`ClientConnection`、`SessionRecord`；本地连接表放入 `session.local`
- `dispatch`：`BusinessMessageHandler` 及上下文
- `send`：`EasyWsMessenger`
- `transport`：握手判断
- `protocol`、`engine`、`config` 保持现有职责

`EasyWsMessenger` 和握手判断目前没有并列的第二套实现，因此放在领域包中，不再套一层 `impl`。

选择按领域分子包，而不是全局 `api`/`impl`，是为了保留现有领域边界，同时让根包只暴露扩展点。

## 风险 / 权衡

- [Lettuce 发布订阅与命令共用连接导致订阅失败] → 命令和订阅使用独立连接，停止投递时关闭这两条连接。
- [core 误关闭 Spring 共享客户端] → Redis 实现只关闭自建连接，客户端生命周期留给 Spring。
- [应用把 Redis 客户端设为 Jedis 后集群启动失败] → 启动期明确失败，并说明集群模式需要 Lettuce。
- [包名调整导致示例和测试编译失败] → 同步更新 starter、测试和示例中的引用。
- [握手判断下沉后与现有传输测试不一致] → 保留现有明文、WSS 和可信代理场景，并补 core 判断测试。

## 迁移计划

1. 先调整 core 包结构并下沉发送、握手判断和 Redis 实现。
2. 再改 starter 自动配置，删除已下沉类，改为注入 Lettuce 客户端。
3. 更新示例引用，运行 core 与 starter 测试，并用服务端示例做浏览器认证和回显。
4. 回滚时恢复 starter 中的原实现和原包名即可；配置键和协议无需回滚。

## 待决问题

无。Redis 客户端来源、发送能力归属、握手判断位置和包结构均已确认。
