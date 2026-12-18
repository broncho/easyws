## 1. 模块结构

- [x] 1.1 创建 `easyws-examples` 聚合 POM，并加入根工程模块列表
- [x] 1.2 创建 `easyws-server-example` 模块，使其依赖 `easyws-spring-boot-starter` 并可独立启动
- [x] 1.3 创建 `easyws-client-example` 模块，用于放置浏览器静态资源

## 2. 服务端示例

- [x] 2.1 添加 Spring Boot 启动类，监听 `8080`，使用默认端点 `/easyws`、明文 WS 和本地集群模式
- [x] 2.2 配置本地演示账号 `demo` / `demo`，主体为 `demo`
- [x] 2.3 注册 `echo` 业务处理器，把收到的业务载荷发回来源会话

## 3. 浏览器示例

- [x] 3.1 将 `clients/browser` 中的 `easyws.js` 和 `index.html` 移到 `easyws-client-example`
- [x] 3.2 保持页面默认连接 `ws://localhost:8080/easyws`，并继续支持认证、发送、显示回包、模拟断线和结束会话
- [x] 3.3 删除 `clients` 目录

## 4. 验证

- [x] 4.1 启动服务端示例，确认浏览器可以完成握手
- [x] 4.2 用示例账号在浏览器页认证，发送 `echo` 消息并确认页面显示服务端回包
- [x] 4.3 在页面上模拟断线，确认重连后会话标识保持不变
