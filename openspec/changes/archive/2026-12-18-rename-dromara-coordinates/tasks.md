## 1. Maven 坐标

- [x] 1.1 将根 POM 和各模块 POM 的 `groupId` 改为 `org.dromara.easyws`，并保持现有短 `artifactId`
- [x] 1.2 将模块间内部依赖的 `groupId` 改为 `org.dromara.easyws`

## 2. Java 包与自动配置

- [x] 2.1 将主代码、测试代码和服务端示例从 `com.easyws` 迁移到 `org.dromara.easyws`，并更新全部 import 与 package 声明
- [x] 2.2 将 starter 自动配置清单中的类名改为新包下的全限定名
- [x] 2.3 确认源码、测试、示例和 POM 中不再残留 `com.easyws`

## 3. 验证

- [x] 3.1 清理构建并运行现有测试，确认新坐标和新包名可用
- [x] 3.2 启动服务端示例，用浏览器页以 `demo`/`demo` 完成认证和回显
