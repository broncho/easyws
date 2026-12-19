## 上下文

`easyws-deploy` 用 nginx 同时提供客户端示例和 WebSocket 入口。`/` 提供 `easyws-client-example` 的静态文件，`location = /easyws` 把 WebSocket 代理到两个服务端节点。`site` 是独立的 VuePress 站点，当前 `base` 为 `/`，只能本机 `npm run dev` 预览，打包脚本不会构建它。

现有规范要求 nginx 打开客户端示例页，并通过同一入口连接 `/easyws`。文档站点要进入部署，但不能抢走这两个入口。

## 目标 / 非目标

**目标：**

- 打包时构建文档站点，并由部署中的 nginx 在 `/docs/` 提供。
- 保留 `/` 上的客户端示例页和精确匹配的 `/easyws` 代理。
- PowerShell 与 shell 打包脚本做同样的事。

**非目标：**

- 不把文档站点做成 Maven 模块。
- 不改 WebSocket 协议、认证、集群节点和客户端示例行为。
- 不把文档站点放到独立域名或独立容器。
- 不在本次加入文档站点的线上发布流水线。

## 决策

### 1. 文档站点挂在 `/docs/`

客户端示例继续占用 `/`。文档站点使用 `/docs/`。nginx 用独立 location 提供文档静态文件，不使用会吞掉 `/easyws` 的前缀。

备选：用文档站点替换 `/`。否决，因为现有部署规范要求 nginx 入口打开客户端示例页。

备选：为文档站点再起一个端口。否决，因为用户要求纳入现有 `easyws-deploy`，一个 nginx 入口即可。

### 2. VuePress base 固定为 `/docs/`

站点配置的 `base` 改为 `/docs/`。本地预览和部署使用同一套资源路径，避免部署后再改一次构建。根 README 和示例 README 中的预览地址改成带 `/docs/` 的地址。

备选：只在打包时临时改 base。否决，因为本地预览和部署会生成不同链接，容易把首页导航打到错误路径。

### 3. 打包脚本构建站点，产物不入库

`package.ps1` 和 `package.sh` 在现有 Maven 打包和客户端复制之后，于 `site` 目录安装依赖并执行 `npm run build`。构建结果复制到 `easyws-deploy/site`，该目录与现有 `client`、`dist` 一样被部署目录忽略。nginx 镜像把这份产物复制到 `/usr/share/nginx/html/docs`。

备选：在 nginx 镜像构建阶段运行 Node。否决，因为当前 nginx 镜像只复制静态文件，构建放在已有打包脚本里，两套脚本的步骤仍然一致。

### 4. 打包需要 Node.js 18 或更高版本

文档站点已经要求 Node.js 18+。打包脚本在缺少 `npm` 时失败，并说明需要 Node.js。镜像构建和启停脚本不额外安装 Node。

## 风险 / 权衡

- [VuePress 1 构建依赖 OpenSSL legacy provider] → 继续使用站点里已有的 `npm run build` 脚本。
- [首次打包要安装 npm 依赖，时间变长] → 只在打包脚本中安装和构建，不在每次 `up` 时重复构建。
- [`/docs` 不带斜杠时静态站点资源可能 404] → nginx 把 `/docs` 重定向到 `/docs/`，站点 `base` 使用带斜杠的 `/docs/`。

## 迁移计划

这是部署内容增加。已运行的 Compose 需要重新执行打包、构建镜像和启动。回滚时恢复 nginx 只复制客户端静态文件，并把站点 `base` 改回 `/`。

## 待决问题

无。文档站点与客户端示例分页存放，客户端示例仍是 `/`。
