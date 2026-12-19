## 修改需求

### 需求:Maven 坐标使用组织 groupId 和短 artifactId
仓库中所有模块的 Maven `groupId` 必须为 `io.github.broncho`。`artifactId` 必须继续使用短名：父工程为 `easyws-parent`，其余模块为 `easyws-core`、`easyws-spring-boot-starter`、`easyws-examples`、`easyws-server-example` 和 `easyws-client-example`。模块之间的内部依赖必须使用该 `groupId` 与对应短 `artifactId`。正式发布提交上的版本必须是 `0.1.0`。正式版发布并基于 `master` 创建 `develop` 之后，`master` 当前版本必须是 `0.1.1-SNAPSHOT`。

#### 场景:查看正式发布提交的模块坐标
- **当** 查看 tag `v0.1.0` 对应提交上的根 POM 和各模块 POM
- **那么** 每个模块的 `groupId` 都是 `io.github.broncho`，`artifactId` 仍是上述短名，版本是 `0.1.0`，并且内部依赖不再引用 `org.dromara.easyws`

#### 场景:查看发布后的主干版本
- **当** 正式版已发布、已创建 tag `v0.1.0`，并且已基于 `master` 创建 `develop`
- **那么** `master` 上各模块版本是 `0.1.1-SNAPSHOT`
