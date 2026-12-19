# easyws-examples

本地示例：`easyws-server-example` 启动 WebSocket 服务，`easyws-client-example` 提供浏览器页面。`easyws-deploy` 用 Docker Compose 以集群模式部署这两个示例。

## 本机单机启动

在仓库根目录构建并启动服务端：

```bash
mvn -pl easyws-examples/easyws-server-example -am -DskipTests install
mvn -f easyws-examples/easyws-server-example/pom.xml spring-boot:run
```

服务监听 `ws://localhost:8080/easyws`。演示账号为 `demo` / `demo`，认证成功后的 subject 为 `10001`。令牌认证使用页面预填的演示 JWT，对应 `easyws.auth.token.hmac-secret=easyws-demo-hmac-secret`。用浏览器打开 `easyws-examples/easyws-client-example/index.html`，或在该目录启动任意静态服务器后访问页面。本机静态页默认仍连接 `8080`。

示例页按认证方式只显示对应凭证字段。认证成功后会自动发送心跳，并在状态区显示最近一次心跳确认。可以用“模拟断线”观察重连是否恢复原会话，用“关闭会话”结束连接且不再重连。

默认配置是单机模式，不需要 Redis。

## 集群部署

部署目录提供 PowerShell 和 shell 脚本，步骤一致：

```powershell
./easyws-examples/easyws-deploy/scripts/package.ps1
./easyws-examples/easyws-deploy/scripts/build-images.ps1
./easyws-examples/easyws-deploy/scripts/up.ps1
```

```bash
./easyws-examples/easyws-deploy/scripts/package.sh
./easyws-examples/easyws-deploy/scripts/build-images.sh
./easyws-examples/easyws-deploy/scripts/up.sh
```

启动后：

- nginx 入口：`http://localhost/`，页面默认连接 `ws://localhost/easyws`
- 文档站点：`http://localhost/docs/`
- 节点 A：`ws://localhost:8081/easyws`
- 节点 B：`ws://localhost:8082/easyws`

打包脚本会构建 `site`。打包环境需要 Node.js 18 或更高版本。

停止部署：

```powershell
./easyws-examples/easyws-deploy/scripts/down.ps1
```

```bash
./easyws-examples/easyws-deploy/scripts/down.sh
```

示例账号只用于本地演示。
