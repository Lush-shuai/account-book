import { ref, computed } from 'vue'
import type { User } from '@/types'
import { toast } from '@/components/useToast'

// 模拟 uni API（实际项目使用微信小程序原生API）
const mockUniApi = {
  login: async (options: any): Promise<{ code: string }> => {
    console.log('模拟uni.login调用:', options)
    return { code: 'mock_code_' + Date.now() }
  },
  chooseImage: async (options: any): Promise<{ tempFilePath: string }> => {
    console.log('模拟uni.chooseImage调用:', options)
    return { tempFilePath: '/tmp/mock_image.jpg' }
  },
  uploadFile: async (options: any): Promise<{ data: string }> => {
    console.log('模拟uni.uploadFile调用:', options)
    return { data: 'https://example.com/avatar.jpg' }
  },
  showModal: async (options: any): Promise<{ index: number }> => {
    console.log('模拟uni.showModal调用:', options)
    return { index: 1 }
  },
  setStorage: async (key: string, data: any): Promise<void> => {
    console.log(`模拟uni.setStorage: ${key}`, data)
    if (typeof data === 'string') {
      localStorage.setItem(key, data)
    } else {
      localStorage.setItem(key, JSON.stringify(data))
    }
  },
  getStorage: async (key: string): Promise<any> => {
    console.log(`模拟uni.getStorage: ${key}`)
    const value = localStorage.getItem(key)
    if (value && (value.startsWith('[') || value.startsWith('{'))) {
      return JSON.parse(value)
    }
    return value
  },
  removeStorage: async (key: string): Promise<void> => {
    console.log(`模拟uni.removeStorage: ${key}`)
    localStorage.removeItem(key)
  },
  navigateTo: async (url: string): Promise<void> => {
    console.log(`模拟uni.navigateToTo: ${url}`)
    // 实际项目使用 uni.navigateTo 或 router.push
    window.location.hash = url
  }
}

// API客户端
const API_BASE_URL = '/api'

class ApiClient {
  private async request<T = any>(config: {
    url: string
    method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
    data?: any
    headers?: Record<string, string>
  }): Promise<ApiResult<T>> {
    const { url, method = 'GET', data, headers } = config
    const fullUrl = `${API_BASE_URL}${url}`

    const token = localStorage.getItem('token')
    const userInfo = localStorage.getItem('userInfo')
    let userId: string | null = null
    
    // 从本地存储获取用户ID
    if (userInfo) {
      try {
        const user = JSON.parse(userInfo)
        if (user && user.id) {
          userId = user.id.toString()
        }
      } catch (error) {
        console.error('Failed to parse userInfo:', error)
      }
    }

    const requestOptions: RequestInit = {
      method,
      headers: {
        'Content-Type': 'application/json',
        ...(token && { 'Authorization': `Bearer ${token}` }),
        ...(userId && { 'X-User-Id': userId }),
        ...headers
      }
    }

    if (data && method !== 'GET') {
      requestOptions.body = JSON.stringify(data)
    }

    try {
      const response = await fetch(fullUrl, requestOptions)
      
      // 尝试解析 JSON
      let result: any
      try {
        result = await response.json()
      } catch (e) {
        const errorMsg = '服务器响应格式错误'
        toast.error(errorMsg)
        throw new Error(errorMsg)
      }

      // 检查业务状态码（优先检查业务逻辑错误）
      if (result.code !== undefined && result.code !== 200 && result.code !== 0) {
        const errorMsg = result.message || result.msg || '操作失败'
        toast.error(errorMsg)
        throw new Error(errorMsg)
      }

      // 检查 HTTP 状态码
      if (!response.ok) {
        const errorMsg = result.message || result.msg || '请求失败'
        toast.error(errorMsg)
        throw new Error(errorMsg)
      }

      return result
    } catch (error: any) {
      console.error('API请求失败:', error)
      // 如果错误已经被处理过（已显示toast），直接抛出
      if (error.message) {
        throw error
      }
      // 处理网络错误或其他未预期的异常
      const errorMsg = error.message === 'Failed to fetch' || error.message?.includes('NetworkError')
        ? '网络连接失败，请检查网络设置'
        : '系统异常，请稍后重试'
      toast.error(errorMsg)
      throw new Error(errorMsg)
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
