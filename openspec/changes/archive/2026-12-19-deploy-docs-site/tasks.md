## 1. 文档站点基础路径

- [x] 1.1 把 `site` 的 VuePress `base` 改为 `/docs/`，并更新导航、首页和资源路径，使本地预览首页位于 `/docs/`
- [x] 1.2 更新根 README 和示例 README 中的文档站点预览地址

## 2. 打包与 nginx

- [x] 2.1 让 PowerShell 和 shell 打包脚本构建 `site`，并把静态产物复制到部署目录；缺少 npm 时给出明确失败
- [x] 2.2 让部署目录忽略文档站点产物，并让 nginx 镜像把该产物放到 `/docs/`
- [x] 2.3 配置 nginx：`/docs` 进入文档站点，`/` 仍提供客户端示例，`location = /easyws` 仍只代理 WebSocket

## 3. 验证

- [x] 3.1 本地启动文档站点，确认首页在 `/docs/` 打开，并能进入快速开始
- [x] 3.2 执行打包、构建镜像和启动部署，用浏览器确认 `/` 仍是客户端示例，`/docs/` 是文档站点，`/easyws` 仍可连接
- [x] 3.3 运行 `openspec-cn validate deploy-docs-site --type change`，确认变更产出物有效
