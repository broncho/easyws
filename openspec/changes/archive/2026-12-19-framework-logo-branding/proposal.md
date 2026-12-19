## 为什么

框架已经有文档站点和浏览器示例，但对外露出的仍是占位图标和纯文字标题，缺少统一的 easyws 标识。现在已经有可用的框架 logo，需要去掉生成水印并接到 README、站点、示例页和 favicon 上。

## 变更内容

- 以现有 logo 图为源，去掉“AI生成”水印，并把背景改为透明。
- 导出两套资源：完整 logo 用于大尺寸展示，上方 `WS` mark 用于导航和 favicon。
- 根目录 `README.md` 标题下展示完整 logo。
- 文档站点首页展示完整 logo，导航改用 `WS` mark，并提供站点 favicon。
- 浏览器示例页页头展示完整 logo，并提供示例页 favicon。
- 部署打包把示例页新增的图片一并复制，保证集群入口上的示例页也能显示 logo 和 favicon。
- 文档站点和演示页的挂载路径保持现状：站点仍在 `/docs/`，示例仍在 `/`，WebSocket 仍在 `/easyws`。

## 功能 (Capabilities)

### 新增功能

### 修改功能

- `project-docs`: README 和文档站点展示框架 logo；站点导航和 favicon 使用 `WS` mark。
- `example-apps`: 浏览器示例页页头展示完整 logo，并提供 favicon。
- `example-deploy`: 打包脚本复制示例页新增的 logo 和 favicon 资源。

## 影响

- 新增透明底完整 logo 和 `WS` mark 图片资源。
- 根目录 `README.md`、`site` 配置与首页、`easyws-client-example` 页面与静态资源。
- `easyws-deploy` 的客户端静态文件复制。
- 主规范 `project-docs`、`example-apps` 与 `example-deploy`。
- 不改协议、认证、集群拓扑，也不改 `/`、`/docs/`、`/easyws` 的挂载关系。
