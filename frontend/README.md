# 记账小程序前端

基于 Vue 3 + TypeScript + Vite 开发的记账小程序前端项目。

## 技术栈

- Vue 3
- TypeScript
- Vite
- Pinia
- Vue Router
- ESLint
- Prettier

## 快速开始

### 安装依赖

```bash
npm install
```

### 开发模式

```bash
npm run dev
```

### 构建生产版本

```bash
npm run build
```

### 预览生产版本

```bash
npm run preview
```

### 代码检查

```bash
npm run lint
```

### 代码格式化

```bash
npm run format
```

## 项目结构

```
frontend/
├── src/
│   ├── api/           # API接口
│   ├── assets/        # 静态资源
│   │   └── styles/    # 样式文件
│   ├── components/    # 组件
│   ├── pages/         # 页面
│   ├── stores/        # 状态管理
│   ├── types/         # 类型定义
│   ├── utils/         # 工具函数
│   ├── App.vue        # 根组件
│   └── main.ts        # 入口文件
├── public/            # 公共资源
└── package.json
```

## 环境变量

- `.env.development` - 开发环境配置
- `.env.production` - 生产环境配置

## 设计系统

### 颜色
- 主色：#3B82F6（天蓝色）
- 收入色：#FA5151（红色）
- 支出色：#10AEFF（蓝色）

### 字体
- 标题1：24px Bold
- 标题2：18px Semibold
- 正文：14px Regular
- 辅助文字：12px Regular

### 间距
- XS：4px
- SM：8px
- MD：16px
- LG：24px
- XL：32px

### 圆角
- Small：4px
- Medium：8px
- Large：16px

## 开发规范

### 组件命名
- 组件名使用 PascalCase：`Button.vue`
- 页面名使用 PascalCase：`HomePage.vue`

### 文件命名
- TypeScript 文件使用 camelCase：`request.ts`
- 样式文件使用 kebab-case：`index.css`

### 提交信息
遵循 Conventional Commits 规范：
- `feat`: 新功能
- `fix`: 修复bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建/工具相关

示例：
```
feat(component): 添加按钮组件
fix(utils): 修复存储工具错误
```

## 浏览器支持

- Chrome >= 87
- Firefox >= 78
- Safari >= 13.1
- Edge >= 88
