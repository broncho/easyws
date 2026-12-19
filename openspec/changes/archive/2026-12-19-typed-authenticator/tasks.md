## 1. 类型化认证模型

- [x] 1.1 在 `easyws-core` 的 auth 根包新增密封凭证 `AuthCredential`、`BasicCredential`、`TokenCredential`，以及用户主体 `AuthUser`、`BasicUser`、`TokenUser`
- [x] 1.2 把 `Authenticator.authenticate` 改为接收 `AuthCredential` 并返回 `Optional<AuthUser>`
- [x] 1.3 让 codec 或引擎把 `auth` 载荷映射成具体凭证，并把可选对象 `extras` 转为 `Map<String, Object>`；类型不正确时记录解析失败并忽略

## 2. 默认实现与引擎分发

- [x] 2.1 更新默认 `basic` 实现，用 `BasicCredential` 匹配 `ConfiguredUser`，成功后返回不含密码的 `BasicUser`
- [x] 2.2 更新默认 `token` 实现，用 `TokenCredential.authorization` 校验 JWT，成功后返回以 `sub` 为 `subject` 的 `TokenUser`
- [x] 2.3 更新引擎，按 `authType` 分发具体凭证，并用返回的 `AuthUser.subject()` 建立会话
- [x] 2.4 更新 core 认证单测和 starter 自定义认证替换测试，覆盖类型化凭证、`AuthUser` 和 `extras`

## 3. 文档

- [x] 3.1 更新根目录 `README.md` 的认证和扩展点说明，写明类型化凭证、`AuthUser` 和可选对象字段 `extras`
- [x] 3.2 更新 `site` 认证文档，使其与 README 和当前认证行为一致

## 4. 验证

- [x] 4.1 运行 core 与 starter 的认证相关测试，确认默认认证、自定义替换和 `extras` 处理可用
- [x] 4.2 启动服务端示例，用浏览器页以 `demo`/`demo` 完成认证和回显
- [x] 4.3 运行 `openspec-cn validate typed-authenticator --type change`，确认变更产出物有效
