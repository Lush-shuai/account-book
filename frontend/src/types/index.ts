// 用户类型
export interface User {
  id: number
  nickname: string
  avatar?: string
  phone?: string
}

// API响应类型
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

// 登录请求
export interface LoginRequest {
  code: string
}

// 登录响应
export interface LoginResponse {
  token: string
  userInfo: User
}

// 更新用户请求
export interface UpdateUserRequest {
  nickname?: string
  avatar?: string
}

// 分类类型
export interface Category {
  id: number
  name: string
  type: number // 1-支出，2-收入
  icon: string
  color: string
  sortOrder: number
  isPreset: number // 0-自定义，1-预设
  usageCount?: number // 使用次数
}

// 创建分类请求
export interface CreateCategoryRequest {
  name: string
  type: number
  icon: string
  color: string
  sortOrder?: number
}

// 更新分类请求
export interface UpdateCategoryRequest {
  name?: string
  icon?: string
  color?: string
  sortOrder?: number
}

