## 1. 处理标识资源

- [x] 1.1 从源图去掉“AI生成”水印，把背景改为透明，导出完整 logo 和方形 `WS` mark
- [x] 1.2 把完整 logo、mark 和 favicon 放到 README、站点和浏览器示例页可引用的位置

## 2. 接入页面与文档

- [x] 2.1 在根目录 `README.md` 标题下展示完整 logo
- [x] 2.2 让文档站点首页展示完整 logo，导航和 favicon 改用 `WS` mark，并替换原来的占位图标
- [x] 2.3 让浏览器示例页页头展示完整 logo，并加上 `WS` mark favicon
- [x] 2.4 更新 PowerShell 与 shell 打包脚本，复制示例页新增的 logo 和 favicon

## 3. 验证

- [x] 3.1 本地打开 README、预览文档站点并打开示例页，确认完整 logo、导航 mark 和 favicon 都已换成新标识，且图片无水印、背景透明
- [x] 3.2 执行打包，确认部署目录中的客户端静态文件包含示例页 logo 和 favicon
- [x] 3.3 运行 `openspec-cn validate framework-logo-branding --type change`，确认变更产出物有效
