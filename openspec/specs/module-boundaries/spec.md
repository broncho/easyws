# module-boundaries 规范

## 目的
规定 starter 与 core 的职责边界、core 的接口/实现包结构、Redis 实现使用 Lettuce，以及 starter 复用 Spring Data Redis 提供的 Lettuce 客户端。

## 需求

### 需求:starter 只负责装配和对外访问
`easyws-spring-boot-starter` 必须只负责自动装配 easyws，并对外提供 WebSocket 访问。starter 必须读取 `easyws` 配置、注册访问端点、把容器连接适配为框架连接，并把运行所需依赖交给 core。会话目录、节点投递、默认认证、发送和握手判断的具体实现必须位于 `easyws-core`。

#### 场景:引入 starter 后可以访问端点
- **当** 应用引入 starter 并启动
- **那么** 服务在配置的端点接受 WebSocket 连接，并且运行时实现来自 core

#### 场景:starter 不再包含已下沉实现
- **当** 查看 starter 主代码
- **那么** starter 中不存在 Redis 会话目录实现、Redis 节点投递实现、发送门面实现和握手判断实现

### 需求:core 按领域区分接口和实现
`easyws-core` 必须按领域划分包。领域根包必须放置该领域的接口和契约类型。具体实现必须放在对应领域的子包中。接入方自定义时必须能够只依赖根包接口，禁止要求继承默认实现。

#### 场景:查看集群领域包
- **当** 查看 core 的集群领域包
- **那么** 会话目录接口和节点投递接口位于该领域根包，内存、本地和 Redis 实现位于子包

#### 场景:自定义实现只依赖接口
- **当** 接入方为某个已有接口提供自定义实现
- **那么** 该实现只需实现根包接口，框架使用该自定义实现替换对应默认实现

### 需求:发送能力由 core 提供
框架必须在 `easyws-core` 提供按会话和按主体发送消息、查询在线会话以及关闭会话的发送能力。starter 必须把该发送能力注册为可注入 bean。业务代码必须能够通过该发送能力完成发送，禁止要求业务代码依赖 starter 内部实现类。

#### 场景:业务处理中按会话回发
- **当** 已认证客户端发送业务消息，业务处理使用框架发送能力向来源会话回发
- **那么** 该客户端收到回发消息

#### 场景:starter 只注册发送能力
- **当** 应用引入 starter 并启动
- **那么** 容器中可以注入 core 提供的发送能力

### 需求:握手判断由 core 完成
框架必须在 `easyws-core` 根据传输模式、连接是否加密、远端地址、转发协议头和可信代理列表判断是否接受握手，以及该连接是否记为经过 WSS 到达。starter 必须只从 HTTP 请求读取这些输入并执行判断结果。

#### 场景:明文模式忽略不可信转发头
- **当** 传输模式为明文 WS，直连客户端不在可信代理列表中，并自行设置转发头声称外部协议为 HTTPS
- **那么** 框架接受该 WebSocket 升级，并且不把该连接记录为经过 WSS 到达

#### 场景:可信代理标明外部协议为 HTTPS
- **当** 传输模式为明文 WS，连接来自已配置的可信代理，且转发协议头标明外部协议为 HTTPS
- **那么** 框架接受该 WebSocket 升级，并把该连接记录为经过 WSS 到达

### 需求:Redis 实现位于 core 并使用 Lettuce
启用集群模式时，框架必须使用 `easyws-core` 中的 Redis 会话目录和 Redis 节点投递实现。这些实现必须通过 Lettuce 访问 Redis。单机模式禁止要求 Redis。

#### 场景:集群模式登记并跨节点投递
- **当** 服务以集群模式启动且 Redis 可用，客户端在节点 A 认证成功，节点 B 向该会话发送消息
- **那么** 共享目录记录持有节点为 A，客户端收到该消息

#### 场景:单机模式不要求 Redis
- **当** 服务以单机模式启动且运行环境没有 Redis
- **那么** 客户端仍可认证成功并收发业务消息

### 需求:starter 复用 Spring Data Redis 的 Lettuce 客户端
starter 在集群模式下必须复用 Spring Data Redis 提供的 Lettuce 客户端，并把该客户端交给 core 的 Redis 实现。Redis 连接必须继续通过 `spring.data.redis` 配置。core 禁止自行创建 Redis 客户端，也禁止关闭 Spring 管理的共享客户端。集群模式在缺少 Redis 依赖，或连接工厂不是 Lettuce 时，必须在启动期失败。

#### 场景:使用现有 Redis 配置启动集群
- **当** 应用配置 `easyws.cluster.mode=redis`，并提供可用的 `spring.data.redis` 连接信息
- **那么** 服务启动成功，集群目录和投递使用该 Redis

#### 场景:集群模式缺少 Redis 依赖
- **当** 应用配置 `easyws.cluster.mode=redis`，但没有可用的 Redis 依赖
- **那么** 服务启动失败

#### 场景:集群模式使用非 Lettuce 客户端
- **当** 应用配置 `easyws.cluster.mode=redis`，且 Redis 客户端不是 Lettuce
- **那么** 服务启动失败
