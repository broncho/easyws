## 上下文

仓库已有 `easyws-core` 和 `easyws-spring-boot-starter`。浏览器示例目前放在 `clients/browser`，包含 `easyws.js` 和 `index.html`，默认连接 `ws://localhost:8080/easyws`。仓库没有可独立启动的 Spring Boot 示例进程，因此这个页面没有配套服务端。

约束：

- 服务端示例必须依赖 `easyws-spring-boot-starter`，用现有协议提供 WebSocket 服务。
- 浏览器示例继续使用现有 ESM 客户端，页面负责连接服务端。
- 框架的会话、认证、重连和消息分发行为保持不变。

## 目标 / 非目标

**目标：**

- 用 `easyws-examples` 聚合两个示例模块。
- `easyws-server-example` 启动后在 `/easyws` 接受连接，并提供可登录的示例账号和回显业务处理。
- `easyws-client-example` 提供浏览器页面，连接该服务端并完成认证、发送、接收和断线重连。
- 根工程构建包含示例模块，并移除 `clients` 目录。

**非目标：**

- 修改框架协议、starter 自动配置或现有主规范行为。
- 在示例中演示集群、WSS 证书或生产用户目录。
- 把浏览器页面做成独立的前端工程或发布到 npm。

## 决策

### 1. 模块结构

```
easyws-examples/                 聚合 POM
  easyws-server-example/        Spring Boot 可运行模块
  easyws-client-example/        浏览器静态资源模块
```

根 `pom.xml` 增加 `easyws-examples`。`easyws-examples` 再聚合两个子模块。

选择独立聚合模块，是为了让示例与框架库分开构建。备选把示例直接挂在根工程下：目录更扁，但示例和服务端库混在同一层。

`easyws-client-example` 使用 `pom` 打包，只承载静态文件，不引入 Java 编译。备选把它做成带静态服务器的 Node 工程：当前页面没有构建步骤，增加 Node 依赖没有必要。

### 2. 服务端示例

`easyws-server-example` 依赖 `easyws-spring-boot-starter`，使用 Spring Boot Maven 插件启动。

- 端口 `8080`，端点沿用 starter 默认值 `/easyws`。
- 传输模式 `ws`，集群模式 `local`。
- 配置示例用户 `demo` / `demo`，主体为 `demo`。
- 注册 `echo` 业务处理器：收到业务消息后，用 `EasyWsMessenger` 把同一载荷发回来源会话。页面因此能看到服务端回包。
- 示例配置只用于本地演示。

选择回显处理器，是为了让浏览器页在不另写服务端业务的情况下看到收发闭环。备选只记录日志、不回包：页面只能显示“已发送”，无法确认服务端处理结果。

### 3. 浏览器示例

把 `clients/browser/easyws.js` 和 `clients/browser/index.html` 移到 `easyws-client-example`。页面默认地址仍是 `ws://localhost:8080/easyws`，并保留密码、令牌、外部认证入口、发送、模拟断线和结束会话。

页面继续用静态文件打开或由任意静态服务器提供。它不由服务端示例托管，这样两个示例的职责分开：服务端只提供 WebSocket，浏览器页只负责连接。

令牌和外部认证入口保留在页面上。服务端示例默认只配置密码用户；未配置令牌密钥或外部认证扩展时，这两种方式会得到认证失败。这与框架现有行为一致。

### 4. 启动方式

在仓库根目录先构建框架模块，再从服务端示例模块启动。根工程是聚合 POM，直接在根目录执行 `spring-boot:run` 会找不到主类：

```bash
mvn -pl easyws-examples/easyws-server-example -am -DskipTests install
mvn -f easyws-examples/easyws-server-example/pom.xml spring-boot:run
```

然后用浏览器打开 `easyws-client-example` 中的页面，使用 `demo` / `demo` 连接。

## 风险 / 权衡

- [页面与服务端不同源] → starter 已允许任意来源的 WebSocket 握手，示例页可以直接连接 `ws://localhost:8080/easyws`。
- [示例账号写在配置里] → 仅用于本地演示，文档中标明不要用于生产。
- [移动 `clients/browser` 后旧路径失效] → 删除旧目录，并在示例说明中写明新路径。
- [回显处理器只处理 `echo`] → 页面默认业务类型保持 `echo`，其他类型仍由框架返回无法处理。

## 迁移计划

1. 新增 `easyws-examples` 及其两个子模块，把浏览器文件移入 `easyws-client-example`。
2. 根工程加入聚合模块，确认服务端示例能启动，页面能连上并收到回显。
3. 删除 `clients` 目录。
4. 回滚时恢复 `clients/browser`，并从根工程移除 `easyws-examples`。

## 待决问题

没有阻塞实现的未决项。示例默认使用明文 WS 和本地密码账号。
