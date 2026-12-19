## 1. Maven 坐标与发布配置

- [x] 1.1 将根 POM 和各模块 POM 的 `groupId` 改为 `io.github.broncho`，保持短 `artifactId` 和版本 `0.1.0-SNAPSHOT`
- [x] 1.2 将模块间内部依赖的 `groupId` 改为 `io.github.broncho`
- [x] 1.3 在父 POM 补齐 `url`、`licenses`、`developers` 和 `scm`，公开地址使用 `https://github.com/broncho/easyws`
- [x] 1.4 配置 sources、javadoc、GPG 签名和 `central-publishing-maven-plugin`，`publishingServerId` 使用 `central`，并保证本地测试和安装不依赖本机密钥
- [x] 1.5 让示例聚合模块和示例子模块跳过 deploy

## 2. Java 包与自动配置

- [x] 2.1 将主代码、测试代码和服务端示例从 `org.dromara.easyws` 迁移到 `io.github.broncho`，并更新全部 import 与 package 声明
- [x] 2.2 将 `module-info.java` 的模块名和导出包改为 `io.github.broncho`
- [x] 2.3 将 starter 自动配置清单中的类名改为新包下的全限定名
- [x] 2.4 确认源码、测试、示例、POM 和文档中不再残留 `org.dromara.easyws`

## 3. 文档

- [x] 3.1 更新根目录 `README.md` 的依赖坐标、GitHub 源码链接和 Central 快照仓库说明
- [x] 3.2 更新站点首页和快速开始中的依赖坐标与快照仓库说明
- [x] 3.3 把 README 和站点中的扩展点包名改为 `io.github.broncho`

## 4. 验证

- [x] 4.1 清理构建并运行现有测试，确认新坐标和新包名可用
- [x] 4.2 打包 `easyws-core` 和 `easyws-spring-boot-starter`，确认生成主 jar、sources jar 和 javadoc jar
- [x] 4.3 在未配置 GPG 密钥的前提下执行 `mvn -DskipTests install`，确认本地安装成功
- [x] 4.4 启动服务端示例，用浏览器页以 `demo`/`demo` 完成认证和回显
- [x] 4.5 打开 README、站点首页和快速开始，确认坐标、GitHub 链接和快照仓库说明已更新
- [x] 4.6 运行 `openspec-cn validate publish-central-snapshot --type change`，确认变更产出物有效
