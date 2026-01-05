# 项目上下文

## 目的
开发一个轻量级、易用的个人记账微信小程序,帮助用户便捷地记录和管理日常收支,提供数据统计和可视化功能,培养良好的理财习惯。

## 技术栈

### 前端
- **框架**: Vue.js 3.x
- **平台**: 微信小程序原生框架
- **状态管理**: Pinia
- **UI组件**: 微信小程序原生组件 / Vant Weapp
- **构建工具**: Vite
- **包管理**: pnpm

### 后端
- **框架**: Spring Boot 3.x
- **Java版本**: JDK 17+
- **数据库**: MySQL 8.0+ / PostgreSQL
- **ORM**: MyBatis-Plus / JPA
- **缓存**: Redis
- **API文档**: SpringDoc / Swagger
- **构建工具**: Maven 3.9+
- **部署**: Docker

### 基础设施
- **API网关**: Spring Cloud Gateway (可选)
- **配置中心**: Nacos / Spring Cloud Config (可选)
- **日志**: Logback + ELK Stack
- **监控**: Prometheus + Grafana (可选)

## 项目约定

### 代码风格

#### 前端 (Vue.js)
- 使用 ESLint + Prettier 统一代码风格
- 组件命名: PascalCase (如: `TransactionList.vue`)
- 文件命名: kebab-case (如: `transaction-api.js`)
- 变量/函数: camelCase (如: `getTransactionList`)
- 常量: UPPER_SNAKE_CASE (如: `API_BASE_URL`)
- 使用 Composition API (setup script)
- 组件使用 `<script setup>` 语法
- Props 使用 TypeScript 类型定义
- 优先使用函数式组件,避免复杂的生命周期

#### 后端 (Java)
- 遵循阿里巴巴 Java 开发手册
- 使用 Checkstyle / Spotless 进行代码格式化
- 类名: PascalCase (如: `TransactionService`)
- 方法名: camelCase (如: `getTransactionById`)
- 常量: UPPER_SNAKE_CASE (如: `MAX_AMOUNT`)
- 包命名: 全小写,使用领域驱动设计 (如: `com.app.account.transaction`)
- Lombok 注解: 仅使用常用注解 (@Data, @Builder, @Slf4j)
- 避免使用魔法数字,定义常量
- 方法参数超过3个时使用对象封装

### 架构模式

#### 前端架构
- 采用分层架构: 页面层 → 组件层 → 服务层 → API 层
- 使用模块化设计,按功能域拆分 (transaction, category, user)
- API 调用统一封装,拦截器处理请求/响应
- 本地存储使用微信小程序 `wx.setStorage` API
- 采用响应式设计,适配不同屏幕尺寸

#### 后端架构
- 分层架构: Controller → Service → Mapper
- 领域驱动设计 (DDD): 按业务域划分模块
- RESTful API 设计规范
- 统一异常处理和响应格式
- 使用 DTO 进行数据传输,避免直接暴露实体
- 读写分离考虑 (查询使用 Query 对象)

### 测试策略

#### 前端测试
- 单元测试: Vitest 测试工具函数和组件
- 组件测试: 使用 @vue/test-utils
- E2E 测试: 微信开发者工具自动化测试 (可选)
- 测试覆盖率目标: 核心业务逻辑 > 80%

#### 后端测试
- 单元测试: JUnit 5 + Mockito
- 集成测试: Spring Boot Test
- API 测试: Postman / REST Assured
- 测试覆盖率目标: 核心业务逻辑 > 80%
- 数据库测试使用 H2 或 Testcontainers

### Git工作流

#### 分支策略
- `main`: 生产环境,仅接受经过测试的代码
- `develop`: 开发主分支,功能开发后合并到此
- `feature/xxx`: 功能分支,从 develop 分支创建
- `bugfix/xxx`: 修复分支,从 develop 分支创建
- `hotfix/xxx`: 紧急修复,从 main 分支创建

#### 提交约定
- 使用 Conventional Commits 规范:
  - `feat`: 新功能
  - `fix`: 修复 bug
  - `docs`: 文档更新
  - `style`: 代码格式调整
  - `refactor`: 重构
  - `test`: 测试相关
  - `chore`: 构建/工具相关
- 提交信息格式: `<type>(<scope>): <subject>`
- 示例: `feat(transaction): 添加交易记录功能`

#### Code Review
- 所有代码必须经过至少一人 Review
- 使用 PR (Pull Request) 进行代码合并
- 确保 CI/CD 检查通过
- 必须包含适当的测试和文档更新

## 领域上下文

### 核心概念

#### 交易 (Transaction)
- 记录用户的收入或支出信息
- 包含金额、类型、分类、日期、备注等属性
- 类型: 收入 (INCOME) / 支出 (EXPENSE) / 转账 (TRANSFER)

#### 分类 (Category)
- 交易分类管理,如"餐饮"、"交通"、"工资"等
- 支持多级分类
- 分类可关联图标和颜色

#### 账户 (Account)
- 用户的资金账户,如"现金"、"银行卡"、"支付宝"
- 记录账户余额和资金流转

#### 预算 (Budget)
- 按分类或周期设置预算目标
- 追踪预算使用情况,提供预警

#### 统计 (Statistics)
- 提供收支统计、趋势分析
- 支持按时间周期 (日、周、月、年) 查看
- 可视化图表展示

### 业务规则
1. 交易记录不可删除,仅可标记为已作废
2. 分类使用时不可删除,仅可停用
3. 账户余额实时计算,不可手动修改
4. 同一用户最多支持 10 个账户
5. 预算超支时发送提醒通知
6. 敏感操作 (如删除账户) 需二次确认

## 重要约束

### 技术约束
- 微信小程序包体积限制 < 2MB
- 后端 API 响应时间 < 500ms (P95)
- 数据库单表记录数 < 1000万 (需考虑分表)
- 支持离线缓存,离线数据最多保存 7 天

### 业务约束
- 单笔交易金额范围: 0.01 - 999999.99 元
- 支持人民币 (CNY) 币种
- 用户数据隔离,严格的多租户设计
- 历史数据至少保留 3 年

### 安全约束
- 敏感数据加密存储 (密码、支付信息)
- API 必须进行身份认证和授权
- 使用 HTTPS 通信
- 数据库连接使用连接池
- 定期进行安全审计

### 合规约束
- 遵守微信小程序开发规范
- 符合个人信息保护法 (PIPL)
- 用户数据可导出 (GDPR 合规)

## 外部依赖

### 第三方服务
- **微信服务**: 微信登录、支付、用户信息
- **短信服务**: 阿里云短信 / 腾讯云短信 (验证码、通知)
- **数据存储**: 对象存储 (图片、附件)
- **日志服务**: ELK Stack / 阿里云日志服务

### API 依赖
- 微信小程序 API (登录、支付、存储、定位等)
- 微信支付 API (可选,支持支付功能)
- 汇率 API (可选,支持多币种转换)

### 开发工具
- **前端开发**: 微信开发者工具、VS Code
- **后端开发**: IntelliJ IDEA / VS Code
- **数据库管理**: Navicat / DBeaver
- **API 测试**: Postman / Apifox
- **版本控制**: Git + GitHub / GitLab
