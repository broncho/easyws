module.exports = {
  title: "easyws",
  description: "面向浏览器的 WebSocket 通信框架",
  base: "/docs/",
  theme: "vdoing",
  head: [
    ["link", { rel: "icon", href: "/favicon.png" }]
  ],
  markdown: {
    lineNumbers: true
  },
  themeConfig: {
    nav: [
      { text: "首页", link: "/" },
      {
        text: "文档",
        link: "/pages/quick-start/",
        items: [
          { text: "快速开始", link: "/pages/quick-start/" },
          { text: "完整配置", link: "/pages/config/" },
          { text: "认证", link: "/pages/auth/" },
          { text: "协议与消息", link: "/pages/protocol/" },
          { text: "集群部署", link: "/pages/cluster/" },
          { text: "示例", link: "/pages/examples/" }
        ]
      }
    ],
    sidebarDepth: 2,
    logo: "/img/logo.png",
    searchMaxSuggestions: 10,
    lastUpdated: "上次更新",
    docsDir: "docs",
    editLinks: false,
    sidebar: { mode: "structuring", collapsable: false },
    category: false,
    tag: false,
    archive: false,
    pageStyle: "line",
    defaultMode: "auto",
    titleBadge: false,
    updateBar: {
      showToArticle: false
    },
    footer: {
      createYear: 2026,
      copyrightInfo: "easyws"
    }
  }
};
