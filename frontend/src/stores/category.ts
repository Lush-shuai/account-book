import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { Category } from '@/types'
import request from '@/utils/request'

export const useCategoryStore = defineStore('category', () => {
  const categories = ref<Category[]>([])
  const loading = ref(false)

  // 获取分类列表
  const fetchCategories = async (type?: number) => {
    loading.value = true
    try {
      const params = type ? { type } : {}
      const response = await request.get<Category[]>('/category/list', params)
      categories.value = response.data
      return response.data
    } finally {
      loading.value = false
    }
  }

  // 创建分类
  const createCategory = async (data: {
    name: string
    type: number
    icon: string
    color: string
  }) => {
    const response = await request.post<Category>('/category', data)
    await fetchCategories()
    return response.data
  }

  // 更新分类
  const updateCategory = async (
    id: number,
    data: {
      name?: string
      icon?: string
      color?: string
    }
  ) => {
    const response = await request.put<Category>(`/category/${id}`, data)
    await fetchCategories()
    return response.data
  }

  // 删除分类
  const deleteCategory = async (id: number) => {
    await request.delete(`/category/${id}`)
    await fetchCategories()
  }

  // 更新排序
  const updateSortOrder = async (categoryIds: number[]) => {
    await request.put('/category/sort', categoryIds)
    await fetchCategories()
  }

  // 初始化预设分类
  const initPresetCategories = async () => {
    await request.post('/category/init')
    await fetchCategories()
  }

  // 按类型获取分类
  const getCategoriesByType = (type: number) => {
    return categories.value.filter(c => c.type === type)
  }

  return {
    categories,
    loading,
    fetchCategories,
    createCategory,
    updateCategory,
    deleteCategory,
    updateSortOrder,
    initPresetCategories,
    getCategoriesByType
  }
})
