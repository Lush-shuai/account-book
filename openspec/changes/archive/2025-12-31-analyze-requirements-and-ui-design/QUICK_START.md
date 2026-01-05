# 🚀 快速查看指南

## 立即查看UI界面原型

### 方法1：双击打开（最简单）
直接在文件管理器中双击以下文件，用浏览器打开：

1. **主界面原型**：`ui-prototypes/index.html`
   - 包含4个完整的手机界面模拟
   - 可以看到首页、记账页、统计页、个人中心

2. **组件库**：`ui-prototypes/components.html`
   - 完整的UI组件和设计规范
   - 颜色、字体、间距、按钮、卡片等

### 方法2：命令行打开
```bash
# macOS
open openspec/changes/analyze-requirements-and-ui-design/ui-prototypes/index.html
open openspec/changes/analyze-requirements-and-ui-design/ui-prototypes/components.html

# Linux
xdg-open openspec/changes/analyze-requirements-and-ui-design/ui-prototypes/index.html
```

### 方法3：使用VS Code
1. 在VS Code中打开HTML文件
2. 右键选择"Open in Default Browser"
3. 或右键选择"Open with Live Server"（需要安装Live Server插件）

## 📱 UI原型包含的内容

### index.html - 4个主界面
1. **首页**：月份切换、收支概览、账单列表、悬浮记账按钮
2. **记账页**：类型切换、金额输入、分类网格、表单信息
3. **统计页**：周期选择、收支总览、趋势图表、分类排行
4. **个人中心**：用户头像、快捷功能、系统设置

### components.html - 完整组件库
1. **颜色系统**：天蓝色主色调、功能色、中性色、分类颜色
2. **字体系统**：5个层级的字体规范
3. **间距系统**：5个等级的间距规范
4. **圆角系统**：3个类型的圆角规范
5. **按钮组件**：多种样式和大小的按钮
6. **卡片组件**：通用卡片和收支概览卡片
7. **输入框组件**：各种状态的输入框
8. **标签组件**：不同用途的标签
9. **图标组件**：16个分类图标
10. **图表组件**：柱状图和进度条示例

## 📄 相关文档

### 项目总览
- `SUMMARY.md` - 完整的项目总结
- `proposal.md` - 变更提案说明
- `design.md` - 设计文档和架构决策

### UI交互图
- `UI_INTERACTION_DIAGRAMS.md` - Mermaid格式的交互流程图

### 功能规范
- `specs/user-management/spec.md` - 用户管理功能
- `specs/transaction/spec.md` - 交易管理功能
- `specs/category/spec.md` - 分类管理功能
- `specs/account/spec.md` - 账户管理功能
- `specs/statistics/spec.md` - 统计分析功能
- `specs/settings/spec.md` - 设置功能
- `specs/ui-ux/spec.md` - UI/UX设计规范

## 💡 提示

- UI原型采用纯HTML+CSS实现，无需任何依赖
- 使用了Emoji作为图标，兼容性好
- 界面尺寸为375x812px（iPhone X尺寸）
- 可以直接作为开发参考或向团队展示

## 🎨 如需生成图片

1. **浏览器截图**：使用浏览器的开发者工具或截图工具
2. **在线转换**：访问 https://html2canvas.hertzen.com/ 上传HTML文件
3. **Puppeteer**：使用Node.js脚本自动生成截图

---
**提示**：建议在桌面端浏览器中查看，以获得最佳体验。
