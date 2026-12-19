---
home: true
heroImage: /img/logo-full.png
heroAlt: easyws
heroText: easyws
tagline: 面向浏览器的 WebSocket 通信框架，业务只处理应用消息
actionText: 开始使用 →
actionLink: /pages/quick-start/
features:
  - title: 接入简单
    details: 引入 Spring Boot Starter 后自动装配，配置都在 easyws 前缀下，默认端点是 /easyws。
  - title: 会话完整
    details: 连接后先认证，再收发应用消息。框架处理心跳、意外断线和保留时间内的重连。
  - title: 认证可替换
    details: 默认支持用户名密码和 HS256 令牌。接入方可以按 authType 替换对应认证实现。
  - title: 按会话或主体发送
    details: 业务代码通过 EasyWsMessenger 向指定会话或同一主体的全部在线会话发送消息。
  - title: 单机或集群
    details: 默认单机模式不需要 Redis。多实例时切换到 Redis 集群模式，消息投递到持有连接的节点。
  - title: WS 与 WSS
    details: 按配置选择一种传输模式。反向代理终止 TLS 时，只信任已配置的代理地址。
footer: easyws
---

## 当前坐标

当前版本是 `0.1.0-SNAPSHOT`。源码见 [https://github.com/broncho/easyws](https://github.com/broncho/easyws)。正式构件从 Maven Central 解析。当前快照需要加入 `https://central.sonatype.com/repository/maven-snapshots/`。

```xml
<dependency>
    <groupId>io.github.broncho</groupId>
    <artifactId>easyws-spring-boot-starter</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

## 运行环境

- JDK 17
- Spring Boot 4.2.1
- Maven 3.9+
- 集群模式需要 Redis，以及 Spring Data Redis 提供的 Lettuce 客户端

文档页说明快速开始、完整配置、认证、协议与消息、集群部署和示例。仓库根目录的 `README.md` 提供同一套接入手册。
