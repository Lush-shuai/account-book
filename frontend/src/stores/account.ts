import { ref } from 'vue'
import { defineStore } from 'pinia'
import type { Account } from '@/api/account'
import * as accountApi from '@/api/account'

export const useAccountStore = defineStore('account', () => {
  const accounts = ref<Account[]>([])
  const defaultAccount = ref<Account | null>(null)
  const loading = ref(false)

  // 获取账户列表
  const fetchAccounts = async () => {
    loading.value = true
    try {
      const response = await accountApi.getAccountList()
      accounts.value = response.data
      // 找到默认账户
      const defaultAcc = accounts.value.find(acc => acc.isDefault === 1)
      if (defaultAcc) {
        defaultAccount.value = defaultAcc
      }
    } finally {
      loading.value = false
    }
  }

  // 创建账户
  const createAccount = async (data: accountApi.AccountCreateRequest) => {
    const response = await accountApi.createAccount(data)
    const newAccount = response.data
    accounts.value.push(newAccount)
    if (newAccount.isDefault === 1) {
      defaultAccount.value = newAccount
    }
    return newAccount
  }

  // 更新账户
  const updateAccount = async (id: number, data: accountApi.AccountUpdateRequest) => {
    const response = await accountApi.updateAccount(id, data)
    const updated = response.data
    const index = accounts.value.findIndex(acc => acc.id === id)
    if (index !== -1) {
      accounts.value[index] = updated
    }
    if (updated.isDefault === 1) {
      defaultAccount.value = updated
    }
    return updated
  }

  // 删除账户
  const deleteAccount = async (id: number) => {
    await accountApi.deleteAccount(id)
    const index = accounts.value.findIndex(acc => acc.id === id)
    if (index !== -1) {
      accounts.value.splice(index, 1)
    }
    // 如果删除的是默认账户，清空默认账户
    if (defaultAccount.value?.id === id) {
      defaultAccount.value = null
    }
  }

  // 设置默认账户
  const setDefaultAccount = async (id: number) => {
    await accountApi.setDefaultAccount(id)
    // 更新本地状态
    accounts.value.forEach(acc => {
      acc.isDefault = acc.id === id ? 1 : 0
    })
    const newDefault = accounts.value.find(acc => acc.id === id)
    if (newDefault) {
      defaultAccount.value = newDefault
    }
  }

  // 获取默认账户
  const fetchDefaultAccount = async () => {
    const response = await accountApi.getDefaultAccount()
    const account = response.data
    defaultAccount.value = account
    return account
  }

  return {
    accounts,
    defaultAccount,
    loading,
    fetchAccounts,
    createAccount,
    updateAccount,
    deleteAccount,
    setDefaultAccount,
    fetchDefaultAccount
  }
})
