import { ApiResponse } from '@/types/api'
import type { User } from '@/types'
import type { LoginRequest, LoginResponse, UpdateUserRequest } from '@/types/api'

const API_BASE_URL = import.meta.env.VITE_APP_API_BASE_URL || '/api'

class ApiClient {
  private async request<T = any>(
    url: string,
    method: 'GET' | 'POST' | 'PUT' | 'DELETE' = 'GET',
    data?: any,
    headers?: Record<string, string>
  ): Promise<ApiResponse<T>> {
    const fullUrl = `${API_BASE_URL}${url}`

    const token = localStorage.getItem('token')

    const requestOptions: RequestInit = {
      method,
      headers: {
        'Content-Type': 'application/json',
        ...(token && { Authorization: `Bearer ${token}` }),
        ...headers
      }
    }

    if (data && method !== 'GET') {
      requestOptions.body = JSON.stringify(data)
    }

    try {
      const response = await fetch(fullUrl, requestOptions)
      const result = await response.json()

      if (!response.ok) {
        throw new Error(result.message || '请求失败')
      }

      return result
    } catch (error) {
      console.error('API请求失败:', error)
      throw error
    }
  }

  get<T>(url: string, params?: any): Promise<ApiResponse<T>> {
    const queryString = params ? new URLSearchParams(params).toString() : ''
    const fullUrl = queryString ? `${url}?${queryString}` : url
    return this.request<T>({ url: fullUrl })
  }

  post<T>(url: string, data?: any): Promise<ApiResponse<T>> {
    return this.request<T>({ url, method: 'POST', data })
  }

  put<T>(url: string, data?: any): Promise<ApiResponse<T>> {
    return this.request<T>({ url, method: 'PUT', data })
  }

  delete<T>(url: string): Promise<ApiResponse<T>> {
    return this.request<T>({ url, method: 'DELETE' })
  }
}

const apiClient = new ApiClient()

export const userApi = {
  // 微信登录
  login: (data: LoginRequest): Promise<ApiResponse<LoginResponse>> {
    return apiClient.post<LoginResponse>('/user/login', data)
  },

  // 获取用户信息
  getUserInfo: (): Promise<ApiResponse<User>> {
    return apiClient.get<User>('/user/info')
  },

  // 更新用户信息
  updateUserInfo: (data: UpdateUserRequest): Promise<ApiResponse<User>> => {
    return apiClient.put<User>('/user/info', data)
  },

  // 用户登出
  logout: (): Promise<ApiResponse<null>> => {
    return apiClient.post<null>('/user/logout')
  }
}

export default userApi
