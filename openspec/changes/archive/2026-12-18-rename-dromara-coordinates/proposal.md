## 为什么

当前 Maven `groupId` 和 Java 包都使用 `com.easyws`，与目标组织坐标 `org.dromara.easyws` 不一致。需要把发布坐标和源码包名统一到该组织命名下，便于后续接入和发布。

## 变更内容

- **BREAKING**：所有模块的 Maven `groupId` 从 `com.easyws` 改为 `org.dromara.easyws`。
- **BREAKING**：Java 包从 `com.easyws` 平移到 `org.dromara.easyws`，子包名保持不变。
- `artifactId` 继续使用 `easyws-parent`、`easyws-core`、`easyws-spring-boot-starter`、`easyws-examples`、`easyws-server-example`、`easyws-client-example`。
- 模块目录、配置前缀 `easyws`、端点 `/easyws` 和线上 JSON 协议保持不变。
- Spring Boot 自动配置入口改为新包下的全限定类名。

## 功能 (Capabilities)

### 新增功能

- `project-coordinates`: 约束仓库的 Maven `groupId`、`artifactId` 和 Java 包命名。

### 修改功能

## 影响

- 根 POM 与各模块 POM 的 `groupId` 和内部依赖坐标。
- `easyws-core`、`easyws-spring-boot-starter`、服务端示例和测试中的 Java 包、import 与自动配置清单。
- 接入方依赖坐标和 import 路径；旧的 `com.easyws` 坐标与包名不再可用。
- 主规范新增 `project-coordinates`。现有行为规范不改。
