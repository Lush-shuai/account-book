import request from '@/utils/request'

export interface StatisticsOverview {
  totalIncome: number
  totalExpense: number
  balance: number
  transactionCount: number
}

export interface CategoryStatistics {
  categoryId: number
  categoryName: string
  categoryIcon: string
  categoryColor: string
  amount: number
  count: number
  percentage: number
}

export interface TrendData {
  date: string
  income: number
  expense: number
  count: number
}

// 获取统计概览
export const getStatisticsOverview = (params: {
  startDate: string
  endDate: string
  type?: string
}) => {
  return request.get<StatisticsOverview>('/statistics/overview', params)
}

// 获取分类统计
export const getCategoryStatistics = (params: {
  startDate: string
  endDate: string
  type: string
  limit?: number
}) => {
  return request.get<CategoryStatistics[]>('/statistics/category', params)
}

// 获取趋势数据
export const getTrendData = (params: {
  startDate: string
  endDate: string
  periodType?: string
}) => {
  return request.get<TrendData[]>('/statistics/trend', params)
}
