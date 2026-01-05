import request from '@/utils/request'

export interface Transaction {
  id: number
  type: string // income, expense, transfer
  categoryId: number
  categoryName?: string
  categoryIcon?: string
  categoryColor?: string
  accountId: number
  accountName?: string
  toAccountId?: number
  toAccountName?: string
  amount: number
  remark?: string
  transactionDate: string
  status: string
}

export interface TransactionCreateRequest {
  type: string
  categoryId?: number
  accountId: number
  toAccountId?: number
  amount: number
  remark?: string
  transactionDate: string
}

export interface TransactionUpdateRequest extends TransactionCreateRequest {
  id: number
}

// 获取交易列表
export const getTransactionList = (params?: {
  type?: string
  startDate?: string
  endDate?: string
  keyword?: string
}) => {
  return request.get<Transaction[]>('/transaction/list', params)
}

// 获取交易详情
export const getTransactionById = (id: number) => {
  return request.get<Transaction>(`/transaction/${id}`)
}

// 创建交易
export const createTransaction = (data: TransactionCreateRequest) => {
  return request.post<Transaction>('/transaction', data)
}

// 更新交易
export const updateTransaction = (id: number, data: TransactionUpdateRequest) => {
  return request.put<Transaction>(`/transaction/${id}`, data)
}

// 删除交易
export const deleteTransaction = (id: number) => {
  return request.delete(`/transaction/${id}`)
}
