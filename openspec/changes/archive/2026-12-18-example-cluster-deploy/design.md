## 上下文

`easyws-server-example` 目前默认 `easyws.cluster.mode=local`，监听 `8080`，浏览器页默认连接 `ws://localhost:8080/easyws`。starter 的 Redis 依赖是 optional，服务端示例尚未引入。集群模式需要 Redis 和唯一 `node-id`。

已确认的约束：

- 服务端示例默认可单机启动，部署时切换集群。
- Redis 使用 `redis:7`。
- `easyws-deploy` 只做部署目录，不进 Maven 模块。
- nginx 使用 `nginx:alpine`，作为唯一默认入口，同时把两个节点暴露到宿主机。
- PowerShell 和 shell 脚本都要提供。
- 参考 `D:\docker\biubiu-devcontainer` 的 Compose、`.env` 和配置分目录约定；该参考环境没有 nginx，也不包含应用镜像构建。

## 目标 / 非目标

**目标：**

- 提供可重复的示例集群部署。
- 保持本机单机启动和现有手工验证路径。
- 用脚本完成打包、构建镜像和启停。

**非目标：**

- 把服务端示例默认改成必须依赖 Redis。
- 把 `easyws-deploy` 做成 Maven 模块。
- 为演示环境启用 WSS 或 Redis 密码。
- 在示例页增加跨节点主动推送界面。
- 使用 `redis-stack` 或 Compose profiles。

## 决策

### 1. 部署目录独立于 Maven 反应器

`easyws-deploy` 放在 `easyws-examples/easyws-deploy`，只包含 Compose、配置、Dockerfile 和脚本。`easyws-examples/pom.xml` 不把它列为 module。

选择目录而不是 Maven 模块，是因为这里没有 Java 编译产物。备选是新增 `packaging=pom` 模块：会改动现有 artifactId 列表，收益很小。

### 2. 同一份服务端 JAR，默认单机，部署时覆盖为集群

服务端示例增加 `spring-boot-starter-data-redis`。`application.yml` 继续默认 `local`。Compose 为两个节点分别注入：

- `EASYWS_CLUSTER_MODE=redis`
- `EASYWS_CLUSTER_NODE_ID=node-a` / `node-b`
- `SPRING_DATA_REDIS_HOST=redis`

选择运行时覆盖，是为了保住本机 `spring-boot:run`。备选是把默认改成 `redis`：本地启动将强制依赖 Redis。

### 3. nginx 做默认入口，节点端口同时暴露

拓扑：

- nginx 宿主机 `80`：`/` 提供客户端静态页，`/easyws` 反代到两个节点
- `node-a` 宿主机 `8081`
- `node-b` 宿主机 `8082`
- Redis 仅在 Compose 网络内访问

nginx 反代必须传递 `Upgrade` 和 `Connection`，并延长读超时。负载使用轮询。WebSocket 升级后连接留在当前节点；重连可能落到另一节点。

选择同时暴露节点端口，是为了能直接连某一个节点做对照。备选是只暴露 nginx：排障时看不到单节点行为。

### 4. 页面默认地址跟随当前访问入口

浏览器页根据当前页面地址生成默认 WebSocket URL。通过 nginx 打开时，默认连该入口的 `/easyws`。本机直接打开静态页时，仍允许手工改回 `ws://localhost:8080/easyws`。

选择跟随入口，是因为写死 `8080` 会让部署后的默认连接失败。

### 5. 脚本分三步，两套平台对齐

提供：

- 打包：Maven 构建服务端 JAR
- 构建镜像：server 镜像和 nginx 镜像
- 启动 / 停止 Compose

PowerShell 与 shell 使用相同步骤。镜像构建基于已打包的 JAR，页面静态文件打进 nginx 镜像。

### 6. Redis 使用 redis:7，演示环境不设密码

集群只需要 Hash、Set 和发布订阅。`redis:7` 足够。演示环境默认无密码，降低本机启动成本。需要时可通过 `.env` 再加密码。

## 风险 / 权衡

- [nginx 未正确升级 WebSocket] → 配置 `Upgrade`/`Connection` 和足够长的读超时，并用页面连接验证。
- [两个节点 node-id 冲突] → Compose 为每个服务写死不同的 `EASYWS_CLUSTER_NODE_ID`。
- [服务端镜像启动时 Redis 未就绪] → Redis 增加健康检查，服务端等待 Redis 可用后再启动。
- [页面默认地址仍指向 8080] → 按当前访问入口生成默认地址，并分别验证本机页和 nginx 页。
- [Windows 与 shell 脚本行为不一致] → 两套脚本使用相同步骤和同一 Compose 文件。

## 迁移计划

1. 先改服务端示例依赖和客户端默认地址，确认本机单机启动仍可用。
2. 再增加 `easyws-deploy`、镜像和脚本。
3. 用脚本完成打包、构建和启动，通过 nginx 与两个节点端口验证认证、回显和重连。
4. 回滚时删除部署目录，并恢复服务端依赖和页面默认地址即可。

## 待决问题

无。默认模式、Redis 镜像、部署目录形态、nginx 入口和脚本平台均已确认。
