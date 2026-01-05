import request from '@/utils/request'

export interface Account {
  id: number
  name: string
  type: string // cash, bank, alipay, wechat, credit, other
  balance: number
  isDefault: number // 0-否, 1-是
}

export interface AccountCreateRequest {
  name: string
  type: string
  balance: number
  isDefault?: number
}

export interface AccountUpdateRequest {
  id: number
  name: string
  type: string
  balance: number
  isDefault?: number
}

// 获取账户列表
export const getAccountList = () => {
  return request.get<Account[]>('/account/list')
}

// 获取账户详情
export const getAccountById = (id: number) => {
  return request.get<Account>(`/account/${id}`)
}

// 创建账户
export const createAccount = (data: AccountCreateRequest) => {
  return request.post<Account>('/account', data)
}

// 更新账户
export const updateAccount = (id: number, data: AccountUpdateRequest) => {
  return request.put<Account>(`/account/${id}`, data)
}

// 删除账户
export const deleteAccount = (id: number) => {
  return request.delete(`/account/${id}`)
}

// 设置默认账户
export const setDefaultAccount = (id: number) => {
  return request.put(`/account/${id}/default`)
}

// 获取默认账户
export const getDefaultAccount = () => {
  return request.get<Account>('/account/default')
}
