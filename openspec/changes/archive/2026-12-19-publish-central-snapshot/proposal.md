## 为什么

当前工程仍使用 `org.dromara.easyws` 坐标和包名，POM 也缺少 Maven Central 发布所需的元数据与构建插件，外部项目无法按公开坐标引入快照。命名空间 `io.github.broncho` 已可用于发布，需要把仓库改成可发布到 Central 快照仓库的工程。

## 变更内容

- **BREAKING**：所有模块的 Maven `groupId` 从 `org.dromara.easyws` 改为 `io.github.broncho`。
- **BREAKING**：Java 包从 `org.dromara.easyws` 平移到 `io.github.broncho`，子包名保持不变。例如 `org.dromara.easyws.auth` 变为 `io.github.broncho.auth`。
- 版本保持 `0.1.0-SNAPSHOT`。`artifactId`、模块目录、配置前缀 `easyws`、端点 `/easyws` 和线上 JSON 协议保持不变。
- 父 POM 补齐 Central 要求的 `url`、`licenses`、`developers` 和 `scm`。项目主页和源码链接使用 `https://github.com/broncho/easyws`。
- 增加 sources、javadoc、GPG 签名和 Central 发布插件。对外发布 `easyws-parent`、`easyws-core` 和 `easyws-spring-boot-starter`；示例模块不发布。
- 发布插件通过本机 Maven `settings.xml` 中的 server id `central` 读取凭证。仓库中禁止写入令牌、私钥或口令。
- README 和文档站点更新依赖坐标，并说明快照仓库 `https://central.sonatype.com/repository/maven-snapshots/`。Gitee 继续作为同步源，文档中的公开源码链接使用 GitHub。

## 功能 (Capabilities)

### 新增功能

- `central-publish`: 约束可发布模块、Central 元数据、sources/javadoc/签名构建，以及示例模块不发布。

### 修改功能

- `project-coordinates`: Maven `groupId` 和 Java 包根改为 `io.github.broncho`，短 `artifactId` 与产品标识保持不变。
- `project-docs`: README 和站点改用新坐标，写明 GitHub 源码地址和 Central 快照仓库。

## 影响

- 根 POM 与各模块 POM 的 `groupId`、内部依赖、发布元数据和插件。
- `easyws-core`、`easyws-spring-boot-starter`、服务端示例和测试中的 Java 包、`module-info.java`、import 与自动配置清单。
- 根目录 `README.md`、站点首页和快速开始中的坐标与接入说明。
- 接入方依赖坐标和 import 路径；旧的 `org.dromara.easyws` 坐标与包名不再可用。
- 本机 `settings.xml`、GPG 安装、密钥生成、公钥上传和实际 `deploy` 不属于本变更的工程范围。
