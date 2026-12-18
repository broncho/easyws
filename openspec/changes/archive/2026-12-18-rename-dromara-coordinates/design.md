## 上下文

仓库是 Maven 多模块工程。当前 `groupId` 为 `com.easyws`，Java 源码位于 `com.easyws.*`。`artifactId` 已经是 `easyws-core` 这类短名。配置前缀是 `easyws`，端点是 `/easyws`。Spring Boot 自动配置清单写的是全限定类名。

已确认的约束：

- `groupId` 和 Java 包改为 `org.dromara.easyws`。
- `artifactId` 继续使用现有短名。
- 模块目录、配置前缀、端点和线上协议保持不变。
- 这是破坏性变更。项目仍是 `0.1.0-SNAPSHOT`，不做旧坐标 relocation。

## 目标 / 非目标

**目标：**

- 统一 Maven `groupId` 与 Java 包到 `org.dromara.easyws`。
- 保持 `artifactId`、模块目录、配置前缀、端点和协议不变。
- 更新自动配置清单、示例和测试，使工程在新包名下可编译、可启动。

**非目标：**

- 修改 `artifactId`、模块目录名或产品名。
- 修改配置前缀、端点或线上 JSON 协议。
- 为旧 `com.easyws` 坐标提供兼容包或 relocation POM。
- 改变认证、会话、重连或消息分发行为。

## 决策

### 1. 只替换命名空间前缀

`com.easyws` 整体替换为 `org.dromara.easyws`，子包保持原样。例如 `com.easyws.spring.auth` 变为 `org.dromara.easyws.spring.auth`，`com.easyws.example` 变为 `org.dromara.easyws.example`。

选择整前缀平移，是为了让包结构与现有模块边界一致。备选是趁机重划包结构：这次只解决组织坐标，不引入额外重构。

### 2. artifactId 保持短名

依赖坐标变为 `org.dromara.easyws:easyws-spring-boot-starter`。`artifactId` 不改成 `org.dromara.easyws`，也不加 `dromara-` 前缀。

选择保留短名，是因为 `groupId` 已经表达组织归属，现有模块名也已经稳定。

### 3. 自动配置与扫描范围一起迁移

`AutoConfiguration.imports` 中的三个类名改为新包路径。示例应用和测试应用随包迁移，`@SpringBootApplication` 的默认扫描范围跟着新包走。

### 4. 规范只新增坐标约束

新增 `project-coordinates` 规范。现有行为规范不写 groupId 或包名，因此不修改那些规范。

## 风险 / 权衡

- [旧依赖和 import 失效] → 在提案中标记 BREAKING；示例、测试和文档中的坐标与包名一并更新。
- [漏改自动配置清单] → 把清单更新列为单独任务，并用启动服务端示例验证自动配置仍生效。
- [漏改目录导致包名与路径不一致] → 按 `src/main/java/com/easyws` 与 `src/test/java/com/easyws` 整树迁移到 `org/dromara/easyws`。
- [`target/` 残留旧类] → 实现后执行清理构建。

## 迁移计划

1. 更新全部 POM 的 `groupId` 和内部依赖坐标。
2. 迁移 Java 源码、测试和示例包，并更新 import。
3. 更新自动配置清单。
4. 清理构建并运行现有测试；启动服务端示例，用浏览器页完成认证和回显。
5. 回滚时恢复 `com.easyws` 坐标、包名和自动配置清单。

## 待决问题

没有阻塞实现的未决项。
