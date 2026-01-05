// 通用响应类型
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 用户类型
export interface User {
  id: number
  nickname: string
  avatar?: string
  phone?: string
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

// API响应
export interface ApiResult<T> {
  code: number
  message: string
  data: T
}
