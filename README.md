<p align="center">
  <img alt="easyws" src="docs/img/logo.png" width="280"/>
</p>
<h1 align="center">easyws</h1>
<p align="center">
  <img alt="java" src="https://img.shields.io/badge/Java-17-blue"/>
  <img alt="spring boot" src="https://img.shields.io/badge/Spring%20Boot-4.2.1-green"/>
  <img alt="websocket" src="https://img.shields.io/badge/WebSocket-JSON-blue"/>
</p>

`easyws` 是面向浏览器的 WebSocket 通信框架。业务代码只处理应用消息；连接、认证、心跳、重连和会话投递由框架负责。引入 Spring Boot Starter 后即可在应用中接受浏览器连接。

源码：https://github.com/broncho/easyws

---

## 目录

- [核心功能](#核心功能)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [完整配置参考](#完整配置参考)
- [模块与依赖](#模块与依赖)
- [认证 Authentication](#认证-authentication)
- [协议与传输](#协议与传输)
- [心跳与重连](#心跳与重连)
- [消息发送](#消息发送)
- [集群部署](#集群部署)
- [扩展点](#扩展点)
- [示例](#示例)
- [文档站点](#文档站点)

---

## 核心功能

### 连接与会话
- **浏览器 WebSocket**：默认端点 `/easyws`，消息使用 JSON 文本信封
- **多客户端会话**：每个认证成功的连接获得独立 `sessionId`
- **心跳保活**：客户端发送 `heartbeat`，服务端回复 `heartbeat_ack`
- **断线重连**：意外断开后，在保留时间内可用原 `sessionId` 和 `reconnectToken` 恢复会话

### 认证
- **basic**：用户名和密码
- **token**：HS256 JWT，主体取自 `sub`
- 认证成功前不接受应用消息

### 投递与部署
- **按会话发送**、**按主体发送**、查询在线会话、关闭会话
- **单机模式**：进程内会话目录，不需要 Redis
- **集群模式**：Redis 共享会话目录，消息投递到持有连接的节点
- **WS / WSS**：按配置选择一种传输模式；反向代理场景只信任已配置的代理

---

## 环境要求

- **JDK**：17
- **Spring Boot**：4.2.1
- **Maven**：3.9+
- 集群模式还需要 Redis，以及 Spring Data Redis 提供的 Lettuce 客户端

当前版本是 `0.1.0-SNAPSHOT`。正式构件从 Maven Central 解析。当前快照发布在 `https://central.sonatype.com/repository/maven-snapshots/`，业务项目需要额外加入该仓库。

---

## 快速开始

### 1. 加入快照仓库

当前版本是快照。在业务项目的 `pom.xml` 中加入 Central 快照仓库：

```xml
<repositories>
    <repository>
        <id>central-portal-snapshots</id>
        <name>Central Portal Snapshots</name>
        <url>https://central.sonatype.com/repository/maven-snapshots/</url>
        <releases>
            <enabled>false</enabled>
        </releases>
        <snapshots>
            <enabled>true</enabled>
        </snapshots>
    </repository>
</repositories>
```

开发本仓库时，也可以先在根目录执行 `mvn -DskipTests install`，再引用本地安装的同一版本。

### 2. 引入依赖

```xml
<dependency>
    <groupId>io.github.broncho</groupId>
    <artifactId>easyws-spring-boot-starter</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

Starter 会自动装配，不需要额外的启用注解。

### 3. 配置文件

所有框架配置都在 `easyws` 前缀下。下面是一份可启动的最小配置：

```yaml
easyws:
  endpoint: /easyws
  auth:
    users:
      - username: demo
        password: demo
        subject: "10001"
    token:
      hmac-secret: change-me
```

未配置 `hmac-secret` 时，默认 token 认证会拒绝全部令牌请求。

### 4. 处理应用消息

实现 `ApplicationMessageHandler` 并注册为 Spring Bean：

```java
@Component
public class EchoMessageHandler implements ApplicationMessageHandler {

    private final EasyWsMessenger messenger;

    public EchoMessageHandler(EasyWsMessenger messenger) {
        this.messenger = messenger;
    }

    @Override
    public boolean supports(String type) {
        return "echo".equals(type);
    }

    @Override
    public void handle(ApplicationMessageContext context) {
        messenger.sendToSession(context.sessionId(), "echo", context.payload());
    }
}
```

启动应用后，浏览器连接 `ws://localhost:8080/easyws`。连接建立后先发送认证消息，成功后再发送应用消息。

---

## 完整配置参考

所有字段及其默认值（前缀统一为 `easyws`）：

```yaml
easyws:
  endpoint: /easyws              # WebSocket 端点
  max-connections: 10000         # 最大连接数

  transport:
    mode: ws                     # ws 或 wss，同一时间只启用一种
    trusted-proxies: []          # 可信代理地址，默认空列表

  auth:
    timeout: 10s                 # 连接建立后必须在此时限内完成认证
    users: []                    # 默认 basic 认证使用的用户列表
    token:
      hmac-secret:               # 默认 token 认证的 HMAC 密钥，空则拒绝全部令牌

  heartbeat:
    interval: 15s                # 心跳间隔
    allowed-misses: 2            # 允许连续未收到心跳的次数

  reconnect:
    retain: 60s                  # 意外断开后保留会话的时间

  message:
    max-payload-bytes: 65536     # 单条消息最大字节数

  cluster:
    mode: local                  # local 或 redis
    node-id:                     # 集群节点标识；local 模式可省略
    delivery-timeout: 2s         # 跨节点投递等待确认的时限
    redis-key-prefix: easyws     # Redis key 前缀
```

`transport.mode=wss` 时，TLS 由应用服务器或反向代理提供。框架根据握手是否加密，以及请求是否来自可信代理，决定是否接受连接。

---

## 模块与依赖

| 功能 | artifactId | 是否必须 |
| --- | --- | --- |
| 协议、会话、认证和集群实现 | `easyws-core` | 由 starter 引入 |
| Spring Boot 自动装配和 WebSocket 端点 | `easyws-spring-boot-starter` | 是 |
| 服务端示例、浏览器示例和集群部署 | `easyws-examples` | 按需 |

所有模块的 groupId 均为 `io.github.broncho`，当前版本均为 `0.1.0-SNAPSHOT`。

集群模式需要应用自行提供 Redis 连接。Starter 已把 `spring-boot-starter-data-redis` 标为可选依赖：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
```

`easyws.cluster.mode=local` 时不要求 Redis。`easyws.cluster.mode=redis` 时，如果缺少 Redis 依赖，或连接工厂不是 Lettuce，应用会在启动期失败。

---

## 认证 Authentication

连接建立后，客户端必须先发送 `auth` 消息。`payload` 必须包含 `authType`，取值只能是 `basic` 或 `token`。缺少 `authType` 或取值无法识别时，框架返回认证错误，不建立可收发应用消息的会话。

### 用户名和密码

```json
{
  "kind": "auth",
  "id": "a1",
  "payload": {
    "authType": "basic",
    "username": "demo",
    "password": "demo"
  }
}
```

默认实现读取 `easyws.auth.users`。用户名和密码都匹配时，主体标识使用该用户的 `subject`；未配置 `subject` 时使用用户名。

### 令牌

```json
{
  "kind": "auth",
  "id": "a1",
  "payload": {
    "authType": "token",
    "authorization": "<HS256 JWT>"
  }
}
```

`authorization` 是原始 JWT，不要加 `Bearer` 前缀。默认实现用 `easyws.auth.token.hmac-secret` 校验 HS256 签名，主体标识取自 `sub`。令牌过期、算法不是 HS256、缺少 `sub`，或未配置密钥时，认证失败。token 请求不需要提交 `subject`。

### extras

`auth` 载荷可以带可选字段 `extras`。缺失或为 `null` 时视为未提供。提供时必须是 JSON 对象，框架会把它转成 `Map<String, Object>` 交给认证实现。如果提供的值不是 JSON 对象，框架记录解析失败并忽略该字段，认证继续按其余凭证字段进行。默认 `basic` 和默认 `token` 实现忽略 `extras`。自定义认证可以读取其中的扩展字段。

```json
{
  "kind": "auth",
  "id": "a1",
  "payload": {
    "authType": "basic",
    "username": "demo",
    "password": "demo",
    "extras": {
      "tenantId": "t1"
    }
  }
}
```

### 认证结果

成功时返回 `auth_result`，其中包含 `sessionId`、`subject` 和 `reconnectToken`。失败时同样返回 `auth_result`，并带有失败代码。密码、`authorization`、`extras` 和重连凭证不会进入业务上下文，也不会以明文写入日志。

接入方可以为某个 `authType` 注册自己的 `Authenticator`，替换对应的默认实现。`authenticate` 接收具体凭证：`basic` 为 `BasicCredential`，`token` 为 `TokenCredential`。认证成功时返回 `AuthUser`。自定义实现只需实现根包接口，不需要继承默认类。

---

## 协议与传输

每条消息都是 JSON 文本，必须包含 `kind` 和 `id`，可以包含 `type` 与 `payload`。入站 `id` 由客户端提供，出站 `id` 由服务端提供。响应类消息另外带有 `replyTo`，其值等于对应请求的 `id`。

| kind | 处理方 | 说明 |
| --- | --- | --- |
| `auth` | 框架 | 提交认证凭证 |
| `auth_result` | 框架 | 认证或重连结果 |
| `heartbeat` | 框架 | 心跳 |
| `heartbeat_ack` | 框架 | 心跳确认 |
| `reconnect` | 框架 | 使用原会话凭证重连 |
| `close` | 框架 | 主动结束会话 |
| `error` | 框架 | 错误代码和说明 |
| `application` | 应用扩展点 | 应用消息，靠 `type` 区分 |

未知 `kind` 会返回错误，连接保持打开。入站消息缺少 `id` 时同样返回错误，连接保持打开。接入方不能新增 `kind`，应用扩展通过 `application.type` 完成。

应用消息示例：

```json
{
  "kind": "application",
  "id": "b1",
  "type": "echo",
  "payload": { "text": "hello" }
}
```

`payload` 保持开放 JSON，框架不要求固定的应用子结构。没有处理器接受该 `type` 时，框架向客户端返回错误，连接保持打开。服务端主动推送的应用消息带有服务端生成的 `id`，不带 `replyTo`。按主体广播时，各会话收到同一个 `id`。

心跳确认示例：

```json
{
  "kind": "heartbeat_ack",
  "id": "s9",
  "replyTo": "h1",
  "payload": { "ok": true }
}
```

### WS 与 WSS

`easyws.transport.mode` 默认是 `ws`。设为 `wss` 后，只接受加密握手。TLS 在反向代理终止、应用本身仍以明文接收时，把代理地址写入 `easyws.transport.trusted-proxies`。只有来自这些地址的连接，框架才采信转发协议头。直连客户端自行伪造转发头时，连接不会被记为经过 WSS 到达。

---

## 心跳与重连

认证成功后，客户端按 `easyws.heartbeat.interval` 发送 `heartbeat`。连续未收到心跳的次数超过 `allowed-misses` 时，框架关闭连接并进入重连保留。

意外断开后，会话在 `easyws.reconnect.retain` 内保留。客户端重新建立连接后发送：

```json
{
  "kind": "reconnect",
  "id": "r1",
  "payload": {
    "sessionId": "<原 sessionId>",
    "reconnectToken": "<原 reconnectToken>"
  }
}
```

凭证有效时，框架把新连接绑定到原会话，`sessionId` 保持不变，并返回新的 `reconnectToken`。重连成功的响应仍然是 `auth_result`。

客户端发送 `close`，或服务端调用关闭会话后，原重连凭证立即失效。

---

## 消息发送

应用代码注入 `EasyWsMessenger`：

```java
messenger.sendToSession(sessionId, "notice", payload);
messenger.sendToSubject(subject, "notice", payload);
messenger.onlineSessions(subject);
messenger.closeSession(sessionId);
```

- `sendToSession`：发往指定会话。会话当前没有可用连接时，结果为未送达，不影响其他会话。
- `sendToSubject`：向同一主体当前全部在线会话各发送一份。
- `onlineSessions`：查询该主体当前在线会话。
- `closeSession`：关闭指定会话。

应用处理器收到的上下文包含 `sessionId`、`subject`、`type`、`payload` 和 `messageId`，不包含密码、令牌或重连凭证。应用回发是主动推送，不会自动带上 `replyTo`。

---

## 集群部署

默认 `easyws.cluster.mode=local`，会话保存在当前进程，不需要 Redis。

多实例部署时改为：

```yaml
easyws:
  cluster:
    mode: redis
    node-id: node-a

spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
```

每个节点使用不同的 `node-id`。认证成功后，共享目录记录持有该连接的节点。其他节点可以向该会话发起发送，由持有节点写入连接。确认时限内没有收到写入确认时，调用方得到未送达，框架不会自动重投。

客户端可以在保留时间内重连到另一个节点。恢复成功后，`sessionId` 不变，共享目录中的持有节点更新为新节点。

Redis 连接继续使用 `spring.data.redis`。框架复用 Spring Data Redis 提供的 Lettuce 客户端，不自行创建或关闭该客户端。当前实现面向 standalone Redis，不支持 Lettuce 的 Redis Cluster 客户端类型。

---

## 扩展点

### 1. 自定义应用处理

实现 `ApplicationMessageHandler` 并注册为 Bean。`supports` 返回 `true` 的处理器会收到对应 `type` 的应用消息。

### 2. 自定义认证

实现 `io.github.broncho.auth.Authenticator` 并注册为 Bean。`supports` 声明处理的 `authType`。`authenticate` 接收具体凭证并返回 `AuthUser`。同一 `authType` 存在自定义实现时，框架使用自定义实现，不再走对应的默认认证。

### 3. 自定义会话目录或节点投递

集群相关接口位于 `io.github.broncho.cluster`。接入方可以实现 `SessionDirectory` 或 `NodeDeliveryBus` 并注册为 Bean，替换默认实现。

---

## 示例

示例位于 `easyws-examples`：

- `easyws-server-example`：启动 WebSocket 服务
- `easyws-client-example`：浏览器验证页
- `easyws-deploy`：Docker Compose 集群部署目录，不是 Maven 模块

### 本机单机启动

```bash
mvn -pl easyws-examples/easyws-server-example -am -DskipTests install
mvn -f easyws-examples/easyws-server-example/pom.xml spring-boot:run
```

服务监听 `ws://localhost:8080/easyws`。演示账号为 `demo` / `demo`，认证成功后的 subject 为 `10001`。令牌认证使用页面预填的演示 JWT，对应 `easyws.auth.token.hmac-secret=easyws-demo-hmac-secret`。

用浏览器打开 `easyws-examples/easyws-client-example/index.html`，或在该目录启动静态服务器后访问页面。本机静态页默认仍连接 `8080`。默认配置是单机模式，不需要 Redis。

### 集群部署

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
- 节点 A：`ws://localhost:8081/easyws`
- 节点 B：`ws://localhost:8082/easyws`

更完整的示例说明见 [easyws-examples/README.md](easyws-examples/README.md)。示例账号只用于本地演示。

---

## 文档站点

项目介绍和分主题文档在 `site` 目录。需要 Node.js 18 或更高版本：

```bash
cd site
npm install
npm run dev
```

预览地址以终端输出为准。站点基础路径是 `/docs/`，默认首页是 `http://localhost:8080/docs/`。如果本机 8080 已被服务端示例占用，先停掉示例，或按 VuePress 提示改用其他端口。集群部署启动后，文档站点在 nginx 入口的 `/docs/`，客户端示例仍在 `/`。
