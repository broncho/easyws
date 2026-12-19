## 重命名需求

- FROM: `### 需求:Java 包统一为 org.dromara.easyws`
- TO: `### 需求:Java 包统一为 io.github.broncho`

## 修改需求

### 需求:Maven 坐标使用组织 groupId 和短 artifactId
仓库中所有模块的 Maven `groupId` 必须为 `io.github.broncho`。`artifactId` 必须继续使用短名：父工程为 `easyws-parent`，其余模块为 `easyws-core`、`easyws-spring-boot-starter`、`easyws-examples`、`easyws-server-example` 和 `easyws-client-example`。模块之间的内部依赖必须使用该 `groupId` 与对应短 `artifactId`。当前版本必须保持 `0.1.0-SNAPSHOT`。

#### 场景:查看模块坐标
- **当** 查看根 POM 和各模块 POM
- **那么** 每个模块的 `groupId` 都是 `io.github.broncho`，`artifactId` 仍是上述短名，版本是 `0.1.0-SNAPSHOT`，并且内部依赖不再引用 `org.dromara.easyws`

### 需求:Java 包统一为 io.github.broncho
仓库中的 Java 源码包必须位于 `io.github.broncho` 之下。子包结构必须按模块职责和领域划分：core 的领域根包放置接口和契约类型，具体实现放置在对应子包中。Spring Boot 自动配置清单必须登记新包下的自动配置类全限定名。源码、测试和示例中禁止继续使用 `org.dromara.easyws` 或 `com.easyws` 包名。

#### 场景:源码包已迁移
- **当** 查看主代码、测试代码和服务端示例的 Java 包
- **那么** 这些包都以 `io.github.broncho` 开头，并且不存在 `org.dromara.easyws` 包

#### 场景:自动配置入口使用新包名
- **当** 查看 starter 的自动配置清单
- **那么** 清单中的类名以 `io.github.broncho` 开头，应用引入 starter 后仍能加载自动配置

#### 场景:core 领域包区分接口和实现
- **当** 查看 `easyws-core` 的领域包
- **那么** 接口位于领域根包，具体实现位于对应子包
