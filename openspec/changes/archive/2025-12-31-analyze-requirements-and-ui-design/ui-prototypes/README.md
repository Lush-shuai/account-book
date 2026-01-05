# UI 界面原型

## 📱 查看方式

### 方式1：直接打开HTML文件
在浏览器中打开以下文件即可查看完整的UI界面原型：

1. **界面原型**：`index.html` - 包含4个主要页面的完整界面
   - 首页（账单列表）
   - 记账页面
   - 统计页面
   - 个人中心

2. **组件规范**：`components.html` - 完整的UI组件库和设计规范
   - 颜色系统
   - 字体系统
   - 间距系统
   - 圆角系统
   - 按钮组件
   - 卡片组件
   - 输入框组件
   - 标签组件
   - 图标组件
   - 图表组件
   - 分类颜色规范

### 方式2：使用本地服务器（推荐）
```bash
# 在 ui-prototypes 目录下运行
cd openspec/changes/analyze-requirements-and-ui-design/ui-prototypes
python -m http.server 8000
```

然后在浏览器访问：http://localhost:8000

### 方式3：使用 VS Code Live Server
1. 在 VS Code 中安装 "Live Server" 插件
2. 右键点击 index.html 或 components.html
3. 选择 "Open with Live Server"

## 📸 界面截图说明

如需生成图片，可以使用以下方法：

### 方法1：浏览器截图
1. 在浏览器中打开HTML文件
2. 使用浏览器的截图功能（如 Chrome DevTools）
3. 或使用截图工具（Snipaste、ShareX等）

### 方法2：命令行转换
```bash
# 安装 puppeteer
npm install puppeteer

# 使用脚本生成截图
node screenshot.js
```

### 方法3：在线转换
使用在线工具：
- https://www.cloudconvert.com/html-to-image
- https://html2canvas.hertzen.com/

## 🎨 设计规范总结

### 页面布局
- **首页**：月份切换 + 收支概览 + 账单列表 + 悬浮按钮
- **记账页**：类型切换 + 金额输入 + 分类选择 + 表单信息 + 保存按钮
- **统计页**：周期选择 + 收支总览 + 趋势图表 + 分类排行
- **个人中心**：用户头像 + 快捷功能 + 系统设置

### 主要颜色
- 主色：#3B82F6（天蓝色）- 清新愉悦
- 收入色：#FA5151（红色）
- 支出色：#10AEFF（蓝色）
- 背景色：#F7F7F7（浅灰）
- 文字主色：#333333（深灰）

### 字体规范
- 标题1：24px Bold
- 标题2：18px Semibold
- 正文：14px Regular
- 辅助文字：12px Regular
- 金额：28px Bold

### 间距规范
- XS：4px
- SM：8px
- MD：16px
- LG：24px
- XL：32px

### 圆角规范
- Small：4px（按钮）
- Medium：8px（卡片）
- Large：16px（弹窗）

## 🔧 技术实现参考

### 小程序开发框架
- **框架**：Vue.js 3 + uni-app
- **UI组件库**：uView UI / Vant Weapp
- **图表库**：ECharts for WeChat
- **图标**：Iconfont / emoji

### 样式单位
- 使用 `rpx` 作为主要单位（750rpx = 屏幕宽度）
- 字体大小推荐使用 `px`
- 边框使用 `1px solid`

### 响应式设计
- 小屏：< 375px
- 中屏：375px - 414px
- 大屏：> 414px

## 📋 交互规范

### 页面切换
- 底部Tab切换
- 页面间跳转使用 wx.navigateTo
- 返回使用 wx.navigateBack

### 表单交互
- 输入框获取焦点高亮
- 表单验证提示
- Loading状态显示

### 反馈提示
- 成功：绿色Toast
- 错误：红色Toast
- 警告：黄色Toast
- 加载：Loading遮罩

## 🎯 后续开发建议

### 1. 根据UI原型创建组件
- 将UI原型拆分为可复用的组件
- 建立组件库和样式规范

### 2. 实现页面路由
- 配置底部TabBar
- 实现页面跳转逻辑

### 3. 对接后端API
- 按照UI原型设计API接口
- 实现数据获取和展示

### 4. 完善交互细节
- 添加动画效果
- 优化用户体验
- 处理边界情况

### 5. 测试和优化
- 兼容性测试
- 性能优化
- 用户体验优化

## 📞 反馈与建议

如对UI设计有任何建议或问题，请及时反馈。

---
**更新时间**：2024-12-31
