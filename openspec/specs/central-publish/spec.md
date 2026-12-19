# central-publish 规范

## 目的
约束可发布模块、Central 元数据、sources/javadoc/签名构建，以及示例模块不发布。

## 需求

### 需求:库模块具备 Central 发布元数据
父工程 POM 必须声明项目 `url`、`licenses`、`developers` 和 `scm`。`url` 和 `scm` 必须指向 `https://github.com/broncho/easyws`。许可证必须是仓库现有的 Apache-2.0。开发者必须使用已确认的公开身份 `broncho`。仓库中的 POM 和文档禁止写入 Maven 令牌、GPG 私钥或口令。

#### 场景:查看父工程发布元数据
- **当** 查看根 POM
- **那么** 其中包含指向 `https://github.com/broncho/easyws` 的 `url` 和 `scm`，包含 Apache-2.0 许可证和开发者 `broncho`，并且不包含发布令牌或私钥

### 需求:发布构建生成 sources、javadoc 和签名配置
工程必须为对外发布的库模块生成 sources jar 和 javadoc jar。工程必须配置 GPG 签名，以及使用 server id `central` 的 Central 发布插件。正式版发布必须打开自动发布，并等待发布完成。本地测试和本地安装禁止因为本机尚未配置 GPG 密钥而失败。

#### 场景:打包库模块得到附属构件
- **当** 在仓库根目录打包 `easyws-core` 和 `easyws-spring-boot-starter`
- **那么** 这两个模块都生成主 jar、sources jar 和 javadoc jar

#### 场景:本地安装不依赖签名密钥
- **当** 本机尚未配置 GPG 密钥，执行本地测试或 `mvn -DskipTests install`
- **那么** 构建成功

#### 场景:正式版自动发布
- **当** 查看父 POM 中的 Central 发布插件配置
- **那么** 正式版发布启用自动发布，并且发布命令会等待发布完成

### 需求:只发布库模块
对外发布的模块必须是 `easyws-parent`、`easyws-core` 和 `easyws-spring-boot-starter`。`easyws-examples`、`easyws-server-example` 和 `easyws-client-example` 禁止发布到 Central。

#### 场景:示例模块跳过发布
- **当** 查看示例聚合模块和示例子模块的 POM
- **那么** 这些模块配置为跳过 deploy

### 需求:正式版发布后创建并推送 tag
正式版在 Maven Central 可解析之后，必须在该次发布对应的提交上创建 tag。正式版 `X.Y.Z` 的 tag 必须是 `vX.Y.Z`。该 tag 必须推送到 Gitee。仓库禁止把发布令牌、私钥或口令写入 tag 说明或相关文档。

#### 场景:Central 可解析后存在 tag
- **当** `io.github.broncho:easyws-spring-boot-starter:0.1.0` 已能从 Maven Central 解析
- **那么** 仓库存在指向该次发布提交的 tag `v0.1.0`

#### 场景:tag 推送到 Gitee
- **当** 已创建 tag `v0.1.0`
- **那么** Gitee 远程包含该 tag

#### 场景:后续正式版按版本号打 tag
- **当** 后续正式版 `X.Y.Z` 已能从 Maven Central 解析
- **那么** 仓库存在指向该次发布提交的 tag `vX.Y.Z`，并且该 tag 已推送到 Gitee
