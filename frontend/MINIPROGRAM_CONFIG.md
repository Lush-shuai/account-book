# 微信小程序配置

## 1. 创建小程序配置文件

在 `frontend/src/` 下创建 `app.json`：

```json
{
  "pages": [
    "pages/home/index",
    "pages/statistics/index",
    "pages/profile/index"
  ],
  "window": {
    "navigationBarTitleText": "记账小程序",
    "navigationBarTextStyle": "black",
    "navigationBarBackgroundColor": "#ffffff",
    "backgroundColor": "#F7F7F7"
  },
  "tabBar": {
    "color": "#999999",
    "selectedColor": "#3B82F6",
    "backgroundColor": "#ffffff",
    "borderStyle": "white",
    "list": [
      {
        "pagePath": "pages/home/index",
        "text": "首页",
        "iconPath": "static/home.png",
        "selectedIconPath": "static/home-active.png"
      },
      {
        "pagePath": "pages/statistics/index",
        "text": "统计",
        "iconPath": "static/statistics.png",
        "selectedIconPath": "static/statistics-active.png"
      },
      {
        "pagePath": "pages/profile/index",
        "text": "我的",
        "iconPath": "static/profile.png",
        "selectedIconPath": "static/profile-active.png"
      }
    ]
  },
  "style": "v2",
  "sitemapLocation": "sitemap.json"
}
```

## 2. 在微信开发者工具中配置

1. 打开微信开发者工具
2. 选择"小程序" → "导入项目"
3. 填写AppID（测试号或正式号）
4. 项目目录选择 `frontend/dist` 目录
5. 编译模式选择 "编译模式"

## 3. 配置 request 合法域名

在微信公众平台配置服务器域名：
- request合法域名
- uploadFile合法域名
- downloadFile合法域名

## 4. 使用 uni-app 转换

如果需要将 Vue 项目转换为小程序：

```bash
# 安装 @dcloudio/uni-app
npm install @dcloudio/uni-app

# 使用 uni-app CLI
npx degit dcloudio/uni-preset-vue#vite
```
