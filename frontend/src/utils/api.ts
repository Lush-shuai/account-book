import type { ApiResult } from '@/types/api'
import type { LoginRequest, LoginResponse, UpdateUserRequest, User } from '@/types/api'

// 临时模拟 uni API（实际项目使用微信小程序原生API）
const mockUniApi = {
  login: async (options: any) => {
    console.log('模拟uni.login调用:', options)
    return { code: 'mock_code_' + Date.now() }
  },
  chooseImage: async (options: any) => {
    console.log('模拟uni.chooseImage调用:', options)
    return { tempFilePath: '/tmp/mock_image.jpg' }
  },
  uploadFile: async (options: any) => {
    console.log('模拟uni.uploadFile调用:', options)
    return { data: 'https://example.com/avatar.jpg' }
  },
  chooseMessage: async (options: any) => {
    console.log('模拟uni.chooseMessage调用:', options)
    return { index: 1 }
  },
  showModal: async (options: any) => {
    console.log('模拟uni.showModal调用:', options)
    return { confirm: true }
  },
  setStorage: async (key: string, data: any) => {
    console.log(`模拟uni.setStorage: ${key}`, data)
    if (typeof data === 'string') {
      localStorage.setItem(key, data)
    } else {
      localStorage.setItem(key, JSON.stringify(data))
    }
  },
  getStorage: async (key: string) => {
    console.log(`模拟uni.getStorage: ${key}`)
    const value = localStorage.getItem(key)
    if (value && value.startsWith('['"', '{']) {
      return JSON.parse(value)
    }
    return value
  },
  removeStorage: async (key: string) => {
    console.log(`模拟uni.removeStorage: ${key}`)
    localStorage.removeItem(key)
  },
  navigateTo: (url: string) => {
    console.log(`模拟uni.navigateToTo: ${url}`)
    // 实际项目会使用 router.push(url)
    window.location.hash = url
  }
}

// API客户端
const API_BASE_URL = '/api'

class ApiClient {
  async request<T = any>(config: {
    url: string
    method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
    data?: any
    headers?: Record<string, string>
  }): Promise<ApiResult<T>> {
    const { url, method = 'GET', data, headers } = config
    const fullUrl = `${API_BASE_URL}${url}`

    const token = await mockUniApi.getStorage('token')

    const requestOptions: RequestInit = {
      method,
      headers: {
        'Content-Type': 'application/json',
        ...(token && { 'Authorization': `Bearer ${token}` }),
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

  get<T = any>(url: string, params?: any): Promise<ApiResult<T>> {
    const queryString = params ? new URLSearchParams(params).toString() : ''
    const fullUrl = queryString ? `${url}?${queryString}` : url
    return this.request<T>({ url: fullUrl })
  }

  post<T = any>(url: string, data?: any): Promise<ApiResult<T>> {
    return this.request<T>({ url, method: 'POST', data })
  }

  put<T = any>(url: string, data?: any): Promise<ApiResult<T>> {
    return this.request<T>({ url, method: 'PUT', data })
  }

  delete<T = any>(url: string): Promise<ApiResult<T>> {
    return this.request<T>({ url, method: 'DELETE' })
  }
}

export default new ApiClient()
