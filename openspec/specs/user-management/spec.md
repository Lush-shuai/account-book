# user-management Specification

## Purpose
TBD - created by archiving change analyze-requirements-and-ui-design. Update Purpose after archive.
## 需求
### 需求：微信登录
已实现系统用户通过微信授权登录应用的功能。

#### 场景：用户首次登录（已实现）
- **当** 用户点击"微信登录"按钮
- **那么** 系统调用微信登录API获取code
- **当** 获取到code后
- **那么** 系统将code发送到后端换取用户信息和token
- **当** 后端返回成功
- **那么** 保存token到本地存储并跳转到首页
- **实现说明**：
  - 前端：LoginPage.vue 实现登录界面和逻辑
  - 后端：POST /user/login 接口实现
  - 自动保存 token 和 userInfo 到 localStorage

#### 场景：用户已登录（已实现）
- **当** 用户打开应用且token有效
- **那么** 系统自动登录并进入首页
- **实现说明**：
  - 路由守卫自动检查登录状态
  - userStore.initFromStorage() 恢复用户信息

### 需求：用户信息管理
已实现用户基本信息管理功能。

#### 场景：查看用户信息（已实现）
- **当** 用户进入"我的"页面
- **那么** 显示用户头像、昵称和手机号
- **实现说明**：
  - ProfilePage.vue 展示用户信息
  - GET /user/info 接口自动添加 X-User-Id 请求头

#### 场景：修改用户昵称（已实现）
- **当** 用户点击编辑昵称
- **那么** 显示输入框供用户修改
- **当** 用户保存修改
- **那么** 更新后端数据并刷新显示
- **实现说明**：
  - PUT /user/info 接口支持昵称更新
  - 统一错误处理和提示

### 需求：用户登出
已实现安全退出功能。

#### 场景：用户主动登出（已实现）
- **当** 用户点击退出登录按钮
- **那么** 显示确认对话框
- **当** 用户确认退出
- **那么** 清除本地token和用户信息并跳转到登录页
- **实现说明**：
  - userStore.logout() 清理所有用户数据
  - 自动跳转到登录页面

