## 1. 示例应用调整

- [x] 1.1 为 `easyws-server-example` 增加 Redis 依赖，并保持默认单机配置可在无 Redis 时启动
- [x] 1.2 让浏览器示例页按当前访问入口生成默认 WebSocket 地址，本机 `8080` 验证路径仍可手工连接
- [x] 1.3 更新示例 README，补充本机启动和集群部署说明

## 2. 部署目录

- [x] 2.1 新增 `easyws-examples/easyws-deploy`，包含 Compose、`.env.example`、nginx 与 Redis 配置，且不加入 Maven 模块
- [x] 2.2 编写服务端和 nginx 的 Dockerfile，分别运行服务端 JAR 和客户端静态页
- [x] 2.3 配置两个 Redis 集群节点、nginx 默认入口，以及节点端口 `8081`/`8082` 的宿主机暴露
- [x] 2.4 提供 PowerShell 与 shell 脚本，完成打包、构建镜像、启动和停止部署

## 3. 验证

- [x] 3.1 本机单机启动服务端示例，用浏览器页以 `demo`/`demo` 完成认证和回显
- [x] 3.2 用脚本完成集群部署，通过 nginx 入口和两个节点端口验证认证、回显和重连
