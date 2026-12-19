## 修改需求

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

## 新增需求

### 需求:正式版发布后创建并推送 tag
正式版 `0.1.0` 在 Maven Central 可解析之后，必须在该次发布对应的提交上创建 tag `v0.1.0`。该 tag 必须推送到 Gitee。仓库禁止把发布令牌、私钥或口令写入 tag 说明或相关文档。

#### 场景:Central 可解析后存在 tag
- **当** `io.github.broncho:easyws-spring-boot-starter:0.1.0` 已能从 Maven Central 解析
- **那么** 仓库存在指向该次发布提交的 tag `v0.1.0`

#### 场景:tag 推送到 Gitee
- **当** 已创建 tag `v0.1.0`
- **那么** Gitee 远程包含该 tag
