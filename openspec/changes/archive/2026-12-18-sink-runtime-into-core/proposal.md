## 为什么

`easyws-spring-boot-starter` 目前同时承担自动装配、对外接入和一部分运行时实现，例如 Redis 会话目录、Redis 节点投递、发送门面和握手判断。这些实现绑在 Spring 接入层后，core 无法单独表达框架能力，starter 的职责也不清晰。需要把 starter 收成自动装配并对外提供访问，把其余运行时实现下沉到 `easyws-core`，并用包结构区分接口和实现。

## 变更内容

- starter 只负责读取配置、注册 WebSocket 端点、适配容器连接，以及把 Spring 环境中的依赖装配给 core。
- Redis 会话目录和 Redis 节点投递下沉到 `easyws-core`，使用 Lettuce 访问 Redis。
- starter 继续复用 Spring Data Redis 提供的 Lettuce 客户端；`spring.data.redis.*` 保持可用。集群模式要求连接工厂为 Lettuce。
- `EasyWsMessenger` 下沉为 core 的发送能力，starter 只把它注册成 bean。**BREAKING**：该类的包名从 `org.dromara.easyws.spring` 改为 core 包。
- WS/WSS 握手判断下沉到 core；starter 只读取 HTTP 中的 TLS 状态、远端地址和转发协议头。
- `easyws-core` 按领域划分包：根包放接口和契约类型，子包放具体实现。
- 配置键 `easyws.*`、端点 `/easyws` 和线上 JSON 协议保持不变。

## 功能 (Capabilities)

### 新增功能

- `module-boundaries`: 规定 starter 与 core 的职责边界、core 的接口/实现包结构、Redis 实现使用 Lettuce，以及 starter 复用 Spring Data Redis 提供的 Lettuce 客户端。

### 修改功能

- `project-coordinates`: 允许按本次职责调整变更子包结构，不再要求原子包结构保持不变。

## 影响

- `easyws-core`：新增 Redis 实现、发送门面、握手判断，并调整包结构；Lettuce 作为可选依赖。
- `easyws-spring-boot-starter`：删除已下沉的实现类，自动配置改为装配 core 实现，并从 Spring Data Redis 取出 Lettuce 客户端。
- `easyws-server-example`：更新 `EasyWsMessenger` 的引用包名。
- 主规范：`project-coordinates`，以及新增的 `module-boundaries`。发送、传输和集群的既有行为保持不变，其归属由 `module-boundaries` 规定。
- 接入方继续使用现有配置和端点；自定义认证、业务处理和集群行为保持现有语义。
