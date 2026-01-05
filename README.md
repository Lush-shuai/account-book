# 记账小程序

一个轻量级、易用的个人记账微信小程序，帮助用户便捷地记录和管理日常收支。

## 技术栈

### 前端
- Vue.js 3
- TypeScript
- Vite
- Pinia
- Vue Router

### 后端
- Spring Boot 3
- MyBatis-Plus
- MySQL 8.0+
- Redis

## 项目结构

```
account-app-openspec/
├── frontend/          # 前端项目
├── backend/           # 后端项目
├── database/          # 数据库脚本
└── openspec/          # OpenSpec规范
```

## 快速开始

### 前端启动

```bash
cd frontend
npm install
npm run dev
```

访问：http://localhost:3000

### 后端启动

```bash
# 1. 启动MySQL
mysql -u root -p < database/init.sql
mysql -u root -p account_app < database/schema.sql

# 2. 启动Redis
redis-server

# 3. 启动后端
cd backend
mvn spring-boot:run
```

访问：http://localhost:8080/api/swagger-ui.html

## 数据库配置

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/account_app
    username: root
    password: your_password

  data:
    redis:
      host: localhost
      port: 6379
      password: your_password
```

## 开发规范

### 命名约定

#### 前端
- 组件：PascalCase - `Button.vue`
- 文件：kebab-case - `request.ts`
- 变量/函数：camelCase - `getUserId`
- 常量：UPPER_SNAKE_CASE - `API_BASE_URL`

#### 后端
- 类：PascalCase - `UserService`
- 方法：camelCase - `getById`
- 常量：UPPER_SNAKE_CASE - `MAX_AMOUNT`
- 包名：全小写 - `com.app.account.user`

### 提交规范

遵循 Conventional Commits：

```
feat(module): 功能描述
fix(module): 修复描述
docs(module): 文档更新
style(module): 代码格式调整
refactor(module): 重构
test(module): 测试相关
chore(module): 构建/工具相关
```

## 测试

### 前端测试

```bash
cd frontend
npm run lint
```

### 后端测试

```bash
cd backend
mvn test
```

## 构建和部署

### 前端构建

```bash
cd frontend
npm run build
```

### 后端构建

```bash
cd backend
mvn clean package -DskipTests
```

## API文档

启动后端后访问Swagger文档：http://localhost:8080/api/swagger-ui.html

## 开发工具

- **前端开发**：VS Code
- **后端开发**：IntelliJ IDEA
- **数据库管理**：Navicat / DBeaver
- **API测试**：Postman

## 许可证

MIT
