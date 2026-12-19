## 上下文

仓库是 Maven 多模块工程。当前 `groupId` 和 Java 包根都是 `org.dromara.easyws`，版本是 `0.1.0-SNAPSHOT`。父 POM 只有 `name` 和 `description`，没有 Central 要求的 `url`、`licenses`、`developers`、`scm`，也没有 sources、javadoc、GPG 和 Central 发布插件。README 和站点仍写旧坐标，并提示公共仓库尚未发布时先本地 `install`。

已确认的约束：

- `groupId` 和 Java 包根改为 `io.github.broncho`，子包保持不变。
- 首发版本保持 `0.1.0-SNAPSHOT`。
- 公开源码链接使用 `https://github.com/broncho/easyws`。Gitee 继续作为同步源，不写进对外文档主链接。
- 发布凭证只存在本机 `settings.xml` 的 server id `central`。
- 本机 GPG 安装、密钥生成、公钥上传和实际 `deploy` 不在本变更内。

## 目标 / 非目标

**目标：**

- 把 Maven 坐标和 Java 包统一到 `io.github.broncho`。
- 让 parent、core、starter 具备发布到 Central 快照仓库的工程配置。
- 更新 README 和站点，使接入方能按新坐标和快照仓库引入依赖。
- 保持 `artifactId`、模块目录、配置前缀、端点和协议不变。

**非目标：**

- 修改本机 `settings.xml`、安装 GPG、生成或上传签名密钥。
- 在本变更中执行 `mvn deploy` 或发布正式版 `0.1.0`。
- 发布示例模块。
- 为旧 `org.dromara.easyws` 坐标提供 relocation。
- 改变认证、会话、重连、消息分发或挂载路径。

## 决策

### 1. 包根与 groupId 使用同一前缀

`org.dromara.easyws` 整体替换为 `io.github.broncho`。例如 `org.dromara.easyws.spring` 变为 `io.github.broncho.spring`，`org.dromara.easyws.example` 变为 `io.github.broncho.example`。`module-info.java` 的模块名改为 `io.github.broncho`。

选择与 `groupId` 对齐，是因为目标包名已经确定为 `io.github.broncho`。备选是保留 `.easyws` 段，变成 `io.github.broncho.easyws`：这与已确认的目标包名不一致。

### 2. 只发布库模块

对外发布 `easyws-parent`、`easyws-core`、`easyws-spring-boot-starter`。`easyws-examples` 及其子模块设置跳过 deploy。

示例只用于本地验证，没有独立接入价值。全部模块一起发布会把演示工程带进 Central。

### 3. 使用 Central Publisher Portal 插件发布快照

父 POM 增加 `central-publishing-maven-plugin`，`publishingServerId` 为 `central`，版本不低于 `0.7.0`。当前可用版本按 `0.12.0` 配置。快照由该插件发到 `https://central.sonatype.com/repository/maven-snapshots/`。

选择官方 Portal 插件，是因为命名空间已经按 Portal 开通。备选是只配 `distributionManagement` 加 deploy 插件：对快照可用，但和当前 Portal 发布方式不一致。

### 4. 默认构建不强制本机已有 GPG

sources 和 javadoc 在常规打包中生成。GPG 签名绑定到发布相关执行，本地 `mvn test` 和 `mvn -DskipTests install` 在尚未配置密钥时仍可通过。真正 `deploy` 时再要求签名。

本变更只准备工程。本机密钥可能稍后才就绪，不能让日常构建依赖它。

### 5. 开发者信息使用已确认的公开身份

POM 的 `developers` 使用 GitHub 用户名 `broncho`，主页为 `https://github.com/broncho`。许可证使用仓库已有的 Apache-2.0。`url` 和 `scm` 指向 `https://github.com/broncho/easyws`。

仓库和对话里没有单独确认的法定姓名，因此不填写未确认的个人姓名。

### 6. 文档同时给出正式仓库和快照仓库

README、站点首页和快速开始把 `groupId` 改为 `io.github.broncho`，版本仍写 `0.1.0-SNAPSHOT`。文档说明：正式构件从 Maven Central 解析；当前快照需要额外加入 `https://central.sonatype.com/repository/maven-snapshots/`。公开源码链接改为 GitHub。

只改坐标而不写快照仓库，接入方按默认 Central 仍然解析不到 `0.1.0-SNAPSHOT`。

## 风险 / 权衡

- [旧依赖和 import 失效] → 提案标记 BREAKING；示例、测试、自动配置清单和文档一并更新。
- [漏改目录导致包名与路径不一致] → 按 `org/dromara/easyws` 整树迁移到 `io/github/broncho`。
- [javadoc 在模块系统下失败] → 实现时用当前 JDK 17 实际生成 javadoc，失败则补模块导出或插件配置。
- [本地构建被 GPG 卡住] → 默认构建跳过签名，只在发布执行时签名。
- [文档仍写本地 install 作为唯一接入方式] → 快速开始改为优先写公开快照坐标，并保留本地 install 作为开发方式。

## 迁移计划

1. 更新全部 POM 的 `groupId`、内部依赖、发布元数据和插件。
2. 迁移 Java 源码、测试和示例包，更新 `module-info.java`、import 和自动配置清单。
3. 更新 README 和站点中的坐标、源码链接和快照仓库说明。
4. 清理构建并运行现有测试；确认 parent、core、starter 能打出主 jar、sources 和 javadoc。
5. 回滚时恢复旧坐标、旧包名、旧 POM 和旧文档。

## 待决问题

没有阻塞实现的未决项。实际发布仍取决于本机 GPG 和 `central` 凭证，这两项不在本变更内完成。
