# 🚀 记账小程序开发路线图

## 📋 项目概述

已将完整的记账小程序需求分析拆分为7个独立的模块化开发变更，总共272个任务。

## 📦 变更列表

| # | 变更ID | 名称 | 任务数 | 状态 | 依赖 |
|---|--------|------|--------|------|------|
| 1 | implement-infrastructure | 基础设施搭建 | 50 | ✅ 已完成 | 无 |
| 2 | implement-user-management | 用户管理 | 30 | ✅ 已完成 | 基础设施 |
| 3 | implement-category | 分类管理 | 34 | 待开始 | 基础设施、用户管理 |
| 4 | implement-account | 账户管理 | 35 | 待开始 | 基础设施、用户管理 |
| 5 | implement-transaction | 交易管理 | 46 | 待开始 | 基础设施、用户管理、分类、账户 |
| 6 | implement-statistics | 统计分析 | 32 | 待开始 | 基础设施、用户管理、交易 |
| 7 | implement-settings | 设置功能 | 45 | 待开始 | 基础设施、用户管理、分类 |

**总计**：7个变更，272个任务

## 🎯 开发优先级

### 第一阶段：基础设施（Week 1-2）✅ 已完成
**变更**：`implement-infrastructure` ✅

**完成时间**：2024-12-31

**主要任务**：
- 前端项目初始化（Vue 3 + uni-app）
- 后端项目初始化（Spring Boot 3）
- 数据库设计和初始化
- UI/UX基础组件实现

**交付物**：
- 可运行的前端项目框架
- 可运行的后端项目框架
- 数据库schema
- 基础UI组件库

### 第二阶段：核心功能1（Week 3）✅ 已完成
**变更**：`implement-user-management` ✅

**完成时间**：2024-12-31

**主要任务**：
- 微信登录实现
- 用户信息管理
- 头像上传
- 用户登出

**交付物**：
- 完整的用户认证系统
- 用户信息页面

### 第三阶段：核心功能2（Week 4）
**变更**：`implement-category`

**主要任务**：
- 分类CRUD操作
- 分类图标和颜色选择
- 预设分类初始化
- 分类拖拽排序

**交付物**：
- 分类管理页面
- 分类数据完整

### 第四阶段：核心功能3（Week 5）
**变更**：`implement-account`

**主要任务**：
- 账户CRUD操作
- 账户类型支持
- 账户余额计算
- 默认账户设置

**交付物**：
- 账户管理页面
- 账户数据完整

### 第五阶段：核心功能4（Week 6-7）
**变更**：`implement-transaction`

**主要任务**：
- 交易CRUD操作
- 账单列表展示
- 记账页面
- 交易搜索和筛选
- 账户余额实时更新

**交付物**：
- 完整的记账功能
- 首页和记账页面

### 第六阶段：数据分析（Week 8）
**变更**：`implement-statistics`

**主要任务**：
- 按周期统计（日/周/月/年）
- 分类排行
- 趋势图表
- 数据可视化

**交付物**：
- 统计页面
- 数据分析功能

### 第七阶段：完善功能（Week 9）
**变更**：`implement-settings`

**主要任务**：
- 预算设置
- 提醒设置
- 数据备份和恢复
- 数据导出
- 应用设置

**交付物**：
- 设置功能完整
- 个人中心完整

## 🔄 开发流程

### 1. 开始某个模块
```bash
# 查看模块详情
openspec-cn show implement-transaction

# 查看任务清单
cat openspec/changes/implement-transaction/tasks.md

# 开始第一个任务
```

### 2. 完成任务
```bash
# 更新任务状态
# 将 [ ] 改为 [x]

# 完成后验证
openspec-cn validate implement-transaction --strict
```

### 3. 归档模块
```bash
# 所有任务完成后
openspec-cn archive implement-transaction --yes
```

## 📊 进度跟踪

### 当前状态
```
✅ 基础设施搭建         50/50  (100%)
✅ 用户管理             30/30  (100%)
□ 分类管理             0/34  (0%)
□ 账户管理             0/35  (0%)
□ 交易管理             0/46  (0%)
□ 统计分析             0/32  (0%)
□ 设置功能             0/45  (0%)
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
总计                  80/272 (29%)
```

## 🎨 UI设计参考

所有UI界面原型已创建，可直接参考：

### 查看UI原型
```bash
# 主界面（4个页面）
open openspec/changes/2025-12-31-analyze-requirements-and-ui-design/ui-prototypes/index.html

# 组件库
open openspec/changes/2025-12-31-analyze-requirements-and-ui-design/ui-prototypes/components.html
```

### 设计系统
- **主色调**：天蓝色 #3B82F6
- **收入色**：红色 #FA5151
- **支出色**：蓝色 #10AEFF
- 详见：`COLOR_CHANGE.md`

## 💻 技术栈

### 前端
- **框架**：Vue.js 3 + uni-app
- **状态管理**：Pinia
- **构建工具**：Vite
- **UI组件**：自定义组件 + uView UI
- **图表**：ECharts for WeChat

### 后端
- **框架**：Spring Boot 3
- **语言**：Java 17+
- **数据库**：MySQL 8.0+
- **ORM**：MyBatis-Plus
- **缓存**：Redis

## 📝 开发规范

### 命名约定
- **前端**：kebab-case（文件）、camelCase（变量）
- **后端**：PascalCase（类）、camelCase（方法）、UPPER_SNAKE_CASE（常量）

### 提交规范
```
feat(module): 功能描述
fix(module): 修复描述
docs(module): 文档更新
```

### 代码检查
```bash
# 前端
npm run lint
npm run typecheck

# 后端
mvn checkstyle:check
mvn spotless:check
```

## 🧪 测试策略

### 单元测试
- 所有Service层必须编写单元测试
- 核心工具函数必须编写单元测试
- 覆盖率目标：> 80%

### 集成测试
- API接口测试
- 数据库操作测试
- 前后端联调测试

### UI测试
- 微信开发者工具自动化测试（可选）

## 📚 相关文档

### UI设计
- `2025-12-31-analyze-requirements-and-ui-design/ui-prototypes/index.html` - 主界面原型
- `2025-12-31-analyze-requirements-and-ui-design/ui-prototypes/components.html` - 组件库
- `2025-12-31-analyze-requirements-and-ui-design/COLOR_CHANGE.md` - 颜色系统

### 功能规范
- `specs/user-management/spec.md` - 用户管理
- `specs/transaction/spec.md` - 交易管理
- `specs/category/spec.md` - 分类管理
- `specs/account/spec.md` - 账户管理
- `specs/statistics/spec.md` - 统计分析
- `specs/settings/spec.md` - 设置功能
- `specs/ui-ux/spec.md` - UI/UX设计

### 项目文档
- `project.md` - 项目约定
- `AGENTS.md` - OpenSpec使用说明

## ✅ 下一步行动

1. **立即开始**：从 `implement-category` 或 `implement-account` 开始（可并行）
2. **查看详情**：`openspec-cn show implement-category`
3. **完成任务**：按tasks.md中的顺序逐一完成
4. **验证代码**：定期运行 `openspec-cn validate`
5. **归档模块**：完成后归档并开始下一个模块
